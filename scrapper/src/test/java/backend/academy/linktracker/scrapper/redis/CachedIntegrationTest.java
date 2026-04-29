package backend.academy.linktracker.scrapper.redis;

import backend.academy.linktracker.scrapper.redis.interfaces.ListCacheService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Testcontainers
@SpringBootTest
class CachedIntegrationTest {

    @Container
    static GenericContainer<?> valkey =
        new GenericContainer<>("redis:7-alpine")
            .withExposedPorts(6379);

    @DynamicPropertySource
    static void redisProps(DynamicPropertyRegistry registry) {
        registry.add("spring.data.redis.host", valkey::getHost);
        registry.add("spring.data.redis.port", valkey::getFirstMappedPort);
    }

    @Autowired
    private ListCacheService cacheService;

    @Test
    void cache_put_and_get_works() {
        String key = "chat:1";
        String value = "{\"response\":[]}";

        cacheService.put(key, value);

        Optional<String> result = cacheService.get(key);

        assertTrue(result.isPresent());
        assertEquals(value, result.get());
    }

    @Test
    void cache_evict_works() {
        String key = "chat:1";

        cacheService.put(key, "data");

        cacheService.evict(key);

        assertTrue(cacheService.get(key).isEmpty());
    }
}
