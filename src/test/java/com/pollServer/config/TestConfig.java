package com.pollServer.config;


import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.ReactiveRedisConnectionFactory;

@Configuration
public class TestConfig {

    @MockBean
    public ReactiveRedisConnectionFactory reactiveRedisConnectionFactory;

}