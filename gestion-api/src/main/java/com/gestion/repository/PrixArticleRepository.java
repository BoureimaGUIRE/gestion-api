package com.gestion.repository;

import com.gestion.entity.PrixArticle;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface PrixArticleRepository extends JpaRepository<PrixArticle, Long> {

    List<PrixArticle> findBySuccursaleIdAndActifTrueOrderByArticleNomAsc(Long succursaleId);

    List<PrixArticle> findBySuccursaleIdOrderByArticleNomAscDateDebutDesc(Long succursaleId);

    List<PrixArticle> findByArticleIdAndSuccursaleIdOrderByDateDebutDesc(Long articleId, Long succursaleId);

    Optional<PrixArticle> findByArticleIdAndSuccursaleIdAndActifTrue(Long articleId, Long succursaleId);

    boolean existsByArticleIdAndSuccursaleIdAndDateDebut(Long articleId, Long succursaleId, LocalDate dateDebut);
}
