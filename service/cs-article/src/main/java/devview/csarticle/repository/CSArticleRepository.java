package devview.csarticle.repository;

import devview.csarticle.entity.CSArticle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CSArticleRepository  extends JpaRepository<CSArticle, Long> {

    @Query(
            value = "select cs.csarticle_id, cs.title, cs.field, cs.question, cs.answer, cs.writer_id, cs.created_at, cs.modified_at " +
                    "from (" +
                    "   select csarticle_id from csarticle " +
                    "   where field = :field " +
                    "   order by csarticle_id desc " +
                    "   limit :limit offset :offset " +
                    ") t left join csarticle cs on t.csarticle_id = cs.csarticle_id",
            nativeQuery = true
    )
    List<CSArticle> findAllByField(
            @Param("field") String field,
            @Param("offset") Long offset,
            @Param("limit") Long limit
    );

    @Query(
            value = "select count(*) from (" +
                    "   select csarticle_id from csarticle where field = :field limit :limit" +
                    ") t",
            nativeQuery = true
    )
    Long countByFieldLimited(@Param("field") String field, @Param("limit") Long limit);

}