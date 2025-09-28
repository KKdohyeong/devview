package devview.csarticle.service.response;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.List;

@Getter
@RequiredArgsConstructor
public class CSArticlePageResponse {
    private final List<CSArticleResponse> items;
    private final Long totalCount;

    public static CSArticlePageResponse of(List<CSArticleResponse> items, Long totalCount) {
        return new CSArticlePageResponse(items, totalCount);
    }
}


