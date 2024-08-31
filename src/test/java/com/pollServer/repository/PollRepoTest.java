package com.pollServer.repository;

import com.pollServer.ApiPollTestUtils;
import com.pollServer.config.TestConfig;
import com.pollServer.model.ApiPoll;
import com.pollServer.model.RedisPoll;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.mockito.verification.VerificationMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.redis.core.ReactiveRedisOperations;
import org.springframework.data.redis.core.ReactiveSetOperations;
import org.springframework.data.redis.core.ReactiveValueOperations;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

@SpringBootTest(classes = {TestConfig.class, PollRepo.class})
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

    private static final List<ApiPoll> apiPolls = ApiPollTestUtils.buildPolls();

    private final String id = UUID.randomUUID().toString();
    private final RedisPoll redisPoll = apiPolls.getFirst().toRedisPoll();
    private final ArgumentCaptor<String> idCapture = ArgumentCaptor.forClass(String.class);
    private final ArgumentCaptor<RedisPoll> rdeisPollCapture = ArgumentCaptor.forClass(RedisPoll.class);
    private final ReactiveValueOperations valueOperations = Mockito.mock(ReactiveValueOperations.class);
    private final ReactiveSetOperations setOperations = Mockito.mock(ReactiveSetOperations.class);

    @Test
    void save() {
        Mockito.when(pollsOps.opsForValue()).thenReturn(valueOperations);
        Mockito.when(valueOperations.set(idCapture.capture(), rdeisPollCapture.capture()))
                .thenReturn(Mono.just(true));

        ArgumentCaptor<String> idCaptureKey = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> idCaptureValue = ArgumentCaptor.forClass(String.class);

        Mockito.when(idsOps.opsForSet()).thenReturn(setOperations);
        Mockito.when(setOperations.add(idCaptureKey.capture(), idCaptureValue.capture()))
                .thenReturn(Mono.just(1L));
        pollRepo.save(id, redisPoll);
    }

    @Test
    void saveWithSetFail() {
        Mockito.when(pollsOps.opsForValue()).thenReturn(valueOperations);
        Mockito.when(valueOperations.set(idCapture.capture(), rdeisPollCapture.capture()))
                .thenReturn(Mono.just(false));

        ArgumentCaptor<String> idCaptureKey = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> idCaptureValue = ArgumentCaptor.forClass(String.class);

        Mockito.when(idsOps.opsForSet()).thenReturn(setOperations);
        Mockito.when(setOperations.add(any(), any()))
                .thenReturn(Mono.just(1L));
        Mono<RedisPoll> redisPollMono = pollRepo.save(id, redisPoll);
        StepVerifier.create(redisPollMono)
                .expectNext(redisPoll)
                .verifyComplete();

        verify(setOperations,Mockito.never()).add(any(), any());
    }

    @Test
    void setPoll() {
        Mockito.when(pollsOps.opsForValue()).thenReturn(valueOperations);
        Mockito.when(valueOperations.set(idCapture.capture(), rdeisPollCapture.capture()))
                .thenReturn(Mono.just(true));
        pollRepo.setPoll(id, redisPoll);
    }

    @Test
    void answerPoll() {
        Mockito.when(answerPollOps.opsForValue()).thenReturn(valueOperations);
        Mockito.when(valueOperations.increment(idCapture.capture()))
                .thenReturn(Mono.just(1L));
        pollRepo.answerPoll(id, 1);
    }

    @Test
    void setAnswerPollToZero() {

        Mockito.when(answerPollOps.opsForValue()).thenReturn(valueOperations);
        Mockito.when(valueOperations.set(idCapture.capture(), eq(0)))
                .thenReturn(Mono.just(true));
        pollRepo.setAnswerPollToZero(id, 1);
    }

    @Test
    void getPoll() {
        Mockito.when(pollsOps.opsForValue()).thenReturn(valueOperations);
        Mockito.when(valueOperations.get(idCapture.capture()))
                .thenReturn(Mono.just(redisPoll));
        pollRepo.getPoll(redisPoll.getId());
    }

    @Test
    void getIds() {
        Mockito.when(idsOps.opsForSet()).thenReturn(setOperations);
        Mockito.when(setOperations.members(idCapture.capture()))
                .thenReturn(Flux.just(String.class));
        pollRepo.getIds();
    }

    @Test
    void setId() {
        Mockito.when(idsOps.opsForSet()).thenReturn(setOperations);
        Mockito.when(setOperations.add(idCapture.capture()))
                .thenReturn(Mono.just(1L));
        pollRepo.setId(redisPoll.getId());
    }

    @Test
    void getPollAnswer() {
        Mockito.when(answerPollOps.opsForValue()).thenReturn(valueOperations);
        Mockito.when(valueOperations.get(idCapture.capture()))
                .thenReturn(Mono.just(1));
        pollRepo.getPollAnswer(redisPoll.getId(), 1);
    }
}