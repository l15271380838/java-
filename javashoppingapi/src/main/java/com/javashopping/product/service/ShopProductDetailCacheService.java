package com.javashopping.product.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.javashopping.product.vo.ShopProductVo;
import java.time.Duration;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

@Service
public class ShopProductDetailCacheService {

    private static final Logger LOGGER = LoggerFactory.getLogger(ShopProductDetailCacheService.class);
    private static final String KEY_PREFIX = "javashopping:cache:shop:product:detail:";
    private static final String EMPTY_VALUE = "__EMPTY__";
    private static final Duration PRODUCT_DETAIL_TTL = Duration.ofMinutes(10);
    private static final Duration EMPTY_TTL = Duration.ofSeconds(60);

    private final StringRedisTemplate stringRedisTemplate;
    private final ObjectMapper objectMapper;

    public ShopProductDetailCacheService(StringRedisTemplate stringRedisTemplate, ObjectMapper objectMapper) {
        this.stringRedisTemplate = stringRedisTemplate;
        this.objectMapper = objectMapper;
    }

    public CacheLookup get(Long productId) {
        String key = toKey(productId);
        try {
            String cachedValue = stringRedisTemplate.opsForValue().get(key);
            if (cachedValue == null) {
                return CacheLookup.miss();
            }
            if (EMPTY_VALUE.equals(cachedValue)) {
                return CacheLookup.hit(null);
            }
            return CacheLookup.hit(objectMapper.readValue(cachedValue, ShopProductVo.class));
        } catch (Exception exception) {
            LOGGER.warn("Read shop product detail cache failed, productId={}", productId, exception);
            evict(productId);
            return CacheLookup.miss();
        }
    }

    public void putProduct(Long productId, ShopProductVo product) {
        try {
            stringRedisTemplate.opsForValue().set(toKey(productId), objectMapper.writeValueAsString(product), PRODUCT_DETAIL_TTL);
        } catch (JsonProcessingException exception) {
            LOGGER.warn("Serialize shop product detail cache failed, productId={}", productId, exception);
        } catch (Exception exception) {
            LOGGER.warn("Write shop product detail cache failed, productId={}", productId, exception);
        }
    }

    public void putEmpty(Long productId) {
        try {
            stringRedisTemplate.opsForValue().set(toKey(productId), EMPTY_VALUE, EMPTY_TTL);
        } catch (Exception exception) {
            LOGGER.warn("Write empty shop product detail cache failed, productId={}", productId, exception);
        }
    }

    public void evict(Long productId) {
        try {
            stringRedisTemplate.delete(toKey(productId));
        } catch (Exception exception) {
            LOGGER.warn("Evict shop product detail cache failed, productId={}", productId, exception);
        }
    }

    public void evictAll() {
        try {
            Set<String> keys = stringRedisTemplate.keys(KEY_PREFIX + "*");
            if (!CollectionUtils.isEmpty(keys)) {
                stringRedisTemplate.delete(keys);
            }
        } catch (Exception exception) {
            LOGGER.warn("Evict all shop product detail cache failed", exception);
        }
    }

    private String toKey(Long productId) {
        return KEY_PREFIX + productId;
    }

    public record CacheLookup(boolean hit, ShopProductVo product) {

        static CacheLookup hit(ShopProductVo product) {
            return new CacheLookup(true, product);
        }

        static CacheLookup miss() {
            return new CacheLookup(false, null);
        }
    }
}
