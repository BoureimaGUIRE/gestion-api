package com.gestion.repository;

import com.gestion.entity.InventaireCorrection;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InventaireCorrectionRepository extends JpaRepository<InventaireCorrection, Long> {

    List<InventaireCorrection> findByInventaireSuccursaleIdOrderByDateDemandeDesc(Long succursaleId);

    List<InventaireCorrection> findByInventaireSuccursaleIdAndStatutOrderByDateDemandeDesc(Long succursaleId, String statut);

    Optional<InventaireCorrection> findByIdAndInventaireSuccursaleId(Long id, Long succursaleId);
}
