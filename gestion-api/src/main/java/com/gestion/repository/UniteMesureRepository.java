package com.gestion.repository;

import com.gestion.entity.UniteMesure;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UniteMesureRepository extends JpaRepository<UniteMesure, Integer> {

    List<UniteMesure> findByActifTrue();

    List<UniteMesure> findByTypeUniteIgnoreCaseAndActifTrue(String typeUnite);
}
