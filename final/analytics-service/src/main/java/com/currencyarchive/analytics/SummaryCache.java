package com.currencyarchive.analytics;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Optional;

@Component
public class SummaryCache {

    private static final Logger log = LoggerFactory.getLogger(SummaryCache.class);

    private final StringRedisTemplate redis;
    private final ObjectMapper mapper;
    private final Duration ttl;

    public SummaryCache(StringRedisTemplate redis, ObjectMapper mapper,
                        @Value("${cache.ttl-seconds}") long ttlSeconds) {
        this.redis = redis;
        this.mapper = mapper;
        this.ttl = Duration.ofSeconds(ttlSeconds);
    }

    public Optional<Summary> get(String code) {
        try {
            String json = redis.opsForValue().get(key(code));
            return json == null ? Optional.empty() : Optional.of(mapper.readValue(json, Summary.class));
        } catch (DataAccessException | JsonProcessingException e) {
            log.warn("Кэш недоступен: {}", e.getMessage());
            return Optional.empty();
        }
    }

    public void put(String code, Summary summary) {
        try {
            redis.opsForValue().set(key(code), mapper.writeValueAsString(summary), ttl);
        } catch (DataAccessException | JsonProcessingException e) {
            log.warn("Кэш недоступен: {}", e.getMessage());
        }
    }

    private String key(String code) {
        return "summary:" + code;
    }
}
