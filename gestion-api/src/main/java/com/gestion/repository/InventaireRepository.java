package com.gestion.repository;

import com.gestion.entity.Inventaire;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface InventaireRepository extends JpaRepository<Inventaire, Long> {

    List<Inventaire> findBySuccursaleIdOrderByDateInventaireDesc(Long succursaleId);

    List<Inventaire> findBySuccursaleIdAndStatutOrderByDateInventaireDesc(Long succursaleId, String statut);

    boolean existsBySuccursaleIdAndDateInventaire(Long succursaleId, LocalDate dateInventaire);

    boolean existsBySuccursaleIdAndStatut(Long succursaleId, String statut);

    long countBySuccursaleIdAndStatut(Long succursaleId, String statut);

    Optional<Inventaire> findByIdAndSuccursaleId(Long id, Long succursaleId);
}
