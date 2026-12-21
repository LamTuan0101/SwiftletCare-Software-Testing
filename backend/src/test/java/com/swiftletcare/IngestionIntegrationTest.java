package com.swiftletcare;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.swiftletcare.alert.AlertEngine;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.net.http.WebSocketHandshakeException;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.ExecutionException;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class IngestionIntegrationTest {
  @Autowired MockMvc mvc;
  @Autowired JdbcTemplate db;
  @Autowired JwtEncoder encoder;
  @Autowired AlertEngine alerts;
  @LocalServerPort int port;

  private long house, foreignHouse, zone, device, ownerId, viewerId, outsiderId;
  private String code, owner, viewer, outsider;
  private Instant now;

  @BeforeEach
  void fixture() {
    house = add("insert into swiftletcare.houses(name,active) values('Ingestion scope',true) returning id");
    foreignHouse = add("insert into swiftletcare.houses(name,active) values('Other scope',true) returning id");
    zone = add("insert into swiftletcare.zones(house_id,name,active) values(?,'Zone',true) returning id", house);
    code = "SIM-" + UUID.randomUUID();
    device = add("""
        insert into swiftletcare.devices(zone_id,device_id,name,type,enabled)
        values(?,?,'Simulation fixture','SENSOR',true) returning id
        """, zone, code);
    db.update("insert into swiftletcare.zone_configs(zone_id,temp_max,temp_hysteresis) values(?,32,1)", zone);
    ownerId = user(house, "OWNER");
    viewerId = user(house, "VIEWER");
    outsiderId = user(foreignHouse, "OWNER");
    now = Instant.now();
    owner = token(ownerId, now);
    viewer = token(viewerId, now);
    outsider = token(outsiderId, now);
  }

  @AfterEach
  void deleteFixture() {
    db.update("delete from swiftletcare.alert_histories where alert_id in (select id from swiftletcare.alerts where zone_id=?)", zone);
    db.update("delete from swiftletcare.alerts where zone_id=?", zone);
    db.update("delete from swiftletcare.telemetry where device_id=?", device);
    db.update("delete from swiftletcare.devices where id=?", device);
    db.update("delete from swiftletcare.zone_configs where zone_id=?", zone);
    db.update("delete from swiftletcare.zones where id=?", zone);
    db.update("delete from swiftletcare.house_memberships where house_id in (?,?)", house, foreignHouse);
    db.update("delete from swiftletcare.users where id in (?,?,?)", ownerId, viewerId, outsiderId);
    db.update("delete from swiftletcare.houses where id in (?,?)", house, foreignHouse);
  }

  @Test
  void checksAuthenticationScopeAndPayloadThroughMockMvc() throws Exception {
    // Arrange: cùng dữ liệu gửi lần lượt từ khách, Viewer, Owner nhà khác và Owner hợp lệ.
    String sample = payload("role", now, "29", "65", "500", "100", "OK");

    // Act và Assert: Spring Security kiểm tra JWT, Access kiểm tra phạm vi, service nhận mẫu hợp lệ.
    submit(sample, null).andExpect(status().isUnauthorized());
    submit(sample, viewer).andExpect(status().isForbidden());
    submit(sample, outsider).andExpect(status().isForbidden());
    submit(sample.replace("\"OK\"", "\"PARTIAL_ERROR\""), owner)
        .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    submit(sample.replace("\"light\":100", "\"light\":100,\"extra\":1"), owner).andExpect(status().isBadRequest());
    submit(payload("future", now.plusSeconds(600), "29", "65", "500", "100", "OK"), owner)
        .andExpect(status().isBadRequest());
    assertThat(rows()).isZero();
    submit(sample, owner).andExpect(status().isCreated())
        .andExpect(jsonPath("$.data.eventId").value("role"))
        .andExpect(jsonPath("$.inserted").value(true));
    db.update("update swiftletcare.devices set enabled=false where id=?", device);
    submit(payload("disabled", now, "29", "65", "500", "100", "OK"), owner).andExpect(status().isBadRequest());
    assertThat(rows()).isEqualTo(1);
  }

  @Test
  void validatesAllMeasurementLimitsAndStatusPartitions() throws Exception {
    submit(payload("min", now, "-10", "0", "0", "0", "OK"), owner).andExpect(status().isCreated());
    submit(payload("max", now, "60", "100", "5000", "100000", "OK"), owner).andExpect(status().isCreated());
    submit(payload("partial", now, "null", "45", "null", "100", "PARTIAL_ERROR"), owner)
        .andExpect(status().isCreated()).andExpect(jsonPath("$.data.temperature").doesNotExist());
    submit(payload("all-null", now, "null", "null", "null", "null", "ERROR"), owner)
        .andExpect(status().isCreated());
    for (var values : new String[][]{
        {"-10.01","50","500","100"}, {"60.01","50","500","100"},
        {"28","-0.01","500","100"}, {"28","100.01","500","100"},
        {"28","50","-1","100"}, {"28","50","5001","100"},
        {"28","50","500","-1"}, {"28","50","500","100001"},
        {"\"NaN\"","50","500","100"}, {"28","\"Infinity\"","500","100"},
        {"28","50","\"-Infinity\"","100"}, {"28","50","500","\"NaN\""}}) {
      submit(payload("invalid", now, values[0], values[1], values[2], values[3], "OK"), owner)
          .andExpect(status().isBadRequest());
    }
    assertThat(rows()).isEqualTo(4);
  }

  @Test
  void sameEventIsAtomicAndConflictingReplayDoesNotChangeHistory() throws Exception {
    String sample = payload("concurrent", now, "29", "65", "500", "100", "OK");
    try (var executor = java.util.concurrent.Executors.newFixedThreadPool(2)) {
      var first = executor.submit(() -> submit(sample, owner).andReturn().getResponse().getStatus());
      var second = executor.submit(() -> submit(sample, owner).andReturn().getResponse().getStatus());
      assertThat(java.util.List.of(first.get(10, TimeUnit.SECONDS), second.get(10, TimeUnit.SECONDS)))
          .containsExactlyInAnyOrder(200, 201);
    }
    submit(sample, owner).andExpect(status().isOk()).andExpect(jsonPath("$.inserted").value(false));
    submit(sample.replace("\"temperature\":29", "\"temperature\":31"), owner).andExpect(status().isConflict())
        .andExpect(jsonPath("$.code").value("DUPLICATE_EVENT"));
    assertThat(rows()).isEqualTo(1);
    mvc.perform(auth(get("/api/v1/devices/" + device + "/telemetry/latest"), viewer))
        .andExpect(status().isOk()).andExpect(jsonPath("$.temperature").value(29.0));
    mvc.perform(auth(get("/api/v1/devices/" + device + "/telemetry")
        .param("from", now.minusSeconds(1).toString()).param("to", now.plusSeconds(1).toString()), viewer))
        .andExpect(status().isOk()).andExpect(jsonPath("$.page.totalElements").value(1));
    mvc.perform(auth(get("/api/v1/devices/" + device + "/telemetry/latest"), outsider))
        .andExpect(status().isForbidden());
  }

  @Test
  void databaseRejectsWriteAndRetryPersistsExactlyOneRecord() throws Exception {
    // Arrange: trigger giả lập PostgreSQL lỗi sau thao tác INSERT của một thiết bị kiểm thử.
    String function = "swiftletcare.test_fail_" + device;
    String trigger = "test_fail_" + device;
    db.execute("create function " + function + "() returns trigger language plpgsql as $$ "
        + "begin raise exception 'test write failure'; end; $$");
    db.execute("create trigger " + trigger + " after insert on swiftletcare.telemetry for each row "
        + "when (new.device_id = " + device + ") execute function " + function + "()");
    String sample = payload("retry", now, "35", "65", "500", "100", "OK");

    // Act và Assert: rollback không để lại hàng. Cùng event_id có thể gửi lại sau khi hết lỗi.
    try {
      submit(sample, owner).andExpect(status().isServiceUnavailable());
      assertThat(rows()).isZero();
    } finally {
      db.execute("drop trigger " + trigger + " on swiftletcare.telemetry");
      db.execute("drop function " + function + "()");
    }
    submit(sample, owner).andExpect(status().isCreated());
    assertThat(rows()).isEqualTo(1);
  }

  @Test
  void websocketPublishesCommittedTelemetryAndValidatesCookieOriginAndJwt() throws Exception {
    mvc.perform(auth(get("/api/v1/devices/" + device), token(ownerId, now.minusSeconds(1_000))))
        .andExpect(status().isUnauthorized());
    db.update("update swiftletcare.users set active=false where id=?", ownerId);
    mvc.perform(auth(get("/api/v1/devices/" + device), owner)).andExpect(status().isUnauthorized());
    db.update("update swiftletcare.users set active=true where id=?", ownerId);

    try (var http = HttpClient.newHttpClient()) {
      URI uri = URI.create("ws://localhost:" + port + "/ws/devices/" + device);
      var messages = new LinkedBlockingQueue<String>();
      var socket = http.newWebSocketBuilder().header("Cookie", "SC_WS=" + owner)
          .header("Origin", "http://localhost:5173").buildAsync(uri, new WebSocket.Listener() {
            @Override public java.util.concurrent.CompletionStage<?> onText(WebSocket ws, CharSequence data, boolean last) {
              if (last) messages.add(data.toString());
              ws.request(1);
              return CompletableFuture.completedFuture(null);
            }
          }).get(5, TimeUnit.SECONDS);
      try {
        submit(payload("broadcast", now, "29", "65", "500", "100", "OK"), owner).andExpect(status().isCreated());
        assertThat(messages.poll(5, TimeUnit.SECONDS)).contains("telemetry.updated", "broadcast");
        assertThat(rows()).isEqualTo(1);
      } finally {
        socket.sendClose(WebSocket.NORMAL_CLOSURE, "done").get(3, TimeUnit.SECONDS);
      }
      var refused = http.newWebSocketBuilder().header("Authorization", "Bearer " + owner)
          .header("Origin", "http://untrusted.example").buildAsync(uri, new WebSocket.Listener() {});
      assertThat(Assertions.assertThrows(ExecutionException.class, () -> refused.get(5, TimeUnit.SECONDS)))
          .hasCauseInstanceOf(WebSocketHandshakeException.class);
    }
  }

  @Test
  void simulatedDiagnosticsAndHeartbeatUseTheAlertEngine() throws Exception {
    String heartbeat = """
        {"device_id":"%s","timestamp":"%s"}
        """.formatted(code, now);
    action("/heartbeat", heartbeat, owner).andExpect(status().isNoContent());
    assertThat(db.queryForObject("select online from swiftletcare.devices where id=?", Boolean.class, device)).isTrue();
    db.update("update swiftletcare.devices set last_seen_at=clock_timestamp()-interval '15 seconds' where id=?", device);
    alerts.scanOffline();
    assertThat(activeAlert("DEVICE_OFFLINE")).isEqualTo(1);
    action("/heartbeat", heartbeat, owner).andExpect(status().isNoContent());
    assertThat(activeAlert("DEVICE_OFFLINE")).isZero();

    String diagnostic = """
        {"device_id":"%s","timestamp":"%s","event_type":"SENSOR_FAULT","sensor":"temperature","reason":"Demo"}
        """.formatted(code, now);
    action("/sensor-events", diagnostic, viewer).andExpect(status().isForbidden());
    action("/sensor-events", diagnostic, owner).andExpect(status().isNoContent());
    assertThat(activeAlert("SENSOR_FAULT")).isEqualTo(1);
    action("/sensor-events", diagnostic.replace("SENSOR_FAULT", "SENSOR_RECOVERED"), owner)
        .andExpect(status().isNoContent());
    assertThat(activeAlert("SENSOR_FAULT")).isZero();
  }

  private String payload(String event, Instant time, String temperature, String humidity,
      String co2, String light, String status) {
    return """
        {"event_id":"%s","device_id":"%s","timestamp":"%s","temperature":%s,
          "humidity":%s,"co2":%s,"light":%s,"sensor_status":"%s"}
        """.formatted(event, code, time, temperature, humidity, co2, light, status);
  }

  private ResultActions submit(String body, String token) throws Exception {
    return action("/telemetry", body, token);
  }

  private ResultActions action(String path, String body, String token) throws Exception {
    return mvc.perform(auth(post("/api/simulation" + path).contentType(MediaType.APPLICATION_JSON).content(body), token));
  }

  private MockHttpServletRequestBuilder auth(MockHttpServletRequestBuilder request, String token) {
    return token == null ? request : request.header("Authorization", "Bearer " + token);
  }

  private long add(String sql, Object... args) {
    return db.queryForObject(sql, Long.class, args);
  }

  private long rows() {
    return add("select count(*) from swiftletcare.telemetry where device_id=?", device);
  }

  private long activeAlert(String type) {
    return add("select count(*) from swiftletcare.alerts where zone_id=? and type=? and cleared_at is null", zone, type);
  }

  private long user(long houseId, String role) {
    long id = add("""
        insert into swiftletcare.users(email,password_hash,role,active) values(?,'unused','OWNER',true) returning id
        """, UUID.randomUUID() + "@test.invalid");
    db.update("insert into swiftletcare.house_memberships(user_id,house_id,role,active,joined_at) values(?,?,?,true,now())",
        id, houseId, role);
    return id;
  }

  private String token(long id, Instant issuedAt) {
    return encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(),
        JwtClaimsSet.builder().issuer("swiftletcare").subject(Long.toString(id)).issuedAt(issuedAt)
            .expiresAt(issuedAt.plusSeconds(600)).build())).getTokenValue();
  }
}
