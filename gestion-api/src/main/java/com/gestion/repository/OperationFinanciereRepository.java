package com.gestion.repository;

import com.gestion.entity.OperationFinanciere;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface OperationFinanciereRepository extends JpaRepository<OperationFinanciere, Long> {

    Optional<OperationFinanciere> findByIdAndSuccursaleId(Long id, Long succursaleId);

    List<OperationFinanciere> findByPartenaireIdAndSuccursaleIdOrderByDateOperationDesc(Long partenaireId, Long succursaleId);

    @Query("""
            select operation
            from OperationFinanciere operation
            where operation.succursale.id = :succursaleId
              and operation.statut = 'EN_COURS'
              and operation.solde > 0
              and operation.typeOperation in ('CREDIT', 'DETTE')
            order by operation.dateOperation desc, operation.id desc
            """)
    List<OperationFinanciere> findOperationsARegler(@Param("succursaleId") Long succursaleId);

    @Query("""
            select coalesce(sum(operation.solde), 0)
            from OperationFinanciere operation
            where operation.succursale.id = :succursaleId
              and operation.typeOperation = :typeOperation
              and operation.statut = 'EN_COURS'
            """)
    BigDecimal sumSoldeEnCoursByType(@Param("succursaleId") Long succursaleId, @Param("typeOperation") String typeOperation);
}
