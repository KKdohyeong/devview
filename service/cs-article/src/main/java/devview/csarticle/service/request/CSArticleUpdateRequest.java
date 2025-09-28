package devview.csarticle.service.request;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class CSArticleUpdateRequest {
    private String title;
    private String question;
    private String answer;
}


