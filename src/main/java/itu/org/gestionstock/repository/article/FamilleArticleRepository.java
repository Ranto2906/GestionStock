package itu.org.gestionstock.repository.article;

import itu.org.gestionstock.model.article.FamilleArticle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FamilleArticleRepository extends JpaRepository<FamilleArticle, Long> {
    Optional<FamilleArticle> findByCode(String code);

    List<FamilleArticle> findByParentIsNull();

    List<FamilleArticle> findByParent(FamilleArticle parent);

    List<FamilleArticle> findByParentIdFamilleArticle(Long parentId);

    List<FamilleArticle> findByTracabiliteLotObligatoireTrue();

    boolean existsByCode(String code);
}
