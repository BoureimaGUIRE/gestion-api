package com.gestion.repository;

import com.gestion.entity.VenteLigne;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VenteLigneRepository extends JpaRepository<VenteLigne, Long> {

    List<VenteLigne> findByVenteIdOrderByIdAsc(Long venteId);

    void deleteByVenteId(Long venteId);

    long countByVenteId(Long venteId);
}
