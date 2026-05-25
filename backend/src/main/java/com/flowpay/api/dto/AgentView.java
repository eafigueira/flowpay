package com.flowpay.api.dto;

import com.flowpay.domain.Attendance;
import com.flowpay.domain.Team;

import java.util.List;

public record AgentView(
        String id,
        String name,
        Team team,
        int activeCount,
        int maxConcurrent,
        List<Attendance> attendances
) {
}
