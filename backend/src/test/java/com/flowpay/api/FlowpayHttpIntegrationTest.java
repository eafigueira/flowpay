package com.flowpay.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class FlowpayHttpIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void healthEndpointIsAvailable() throws Exception {
        mockMvc.perform(get("/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ok"));
    }

    @Test
    void fullAttendanceLifecycleThroughHttp() throws Exception {
        mockMvc.perform(post("/api/attendances")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customerName":"Integração","subject":"Problemas com cartão"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.customerName").value("Integração"))
                .andExpect(jsonPath("$.team").value("CARDS"))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.agentId").isNotEmpty());

        mockMvc.perform(get("/api/dashboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stats.totalActive").value(greaterThanOrEqualTo(1)));
    }

    @Test
    void listsAttendancesPaginatedInDescendingCreatedAtOrder() throws Exception {
        String prefix = "Pag-" + UUID.randomUUID();

        for (int i = 1; i <= 3; i++) {
            mockMvc.perform(post("/api/attendances")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"customerName":"%s-%d","subject":"Problemas com cartão"}
                                    """.formatted(prefix, i)))
                    .andExpect(status().isCreated());
        }

        mockMvc.perform(get("/api/attendances").param("page", "0").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.content[0].customerName").value(prefix + "-3"))
                .andExpect(jsonPath("$.content[1].customerName").value(prefix + "-2"))
                .andExpect(jsonPath("$.number").value(0))
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.totalElements").value(greaterThanOrEqualTo(3)));

        mockMvc.perform(get("/api/attendances").param("page", "1").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].customerName").value(prefix + "-1"));
    }

    @Test
    void rejectsInvalidCreatePayload() throws Exception {
        mockMvc.perform(post("/api/attendances")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customerName":"","subject":""}
                                """))
                .andExpect(status().isBadRequest());
    }
}
