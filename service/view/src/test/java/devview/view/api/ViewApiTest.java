package devview.view.api;


import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class ViewApiTest {
    RestClient restClient = RestClient.create("http://localhost:9003");

    @Test
    void viewTest() throws InterruptedException {
        ExecutorService executorService = Executors.newFixedThreadPool(100);
        CountDownLatch latch = new CountDownLatch(10000);

        for(int i=0; i<10000; i++) {
            executorService.submit(() -> {
                try {
                    restClient.post()
                            .uri("/v1/article-views/articles/{articleId}/users/{userId}", 4L, 1L)
                            .retrieve()
                            .toBodilessEntity();
                } catch (Exception ignore) {
                    // 실패하더라도 래치 감소시켜 테스트가 무한 대기하지 않도록 함
                } finally {
                    latch.countDown();
                }
            });
        }

        // 무한 대기 방지용 타임아웃
        boolean completed = latch.await(120, TimeUnit.SECONDS);

        Long count = completed ? restClient.get()
                .uri("/v1/article-views/articles/{articleId}/count", 4L)
                .retrieve()
                .body(Long.class) : -1L;

        System.out.println("count = " + count);

        executorService.shutdown();
        executorService.awaitTermination(30, TimeUnit.SECONDS);
    }
}
