package com.flowpay.domain;

import com.flowpay.config.SeedData;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public final class TeamRoutingPolicy {

    public static final String SUBJECT_CARD = "Problemas com cartão";
    public static final String SUBJECT_LOAN = "Contratação de empréstimo";

    public static final Map<Team, String> TEAM_LABELS = Map.of(
            Team.CARDS, "Time Cartões",
            Team.LOANS, "Time Empréstimos",
            Team.OTHER, "Time Outros Assuntos"
    );

    public static final List<String> PREDEFINED_SUBJECTS = List.of(SUBJECT_CARD, SUBJECT_LOAN);

    public static final Map<Team, List<String>> SUBJECTS_BY_TEAM = Map.of(
            Team.CARDS, List.of(SUBJECT_CARD),
            Team.LOANS, List.of(SUBJECT_LOAN),
            Team.OTHER, List.of("(demais assuntos)")
    );

    private TeamRoutingPolicy() {
    }

    public static Team resolveTeam(String subject) {
        if (SUBJECT_CARD.equals(subject)) {
            return Team.CARDS;
        }
        if (SUBJECT_LOAN.equals(subject)) {
            return Team.LOANS;
        }
        return Team.OTHER;
    }

    public static List<String> agentNamesForTeam(Team team) {
        return SeedData.AGENTS.stream()
                .filter(agent -> agent.team() == team)
                .map(Agent::name)
                .toList();
    }

    public static Map<Team, TeamRoutingView> policyOverview() {
        return Map.of(
                Team.CARDS, new TeamRoutingView(
                        TEAM_LABELS.get(Team.CARDS),
                        SUBJECTS_BY_TEAM.get(Team.CARDS),
                        agentNamesForTeam(Team.CARDS)),
                Team.LOANS, new TeamRoutingView(
                        TEAM_LABELS.get(Team.LOANS),
                        SUBJECTS_BY_TEAM.get(Team.LOANS),
                        agentNamesForTeam(Team.LOANS)),
                Team.OTHER, new TeamRoutingView(
                        TEAM_LABELS.get(Team.OTHER),
                        SUBJECTS_BY_TEAM.get(Team.OTHER),
                        agentNamesForTeam(Team.OTHER))
        );
    }

    public record TeamRoutingView(String teamLabel, List<String> subjects, List<String> agents) {
    }
}
