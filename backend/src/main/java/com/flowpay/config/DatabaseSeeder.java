package com.flowpay.config;

import com.flowpay.persistence.entity.AgentEntity;
import com.flowpay.persistence.repository.AgentRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class DatabaseSeeder implements ApplicationRunner {

    private final AgentRepository agentRepository;

    public DatabaseSeeder(AgentRepository agentRepository) {
        this.agentRepository = agentRepository;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (agentRepository.count() > 0) {
            return;
        }
        for (var agent : SeedData.AGENTS) {
            agentRepository.save(new AgentEntity(agent.id(), agent.name(), agent.team()));
        }
    }
}
