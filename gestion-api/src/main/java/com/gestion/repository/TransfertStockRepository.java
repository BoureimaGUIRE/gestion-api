package com.gestion.repository;

import com.gestion.entity.TransfertStock;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TransfertStockRepository extends JpaRepository<TransfertStock, Long> {

    List<TransfertStock> findBySuccursaleSourceIdOrderByDateTransfertDesc(Long succursaleSourceId);

    Optional<TransfertStock> findByIdAndSuccursaleSourceId(Long id, Long succursaleSourceId);
}
