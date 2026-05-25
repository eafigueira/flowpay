package com.flowpay.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TeamRoutingPolicyTest {

    @Test
    void mapsSubjectsToExpectedTeams() {
        assertThat(TeamRoutingPolicy.resolveTeam(TeamRoutingPolicy.SUBJECT_CARD)).isEqualTo(Team.CARDS);
        assertThat(TeamRoutingPolicy.resolveTeam(TeamRoutingPolicy.SUBJECT_LOAN)).isEqualTo(Team.LOANS);
        assertThat(TeamRoutingPolicy.resolveTeam("PIX")).isEqualTo(Team.OTHER);
    }

    @Test
    void listsAgentsPerTeam() {
        assertThat(TeamRoutingPolicy.agentNamesForTeam(Team.CARDS))
                .containsExactly("Ana Silva", "Bruno Costa", "Carla Mendes");
        assertThat(TeamRoutingPolicy.agentNamesForTeam(Team.LOANS))
                .containsExactly("Diego Souza", "Elena Rocha");
        assertThat(TeamRoutingPolicy.agentNamesForTeam(Team.OTHER))
                .containsExactly("Felipe Lima", "Gabriela Nunes");
    }

    @Test
    void policyOverviewLinksSubjectsAndAgents() {
        var overview = TeamRoutingPolicy.policyOverview();

        assertThat(overview.get(Team.CARDS).subjects()).contains(TeamRoutingPolicy.SUBJECT_CARD);
        assertThat(overview.get(Team.CARDS).agents()).hasSize(3);
        assertThat(overview.get(Team.OTHER).subjects()).contains("(demais assuntos)");
    }
}
