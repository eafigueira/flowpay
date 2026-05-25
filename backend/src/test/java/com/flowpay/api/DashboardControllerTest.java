package com.flowpay.api;

import com.flowpay.api.dto.AgentView;
import com.flowpay.api.dto.DashboardSnapshot;
import com.flowpay.api.dto.DashboardStats;
import com.flowpay.api.dto.TeamQueueView;
import com.flowpay.domain.Team;
import com.flowpay.service.DistributionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DashboardController.class)
class DashboardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DistributionService distributionService;

    @Test
    void returnsDashboardSnapshot() throws Exception {
        DashboardSnapshot snapshot = new DashboardSnapshot(
                List.of(),
                List.of(new TeamQueueView(Team.CARDS, "Time Cartões", 2, List.of())),
                new DashboardStats(5, 2, 10),
                List.of()
        );
        when(distributionService.getDashboard()).thenReturn(snapshot);

        mockMvc.perform(get("/api/dashboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stats.totalActive").value(5))
                .andExpect(jsonPath("$.stats.totalQueued").value(2))
                .andExpect(jsonPath("$.stats.totalCompleted").value(10))
                .andExpect(jsonPath("$.queues[0].teamLabel").value("Time Cartões"))
                .andExpect(jsonPath("$.queues[0].queueLength").value(2));
    }
}
