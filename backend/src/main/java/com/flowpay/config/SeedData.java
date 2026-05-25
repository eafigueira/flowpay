package com.flowpay.config;

import com.flowpay.domain.Agent;
import com.flowpay.domain.Team;

import java.util.List;

public final class SeedData {

    public static final List<Agent> AGENTS = List.of(
            new Agent("agent-cards-1", "Ana Silva", Team.CARDS),
            new Agent("agent-cards-2", "Bruno Costa", Team.CARDS),
            new Agent("agent-cards-3", "Carla Mendes", Team.CARDS),
            new Agent("agent-loans-1", "Diego Souza", Team.LOANS),
            new Agent("agent-loans-2", "Elena Rocha", Team.LOANS),
            new Agent("agent-other-1", "Felipe Lima", Team.OTHER),
            new Agent("agent-other-2", "Gabriela Nunes", Team.OTHER)
    );

    private SeedData() {
    }
}
