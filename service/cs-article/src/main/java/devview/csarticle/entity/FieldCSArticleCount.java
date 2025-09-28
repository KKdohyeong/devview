package devview.csarticle.entity;


import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Table(name = "field_cs_article_count")
@Entity
@Getter
@ToString
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class FieldCSArticleCount {
    @Id
    private Field field;
    private Long csarticleCount;

    public static FieldCSArticleCount init(Field field, Long csarticleCount){
        FieldCSArticleCount fieldCSArticleCount = new FieldCSArticleCount();
        fieldCSArticleCount.field = field;
        fieldCSArticleCount.csarticleCount = csarticleCount;
        return fieldCSArticleCount;
    }


}
