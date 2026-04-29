package backend.academy.linktracker.scrapper.redis;

import backend.academy.dto.responses.ListLink;
import backend.academy.linktracker.scrapper.redis.interfaces.ListCacheService;
import backend.academy.linktracker.scrapper.services.cache.CachedLinkService;
import backend.academy.linktracker.scrapper.services.interfaces.LinkService;
import backend.academy.linktracker.scrapper.services.utils.CachedUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CachedLinkServiceUnitTest {

        @Mock
        private LinkService proxyService;

        @Mock
        private ListCacheService cacheService;

        @Mock
        private ObjectMapper objectMapper;

        @Mock
        private RedisTemplate<String, String> redisTemplate;

        @Mock
        private CachedUtils cachedUtils;

        @InjectMocks
        private CachedLinkService cachedService;

    @Test
    void shouldReturnFromCacheIfExists() {
        Long chatId = 1L;
        String key = "tg-chat-id:1:null:0:10";

        ListLink cached = new ListLink(chatId, List.of());

        when(cacheService.get(key)).thenReturn(Optional.of("{json}"));
        when(cachedUtils.deserialize("{json}")).thenReturn(cached);

        ListLink result = cachedService.getLinks(chatId, null, 0, 10);

        assertEquals(chatId, result.getChatId());

        verify(proxyService, never()).getLinks(any(), any(), anyInt(), anyInt());
    }

    @Test
    void shouldCallServiceIfCacheEmpty() {
        Long chatId = 1L;
        String key = "tg-chat-id:1:null:0:10";

        ListLink response = new ListLink(chatId, List.of());

        when(cacheService.get(key)).thenReturn(Optional.empty());
        when(proxyService.getLinks(chatId, null, 0, 10)).thenReturn(response);

        when(cachedUtils.serialize(response)).thenReturn("{json}");

        cachedService.getLinks(chatId, null, 0, 10);

        verify(cacheService).put(key, "{json}");
    }
}

