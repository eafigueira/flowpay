package com.flowpay.api.dto;

import com.flowpay.domain.Attendance;
import com.flowpay.domain.Team;

import java.util.List;

public record TeamQueueView(
        Team team,
        String teamLabel,
        int queueLength,
        List<Attendance> queued
) {
}
