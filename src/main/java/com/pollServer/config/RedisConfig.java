package com.pollServer.config;

import com.pollServer.model.RedisPoll;
import com.pollServer.model.User;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.ReactiveRedisConnectionFactory;
import org.springframework.data.redis.core.ReactiveRedisOperations;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

@Configuration
public class RedisConfig {

    @Bean
    protected ReactiveRedisOperations<String, RedisPoll> reactiveRedisPoll(ReactiveRedisConnectionFactory factory) {

        // Since the key is just a String, we can use the StringRedisSerializer for that.
        StringRedisSerializer keySerializer = new StringRedisSerializer();

        Jackson2JsonRedisSerializer<RedisPoll> valueSerializer = new Jackson2JsonRedisSerializer<>(RedisPoll.class);

        RedisSerializationContext.RedisSerializationContextBuilder<String, RedisPoll> builder =
                RedisSerializationContext.newSerializationContext(keySerializer);

        RedisSerializationContext<String, RedisPoll> context = builder.value(valueSerializer).build();

        return new ReactiveRedisTemplate<>(factory, context);
    }

    @Bean
    protected ReactiveRedisOperations<String, String> reactiveRedisTemplateString(ReactiveRedisConnectionFactory factory) {

        // Since the key is just a String, we can use the StringRedisSerializer for that.
        StringRedisSerializer keySerializer = new StringRedisSerializer();

        Jackson2JsonRedisSerializer<String> valueSerializer = new Jackson2JsonRedisSerializer<>(String.class);

        RedisSerializationContext.RedisSerializationContextBuilder<String, String> builder =
                RedisSerializationContext.newSerializationContext(keySerializer);

        RedisSerializationContext<String, String> context = builder.value(valueSerializer).build();

        return new ReactiveRedisTemplate<>(factory, context);
    }

    @Bean
    protected ReactiveRedisOperations<String, Integer> reactiveRedisTemplateInteger(ReactiveRedisConnectionFactory factory) {

        // Since the key is just a String, we can use the StringRedisSerializer for that.
        StringRedisSerializer keySerializer = new StringRedisSerializer();

        Jackson2JsonRedisSerializer<Integer> valueSerializer = new Jackson2JsonRedisSerializer<>(Integer.class);

        RedisSerializationContext.RedisSerializationContextBuilder<String, Integer> builder =
                RedisSerializationContext.newSerializationContext(keySerializer);

        RedisSerializationContext<String, Integer> context = builder.value(valueSerializer).build();

        return new ReactiveRedisTemplate<>(factory, context);
    }

    @Bean
    protected ReactiveRedisOperations<String, User> reactiveRedisTemplateUser(ReactiveRedisConnectionFactory factory) {

        // Since the key is just a String, we can use the StringRedisSerializer for that.
        StringRedisSerializer keySerializer = new StringRedisSerializer();

        Jackson2JsonRedisSerializer<User> valueSerializer = new Jackson2JsonRedisSerializer<>(User.class);

        RedisSerializationContext.RedisSerializationContextBuilder<String, User> builder =
                RedisSerializationContext.newSerializationContext(keySerializer);

        RedisSerializationContext<String, User> context = builder.value(valueSerializer).build();

        return new ReactiveRedisTemplate<>(factory, context);
    }
}