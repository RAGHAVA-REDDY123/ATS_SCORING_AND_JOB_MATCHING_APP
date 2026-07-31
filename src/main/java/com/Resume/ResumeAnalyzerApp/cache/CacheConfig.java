package com.Resume.ResumeAnalyzerApp.cache;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CachingConfigurer;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.interceptor.CacheErrorHandler;
import org.springframework.cache.interceptor.SimpleCacheErrorHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCache;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.cache.RedisCacheWriter;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;

@Slf4j
@Configuration
@EnableCaching
public class CacheConfig implements CachingConfigurer {

    @Value("${app.cache.ats-ttl:30m}")
    private Duration atsTtl;

    @Bean
    public RedisCacheManager cacheManager(RedisConnectionFactory connectionFactory) {
        RedisSerializer<Object> jsonSerializer = RedisSerializer.json();

        RedisCacheConfiguration config = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(atsTtl)
                .disableCachingNullValues()
                .serializeKeysWith(RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(jsonSerializer));

        RedisCacheWriter cacheWriter = RedisCacheWriter.nonLockingRedisCacheWriter(connectionFactory);

        return new RedisCacheManager(cacheWriter, config) {
            @Override
            protected RedisCache createRedisCache(String name, RedisCacheConfiguration cacheConfiguration) {
                return new LoggingRedisCache(name, cacheWriter, cacheConfiguration != null ? cacheConfiguration : config);
            }
        };
    }

    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);
        template.setKeySerializer(new StringRedisSerializer());
        template.setHashKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(new StringRedisSerializer());
        template.setHashValueSerializer(new StringRedisSerializer());
        return template;
    }

    @Override
    public CacheErrorHandler errorHandler() {
        return new SimpleCacheErrorHandler() {
            @Override
            public void handleCacheGetError(RuntimeException exception, org.springframework.cache.Cache cache, Object key) {
                log.warn("Redis cache GET failed for key [{}] in cache [{}]. Falling back to direct execution. Error: {}", key, cache != null ? cache.getName() : "unknown", exception.getMessage());
            }

            @Override
            public void handleCachePutError(RuntimeException exception, org.springframework.cache.Cache cache, Object key, Object value) {
                log.warn("Redis cache PUT failed for key [{}] in cache [{}]. Proceeding without caching. Error: {}", key, cache != null ? cache.getName() : "unknown", exception.getMessage());
            }

            @Override
            public void handleCacheEvictError(RuntimeException exception, org.springframework.cache.Cache cache, Object key) {
                log.warn("Redis cache EVICT failed for key [{}] in cache [{}]. Error: {}", key, cache != null ? cache.getName() : "unknown", exception.getMessage());
            }

            @Override
            public void handleCacheClearError(RuntimeException exception, org.springframework.cache.Cache cache) {
                log.warn("Redis cache CLEAR failed for cache [{}]. Error: {}", cache != null ? cache.getName() : "unknown", exception.getMessage());
            }
        };
    }

    private static class LoggingRedisCache extends RedisCache {
        private final String cacheName;

        public LoggingRedisCache(String name, RedisCacheWriter cacheWriter, RedisCacheConfiguration cacheConfig) {
            super(name, cacheWriter, cacheConfig);
            this.cacheName = name;
        }

        @Override
        public ValueWrapper get(Object key) {
            ValueWrapper value = super.get(key);
            if (value != null && value.get() != null) {
                log.info("ATS cache HIT: key=[{}] in cache [{}]", key, cacheName);
            }
            return value;
        }

        @Override
        public <T> T get(Object key, Class<T> type) {
            T value = super.get(key, type);
            if (value != null) {
                log.info("ATS cache HIT: key=[{}] in cache [{}]", key, cacheName);
            }
            return value;
        }

        @Override
        public <T> T get(Object key, java.util.concurrent.Callable<T> valueLoader) {
            ValueWrapper value = super.get(key);
            if (value != null && value.get() != null) {
                log.info("ATS cache HIT: key=[{}] in cache [{}]", key, cacheName);
                @SuppressWarnings("unchecked")
                T casted = (T) value.get();
                return casted;
            }
            log.info("ATS cache MISS: key=[{}] in cache [{}]. Calculating...", key, cacheName);
            return super.get(key, valueLoader);
        }
    }
}
