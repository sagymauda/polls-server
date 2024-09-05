package com.pollServer.repository;

import com.pollServer.ApiPollTestUtils;
import com.pollServer.config.TestConfig;
import com.pollServer.model.RedisPoll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.redis.core.ReactiveRedisOperations;
import org.springframework.data.redis.core.ReactiveSetOperations;
import org.springframework.data.redis.core.ReactiveValueOperations;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;
import java.util.UUID;

import static com.pollServer.repository.PollRepo.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = PollRepo.class)
class PollRepoTest {

    @Autowired
    private PollRepo pollRepo;

    @Qualifier("reactiveRedisPoll")
    @MockBean
    private ReactiveRedisOperations<String, RedisPoll> pollsOps;

    @Qualifier("reactiveRedisTemplateString")
    @MockBean
    private ReactiveRedisOperations<String, String> idsOps;

    @Qualifier("reactiveRedisTemplateInteger")
    @MockBean
    private ReactiveRedisOperations<String, Integer> answerPollOps;

    private final String id = UUID.randomUUID().toString();
    private final RedisPoll redisPoll = ApiPollTestUtils.buildPolls().getFirst().toRedisPoll();

    private final ReactiveValueOperations valueOperations = Mockito.mock(ReactiveValueOperations.class);
    private final ReactiveSetOperations setOperations = Mockito.mock(ReactiveSetOperations.class);

    @Test
    void save() {
        Mockito.when(pollsOps.opsForValue()).thenReturn(valueOperations);
        Mockito.when(valueOperations.set(eq(POLL_PREFIX + SEPARATOR_PREFIX + id), eq(redisPoll)))
                .thenReturn(Mono.just(true));

        Mockito.when(idsOps.opsForSet()).thenReturn(setOperations);
        Mockito.when(setOperations.add(eq(PollRepo.IDS_PREFIX), eq(id)))
                .thenReturn(Mono.just(1L));

        Mono<RedisPoll> save = pollRepo.save(id, redisPoll);
        StepVerifier.create(save)
                .expectNext(redisPoll)
                .verifyComplete();
    }

    @Test
    void saveWithSetFail() {
        Mockito.when(pollsOps.opsForValue()).thenReturn(valueOperations);
        Mockito.when(valueOperations.set(eq(POLL_PREFIX + SEPARATOR_PREFIX + id), eq(redisPoll)))
                .thenReturn(Mono.just(false));

        Mockito.when(idsOps.opsForSet()).thenReturn(setOperations);
        Mockito.when(setOperations.add(any(), any()))
                .thenReturn(Mono.empty());

        StepVerifier.create(pollRepo.save(id, redisPoll))
                    .verifyComplete();

        verify(setOperations,Mockito.never()).add(any(), any());
    }

    @Test
    void answerPoll() {
        Mockito.when(answerPollOps.opsForValue()).thenReturn(valueOperations);
        Mockito.when(valueOperations.increment(eq(POLL_ANSWER_PREFIX + SEPARATOR_PREFIX + id + SEPARATOR_PREFIX + "1")))
                .thenReturn(Mono.just(1L));

        Mono<Boolean> booleanMono = pollRepo.answerPoll(id, 1);
        StepVerifier.create(booleanMono)
                .expectNext(true)
                .verifyComplete();
    }

    @Test
    void getPoll() {
        redisPoll.setId(id);

        Mockito.when(pollsOps.opsForValue()).thenReturn(valueOperations);
        Mockito.when(valueOperations.get(eq(POLL_PREFIX + SEPARATOR_PREFIX + id)))
                .thenReturn(Mono.just(redisPoll));

        Mono<RedisPoll> poll = pollRepo.getPoll(redisPoll.getId());
        StepVerifier.create(poll)
                .expectNext(redisPoll)
                .verifyComplete();
    }

    @Test
    void getIds() {
        Mockito.when(idsOps.opsForSet()).thenReturn(setOperations);

        var id1 = UUID.randomUUID().toString();
        var id2 = UUID.randomUUID().toString();
        var id3 = UUID.randomUUID().toString();

        Mockito.when(setOperations.members(eq(IDS_PREFIX)))
                .thenReturn(Flux.fromIterable(List.of(id1, id2, id3)));

        Flux<String> ids = pollRepo.getIds();

        StepVerifier.create(ids)
                .expectNext(id1, id2, id3)
                .verifyComplete();
    }

    @Test
    void getPollAnswer() {
        Mockito.when(answerPollOps.opsForValue()).thenReturn(valueOperations);
        Mockito.when(valueOperations.get(eq(POLL_ANSWER_PREFIX + SEPARATOR_PREFIX + id + SEPARATOR_PREFIX+1)))
                .thenReturn(Mono.just(37));

        redisPoll.setId(id);
        Mono<Integer> pollAnswer = pollRepo.getPollAnswer(redisPoll.getId(), 1);
        StepVerifier.create(pollAnswer)
                .expectNext(37)
                .verifyComplete();
    }

    @Test
    void getPollAnswerFail() {
        Mockito.when(answerPollOps.opsForValue()).thenReturn(valueOperations);
        Mockito.when(valueOperations.get(eq(POLL_ANSWER_PREFIX + SEPARATOR_PREFIX + id + SEPARATOR_PREFIX+1)))
                .thenReturn(Mono.empty());

        redisPoll.setId(id);
        Mono<Integer> pollAnswer = pollRepo.getPollAnswer(redisPoll.getId(), 1);
        StepVerifier.create(pollAnswer)
                .expectNext(0)
                .verifyComplete();
    }
}