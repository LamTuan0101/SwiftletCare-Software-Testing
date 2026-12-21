package com.swiftletcare.iot;

import com.swiftletcare.api.ApiError;
import com.swiftletcare.management.DeviceRepository;
import com.swiftletcare.management.ZoneRepository;
import com.swiftletcare.security.Access;
import jakarta.validation.Valid;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Profile({"demo", "test"})
@RequestMapping("/api/simulation")
public class SimulationController {
  private record Scope(long houseId, long zoneId) {}

  private final DeviceRepository devices;
  private final ZoneRepository zones;
  private final Access access;
  private final Ingestion ingestion;
  private final DeviceEvents events;

  public SimulationController(DeviceRepository devices, ZoneRepository zones, Access access,
      Ingestion ingestion, DeviceEvents events) {
    this.devices = devices;
    this.zones = zones;
    this.access = access;
    this.ingestion = ingestion;
    this.events = events;
  }

  @PostMapping("/telemetry")
  public ResponseEntity<Ingestion.Stored> telemetry(@AuthenticationPrincipal Jwt jwt,
      @Valid @RequestBody Ingestion.Payload payload) {
    var scope = scope(jwt, payload.device_id());
    var stored = ingestion.store(scope.houseId(), scope.zoneId(), payload);
    return ResponseEntity.status(stored.inserted() ? 201 : 200).body(stored);
  }

  @PostMapping("/heartbeat")
  public ResponseEntity<Void> heartbeat(@AuthenticationPrincipal Jwt jwt,
      @Valid @RequestBody Ingestion.Heartbeat payload) {
    var scope = scope(jwt, payload.device_id());
    ingestion.heartbeat(scope.houseId(), scope.zoneId(), payload);
    return ResponseEntity.noContent().build();
  }

  @PostMapping("/sensor-events")
  public ResponseEntity<Void> sensorEvent(@AuthenticationPrincipal Jwt jwt,
      @Valid @RequestBody DeviceEvents.Event payload) {
    var scope = scope(jwt, payload.device_id());
    events.accept(scope.houseId(), scope.zoneId(), payload);
    return ResponseEntity.noContent().build();
  }

  private Scope scope(Jwt jwt, String code) {
    var device = devices.findByDeviceId(code).orElseThrow(ApiError::missing);
    access.requireDevice(jwt, device.id, Access.Permission.WRITE);
    var zone = zones.findById(device.zoneId).orElseThrow(ApiError::missing);
    return new Scope(zone.houseId, zone.id);
  }
}
