package com.flowpay.persistence.repository;

import com.flowpay.domain.Team;
import com.flowpay.persistence.entity.AgentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AgentRepository extends JpaRepository<AgentEntity, String> {

    List<AgentEntity> findByTeam(Team team);
}
