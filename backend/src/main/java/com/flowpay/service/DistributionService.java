package com.flowpay.service;

import com.flowpay.api.dto.AgentView;
import com.flowpay.api.dto.DashboardSnapshot;
import com.flowpay.api.dto.DashboardStats;
import com.flowpay.api.dto.TeamQueueView;
import com.flowpay.config.FlowpayProperties;
import com.flowpay.domain.Agent;
import com.flowpay.domain.Attendance;
import com.flowpay.domain.AttendanceStatus;
import com.flowpay.domain.TeamRoutingPolicy;
import com.flowpay.domain.Team;
import com.flowpay.persistence.AttendanceMapper;
import com.flowpay.persistence.entity.AgentEntity;
import com.flowpay.persistence.entity.AttendanceEntity;
import com.flowpay.persistence.repository.AgentRepository;
import com.flowpay.persistence.repository.AttendanceRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

@Service
public class DistributionService {

    private final AgentRepository agentRepository;
    private final AttendanceRepository attendanceRepository;
    private final FlowpayProperties flowpayProperties;
    private final List<Consumer<DashboardSnapshot>> listeners = new CopyOnWriteArrayList<>();

    public DistributionService(
            AgentRepository agentRepository,
            AttendanceRepository attendanceRepository,
            FlowpayProperties flowpayProperties
    ) {
        this.agentRepository = agentRepository;
        this.attendanceRepository = attendanceRepository;
        this.flowpayProperties = flowpayProperties;
    }

    public Runnable subscribe(Consumer<DashboardSnapshot> listener) {
        listeners.add(listener);
        listener.accept(getDashboard());
        return () -> listeners.remove(listener);
    }

    @Transactional
    public Attendance createAttendance(String customerName, String subject) {
        Team team = TeamRoutingPolicy.resolveTeam(subject);
        AttendanceEntity entity = new AttendanceEntity();
        entity.setId(UUID.randomUUID().toString());
        entity.setCustomerName(customerName);
        entity.setSubject(subject);
        entity.setTeam(team);
        entity.setStatus(AttendanceStatus.QUEUED);
        entity.setCreatedAt(Instant.now());
        attendanceRepository.save(entity);

        assignOrEnqueue(entity);
        notifyListeners();
        return AttendanceMapper.toDomain(entity);
    }

    @Transactional
    public Attendance completeAttendance(String attendanceId) {
        AttendanceEntity attendance = attendanceRepository.findById(attendanceId)
                .orElseThrow(() -> new AttendanceNotFoundException("Atendimento não encontrado"));
        if (attendance.getStatus() == AttendanceStatus.COMPLETED) {
            throw new IllegalStateException("Atendimento já foi finalizado");
        }

        String agentId = attendance.getAgentId();
        attendance.setStatus(AttendanceStatus.COMPLETED);
        attendance.setCompletedAt(Instant.now());
        attendanceRepository.save(attendance);

        if (agentId != null) {
            processQueueForTeam(attendance.getTeam(), agentId);
        }

        notifyListeners();
        return AttendanceMapper.toDomain(attendance);
    }

    @Transactional(readOnly = true)
    public Page<Attendance> listAttendances(Pageable pageable) {
        return attendanceRepository.findAllByOrderByCreatedAtDesc(pageable)
                .map(AttendanceMapper::toDomain);
    }

    @Transactional(readOnly = true)
    public DashboardSnapshot getDashboard() {
        List<AgentEntity> agents = agentRepository.findAll();
        List<AgentView> agentViews = agents.stream()
                .sorted(Comparator.comparing(AgentEntity::getName))
                .map(this::toAgentView)
                .toList();

        List<TeamQueueView> queueViews = List.of(Team.CARDS, Team.LOANS, Team.OTHER).stream()
                .map(team -> {
                    List<Attendance> queued = AttendanceMapper.toDomainList(
                            attendanceRepository.findByTeamAndStatusOrderByCreatedAtAsc(
                                    team, AttendanceStatus.QUEUED));
                    return new TeamQueueView(
                            team,
                            TeamRoutingPolicy.TEAM_LABELS.get(team),
                            queued.size(),
                            queued
                    );
                })
                .toList();

        DashboardStats stats = new DashboardStats(
                (int) attendanceRepository.countByStatus(AttendanceStatus.IN_PROGRESS),
                (int) attendanceRepository.countByStatus(AttendanceStatus.QUEUED),
                (int) attendanceRepository.countByStatus(AttendanceStatus.COMPLETED)
        );

        List<Attendance> recentCompleted = AttendanceMapper.toDomainList(
                attendanceRepository.findTop10ByStatusOrderByCompletedAtDesc(AttendanceStatus.COMPLETED));

        return new DashboardSnapshot(agentViews, queueViews, stats, recentCompleted);
    }

    private void assignOrEnqueue(AttendanceEntity attendance) {
        Agent agent = findAvailableAgent(attendance.getTeam(), null);
        if (agent != null) {
            assignToAgent(attendance, agent.id());
        }
    }

    private Agent findAvailableAgent(Team team, String preferAgentId) {
        List<AgentLoad> available = agentRepository.findByTeam(team).stream()
                .map(entity -> new Agent(entity.getId(), entity.getName(), entity.getTeam()))
                .map(agent -> new AgentLoad(agent, getActiveCount(agent.id())))
                .filter(load -> load.count() < flowpayProperties.maxConcurrentPerAgent())
                .toList();

        if (available.isEmpty()) {
            return null;
        }

        if (preferAgentId != null) {
            for (AgentLoad load : available) {
                if (load.agent().id().equals(preferAgentId)) {
                    return load.agent();
                }
            }
        }

        return available.stream()
                .min(Comparator.comparingInt(AgentLoad::count))
                .map(AgentLoad::agent)
                .orElseThrow();
    }

    private int getActiveCount(String agentId) {
        return (int) attendanceRepository.countByAgentIdAndStatus(agentId, AttendanceStatus.IN_PROGRESS);
    }

    private void assignToAgent(AttendanceEntity attendance, String agentId) {
        attendance.setStatus(AttendanceStatus.IN_PROGRESS);
        attendance.setAgentId(agentId);
        attendance.setStartedAt(Instant.now());
        attendanceRepository.save(attendance);
    }

    private void processQueueForTeam(Team team, String freedAgentId) {
        while (true) {
            Agent agent = findAvailableAgent(team, freedAgentId);
            if (agent == null) {
                break;
            }

            AttendanceEntity next = attendanceRepository
                    .findFirstByTeamAndStatusOrderByCreatedAtAsc(team, AttendanceStatus.QUEUED)
                    .orElse(null);
            if (next == null) {
                break;
            }

            assignToAgent(next, agent.id());
            freedAgentId = null;
        }
    }

    private AgentView toAgentView(AgentEntity agent) {
        List<Attendance> active = AttendanceMapper.toDomainList(
                attendanceRepository.findByAgentIdAndStatusOrderByStartedAtAsc(
                        agent.getId(), AttendanceStatus.IN_PROGRESS));

        return new AgentView(
                agent.getId(),
                agent.getName(),
                agent.getTeam(),
                active.size(),
                flowpayProperties.maxConcurrentPerAgent(),
                active
        );
    }

    private void notifyListeners() {
        DashboardSnapshot snapshot = getDashboard();
        for (Consumer<DashboardSnapshot> listener : listeners) {
            listener.accept(snapshot);
        }
    }

    private record AgentLoad(Agent agent, int count) {
    }
}
