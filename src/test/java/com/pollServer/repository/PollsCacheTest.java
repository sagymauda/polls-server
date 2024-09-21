package com.pollServer.repository;

import com.pollServer.ApiPollTestUtils;
import com.pollServer.config.TestConfig;
import com.pollServer.model.ApiPoll;
import com.pollServer.model.RedisPoll;
import com.pollServer.service.UserService;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = PollsCache.class)
class PollsCacheTest {

    @MockBean
    private PollRepo pollRepo;

    @Autowired
    private PollsCache pollsCache;

    @MockBean
    private UserRepo userRepo;

    @MockBean
    private UserService userService;

    private final List<RedisPoll> polls = ApiPollTestUtils.buildRedisPolls();

    @Test
    public void getAllCachePolls() {
        when(pollRepo.getIds()).thenReturn(Flux.fromIterable(List.of("1","2","3")));
        when(pollRepo.getPoll(eq("1"))).thenReturn(Mono.just(polls.getFirst()));
        when(pollRepo.getPoll(eq("2"))).thenReturn(Mono.just(polls.get(1)));
        when(pollRepo.getPoll(eq("3"))).thenReturn(Mono.just(polls.getLast()));

        when(pollRepo.getPollAnswer(any(), any())).thenReturn(Mono.just(0));

        pollsCache.run();

        Awaitility.await().atMost(Duration.of(3, ChronoUnit.SECONDS))
                .until(() -> pollsCache.getAll().count().block() == 3);

        Flux<ApiPoll> cachePolls = pollsCache.getAll();

        StepVerifier.create(cachePolls)
                .expectNext(ApiPoll.from(polls.getFirst()))
                .expectNext(ApiPoll.from(polls.get(1)))
                .expectNext(ApiPoll.from(polls.getLast()))
                .verifyComplete();

        for (int i = 0 ; i < polls.size() ; i++) {
            verifyGetPoll(i);
        }

        StepVerifier.create(pollsCache.get(UUID.randomUUID().toString()))
                .verifyComplete();
    }


    private void verifyGetPoll(Integer indx) {
        Mono<ApiPoll> cachePoll = pollsCache.get(polls.get(indx).getId());
        StepVerifier.create(cachePoll)
                .expectNext(ApiPoll.from(polls.get(indx)))
                .verifyComplete();
    }

}