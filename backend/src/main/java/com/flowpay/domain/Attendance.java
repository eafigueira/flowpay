package com.flowpay.domain;

import java.time.Instant;

public class Attendance {

    private final String id;
    private final String customerName;
    private final String subject;
    private final Team team;
    private AttendanceStatus status;
    private String agentId;
    private final Instant createdAt;
    private Instant startedAt;
    private Instant completedAt;

    public Attendance(
            String id,
            String customerName,
            String subject,
            Team team,
            AttendanceStatus status,
            String agentId,
            Instant createdAt,
            Instant startedAt,
            Instant completedAt
    ) {
        this.id = id;
        this.customerName = customerName;
        this.subject = subject;
        this.team = team;
        this.status = status;
        this.agentId = agentId;
        this.createdAt = createdAt;
        this.startedAt = startedAt;
        this.completedAt = completedAt;
    }

    public String getId() {
        return id;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getSubject() {
        return subject;
    }

    public Team getTeam() {
        return team;
    }

    public AttendanceStatus getStatus() {
        return status;
    }

    public void setStatus(AttendanceStatus status) {
        this.status = status;
    }

    public String getAgentId() {
        return agentId;
    }

    public void setAgentId(String agentId) {
        this.agentId = agentId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(Instant startedAt) {
        this.startedAt = startedAt;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(Instant completedAt) {
        this.completedAt = completedAt;
    }
}
