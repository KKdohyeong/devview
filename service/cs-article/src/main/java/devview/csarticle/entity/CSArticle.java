package devview.csarticle.entity;


import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDateTime;


@Table(name = "csarticle")
@Getter
@Entity
@ToString
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CSArticle {

    @Id
    private Long csarticleId;

    private String title;

    @Enumerated(EnumType.STRING)
    private Field field;
    @Column(length = 3600, nullable = false)
    private String question;
    @Column(length = 3600, nullable = false)
    private String answer;
    private Long writerId;
    private LocalDateTime createdAt;
    private LocalDateTime modifiedAt;


    public static CSArticle create(Long csarticleId, String title, Field field, String question, String answer, Long writerId){
        CSArticle csArticle = new CSArticle();
        csArticle.csarticleId = csarticleId;
        csArticle.title = title;
        csArticle.field = field;
        csArticle.question = question;
        csArticle.answer = answer;
        csArticle.writerId = writerId;

        csArticle.createdAt = LocalDateTime.now();
        csArticle.modifiedAt = csArticle.createdAt;

        return csArticle;
    }

    public void update(String title, String content, String answer){
        this.title=title;
        this.question=content;
        this.answer = answer;
        this.modifiedAt =LocalDateTime.now();

    }

}
