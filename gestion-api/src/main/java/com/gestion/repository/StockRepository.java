package com.gestion.repository;

import com.gestion.entity.Stock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface StockRepository extends JpaRepository<Stock, Long> {

    List<Stock> findBySuccursaleId(Long succursaleId);

    @Query("select stock from Stock stock where stock.succursale.id = :succursaleId and stock.quantite <= stock.seuilAlerte")
    List<Stock> findLowBySuccursaleId(@Param("succursaleId") Long succursaleId);

    Optional<Stock> findByArticleIdAndSuccursaleId(Long articleId, Long succursaleId);

    boolean existsByArticleIdAndSuccursaleId(Long articleId, Long succursaleId);
}
