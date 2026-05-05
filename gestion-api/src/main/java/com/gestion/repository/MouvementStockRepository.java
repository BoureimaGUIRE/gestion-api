package com.gestion.repository;

import com.gestion.entity.MouvementStock;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MouvementStockRepository extends JpaRepository<MouvementStock, Long> {

    List<MouvementStock> findTop30ByStockSuccursaleIdOrderByDateMouvementDesc(Long succursaleId);

    List<MouvementStock> findTop5ByStockSuccursaleIdOrderByDateMouvementDesc(Long succursaleId);
}
