package com.flowpay.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.flowpay.api.dto.DashboardSnapshot;
import com.flowpay.api.dto.WebSocketMessage;
import com.flowpay.service.DistributionService;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class DashboardWebSocketHandler extends TextWebSocketHandler {

    private final Set<WebSocketSession> sessions = ConcurrentHashMap.newKeySet();
    private final DistributionService distributionService;
    private final ObjectMapper objectMapper;

    public DashboardWebSocketHandler(DistributionService distributionService, ObjectMapper objectMapper) {
        this.distributionService = distributionService;
        this.objectMapper = objectMapper;
        distributionService.subscribe(this::broadcast);
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        sessions.add(session);
        sendSnapshot(session, distributionService.getDashboard());
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        sessions.remove(session);
    }

    private void broadcast(DashboardSnapshot snapshot) {
        for (WebSocketSession session : sessions) {
            sendSnapshot(session, snapshot);
        }
    }

    private void sendSnapshot(WebSocketSession session, DashboardSnapshot snapshot) {
        if (!session.isOpen()) {
            return;
        }
        try {
            String json = objectMapper.writeValueAsString(new WebSocketMessage("dashboard", snapshot));
            session.sendMessage(new TextMessage(json));
        } catch (Exception ignored) {
            // sessão pode ter sido fechada durante o envio
        }
    }
}
