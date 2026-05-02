package com.gestion.repository;

import com.gestion.entity.Agent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AgentRepository extends JpaRepository<Agent, Long> {

    Optional<Agent> findByLogin(String login);

    Optional<Agent> findByCodeAgent(String codeAgent);

    List<Agent> findByActifTrue();
}
