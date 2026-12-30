package com.bkbits.cache.config;

import org.noear.redisx.RedisClient;
import org.noear.solon.Solon;
import org.noear.solon.annotation.Bean;
import org.noear.solon.annotation.Condition;
import org.noear.solon.annotation.Configuration;
import org.noear.solon.annotation.Inject;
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
@Configuration
public class CacheConfig {

    @Bean
    public CacheService cacheService(
            @Inject("${solon.cache}") RedisCacheService redisCacheService
    ) {
        redisCacheService.serializer(Solon.app().serializers().get(SerializerNames.AT_JSON_TYPED));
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
