package devview.csarticle.repository;

import devview.csarticle.entity.Field;
import devview.csarticle.entity.FieldCSArticleCount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface FieldCSArticleCountRepository extends JpaRepository<FieldCSArticleCount, Field> {

    @Query(
            value = "update field_cs_article_count set csarticle_count = csarticle_count + 1 where field = :field",
            nativeQuery = true
    )
    @Modifying
    int increase(@Param("field") String field);

    @Query(
            value = "update field_cs_article_count set csarticle_count = csarticle_count - 1 where field = :field",
            nativeQuery = true
    )
    @Modifying
    int decrease(@Param("field") String field);
}


