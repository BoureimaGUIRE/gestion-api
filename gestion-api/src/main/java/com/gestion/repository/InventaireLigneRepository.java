package com.gestion.repository;

import com.gestion.entity.InventaireLigne;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InventaireLigneRepository extends JpaRepository<InventaireLigne, Long> {

    List<InventaireLigne> findByInventaireIdOrderByStockArticleNomAsc(Long inventaireId);

    Optional<InventaireLigne> findByIdAndInventaireId(Long id, Long inventaireId);

    Optional<InventaireLigne> findByInventaireIdAndStockId(Long inventaireId, Long stockId);

    long countByInventaireId(Long inventaireId);
}
