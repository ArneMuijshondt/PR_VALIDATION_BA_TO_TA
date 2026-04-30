package com.hessers.testrepo.controller;

import tools.jackson.databind.ObjectMapper;
import com.hessers.testrepo.dto.AppointmentResponseDTO;
import com.hessers.testrepo.exception.DailyLimitExceededException;
import com.hessers.testrepo.exception.TimeSlotLimitExceededException;
import com.hessers.testrepo.exception.TimeSlotUnavailableException;
import com.hessers.testrepo.service.AppointmentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AppointmentController.class)
class AppointmentControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @MockitoBean
    AppointmentService appointmentService;

    private String tomorrow() {
        return LocalDate.now().plusDays(1).toString();
    }

    private String asJson(Map<String, Object> map) throws Exception {
        return objectMapper.writeValueAsString(map);
    }

    @Test
    void createAppointment_validRequest_returns201WithAppointmentNumber() throws Exception {
        when(appointmentService.createAppointment(any()))
                .thenReturn(new AppointmentResponseDTO("APP-2026-000001", "CONFIRMED"));

        mockMvc.perform(post("/api/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(asJson(Map.of(
                                "customerName", "Jan Janssen",
                                "email", "jan@example.com",
                                "date", tomorrow(),
                                "timeSlot", "09:00"
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.appointmentNumber").value("APP-2026-000001"))
                .andExpect(jsonPath("$.status").value("CONFIRMED"));
    }

    @Test
    void createAppointment_missingCustomerName_returns400WithFieldError() throws Exception {
        mockMvc.perform(post("/api/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(asJson(Map.of(
                                "email", "jan@example.com",
                                "date", tomorrow(),
                                "timeSlot", "09:00"
                        ))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.fieldErrors").isArray());
    }

    @Test
    void createAppointment_customerNameTooShort_returns400() throws Exception {
        mockMvc.perform(post("/api/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(asJson(Map.of(
                                "customerName", "J",
                                "email", "jan@example.com",
                                "date", tomorrow(),
                                "timeSlot", "09:00"
                        ))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_ERROR"));
    }

    @Test
    void createAppointment_invalidEmail_returns400() throws Exception {
        mockMvc.perform(post("/api/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(asJson(Map.of(
                                "customerName", "Jan Janssen",
                                "email", "not-an-email",
                                "date", tomorrow(),
                                "timeSlot", "09:00"
                        ))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_ERROR"));
    }

    @Test
    void createAppointment_pastDate_returns400() throws Exception {
        mockMvc.perform(post("/api/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(asJson(Map.of(
                                "customerName", "Jan Janssen",
                                "email", "jan@example.com",
                                "date", LocalDate.now().minusDays(1).toString(),
                                "timeSlot", "09:00"
                        ))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_ERROR"));
    }

    @Test
    void createAppointment_timeSlotBeforeOpeningHours_returns400() throws Exception {
        mockMvc.perform(post("/api/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(asJson(Map.of(
                                "customerName", "Jan Janssen",
                                "email", "jan@example.com",
                                "date", tomorrow(),
                                "timeSlot", "07:00"
                        ))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_ERROR"));
    }

    @Test
    void createAppointment_timeSlotAfterClosingHours_returns400() throws Exception {
        mockMvc.perform(post("/api/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(asJson(Map.of(
                                "customerName", "Jan Janssen",
                                "email", "jan@example.com",
                                "date", tomorrow(),
                                "timeSlot", "17:00"
                        ))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_ERROR"));
    }

    @Test
    void createAppointment_timeSlotNotOnGrid_returns400() throws Exception {
        mockMvc.perform(post("/api/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(asJson(Map.of(
                                "customerName", "Jan Janssen",
                                "email", "jan@example.com",
                                "date", tomorrow(),
                                "timeSlot", "09:15"
                        ))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_ERROR"));
    }

    @Test
    void createAppointment_timeSlotUnavailable_returns409() throws Exception {
        when(appointmentService.createAppointment(any())).thenThrow(new TimeSlotUnavailableException());

        mockMvc.perform(post("/api/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(asJson(Map.of(
                                "customerName", "Jan Janssen",
                                "email", "jan@example.com",
                                "date", tomorrow(),
                                "timeSlot", "09:00"
                        ))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errorCode").value("TIME_SLOT_UNAVAILABLE"));
    }

    @Test
    void createAppointment_dailyLimitReached_returns409() throws Exception {
        when(appointmentService.createAppointment(any())).thenThrow(new DailyLimitExceededException());

        mockMvc.perform(post("/api/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(asJson(Map.of(
                                "customerName", "Jan Janssen",
                                "email", "jan@example.com",
                                "date", tomorrow(),
                                "timeSlot", "09:00"
                        ))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errorCode").value("DAILY_LIMIT_REACHED"));
    }

    @Test
    void createAppointment_timeslotLimitReached_returns409() throws Exception {
        when(appointmentService.createAppointment(any())).thenThrow(new TimeSlotLimitExceededException());

        mockMvc.perform(post("/api/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(asJson(Map.of(
                                "customerName", "Jan Janssen",
                                "email", "jan@example.com",
                                "date", tomorrow(),
                                "timeSlot", "09:00"
                        ))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errorCode").value("TIMESLOT_LIMIT_REACHED"));
    }

    @Test
    void createAppointment_unexpectedError_returns500WithCorrelationId() throws Exception {
        when(appointmentService.createAppointment(any())).thenThrow(new RuntimeException("unexpected"));

        mockMvc.perform(post("/api/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(asJson(Map.of(
                                "customerName", "Jan Janssen",
                                "email", "jan@example.com",
                                "date", tomorrow(),
                                "timeSlot", "09:00"
                        ))))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.errorCode").value("INTERNAL_SERVER_ERROR"))
                .andExpect(jsonPath("$.correlationId").isNotEmpty());
    }

    @Test
    void createAppointment_withCorrelationIdHeader_returnsItInErrorResponse() throws Exception {
        when(appointmentService.createAppointment(any())).thenThrow(new TimeSlotUnavailableException());

        mockMvc.perform(post("/api/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("X-Correlation-Id", "my-trace-id-123")
                        .content(asJson(Map.of(
                                "customerName", "Jan Janssen",
                                "email", "jan@example.com",
                                "date", tomorrow(),
                                "timeSlot", "09:00"
                        ))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.correlationId").value("my-trace-id-123"));
    }
}
