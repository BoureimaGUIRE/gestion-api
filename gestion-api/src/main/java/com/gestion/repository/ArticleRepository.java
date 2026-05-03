package com.gestion.repository;

import com.gestion.entity.Article;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ArticleRepository extends JpaRepository<Article, Long> {

    Optional<Article> findByCodeArticle(String codeArticle);

    Optional<Article> findByCodeBarre(String codeBarre);

    List<Article> findByActifTrue();

    @Query("""
            select article
            from Article article
            where article.actif = true
              and not exists (
                  select stock.id
                  from Stock stock
                  where stock.article = article
                    and stock.succursale.id = :succursaleId
              )
            order by article.nom asc
            """)
    List<Article> findActiveAvailableForStockBySuccursaleId(@Param("succursaleId") Long succursaleId);
}
