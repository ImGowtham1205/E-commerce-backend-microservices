package com.example.cart_service.configuration;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.JacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;

import com.example.cart_service.dto.Products;

import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;

@Configuration
public class RedisConfig {

    @Bean
    RedisCacheManager cacheManager(RedisConnectionFactory connectionFactory) {

        JsonMapper mapper = JsonMapper.builder()
        		.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES).build();
        
        JacksonJsonRedisSerializer<Products> productSerializer = new JacksonJsonRedisSerializer<>(mapper, Products.class);
        
        RedisCacheConfiguration config =
                RedisCacheConfiguration.defaultCacheConfig()
                		.entryTtl(Duration.ofMinutes(10))
                        .serializeValuesWith(
                                RedisSerializationContext.SerializationPair
                                        .fromSerializer(new GenericJacksonJsonRedisSerializer(mapper)));
        
        Map<String,RedisCacheConfiguration> cacheConfig = new HashMap<>();
        cacheConfig.put("product-id", config.serializeValuesWith(
        		RedisSerializationContext.SerializationPair.fromSerializer(productSerializer)));
        
        return RedisCacheManager.builder(connectionFactory)
                .cacheDefaults(config)
                .withInitialCacheConfigurations(cacheConfig)
                .build();
    }
}