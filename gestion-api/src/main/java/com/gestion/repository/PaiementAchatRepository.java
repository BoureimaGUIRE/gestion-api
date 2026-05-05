package com.gestion.repository;

import com.gestion.entity.PaiementAchat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PaiementAchatRepository extends JpaRepository<PaiementAchat, Long> {
    List<PaiementAchat> findByAchatIdOrderByDatePaiementAsc(Long achatId);
}
