package devview.csarticle.data;

import devview.csarticle.entity.CSArticle;
import devview.csarticle.entity.Field;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import kuke.board.common.snowflake.Snowflake;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@SpringBootTest
@ActiveProfiles("test")
public class CSArticleDataInitializerTest {

    @PersistenceContext
    EntityManager entityManager;

    @Autowired
    TransactionTemplate transactionTemplate;

    Snowflake snowflake = new Snowflake();

    // 기본값: 1천만 건. 시스템 프로퍼티나 환경변수로 덮어쓰기 가능
    static final long TOTAL_INSERT = Long.getLong("CS_TOTAL_INSERT", Long.parseLong(System.getenv().getOrDefault("CS_TOTAL_INSERT", "10000000")));
    static final int BULK_INSERT_SIZE = Integer.getInteger("CS_BULK_SIZE", Integer.parseInt(System.getenv().getOrDefault("CS_BULK_SIZE", "2000")));
    static final int THREADS = Integer.getInteger("CS_THREADS", Integer.parseInt(System.getenv().getOrDefault("CS_THREADS", "10")));

    @Test
    //@Disabled("매우 대량의 데이터를 삽입합니다. 의도적으로 비활성화되어 있으며 필요 시 @Disabled 제거 후 실행하세요.")
    void initialize() throws InterruptedException {
        long batches = (TOTAL_INSERT + BULK_INSERT_SIZE - 1) / BULK_INSERT_SIZE;
        ExecutorService executorService = Executors.newFixedThreadPool(THREADS);
        CountDownLatch latch = new CountDownLatch((int) batches);

        for (long i = 0; i < batches; i++) {
            executorService.submit(() -> {
                try {
                    insertBatch();
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();
        executorService.shutdown();
    }

    void insertBatch() {
        transactionTemplate.executeWithoutResult(status -> {
            for (int i = 0; i < BULK_INSERT_SIZE; i++) {
                long id = snowflake.nextId();
                Field field = Field.OS;
                CSArticle article = CSArticle.create(
                        id,
                        "title" + id,
                        field,
                        "question" + id,
                        "answer" + id,
                        1L
                );
                entityManager.persist(article);
            }
            entityManager.flush();
            entityManager.clear();
        });
    }
}



