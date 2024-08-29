package com.pollServer.repository;

import com.pollServer.ApiPollTestUtils;
import com.pollServer.config.TestConfig;
import com.pollServer.model.ApiPoll;
import lombok.SneakyThrows;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;
import java.util.stream.IntStream;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@SpringBootTest(classes = {TestConfig.class, PollsCache.class})
class PollsCacheTest {

    @MockBean
    private PollRepo pollRepo;

    @Autowired
    private PollsCache pollsCache;

    //buildRedisPolls
    @Test
    @SneakyThrows
    public void getAllCachePolls() {
//        when(pollRepo.getIds()).thenReturn(Flux.fromIterable(List.of("1","2","3")));
//        when(pollRepo.getPoll(eq("1"))).thenReturn(Mono.just(ApiPollTestUtils.buildRedisPolls().getFirst()));
//        when(pollRepo.getPoll(eq("2"))).thenReturn(Mono.just(ApiPollTestUtils.buildRedisPolls().get(1)));
//        when(pollRepo.getPoll(eq("3"))).thenReturn(Mono.just(ApiPollTestUtils.buildRedisPolls().getLast()));
//
//        IntStream.range(0, 3).boxed()
//                .forEach(i -> when(pollRepo.getPollAnswer(eq("1"), eq(0))).thenReturn(Mono.empty()));
//
//        pollsCache.run();
//        Thread.sleep(2000);
//        Flux<ApiPoll> polls = pollsCache.getAll();
//
//        StepVerifier.create(polls)
//                .expectNext(ApiPoll.from(ApiPollTestUtils.buildRedisPolls().getFirst()))
//                .expectNext(ApiPoll.from(ApiPollTestUtils.buildRedisPolls().get(1)))
//                .expectNext(ApiPoll.from(ApiPollTestUtils.buildRedisPolls().getLast()))
//                .verifyComplete();
  }

    @Test
    public void getCachePoll() {
//        polls.put(utils.buildPolls().get(1).getId(),utils.buildPolls().get(1));
//        assertThat(polls.size()==1).isTrue();
    }

}