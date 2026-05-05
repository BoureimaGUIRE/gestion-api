package com.gestion.repository;

import com.gestion.entity.Vente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface VenteRepository extends JpaRepository<Vente, Long> {

    List<Vente> findBySuccursaleIdOrderByDateVenteDesc(Long succursaleId);

    List<Vente> findTop5BySuccursaleIdOrderByDateVenteDesc(Long succursaleId);

    Optional<Vente> findByIdAndSuccursaleId(Long id, Long succursaleId);

    long countBySuccursaleIdAndStatutAndDateVenteGreaterThanEqualAndDateVenteLessThan(Long succursaleId, String statut, LocalDateTime dateDebut, LocalDateTime dateFin);

    @Query("""
            select coalesce(sum(vente.montantTotal), 0)
            from Vente vente
            where vente.succursale.id = :succursaleId
              and vente.statut = 'VALIDEE'
              and vente.dateVente >= :dateDebut
              and vente.dateVente < :dateFin
            """)
    BigDecimal sumChiffreAffairesJour(@Param("succursaleId") Long succursaleId,
                                      @Param("dateDebut") LocalDateTime dateDebut,
                                      @Param("dateFin") LocalDateTime dateFin);

    @Query("""
            select coalesce(sum(vente.montantPaye), 0)
            from Vente vente
            where vente.succursale.id = :succursaleId
              and vente.statut = 'VALIDEE'
              and vente.modePaiement <> 'CREDIT'
              and vente.dateVente >= :dateDebut
              and vente.dateVente < :dateFin
            """)
    BigDecimal sumPaiementsComptantJour(@Param("succursaleId") Long succursaleId,
                                        @Param("dateDebut") LocalDateTime dateDebut,
                                        @Param("dateFin") LocalDateTime dateFin);
}
