package com.gestion.repository;

import com.gestion.entity.InventaireCorrectionLigne;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InventaireCorrectionLigneRepository extends JpaRepository<InventaireCorrectionLigne, Long> {

    List<InventaireCorrectionLigne> findByCorrectionIdOrderByStockArticleNomAsc(Long correctionId);

    long countByCorrectionId(Long correctionId);
}
