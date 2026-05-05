package com.gestion.repository;

import com.gestion.entity.Partenaire;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PartenaireRepository extends JpaRepository<Partenaire, Long> {

    List<Partenaire> findByActifTrueOrderByNomAsc();

    List<Partenaire> findByTypePartenaireAndActifTrueOrderByNomAsc(String typePartenaire);

    List<Partenaire> findByTypePartenaireOrderByNomAsc(String typePartenaire);

    List<Partenaire> findAllByOrderByNomAsc();

    Optional<Partenaire> findByCodePartenaire(String codePartenaire);

    Optional<Partenaire> findByIdAndTypePartenaireAndActifTrue(Long id, String typePartenaire);
}
