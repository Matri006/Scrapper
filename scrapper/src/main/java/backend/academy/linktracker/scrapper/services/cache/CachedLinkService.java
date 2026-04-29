package backend.academy.linktracker.scrapper.services.cache;

import backend.academy.dto.requests.AddLink;
import backend.academy.dto.requests.RemoveLink;
import backend.academy.dto.responses.ListLink;
import backend.academy.linktracker.scrapper.entity.Link;
import backend.academy.linktracker.scrapper.redis.interfaces.ListCacheService;
import backend.academy.linktracker.scrapper.services.interfaces.LinkService;
import backend.academy.linktracker.scrapper.services.utils.CachedUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Primary;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Primary
public class CachedLinkService implements LinkService {
    private final LinkService proxyService;
    private final ListCacheService cacheService;
    private final ObjectMapper objectMapper;
    private final RedisTemplate<String, String> redisTemplate;
    private final CachedUtils cachedUtils;

    public CachedLinkService(LinkService proxyService, ListCacheService cacheService, ObjectMapper objectMapper, RedisTemplate<String, String> redisTemplate, CachedUtils cachedUtils) {
        this.proxyService = proxyService;
        this.cacheService = cacheService;
        this.objectMapper = objectMapper;
        this.redisTemplate = redisTemplate;
        this.cachedUtils = cachedUtils;
    }

    @Override
    public ListLink getLinks(Long chatId, String tag) {
        return proxyService.getLinks(chatId, tag);
    }

    @Override
    public AddLink addLink(Long chatId, AddLink request) {
        AddLink result = proxyService.addLink(chatId, request);

        cacheService.evictAll(chatId);

        return result;
    }

    @Override
    public void removeLink(Long chatId, RemoveLink request) {
        proxyService.removeLink(chatId, request);

        cacheService.evictAll(chatId);
    }

    @Override
    public List<Link> getAllLinks() {
        return proxyService.getAllLinks();
    }

    @Override
    public void updateLastUpdated(Long linkId, LocalDateTime lastUpdated) {
        proxyService.updateLastUpdated(linkId, lastUpdated);
    }

    @Override
    public Page<Link> getLinksPage(Long chatId, Pageable pageable) {
        return proxyService.getLinksPage(chatId, pageable);
    }

    @Override
    public Page<Link> getAllLinksWithPagination(Pageable pageable) {
        return proxyService.getAllLinksWithPagination(pageable);
    }

    @Override
    public ListLink getLinks(Long chatId, String tag, int page, int size) {
        String key = "tg-chat-id:" + chatId + ":" + tag + ":" + page + ":" + size;

        return cacheService.get(key)
            .map(cachedUtils::deserialize)
            .orElseGet(() -> {
                ListLink response = proxyService.getLinks(chatId, tag, page, size);

                cacheService.put(key, cachedUtils.serialize(response));

                return response;
            });
    }
}
