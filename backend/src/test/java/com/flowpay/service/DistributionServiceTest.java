package com.flowpay.service;

import com.flowpay.api.dto.DashboardSnapshot;
import com.flowpay.config.FlowpayProperties;
import com.flowpay.config.SeedData;
import com.flowpay.domain.Attendance;
import com.flowpay.domain.AttendanceStatus;
import com.flowpay.domain.TeamRoutingPolicy;
import com.flowpay.domain.Team;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
@DisplayName("DistributionService")
class DistributionServiceTest {

    @Autowired
    private DistributionService service;

    @Autowired
    private FlowpayProperties flowpayProperties;

    @Nested
    @DisplayName("Roteamento por assunto")
    class Routing {

        @Test
        void routesCardSubjectToCardsTeam() {
            Attendance attendance = service.createAttendance("Maria", TeamRoutingPolicy.SUBJECT_CARD);
            assertThat(attendance.getTeam()).isEqualTo(Team.CARDS);
            assertThat(attendance.getStatus()).isEqualTo(AttendanceStatus.IN_PROGRESS);
            assertThat(attendance.getAgentId()).isNotNull();
        }

        @Test
        void routesLoanSubjectToLoansTeam() {
            Attendance attendance = service.createAttendance("João", TeamRoutingPolicy.SUBJECT_LOAN);
            assertThat(attendance.getTeam()).isEqualTo(Team.LOANS);
            assertThat(attendance.getStatus()).isEqualTo(AttendanceStatus.IN_PROGRESS);
        }

        @Test
        void routesCustomSubjectToOtherTeam() {
            Attendance attendance = service.createAttendance("Ana", "Dúvida sobre PIX");
            assertThat(attendance.getTeam()).isEqualTo(Team.OTHER);
            assertThat(attendance.getStatus()).isEqualTo(AttendanceStatus.IN_PROGRESS);
        }
    }

    @Nested
    @DisplayName("Limite de 3 atendimentos por atendente")
    class ConcurrencyLimit {

        @Test
        void neverAssignsMoreThanThreePerAgent() {
            int cardsAgents = teamSize(Team.CARDS);
            int total = cardsAgents * flowpayProperties.maxConcurrentPerAgent() + 5;

            for (int i = 0; i < total; i++) {
                service.createAttendance("Cliente " + i, TeamRoutingPolicy.SUBJECT_CARD);
            }

            service.getDashboard().agents().stream()
                    .filter(a -> a.team() == Team.CARDS)
                    .forEach(agent -> assertThat(agent.activeCount())
                            .isLessThanOrEqualTo(flowpayProperties.maxConcurrentPerAgent()));
        }

        @Test
        void balancesLoadAcrossAgents() {
            for (int i = 0; i < 6; i++) {
                service.createAttendance("Cliente " + i, TeamRoutingPolicy.SUBJECT_CARD);
            }

            List<Integer> loads = service.getDashboard().agents().stream()
                    .filter(a -> a.team() == Team.CARDS)
                    .map(a -> a.activeCount())
                    .toList();

            assertThat(loads).allMatch(count -> count <= flowpayProperties.maxConcurrentPerAgent());
            assertThat(loads.stream().mapToInt(Integer::intValue).max().orElse(0)
                    - loads.stream().mapToInt(Integer::intValue).min().orElse(0))
                    .isLessThanOrEqualTo(1);
        }
    }

    @Nested
    @DisplayName("Fila por time")
    class Queue {

        @Test
        void enqueuesWhenAllAgentsAreAtCapacity() {
            int capacity = teamCapacity(Team.CARDS);

            for (int i = 0; i < capacity; i++) {
                service.createAttendance("Cliente " + i, TeamRoutingPolicy.SUBJECT_CARD);
            }

            Attendance queued = service.createAttendance("Cliente fila", TeamRoutingPolicy.SUBJECT_CARD);
            assertThat(queued.getStatus()).isEqualTo(AttendanceStatus.QUEUED);
            assertThat(queued.getAgentId()).isNull();

            DashboardSnapshot dashboard = service.getDashboard();
            assertThat(dashboard.stats().totalActive()).isEqualTo(capacity);
            assertThat(dashboard.stats().totalQueued()).isEqualTo(1);
            assertThat(dashboard.queues()).filteredOn(q -> q.team() == Team.CARDS)
                    .singleElement()
                    .satisfies(q -> {
                        assertThat(q.queueLength()).isEqualTo(1);
                        assertThat(q.queued()).extracting(Attendance::getCustomerName)
                                .containsExactly("Cliente fila");
                    });
        }

        @Test
        void preservesFifoOrderInQueue() {
            int capacity = teamCapacity(Team.LOANS);

            for (int i = 0; i < capacity; i++) {
                service.createAttendance("Ativo " + i, TeamRoutingPolicy.SUBJECT_LOAN);
            }

            service.createAttendance("Fila 1", TeamRoutingPolicy.SUBJECT_LOAN);
            service.createAttendance("Fila 2", TeamRoutingPolicy.SUBJECT_LOAN);

            var queue = service.getDashboard().queues().stream()
                    .filter(q -> q.team() == Team.LOANS)
                    .findFirst()
                    .orElseThrow();

            assertThat(queue.queued()).extracting(Attendance::getCustomerName)
                    .containsExactly("Fila 1", "Fila 2");
        }

        @Test
        void distributesQueueAfterCompletion() {
            int capacity = teamCapacity(Team.CARDS);

            Attendance toComplete = null;
            for (int i = 0; i < capacity + 1; i++) {
                Attendance created = service.createAttendance("Cliente " + i, TeamRoutingPolicy.SUBJECT_CARD);
                if (i == 0) {
                    toComplete = created;
                }
            }

            assertThat(service.getDashboard().stats().totalQueued()).isEqualTo(1);

            Attendance completed = service.completeAttendance(toComplete.getId());

            assertThat(completed.getStatus()).isEqualTo(AttendanceStatus.COMPLETED);
            assertThat(completed.getCompletedAt()).isNotNull();
            assertThat(service.getDashboard().stats().totalQueued()).isZero();
            assertThat(service.getDashboard().stats().totalActive()).isEqualTo(capacity);
        }

        @Test
        void drainsMultipleQueuedItemsAsAgentsBecomeAvailable() {
            int capacity = teamCapacity(Team.OTHER);

            List<Attendance> actives = new ArrayList<>();
            for (int i = 0; i < capacity; i++) {
                actives.add(service.createAttendance("Ativo " + i, "Assunto genérico"));
            }

            service.createAttendance("Fila A", "Outro assunto A");
            service.createAttendance("Fila B", "Outro assunto B");

            service.completeAttendance(actives.get(0).getId());
            service.completeAttendance(actives.get(1).getId());

            assertThat(service.getDashboard().stats().totalQueued()).isZero();
            assertThat(service.getDashboard().stats().totalActive()).isEqualTo(capacity);
        }
    }

    @Nested
    @DisplayName("Finalização e erros")
    class Completion {

        @Test
        void throwsWhenAttendanceNotFound() {
            assertThatThrownBy(() -> service.completeAttendance("invalid"))
                    .isInstanceOf(AttendanceNotFoundException.class)
                    .hasMessage("Atendimento não encontrado");
        }

        @Test
        void throwsWhenAlreadyCompleted() {
            Attendance attendance = service.createAttendance("Maria", TeamRoutingPolicy.SUBJECT_CARD);
            service.completeAttendance(attendance.getId());

            assertThatThrownBy(() -> service.completeAttendance(attendance.getId()))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("Atendimento já foi finalizado");
        }
    }

    @Nested
    @DisplayName("Dashboard e notificações")
    class Dashboard {

        @Test
        void recentCompletedReturnsAtMostTenOrderedByCompletionTime() {
            for (int i = 0; i < 12; i++) {
                Attendance a = service.createAttendance("C" + i, TeamRoutingPolicy.SUBJECT_CARD);
                service.completeAttendance(a.getId());
            }

            assertThat(service.getDashboard().recentCompleted()).hasSize(10);
            assertThat(service.getDashboard().stats().totalCompleted()).isEqualTo(12);
            assertThat(service.getDashboard().recentCompleted())
                    .extracting(Attendance::getStatus)
                    .containsOnly(AttendanceStatus.COMPLETED);
        }

        @Test
        void subscribeNotifiesListenerImmediatelyAndOnChange() {
            AtomicInteger notifications = new AtomicInteger();
            List<DashboardSnapshot> snapshots = new ArrayList<>();

            Runnable unsubscribe = service.subscribe(snapshot -> {
                notifications.incrementAndGet();
                snapshots.add(snapshot);
            });

            assertThat(notifications).hasValue(1);

            service.createAttendance("Novo", TeamRoutingPolicy.SUBJECT_LOAN);
            assertThat(notifications).hasValue(2);
            assertThat(snapshots.getLast().stats().totalActive()).isEqualTo(1);

            unsubscribe.run();
            service.createAttendance("Outro", TeamRoutingPolicy.SUBJECT_LOAN);
            assertThat(notifications).hasValue(2);
        }

        @Test
        void listAttendancesReturnsPageOrderedByCreatedAtDesc() {
            service.createAttendance("Primeiro", TeamRoutingPolicy.SUBJECT_CARD);
            service.createAttendance("Segundo", TeamRoutingPolicy.SUBJECT_CARD);
            service.createAttendance("Terceiro", TeamRoutingPolicy.SUBJECT_LOAN);

            var page = service.listAttendances(
                    PageRequest.of(0, 2, Sort.by(Sort.Direction.DESC, "createdAt")));

            assertThat(page.getTotalElements()).isEqualTo(3);
            assertThat(page.getContent()).hasSize(2);
            assertThat(page.getContent())
                    .extracting(Attendance::getCustomerName)
                    .containsExactly("Terceiro", "Segundo");
        }

        @Test
        void listAttendancesSupportsSecondPage() {
            for (int i = 0; i < 5; i++) {
                service.createAttendance("Cliente " + i, TeamRoutingPolicy.SUBJECT_CARD);
            }

            var page = service.listAttendances(
                    PageRequest.of(1, 2, Sort.by(Sort.Direction.DESC, "createdAt")));

            assertThat(page.getTotalElements()).isEqualTo(5);
            assertThat(page.getTotalPages()).isEqualTo(3);
            assertThat(page.getNumber()).isEqualTo(1);
            assertThat(page.getContent()).hasSize(2);
        }
    }

    private static int teamSize(Team team) {
        return (int) SeedData.AGENTS.stream().filter(a -> a.team() == team).count();
    }

    private int teamCapacity(Team team) {
        return teamSize(team) * flowpayProperties.maxConcurrentPerAgent();
    }
}
