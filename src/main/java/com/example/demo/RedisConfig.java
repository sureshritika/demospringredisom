package com.example.demo;

import com.redis.om.spring.annotations.EnableRedisDocumentRepositories;
import org.apache.commons.pool2.impl.GenericObjectPool;
import org.apache.commons.pool2.impl.GenericObjectPoolConfig;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.cache.RedisCacheWriter;
import org.springframework.data.redis.connection.RedisConfiguration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.jedis.JedisClientConfiguration;
import org.springframework.data.redis.connection.jedis.JedisConnection;
import org.springframework.data.redis.connection.jedis.JedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.JdkSerializationRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.io.Serializable;
import java.lang.invoke.SerializedLambda;
import java.time.Duration;
import java.util.*;

@Configuration
@EnableCaching
@EnableRedisDocumentRepositories(basePackages = "com.example.demo")
public class RedisConfig {

    @Value("${redis.host}")
    String host;

    @Value("${redis.port}")
    int port;

    @Value("#{${redis.cache.ttl}}")
    Map<String, Integer> cacheTtlMap;

    @Bean
    public RedisConfiguration redisConfiguration() {
        RedisStandaloneConfiguration redisStandaloneConfiguration = new RedisStandaloneConfiguration();
        redisStandaloneConfiguration.setPort(port);
        redisStandaloneConfiguration.setHostName(host);
        return redisStandaloneConfiguration;
    }

    @Bean
    public JedisClientConfiguration jedisClientCOnfiguration(GenericObjectPoolConfig poolConfig) {
        JedisClientConfiguration.JedisClientConfigurationBuilder builder = JedisClientConfiguration.builder().connectTimeout(Duration.ofSeconds(60)).readTimeout(Duration.ofSeconds(120));
        return builder.build();
    }

    @Bean(name = "redisCacheManager")
    @Primary
    public CacheManager cacheManager(RedisConnectionFactory redisConnectionFactory) {
        RedisCacheConfiguration redisCacheConfiguration = RedisCacheConfiguration.defaultCacheConfig().computePrefixWith(cacheName -> "PREFIX" + "::" + cacheName + "::").entryTtl(Duration.ofSeconds(7200)).serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(new GenericJackson2JsonRedisSerializer()));
        Map<String, RedisCacheConfiguration> cacheConfigMap = new HashMap<>();
        Map<String, Integer> cacheMap = Optional.ofNullable(cacheTtlMap).orElse(Collections.emptyMap());
        cacheMap.forEach((cacheName, ttl) -> cacheConfigMap.put(cacheName, RedisCacheConfiguration.defaultCacheConfig().computePrefixWith(cache -> "PREFIX" + "::" + cache + "::").entryTtl(Duration.ofSeconds(7200))));
        return RedisCacheManager.builder(RedisCacheWriter.lockingRedisCacheWriter(redisConnectionFactory)).cacheDefaults(redisCacheConfiguration).withInitialCacheConfigurations(cacheConfigMap).build();
    }

    @Bean
    @Primary
    public RedisConnectionFactory redisConnectionFactory(RedisConfiguration redisConfiguration, JedisClientConfiguration jedisClientConfiguration) {
        return this.jedisConnectionFactory(redisConfiguration, jedisClientConfiguration);
    }

    @Bean
    public JedisConnectionFactory jedisConnectionFactory(RedisConfiguration redisConfiguration, JedisClientConfiguration jedisClientConfiguration) {
        return new JedisConnectionFactory((RedisStandaloneConfiguration) redisConfiguration, jedisClientConfiguration);
    }

    @Bean
    public GenericObjectPoolConfig genericObjectPoolConfig() {
        GenericObjectPoolConfig poolConfig = new GenericObjectPoolConfig();
        poolConfig.setMinIdle(-1);
        poolConfig.setMaxIdle(-1);
        poolConfig.setMaxTotal(50);
        poolConfig.setMaxWaitMillis(-1);
        poolConfig.setTestWhileIdle(true);
        poolConfig.setTimeBetweenEvictionRunsMillis(1000);
        poolConfig.setNumTestsPerEvictionRun(-5);
        poolConfig.setTestOnBorrow(false);
        poolConfig.setTestOnReturn(false);
        poolConfig.setMinEvictableIdleTimeMillis(-1);
        poolConfig.setSoftMinEvictableIdleTimeMillis(-1);
        poolConfig.setLifo(true);
        poolConfig.setFairness(false);
        poolConfig.setBlockWhenExhausted(true);
        return poolConfig;
    }

    @Bean
    public RedisTemplate<String, Serializable> redisTemplate(RedisConnectionFactory redisConnectionFactory) {
        RedisTemplate<String, Serializable> redisTemplate = new RedisTemplate<>();
        redisTemplate.setKeySerializer(new StringRedisSerializer());
        redisTemplate.setValueSerializer(new GenericJackson2JsonRedisSerializer());
        redisTemplate.setConnectionFactory(redisConnectionFactory);
        return redisTemplate;
    }

    @Bean
    public StringRedisTemplate stringRedisTemplate(RedisConnectionFactory redisConnectionFactory) {
        return new StringRedisTemplate(redisConnectionFactory);
    }
}

