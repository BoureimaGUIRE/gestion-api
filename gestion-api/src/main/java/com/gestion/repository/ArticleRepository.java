package com.gestion.repository;

import com.gestion.entity.Article;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ArticleRepository extends JpaRepository<Article, Long> {

    Optional<Article> findByCodeArticle(String codeArticle);

    Optional<Article> findByCodeBarre(String codeBarre);

    List<Article> findByActifTrue();
}
