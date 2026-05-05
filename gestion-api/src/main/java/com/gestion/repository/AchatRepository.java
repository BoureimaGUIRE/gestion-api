package com.gestion.repository;

import com.gestion.entity.Achat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AchatRepository extends JpaRepository<Achat, Long> {
    List<Achat> findBySuccursaleIdOrderByDateAchatDesc(Long succursaleId);
    List<Achat> findTop5BySuccursaleIdOrderByDateAchatDesc(Long succursaleId);
    Optional<Achat> findByIdAndSuccursaleId(Long id, Long succursaleId);
}
