package com.flowpay.api.dto;

import com.flowpay.domain.Attendance;

import java.util.List;

public record DashboardSnapshot(
        List<AgentView> agents,
        List<TeamQueueView> queues,
        DashboardStats stats,
        List<Attendance> recentCompleted
) {
}
