package com.bkbits.cache.config;

import lombok.extern.slf4j.Slf4j;
import org.noear.redisx.RedisClient;
import org.noear.solon.Solon;
import org.noear.solon.annotation.*;
import org.noear.solon.cache.jedis.RedisCacheService;
import org.noear.solon.data.cache.CacheService;
import org.noear.solon.data.cache.CacheTagsService;
import org.noear.solon.data.cache.CacheTagsServiceImpl;
import org.noear.solon.data.cache.LocalCacheService;
import org.noear.solon.serialization.SerializerNames;

/**
 * cache 配置。
 *
 * <p>缓存服务由 {@code cache.redis} 配置块自动构建，示例：</p>
 * <pre>
 * cache.redis:
 *   driverType: "redis"
 *   server: "localhost:6379"
 *   db: 0
 *   password: ""
 *   maxTotal: 200
 * </pre>
 */
@Slf4j
@Configuration
public class CacheConfig {
    @Bean
    public CacheService cacheService(
            @Inject("${solon.cache}") RedisCacheService redisCacheService
    ) {
        redisCacheService.serializer(Solon.app().serializers().jsonOf());
        return redisCacheService;
    }

    @Bean
    public CacheTagsService cacheTagsService(
            @Inject CacheService cacheService
    ) {
        return new CacheTagsServiceImpl(cacheService);
    }

    @Bean
    public RedisClient redisClient(
            @Inject("${solon.cache}") RedisCacheService redisCacheService
    ) {
        return redisCacheService.client();
    }
}
