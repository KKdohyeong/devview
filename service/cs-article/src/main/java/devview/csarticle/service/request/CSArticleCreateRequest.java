package devview.csarticle.service.request;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class CSArticleCreateRequest {
    private String title;
    private String question;
    private String answer;
    private Long writerId;
    private String field; // enum name (e.g., OS, DATABASE)
}


