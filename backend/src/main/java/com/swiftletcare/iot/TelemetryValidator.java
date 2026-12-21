package com.swiftletcare.iot;

import com.swiftletcare.api.ApiError;
import java.time.Clock;
import java.time.Instant;

final class TelemetryValidator {
  private TelemetryValidator() {}

  static boolean validTimestamp(Instant timestamp, Clock clock) {
    return timestamp != null && !timestamp.isAfter(clock.instant().plusSeconds(300));
  }

  static void validate(Ingestion.Payload p, Clock clock) {
    if (p == null || p.event_id() == null || p.event_id().isBlank() || p.event_id().length() > 150
        || p.device_id() == null || p.device_id().isBlank() || p.device_id().length() > 100)
      throw ApiError.bad("Event and device IDs are required");
    if (!validTimestamp(p.timestamp(), clock))
      throw ApiError.bad("Invalid measurement timestamp");
    Double[] values = {p.temperature(), p.humidity(), p.co2(), p.light()};
    int present = 0;
    for (Double v : values)
      if (v != null) {
        if (!Double.isFinite(v)) throw ApiError.bad("Measurement must be finite");
        present++;
      }
    // NFR-IOT-004: inclusive measurement ranges; null still represents a failed sensor.
    if (p.temperature() != null && (p.temperature() < -10 || p.temperature() > 60)
        || p.humidity() != null && (p.humidity() < 0 || p.humidity() > 100)
        || p.co2() != null && (p.co2() < 0 || p.co2() > 5000)
        || p.light() != null && (p.light() < 0 || p.light() > 100000))
      throw ApiError.bad("Measurement outside NFR-IOT-004 range");
    String status = present == 4 ? "OK" : present == 0 ? "ERROR" : "PARTIAL_ERROR";
    if (!status.equals(p.sensor_status()))
      throw ApiError.bad("sensor_status inconsistent with null measurements");
  }

}
