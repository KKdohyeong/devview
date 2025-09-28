package devview.csarticle.api;

import devview.csarticle.service.response.CSArticlePageResponse;
import devview.csarticle.service.response.CSArticleResponse;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

public class CSArticleApiTest {
    RestClient restClient = RestClient.create("http://localhost:9000");

    @Test
    void createTest() {
        CSArticleResponse response = create(new CSArticleCreateRequest(
                "Spring Boot 질문", "Spring Boot에서 JPA를 어떻게 사용하나요?", "JPA는 Java Persistence API로...", 1L, "JAVA"
        ));
        System.out.println("response = " + response);
    }

    CSArticleResponse create(CSArticleCreateRequest request) {
        return restClient.post()
                .uri("/v1/cs-articles")
                .body(request)
                .retrieve()
                .body(CSArticleResponse.class);
    }

    @Test
    void readTest() {
        // 먼저 게시글을 생성
        CSArticleResponse created = create(new CSArticleCreateRequest(
                "읽기 테스트", "읽기 테스트 질문", "읽기 테스트 답변", 1L, "JAVA"
        ));
        
        // 생성된 게시글을 읽기
        CSArticleResponse response = read(created.getCsarticleId());
        System.out.println("response = " + response);
        
        // 테스트 후 정리
        restClient.delete()
                .uri("/v1/cs-articles/{csArticleId}", created.getCsarticleId())
                .retrieve();
    }

    CSArticleResponse read(Long csArticleId) {
        return restClient.get()
                .uri("/v1/cs-articles/{csArticleId}", csArticleId)
                .retrieve()
                .body(CSArticleResponse.class);
    }

    @Test
    void updateTest() {
        // 먼저 게시글을 생성
        CSArticleResponse created = create(new CSArticleCreateRequest(
                "수정 테스트", "수정 테스트 질문", "수정 테스트 답변", 1L, "JAVA"
        ));
        
        // 게시글 수정
        update(created.getCsarticleId());
        CSArticleResponse response = read(created.getCsarticleId());
        System.out.println("response = " + response);
        
        // 테스트 후 정리
        restClient.delete()
                .uri("/v1/cs-articles/{csArticleId}", created.getCsarticleId())
                .retrieve();
    }

    void update(Long csArticleId) {
        restClient.put()
                .uri("/v1/cs-articles/{csArticleId}", csArticleId)
                .body(new CSArticleUpdateRequest("수정된 제목", "수정된 질문", "수정된 답변"))
                .retrieve();
    }

    @Test
    void deleteTest() {
        // 먼저 게시글을 생성
        CSArticleResponse created = create(new CSArticleCreateRequest(
                "삭제 테스트", "삭제 테스트 질문", "삭제 테스트 답변", 1L, "JAVA"
        ));
        
        // 게시글 삭제
        restClient.delete()
                .uri("/v1/cs-articles/{csArticleId}", created.getCsarticleId())
                .retrieve();
        
        System.out.println("게시글이 성공적으로 삭제되었습니다.");
    }

    @Test
    void readAllByFieldTest() {
        CSArticlePageResponse response = restClient.get()
                .uri("/v1/cs-articles?fieldName=JAVA&pageSize=30&page=1")
                .retrieve()
                .body(CSArticlePageResponse.class);

        System.out.println("response.getTotalCount() = " + response.getTotalCount());
        for (CSArticleResponse article : response.getItems()) {
            System.out.println("csarticleId = " + article.getCsarticleId());
        }
    }

    @Test
    void countByFieldTest() {
        CSArticleResponse response = create(new CSArticleCreateRequest("테스트 질문", "테스트 내용", "테스트 답변", 1L, "DATABASE"));

        Long count1 = restClient.get()
                .uri("/v1/cs-articles/fields/{fieldName}/count?page=1&pageSize=10", "DATABASE")
                .retrieve()
                .body(Long.class);
        System.out.println("count1 = " + count1);

        restClient.delete()
                .uri("/v1/cs-articles/{csArticleId}", response.getCsarticleId())
                .retrieve();

        Long count2 = restClient.get()
                .uri("/v1/cs-articles/fields/{fieldName}/count?page=1&pageSize=10", "DATABASE")
                .retrieve()
                .body(Long.class);
        System.out.println("count2 = " + count2);
    }

    @Test
    void fullFlowTest() {
        // 1. 게시글 생성
        CSArticleResponse created = create(new CSArticleCreateRequest(
                "전체 플로우 테스트", "이것은 전체 플로우를 테스트하는 질문입니다.", "이것은 전체 플로우를 테스트하는 답변입니다.", 1L, "ALGORITHM"
        ));
        System.out.println("Created: " + created);

        // 2. 게시글 조회
        CSArticleResponse read = read(created.getCsarticleId());
        System.out.println("Read: " + read);

        // 3. 게시글 수정
        update(created.getCsarticleId());
        CSArticleResponse updated = read(created.getCsarticleId());
        System.out.println("Updated: " + updated);

        // 4. 필드별 목록 조회
        CSArticlePageResponse list = restClient.get()
                .uri("/v1/cs-articles?fieldName=ALGORITHM&pageSize=10&page=1")
                .retrieve()
                .body(CSArticlePageResponse.class);
        System.out.println("List total count: " + list.getTotalCount());

        // 5. 필드별 개수 조회
        Long count = restClient.get()
                .uri("/v1/cs-articles/fields/{fieldName}/count?page=1&pageSize=10", "ALGORITHM")
                .retrieve()
                .body(Long.class);
        System.out.println("Field count: " + count);

        // 6. 게시글 삭제
        restClient.delete()
                .uri("/v1/cs-articles/{csArticleId}", created.getCsarticleId())
                .retrieve();
        System.out.println("Deleted successfully");
    }

    @Getter
    @AllArgsConstructor
    static class CSArticleCreateRequest {
        private String title;
        private String question;
        private String answer;
        private Long writerId;
        private String field; // enum name (e.g., OS, DATABASE, NETWORK, JAVA, ALGORITHM, DATASTRUCTURE, SW, WEB)
    }

    @Getter
    @AllArgsConstructor
    static class CSArticleUpdateRequest {
        private String title;
        private String question;
        private String answer;
    }
}
