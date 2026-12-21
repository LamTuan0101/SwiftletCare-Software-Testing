package com.swiftletcare.alert;

import java.time.Instant;
import java.util.List;

final class AlertRules {
  private AlertRules() {}

  record Thresholds(
    Double rhOn, Double rhOff,
    Double tempMin, Double tempMax, Double hysteresis,
    Double co2Min, Double co2Max,
    Double lightMin, Double lightMax
  ) {}

  record Sample(
    Double humidity, Double temperature,
    Double co2, Double light,
    String status, Instant receivedAt
  ) {}

  static boolean configured(Thresholds c) {
    return c != null && (
        c.rhOn() != null ||
        c.tempMin() != null || c.tempMax() != null ||
        c.co2Min() != null || c.co2Max() != null ||
        c.lightMin() != null || c.lightMax() != null
    );
  }

  static String violation(Thresholds c, Sample s) {
    if (!configured(c)) return null;

    if (c.rhOn() != null && s.humidity() != null
            && s.humidity() < c.rhOn())
        return "LOW_HUMIDITY";

    if (c.tempMin() != null && s.temperature() != null
            && s.temperature() < c.tempMin())
        return "LOW_TEMPERATURE";

    if (c.tempMax() != null && s.temperature() != null
            && s.temperature() > c.tempMax())
        return "HIGH_TEMPERATURE";

    if (c.co2Min() != null && s.co2() != null
            && s.co2() < c.co2Min())
        return "LOW_CO2";

    if (c.co2Max() != null && s.co2() != null
            && s.co2() > c.co2Max())
        return "HIGH_CO2";

    if (c.lightMin() != null && s.light() != null
            && s.light() < c.lightMin())
        return "LOW_LIGHT";

    if (c.lightMax() != null && s.light() != null
            && s.light() > c.lightMax())
        return "HIGH_LIGHT";

    return null;
  }

  static String threeConsecutive(
      Thresholds c, List<Sample> values) {
    if (values.size() != 3) return null;

    String reason = violation(c, values.getFirst());
    if (reason == null) return null;

    for (var sample : values) {
      if (!reason.equals(violation(c, sample))) return null;
    }
    return reason;
  }

  static boolean healthy(Thresholds c, Sample s) {
    if (!configured(c)) return false;

    double hysteresis =
        c.hysteresis() == null ? 0.0 : c.hysteresis();

    if (c.rhOn() != null) {
        double recovery =
            c.rhOff() == null ? c.rhOn() : c.rhOff();

        if (s.humidity() == null || s.humidity() < recovery)
            return false;
    }

    if (c.tempMin() != null &&
            (s.temperature() == null ||
              s.temperature() < c.tempMin() + hysteresis))
        return false;

    if (c.tempMax() != null &&
            (s.temperature() == null ||
              s.temperature() > c.tempMax() - hysteresis))
        return false;

    if (c.co2Min() != null &&
            (s.co2() == null || s.co2() < c.co2Min()))
        return false;

    if (c.co2Max() != null &&
            (s.co2() == null || s.co2() > c.co2Max()))
        return false;

    if (c.lightMin() != null &&
            (s.light() == null || s.light() < c.lightMin()))
        return false;

    if (c.lightMax() != null &&
            (s.light() == null || s.light() > c.lightMax()))
        return false;

    return true;
  }

}
