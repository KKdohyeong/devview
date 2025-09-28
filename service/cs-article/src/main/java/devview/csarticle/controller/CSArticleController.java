package devview.csarticle.controller;

import devview.csarticle.entity.CSArticle;
import devview.csarticle.service.CSArticleService;
import devview.csarticle.service.request.CSArticleCreateRequest;
import devview.csarticle.service.request.CSArticleUpdateRequest;
import devview.csarticle.service.response.CSArticlePageResponse;
import devview.csarticle.service.response.CSArticleResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class CSArticleController {
    private final CSArticleService csArticleService;

    @GetMapping("/v1/cs-articles/{csArticleId}")
    public CSArticleResponse read(@PathVariable Long csArticleId) {
        CSArticle article = csArticleService.read(csArticleId);
        return CSArticleResponse.from(article);
    }

    @GetMapping("/v1/cs-articles")
    public CSArticlePageResponse readAllByField(
            @RequestParam("fieldName") String fieldName,
            @RequestParam("page") Long page,
            @RequestParam("pageSize") Long pageSize
    ) {
        return csArticleService.readAllByField(fieldName, page, pageSize);
    }

    @PostMapping("/v1/cs-articles")
    public CSArticleResponse create(@RequestBody CSArticleCreateRequest request) {
        CSArticle article = csArticleService.create(request);
        return CSArticleResponse.from(article);
    }

    @PutMapping("/v1/cs-articles/{csArticleId}")
    public CSArticleResponse update(@PathVariable Long csArticleId, @RequestBody CSArticleUpdateRequest request) {
        CSArticle article = csArticleService.update(csArticleId, request);
        return CSArticleResponse.from(article);
    }

    @DeleteMapping("/v1/cs-articles/{csArticleId}")
    public void delete(@PathVariable Long csArticleId) {
        csArticleService.delete(csArticleId);
    }

    @GetMapping("/v1/cs-articles/fields/{fieldName}/count")
    public Long countByField(
            @PathVariable String fieldName,
            @RequestParam("page") Long page,
            @RequestParam("pageSize") Long pageSize
    ) {
        return csArticleService.countByField(fieldName, page, pageSize);
    }
}
