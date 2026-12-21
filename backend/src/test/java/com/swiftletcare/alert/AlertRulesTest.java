package com.swiftletcare.alert;

import static org.junit.jupiter.api.Assertions.*;

import com.swiftletcare.alert.AlertRules.Sample;
import com.swiftletcare.alert.AlertRules.Thresholds;
import java.time.Instant;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class AlertRulesTest {
  private static final Thresholds RULES = new Thresholds(
      65.0, 70.0, 24.0, 32.0, 1.0, null, 1_000.0, null, 400.0);

  @ParameterizedTest
  @CsvSource(value = {"64;38;LOW_HUMIDITY", "65;38;HIGH_TEMPERATURE", "65;32;NONE"},
      delimiter = ';', nullValues = "NONE")
  void picksFirstReasonUsingDecisionTable(double humidity, double temperature, String expected) {
    // Arrange: bảng kết hợp độ ẩm thấp và nhiệt độ cao để thấy thứ tự ưu tiên.
    var sample = sample(humidity, temperature);

    // Act và Assert: khi có hai vi phạm, ba mẫu giống nhau dùng nguyên nhân độ ẩm trước.
    assertEquals(expected, AlertRules.threeConsecutive(RULES, Collections.nCopies(3, sample)));
  }

  @Test
  void traversesMissingAndMixedReasonsAndRecoveryBranches() {
    // Arrange: mẫu vừa hết vi phạm nhưng chưa qua hysteresis và mẫu đúng mốc phục hồi.
    var hot = sample(75, 34);
    var cold = sample(75, 23);
    var almostHealthy = sample(75, 31.5);
    var healthy = sample(70, 31);

    // Act và Assert: đủ ba mẫu vẫn chưa tạo cảnh báo nếu nguyên nhân thay đổi.
    assertNull(AlertRules.threeConsecutive(RULES, List.of(hot, hot)));
    assertNull(AlertRules.threeConsecutive(RULES, List.of(hot, cold, hot)));
    assertFalse(AlertRules.healthy(RULES, almostHealthy));
    assertTrue(AlertRules.healthy(RULES, healthy));
  }

  private static Sample sample(double humidity, double temperature) {
    return new Sample(humidity, temperature, 500.0, 100.0, "OK", Instant.EPOCH);
  }
}
