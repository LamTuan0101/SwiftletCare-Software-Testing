package com.swiftletcare.iot;

import static org.junit.jupiter.api.Assertions.*;

import com.swiftletcare.api.ApiError;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TelemetryValidatorTest {
  private static final Instant NOW = Instant.parse("2026-01-01T00:00:00Z");
  private static final Clock CLOCK = Clock.fixed(NOW, ZoneOffset.UTC);

  @ParameterizedTest
  @CsvSource({"-10,true", "-10.01,false", "60,true", "60.01,false", "NaN,false", "Infinity,false"})
  void temperatureBoundsAndFiniteValues(double temperature, boolean valid) {
    // Arrange: giữ cố định ba cảm biến còn lại. Chọn ngay tại biên, sát ngoài biên và số không hữu hạn.
    var sample = new Ingestion.Payload("evt", "SIM-001", NOW, temperature, 65.0, 500.0, 100.0, "OK");

    // Act và Assert: dữ liệu trong miền được chấp nhận. Ngoài miền trả VALIDATION_ERROR.
    if (valid) {
      assertDoesNotThrow(() -> TelemetryValidator.validate(sample, CLOCK));
    } else {
      var failure = assertThrows(ApiError.Failure.class, () -> TelemetryValidator.validate(sample, CLOCK));
      assertEquals("VALIDATION_ERROR", failure.code);
    }
  }

  @ParameterizedTest
  @CsvSource({"OK,false", "PARTIAL_ERROR,true", "ERROR,false"})
  void partitionsByStatusWhenOneSensorIsMissing(String status, boolean valid) {
    // Arrange: một cảm biến mất dữ liệu. Thay đổi status để đi qua các lớp tương đương.
    var sample = new Ingestion.Payload("evt", "SIM-001", NOW, 28.0, null, 500.0, 100.0, status);

    // Act và Assert: chỉ PARTIAL_ERROR phù hợp với nhóm dữ liệu này.
    if (valid) {
      assertDoesNotThrow(() -> TelemetryValidator.validate(sample, CLOCK));
    } else {
      assertThrows(ApiError.Failure.class, () -> TelemetryValidator.validate(sample, CLOCK));
    }
  }

  @Test
  void timestampAcceptsExactFutureLimit() {
    // Dùng Clock cố định để nhận ra đúng biên 300 giây và phần thời gian vượt biên.
    assertTrue(TelemetryValidator.validTimestamp(NOW.plusSeconds(300), CLOCK));
    assertFalse(TelemetryValidator.validTimestamp(NOW.plusSeconds(300).plusNanos(1), CLOCK));
    assertFalse(TelemetryValidator.validTimestamp(null, CLOCK));
  }
}
