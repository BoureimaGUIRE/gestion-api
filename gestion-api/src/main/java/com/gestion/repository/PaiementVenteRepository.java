package com.gestion.repository;

import com.gestion.entity.PaiementVente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PaiementVenteRepository extends JpaRepository<PaiementVente, Long> {

    List<PaiementVente> findByVenteIdOrderByDatePaiementAsc(Long venteId);
}
