package com.gestion.repository;

import com.gestion.entity.Categorie;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategorieRepository extends JpaRepository<Categorie, Integer> {

    Optional<Categorie> findByCode(String code);

    Optional<Categorie> findByIdAndActifTrue(Integer id);

    List<Categorie> findByActifTrue();
}
