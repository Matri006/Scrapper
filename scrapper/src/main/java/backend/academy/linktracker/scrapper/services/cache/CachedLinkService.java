package backend.academy.linktracker.scrapper.services.cache;


import backend.academy.dto.requests.AddLink;
import backend.academy.dto.requests.RemoveLink;
import backend.academy.dto.responses.ListLink;
import backend.academy.linktracker.scrapper.entity.Link;
import backend.academy.linktracker.scrapper.services.interfaces.LinkService;
import backend.academy.linktracker.scrapper.services.utils.CachedUtils;
import org.redisson.api.LocalCachedMapOptions;
import org.redisson.api.RLocalCachedMap;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
@Primary
public class CachedLinkService implements LinkService {
    private final LinkService proxyService;
    private final CachedUtils cachedUtils;
    private final RedissonClient redissonClient;

    private RLocalCachedMap<String, String> cache;

    public CachedLinkService(LinkService proxyService, CachedUtils cachedUtils, RedissonClient redissonClient) {
        this.proxyService = proxyService;
        this.cachedUtils = cachedUtils;
        this.redissonClient = redissonClient;
    }

//    @Value("${spring.data.redis.cluster.ttl-minutes}")
    @Value("${valkey.ttl:300}")
    private int ttlMinutes;

    private RLocalCachedMap<String, String> getCache() {
        if (cache == null) {
            LocalCachedMapOptions<String, String> options = LocalCachedMapOptions.<String, String>defaults()
                .cacheSize(1000)
                .evictionPolicy(LocalCachedMapOptions.EvictionPolicy.LRU)
                .syncStrategy(LocalCachedMapOptions.SyncStrategy.NONE)
                .timeToLive(ttlMinutes, TimeUnit.MINUTES);

            cache = redissonClient.getLocalCachedMap("links-cache", options);
        }
        return cache;
    }


    @Override
    public ListLink getLinks(Long chatId, String tag) {
        return proxyService.getLinks(chatId, tag);
    }

    @Override
    public AddLink addLink(Long chatId, AddLink request) {
        AddLink result = proxyService.addLink(chatId, request);
        bumpVersion(chatId);
        return result;
    }

    @Override
    public void removeLink(Long chatId, RemoveLink request) {
        proxyService.removeLink(chatId, request);
        bumpVersion(chatId);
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
        long currentVersion = version(chatId);
        String key = String.format(
            "links:%d:v%d:%s:%d:%d",
            chatId, currentVersion, tag, page, size
        );

        String cachedValue = getCache().get(key);
        if (cachedValue != null) {
            return cachedUtils.deserialize(cachedValue);
        }

        ListLink response = proxyService.getLinks(chatId, tag, page, size);
        cache.put(key, cachedUtils.serialize(response));
        return response;
    }
    private long version(Long chatId) {
        String v = getCache().get("version:" + chatId);
        return v == null ? 0L : Long.parseLong(v);
    }

    private void bumpVersion(Long chatId) {
        String key = "version:" + chatId;
        long newVersion = version(chatId) + 1;
        getCache().put(key, String.valueOf(newVersion));
    }
}
