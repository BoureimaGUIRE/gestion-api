package com.gestion.repository;

import com.gestion.entity.DimensionArticle;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DimensionArticleRepository extends JpaRepository<DimensionArticle, Long> {

    Optional<DimensionArticle> findByArticleId(Long articleId);
}
