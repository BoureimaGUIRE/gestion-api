package com.gestion.repository;

import com.gestion.entity.ReglementOperation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface ReglementOperationRepository extends JpaRepository<ReglementOperation, Long> {

    List<ReglementOperation> findBySuccursaleIdOrderByDateReglementDesc(Long succursaleId);

    List<ReglementOperation> findTop5BySuccursaleIdOrderByDateReglementDesc(Long succursaleId);

    @Query("""
            select coalesce(sum(reglement.montant), 0)
            from ReglementOperation reglement
            where reglement.succursale.id = :succursaleId
              and reglement.typeReglement = 'ENCAISSEMENT_CLIENT'
              and reglement.dateReglement >= :dateDebut
              and reglement.dateReglement < :dateFin
            """)
    BigDecimal sumEncaissementsClientJour(@Param("succursaleId") Long succursaleId,
                                          @Param("dateDebut") LocalDateTime dateDebut,
                                          @Param("dateFin") LocalDateTime dateFin);
}
