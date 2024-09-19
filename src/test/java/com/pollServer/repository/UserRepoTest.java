package com.pollServer.repository;

import com.pollServer.ApiUserTestUtils;
import com.pollServer.model.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.redis.core.ReactiveRedisOperations;
import org.springframework.data.redis.core.ReactiveValueOperations;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;
import static org.mockito.ArgumentMatchers.eq;


@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = UserRepo.class)
public class UserRepoTest {

    @Autowired
    private UserRepo userRepo;
    @Qualifier("reactiveRedisTemplateUser")
    @MockBean
    private ReactiveRedisOperations<String, User> userOps;

    private final ReactiveValueOperations valueOperations = Mockito.mock(ReactiveValueOperations.class);

    private final User user = ApiUserTestUtils.buildUsers().getFirst();


    @Test
    void saveUser(){
        Mockito.when(userOps.opsForValue()).thenReturn(valueOperations);
        Mockito.when(valueOperations.set(eq(user.getPassword()), eq(user)))
                .thenReturn(Mono.just(true));

        Mono<Boolean> saveUser  = userRepo.saverUser(user.getPassword(),user);
        StepVerifier.create(saveUser)
                .expectNext(Boolean.TRUE)
                .verifyComplete();

    }

    @Test
    void getUser(){
        Mockito.when(userOps.opsForValue()).thenReturn(valueOperations);
        Mockito.when(valueOperations.get(eq(user.getPassword())))
                .thenReturn(Mono.just(user));

        Mono<User> saveUser  = userRepo.getUser(user.getPassword());
        StepVerifier.create(saveUser)
                .expectNext(user)
                .verifyComplete();

    }
}
