package devview.view.repository;


import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class ArticleViewCountRepository {
    //redistemplate을 통해서 redis에연결되는 것
    private final StringRedisTemplate redisTemplate;

    // view::article::{article_id}::view_count
    //redis는 key value로 값을 저장하니까 key를 이런 식으로 저장해놓자.
    private static final String KEY_FORMAT = "view::article::%s::view_count";


    //null이라면 게시글은 있는데 아무도 안본것이다. 지금 이렇게 하는 이유는 생성주기를 다르게 하기 위해서이다.
    public Long read(Long articleId) {
        String result = redisTemplate.opsForValue().get(generateKey(articleId));
        return result == null ? 0L : Long.valueOf(result);
    }

    // 증가시키는 함수
    public Long increase(Long articleId) {
        return redisTemplate.opsForValue().increment(generateKey(articleId));
    }


    //id로만 저장하진 않을거니까 id를 이제 key로 generate하는 함수
    private String generateKey(Long articleId) {
        return KEY_FORMAT.formatted(articleId);
    }
}

