package backend.academy.linktracker.scrapper.redis;

import backend.academy.dto.responses.ListLink;
import backend.academy.linktracker.scrapper.services.cache.CachedLinkService;
import backend.academy.linktracker.scrapper.services.interfaces.LinkService;
import backend.academy.linktracker.scrapper.services.utils.CachedUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.redisson.api.RLocalCachedMap;
import org.redisson.api.RedissonClient;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CachedLinkServiceUnitTest {

    @Mock
    private LinkService proxyService;

    @Mock
    private CachedUtils cachedUtils;

    @Mock
    private RedissonClient redissonClient;

    @Mock
    private RLocalCachedMap<String, String> cache;

    @InjectMocks
    private CachedLinkService cachedService;

    @BeforeEach
    void setUp() {
        lenient().when(redissonClient.<String, String>getLocalCachedMap(anyString(), any()))
            .thenReturn(cache);
    }

    @Test
    void shouldReturnFromCacheIfExists() {
        Long chatId = 1L;
        when(cache.get("version:1")).thenReturn("0");
        String key = "links:1:v0:null:0:10";
        ListLink expectedResponse = new ListLink(chatId, List.of());
        when(cache.get(key)).thenReturn("{json}");
        when(cachedUtils.deserialize("{json}")).thenReturn(expectedResponse);
        ListLink result = cachedService.getLinks(chatId, null, 0, 10);
        assertEquals(chatId, result.getChatId());
        verify(proxyService, never()).getLinks(anyLong(), any(), anyInt(), anyInt());
    }

    @Test
    void shouldCallServiceIfCacheEmpty() {
        Long chatId = 1L;
        when(cache.get("version:1")).thenReturn(null);
        String key = "links:1:v0:null:0:10";
        ListLink responseFromDb = new ListLink(chatId, List.of());
        when(cache.get(key)).thenReturn(null);
        when(proxyService.getLinks(chatId, null, 0, 10)).thenReturn(responseFromDb);
        when(cachedUtils.serialize(responseFromDb)).thenReturn("{json}");
        ListLink result = cachedService.getLinks(chatId, null, 0, 10);
        assertEquals(chatId, result.getChatId());
        verify(cache).put(eq(key), eq("{json}"));
    }
}
