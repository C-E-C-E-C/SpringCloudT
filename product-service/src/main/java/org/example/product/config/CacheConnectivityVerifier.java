package org.example.product.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationRunner;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;

/**
 * 启动时打印缓存与 Redis 连接信息，并写入一条测试缓存；便于确认是否与 ARDM 查看的是同一实例、缓存是否走 Redis。
 */
@Slf4j
@Configuration
public class CacheConnectivityVerifier {

    @Bean
    ApplicationRunner verifyRedisCache(
            Environment env,
            CacheManager cacheManager,
            RedisConnectionFactory redisConnectionFactory) {
        return args -> {
            log.warn("[cache-diag] spring.cache.type={}", env.getProperty("spring.cache.type", "(未设置)"));
            log.warn("[cache-diag] CacheManager={}", cacheManager.getClass().getName());
            if (redisConnectionFactory instanceof LettuceConnectionFactory lcf) {
                log.warn(
                        "[cache-diag] Lettuce Redis host={} port={} db={} ssl={}",
                        lcf.getHostName(),
                        lcf.getPort(),
                        lcf.getDatabase(),
                        lcf.isUseSsl());
            } else {
                log.warn("[cache-diag] RedisConnectionFactory={}", redisConnectionFactory.getClass().getName());
            }
            try {
                redisConnectionFactory.getConnection().ping();
                log.warn("[cache-diag] Redis PING 成功");
            } catch (Exception e) {
                log.error("[cache-diag] Redis PING 失败（连接/密码/网络）", e);
            }
            try {
                var cache = cacheManager.getCache("productPageProduct");
                if (cache == null) {
                    log.error("[cache-diag] 未找到名为 productPageProduct 的 Cache，请检查 RedisCacheManager 是否注册");
                    return;
                }
                cache.put("__startup_diag__", "ok");
                log.warn("[cache-diag] 已向缓存 productPageProduct 写入测试键 __startup_diag__，请在 Redis 中搜索包含 productPageProduct 的 key");
            } catch (Exception e) {
                log.error("[cache-diag] 写入测试缓存失败（序列化或 Redis 写入异常）", e);
            }
        };
    }
}
