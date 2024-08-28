package com.pollServer.repository;

import com.pollServer.config.TestConfig;
import com.pollServer.model.ApiPoll;
import com.pollServer.model.RedisPoll;
import lombok.SneakyThrows;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.HashMap;
import java.util.List;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@SpringBootTest(classes = {TestConfig.class, PollsCache.class})
public class PollsCacheTest {

    @MockBean
    private PollRepo pollRepo;

    @Autowired
    private PollsCache pollsCache;

    private final HashMap<String, ApiPoll> polls = new HashMap<>();


    @Test
    @SneakyThrows
    public void getAllCachePolls() {
        when(pollRepo.getIds()).thenReturn(Flux.fromIterable(List.of("1","2","3")));
        when(pollRepo.getPoll(eq("1"))).thenReturn(Mono.empty());
        when(pollRepo.getPoll(eq("2"))).thenReturn(Mono.empty());

        IntStream.range(0, 3).boxed()
                .forEach(i -> when(pollRepo.getPollAnswer(eq("1"), eq(0))).thenReturn(Mono.empty()));

        pollsCache.run();
        Thread.sleep(2000);
        Flux<ApiPoll> polls = pollsCache.getAll();

        StepVerifier.create(polls)
                .expectNext(new ApiPoll())
                .expectNext(new ApiPoll())
                .verifyComplete();
    }

    @Test
    public void getCachePoll() {
//        polls.put(utils.buildPolls().get(1).getId(),utils.buildPolls().get(1));
//        assertThat(polls.size()==1).isTrue();
    }

}