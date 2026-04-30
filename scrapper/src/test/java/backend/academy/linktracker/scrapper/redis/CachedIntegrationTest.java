package backend.academy.linktracker.scrapper.redis;

import org.junit.jupiter.api.Test;
import org.redisson.api.LocalCachedMapOptions;
import org.redisson.api.RLocalCachedMap;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

@Testcontainers
@SpringBootTest(properties = "spring.autoconfigure.exclude=org.redisson.spring.starter.RedissonAutoConfigurationV2")
class CachedIntegrationTest {

    @Container
    static GenericContainer<?> valkey =
        new GenericContainer<>(DockerImageName.parse("valkey/valkey:latest"))
            .withExposedPorts(6379);

    @DynamicPropertySource
    static void valkeyProps(DynamicPropertyRegistry registry) {
        registry.add("spring.data.redis.cluster.nodes",
            () -> valkey.getHost() + ":" + valkey.getMappedPort(6379));
        registry.add("spring.data.redis.cluster.ttl-minutes", () -> 10);
    }

    @Autowired
    private RedissonClient redissonClient;

    @Test
    void cache_put_and_get_works() {
        RLocalCachedMap<String, String> cache = redissonClient.getLocalCachedMap(
            "links-cache",
            LocalCachedMapOptions.defaults()
        );
        String key = "chat:1";
        String value = "{\"response\":[]}";
        cache.put(key, value);
        assertEquals(value, cache.get(key));
    }

    @Test
    void cache_evict_works() {
        RLocalCachedMap<String, String> cache = redissonClient.getLocalCachedMap(
            "links-cache",
            LocalCachedMapOptions.defaults()
        );
        String key = "chat:2";
        cache.put(key, "data");
        cache.remove(key);
        assertNull(cache.get(key));
    }
}

