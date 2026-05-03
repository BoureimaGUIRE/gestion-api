package com.gestion.repository;

import com.gestion.entity.TransfertStockLigne;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransfertStockLigneRepository extends JpaRepository<TransfertStockLigne, Long> {

    List<TransfertStockLigne> findByTransfertIdOrderByIdAsc(Long transfertId);

    void deleteByTransfertId(Long transfertId);

    long countByTransfertId(Long transfertId);
}
