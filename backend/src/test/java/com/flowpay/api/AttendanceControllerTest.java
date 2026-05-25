package com.flowpay.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.flowpay.api.dto.CreateAttendanceRequest;
import com.flowpay.domain.Attendance;
import com.flowpay.domain.AttendanceStatus;
import com.flowpay.domain.TeamRoutingPolicy;
import com.flowpay.domain.Team;
import com.flowpay.service.AttendanceNotFoundException;
import com.flowpay.service.DistributionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AttendanceController.class)
class AttendanceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private DistributionService distributionService;

    @Test
    void listReturnsPaginatedAttendances() throws Exception {
        Attendance attendance = sampleAttendance();
        var pageable = PageRequest.of(0, 20, Sort.by(Sort.Direction.DESC, "createdAt"));
        when(distributionService.listAttendances(any())).thenReturn(new PageImpl<>(List.of(attendance), pageable, 1));

        mockMvc.perform(get("/api/attendances"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].customerName").value("Maria"))
                .andExpect(jsonPath("$.content[0].team").value("CARDS"))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.number").value(0))
                .andExpect(jsonPath("$.size").value(20));
    }

    @Test
    void subjectsReturnsPredefinedList() throws Exception {
        mockMvc.perform(get("/api/attendances/subjects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.predefined[0]").value(TeamRoutingPolicy.SUBJECT_CARD))
                .andExpect(jsonPath("$.predefined[1]").value(TeamRoutingPolicy.SUBJECT_LOAN))
                .andExpect(jsonPath("$.hint").isNotEmpty());
    }

    @Test
    void createReturns201WithAttendance() throws Exception {
        Attendance created = sampleAttendance();
        when(distributionService.createAttendance(eq("Maria"), eq(TeamRoutingPolicy.SUBJECT_CARD)))
                .thenReturn(created);

        mockMvc.perform(post("/api/attendances")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new CreateAttendanceRequest("Maria", TeamRoutingPolicy.SUBJECT_CARD))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("att-1"))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));

        verify(distributionService).createAttendance("Maria", TeamRoutingPolicy.SUBJECT_CARD);
    }

    @Test
    void createReturns400WhenCustomerNameBlank() throws Exception {
        mockMvc.perform(post("/api/attendances")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customerName":"  ","subject":"Problemas com cartão"}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void completeReturnsAttendance() throws Exception {
        Attendance completed = sampleAttendance();
        completed.setStatus(AttendanceStatus.COMPLETED);
        when(distributionService.completeAttendance("att-1")).thenReturn(completed);

        mockMvc.perform(post("/api/attendances/att-1/complete"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));
    }

    @Test
    void completeReturns404WhenNotFound() throws Exception {
        when(distributionService.completeAttendance(anyString()))
                .thenThrow(new AttendanceNotFoundException("Atendimento não encontrado"));

        mockMvc.perform(post("/api/attendances/unknown/complete"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Atendimento não encontrado"));
    }

    @Test
    void completeReturns400WhenAlreadyCompleted() throws Exception {
        when(distributionService.completeAttendance("att-1"))
                .thenThrow(new IllegalStateException("Atendimento já foi finalizado"));

        mockMvc.perform(post("/api/attendances/att-1/complete"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Atendimento já foi finalizado"));
    }

    private static Attendance sampleAttendance() {
        Attendance attendance = new Attendance(
                "att-1",
                "Maria",
                TeamRoutingPolicy.SUBJECT_CARD,
                Team.CARDS,
                AttendanceStatus.IN_PROGRESS,
                "agent-cards-1",
                Instant.parse("2026-05-21T10:00:00Z"),
                Instant.parse("2026-05-21T10:01:00Z"),
                null
        );
        return attendance;
    }
}
