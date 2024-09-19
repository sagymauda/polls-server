package com.pollServer.repository;

import com.pollServer.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.ReactiveRedisOperations;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

@Repository
public class UserRepo {

    @Qualifier("reactiveRedisTemplateUser")
    @Autowired
    private ReactiveRedisOperations<String, User> userOps;


    public Mono<Boolean> saverUser(String id , User user){
        return userOps.opsForValue().set(id, user);

    }

    public Mono<User> getUser(String id) {
        return userOps.opsForValue().get(id);
    }
}
