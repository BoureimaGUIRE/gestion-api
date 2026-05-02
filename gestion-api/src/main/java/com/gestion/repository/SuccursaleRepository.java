package com.gestion.repository;

import com.gestion.entity.Succursale;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SuccursaleRepository extends JpaRepository<Succursale, Long> {

    Optional<Succursale> findByCodeSuccursale(String codeSuccursale);

    List<Succursale> findByActifTrue();
}