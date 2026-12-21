package com.swiftletcare.iot;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.swiftletcare.api.ApiError;
import com.swiftletcare.management.DeviceRepository;
import com.swiftletcare.management.ZoneRepository;
import com.swiftletcare.security.Access;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class SimulationControllerTest {
  @Test
  void missingEventIdReturnsValidationErrorBeforeLookup() throws Exception {
    // Arrange: dùng MockMvc với controller thật và gửi JSON thiếu event_id.
    var devices = mock(DeviceRepository.class);
    var ingestion = mock(Ingestion.class);
    var controller = new SimulationController(devices, mock(ZoneRepository.class),
        mock(Access.class), ingestion, mock(DeviceEvents.class));
    var mvc = MockMvcBuilders.standaloneSetup(controller)
        .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
        .setControllerAdvice(new ApiError()).build();

    // Act và Assert: HTTP 400, JSON giải thích lỗi và không truy cập dữ liệu.
    mvc.perform(post("/api/simulation/telemetry").contentType(MediaType.APPLICATION_JSON)
        .content("""
            {"device_id":"SIM-001","timestamp":"2026-01-01T00:00:00Z","sensor_status":"ERROR"}
            """))
        .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    verifyNoInteractions(devices, ingestion);
  }
}
