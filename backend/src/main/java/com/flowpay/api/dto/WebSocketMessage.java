package com.flowpay.api.dto;

public record WebSocketMessage(String type, DashboardSnapshot payload) {
}
