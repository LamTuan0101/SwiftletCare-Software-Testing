package com.swiftletcare.config;

import com.swiftletcare.iot.Ingestion;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@Configuration
@Profile("demo")
public class DemoData {
  private record DemoZone(long houseId, long zoneId, String code, Instant seededAt) {}

  @Bean
  ApplicationRunner demoSeed(JdbcTemplate db, BCryptPasswordEncoder encoder,
      PlatformTransactionManager manager, Ingestion ingestion,
      @Value("${DEMO_ADMIN_PASSWORD}") String adminPassword,
      @Value("${DEMO_OWNER_PASSWORD}") String ownerPassword,
      @Value("${DEMO_VIEWER_PASSWORD}") String viewerPassword) {
    return args -> {
      new TransactionTemplate(manager).executeWithoutResult(status -> {
        db.queryForList("select pg_advisory_xact_lock(613, 21)");
        if (Boolean.TRUE.equals(db.queryForObject("""
            select exists(select 1 from swiftletcare.users where email='admin@demo.test')
            """, Boolean.class))) return;

        user(db, encoder, "admin", "ADMIN", adminPassword);
        long owner = user(db, encoder, "owner", "OWNER", ownerPassword);
        long viewer = user(db, encoder, "viewer", "OWNER", viewerPassword);

        long first = house(db, "Nhà yến Demo 1", "SIM-001", owner);
        house(db, "Nhà yến Demo 2", "SIM-002", owner);
        membership(db, first, viewer, "VIEWER");
      });

      // Dùng luồng xử lý thật để sinh ba mẫu vi phạm và bản ghi lịch sử cảnh báo.
      // ID và timestamp ổn định để lần chạy sau có thể hoàn tất nếu seed bị gián đoạn.
      var zones = db.query("""
          select h.id as house_id, z.id as zone_id, d.device_id, m.joined_at
          from swiftletcare.devices d
          join swiftletcare.zones z on z.id=d.zone_id and z.active
          join swiftletcare.houses h on h.id=z.house_id and h.active
          join swiftletcare.house_memberships m on m.house_id=h.id and m.active and m.role='OWNER'
          join swiftletcare.users u on u.id=m.user_id and u.email='owner@demo.test'
          where d.enabled and d.device_id in ('SIM-001','SIM-002')
          """, (rs, row) -> new DemoZone(rs.getLong("house_id"), rs.getLong("zone_id"),
              rs.getString("device_id"), rs.getTimestamp("joined_at").toInstant()));
      for (var zone : zones) {
        for (int i = 0; i < 3; i++) {
          double temperature = zone.code().equals("SIM-001") ? 38.0 : 28.0;
          ingestion.store(zone.houseId(), zone.zoneId(), new Ingestion.Payload(
              "DEMO-" + i, zone.code(), zone.seededAt().minusSeconds(2L - i),
              temperature, 75.0, 500.0, 100.0, "OK"));
        }
      }
    };
  }

  private long user(JdbcTemplate db, BCryptPasswordEncoder encoder, String name, String role,
      String password) {
    if (password.length() < 12 || password.getBytes(StandardCharsets.UTF_8).length > 72)
      throw new IllegalArgumentException("Demo passwords require at least 12 characters and at most 72 UTF-8 bytes");
    return db.queryForObject("""
        insert into swiftletcare.users(email,password_hash,full_name,role,active)
        values(?,?,?,?,true) returning id
        """, Long.class, name + "@demo.test", encoder.encode(password), name, role);
  }

  private long house(JdbcTemplate db, String name, String code, long owner) {
    long house = db.queryForObject("""
        insert into swiftletcare.houses(name,active) values(?,true) returning id
        """, Long.class, name);
    membership(db, house, owner, "OWNER");
    long zone = db.queryForObject("""
        insert into swiftletcare.zones(house_id,name,active) values(?,'Khu cảm biến',true) returning id
        """, Long.class, house);
    db.update("""
        insert into swiftletcare.zone_configs
          (zone_id,humidity_on,humidity_off,temp_min,temp_max,temp_hysteresis,co2_max,light_max)
        values(?,65,70,24,32,1,1000,400)
        """, zone);
    db.update("""
        insert into swiftletcare.devices(zone_id,device_id,name,type,enabled)
        values(?,?,'Cảm biến giả lập','SENSOR',true)
        """, zone, code);
    return house;
  }

  private void membership(JdbcTemplate db, long house, long user, String role) {
    db.update("""
        insert into swiftletcare.house_memberships(user_id,house_id,role,active,joined_at)
        values(?,?,?,true,clock_timestamp())
        """, user, house, role);
  }
}
