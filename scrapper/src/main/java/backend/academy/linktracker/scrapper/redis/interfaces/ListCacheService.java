package backend.academy.linktracker.scrapper.redis.interfaces;

import java.util.Optional;

public interface ListCacheService {
    Optional<String> get(String key);
    void put(String key, String value);
    void evict(String key);
    void evictAll(Long chatId);
}
