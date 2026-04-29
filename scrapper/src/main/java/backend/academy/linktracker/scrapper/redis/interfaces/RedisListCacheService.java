package backend.academy.linktracker.scrapper.redis.interfaces;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import java.time.Duration;
import java.util.Optional;

@Service
public class RedisListCacheService implements ListCacheService {
    private final RedisTemplate<String, String> redisTemplate;
    private final Duration ttl;

    public RedisListCacheService(RedisTemplate<String, String> redisTemplate, @Value("${valkey.ttl}") Duration ttl){
        this.redisTemplate = redisTemplate;
        this.ttl=ttl;
    }

    @Override
    public Optional<String> get(String key) {
        String value = redisTemplate.opsForValue().get(key);
        return Optional.ofNullable(value);
    }

    @Override
    public void put(String key, String value) {
        redisTemplate.opsForValue().set(key, value, ttl);
    }

    @Override
    public void evict(String key) {
        redisTemplate.delete(key);
    }
    @Override
    public void evictAll(Long chatId) {
        var keys = redisTemplate.keys("tg-chat-id:" + chatId + "*");

        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
        }
    }
}
