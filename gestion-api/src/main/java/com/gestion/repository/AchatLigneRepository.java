package com.gestion.repository;

import com.gestion.entity.AchatLigne;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AchatLigneRepository extends JpaRepository<AchatLigne, Long> {
    List<AchatLigne> findByAchatIdOrderByIdAsc(Long achatId);
    void deleteByAchatId(Long achatId);
    long countByAchatId(Long achatId);
}
