package devview.csarticle.service;

import devview.csarticle.entity.CSArticle;
import devview.csarticle.entity.Field;
import devview.csarticle.entity.FieldCSArticleCount;
import devview.csarticle.repository.CSArticleRepository;
import devview.csarticle.repository.FieldCSArticleCountRepository;
import devview.csarticle.service.response.CSArticlePageResponse;
import devview.csarticle.service.response.CSArticleResponse;
import devview.csarticle.service.request.CSArticleCreateRequest;
import devview.csarticle.service.request.CSArticleUpdateRequest;
import kuke.board.common.snowflake.Snowflake;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
@RequiredArgsConstructor
public class CSArticleService {
    private final Snowflake snowflake = new Snowflake();
    private final CSArticleRepository csArticleRepository;
    private final FieldCSArticleCountRepository fieldCSArticleCountRepository;

    @Transactional
    public CSArticle create(CSArticleCreateRequest request) {
        Field field = Field.fromName(request.getField());
        CSArticle article = csArticleRepository.save(
                CSArticle.create(snowflake.nextId(), request.getTitle(), field, request.getQuestion(), request.getAnswer(), request.getWriterId())
        );

        int result = fieldCSArticleCountRepository.increase(field.name());
        if (result == 0) {
            fieldCSArticleCountRepository.save(
                    FieldCSArticleCount.init(field, 1L)
            );
        }
        return article;
    }

    @Transactional
    public CSArticle update(Long csArticleId, CSArticleUpdateRequest request) {
        CSArticle article = csArticleRepository.findById(csArticleId).orElseThrow();
        article.update(request.getTitle(), request.getQuestion(), request.getAnswer());
        return article;
    }

    public CSArticle read(Long csArticleId) {
        return csArticleRepository.findById(csArticleId).orElseThrow();
    }

    @Transactional
    public void delete(Long csArticleId) {
        CSArticle article = csArticleRepository.findById(csArticleId).orElseThrow();
        csArticleRepository.delete(article);
        fieldCSArticleCountRepository.decrease(article.getField().name());
    }

    public CSArticlePageResponse readAllByField(String fieldName, Long page, Long pageSize) {
        return CSArticlePageResponse.of(
                csArticleRepository.findAllByField(fieldName, (page - 1) * pageSize, pageSize).stream()
                        .map(CSArticleResponse::from)
                        .toList(),
                csArticleRepository.countByFieldLimited(
                        fieldName,
                        PageLimitCalculator.calculatePageLimit(page, pageSize, 10L)
                )
        );
    }

    public Long countByField(String fieldName, Long page, Long pageSize) {
        return csArticleRepository.countByFieldLimited(fieldName, PageLimitCalculator.calculatePageLimit(page, pageSize, 10L));
    }
}


