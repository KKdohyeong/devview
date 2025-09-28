package devview.csarticle.service.response;

import devview.csarticle.entity.CSArticle;
import devview.csarticle.entity.Field;
import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

import java.time.LocalDateTime;

@Getter
@ToString
@Builder
public class CSArticleResponse {
    private Long csarticleId;
    private String title;
    private Field field;
    private String question;
    private String answer;
    private Long writerId;
    private LocalDateTime createdAt;
    private LocalDateTime modifiedAt;

    public static CSArticleResponse from(CSArticle article) {
        return CSArticleResponse.builder()
                .csarticleId(article.getCsarticleId())
                .title(article.getTitle())
                .field(article.getField())
                .question(article.getQuestion())
                .answer(article.getAnswer())
                .writerId(article.getWriterId())
                .createdAt(article.getCreatedAt())
                .modifiedAt(article.getModifiedAt())
                .build();
    }
}


