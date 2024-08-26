package com.pollServer.repository;

import com.pollServer.ApiPollTestUtils;
import com.pollServer.config.TestConfig;
import com.pollServer.model.ApiPoll;
import com.pollServer.model.RedisPoll;
import com.pollServer.service.PollService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.autoconfigure.data.couchbase.AutoConfigureDataCouchbase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.redis.core.ReactiveRedisOperations;
import org.springframework.data.redis.core.ReactiveSetOperations;
import org.springframework.data.redis.core.ReactiveValueOperations;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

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

    private static List<ApiPoll> apiPolls = ApiPollTestUtils.buildPolls();
//
//    ArgumentCaptor<String> id =  ArgumentCaptor.forClass(String.class);
//    ArgumentCaptor<RedisPoll> redisPoll = ArgumentCaptor.forClass(RedisPoll.class);;
//        Mockito.when(pollRepo.save(id.capture(),redisPoll.capture())).thenReturn(Mono.just(apiPolls.get(0)));
//    Mono<ApiPoll> savedPoll = pollService.save(apiPolls.get(0));
//        StepVerifier.create(savedPoll)
//            .expectNext(apiPolls.get(0))
//            .verifyComplete();
    @Test
    void save() {
        String id = UUID.randomUUID().toString();
        RedisPoll redisPoll = apiPolls.getFirst().toRedisPoll();
        ArgumentCaptor<String> idCapture =  ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<RedisPoll> rdeisPollCapture = ArgumentCaptor.forClass(RedisPoll.class);
        ReactiveValueOperations valueOperations = Mockito.mock(ReactiveValueOperations.class);
        Mockito.when(pollsOps.opsForValue()).thenReturn(valueOperations);
        Mockito.when(valueOperations.set(idCapture.capture(),rdeisPollCapture.capture()))
                .thenReturn(Mono.just(true));
        ArgumentCaptor<String> idCaptureKey =  ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> idCaptureValue=  ArgumentCaptor.forClass(String.class);

        ReactiveSetOperations setOperations = Mockito.mock(ReactiveSetOperations.class);
        Mockito.when(idsOps.opsForSet()).thenReturn(setOperations);


        Mockito.when(setOperations.add(idCaptureKey.capture(),idCaptureValue.capture()))
                .thenReturn(Mono.just(1L));

        pollRepo.save(id, redisPoll);
    }

    @Test
    void setPoll() {
    }

    @Test
    void answerPoll() {
    }

    @Test
    void setAnswerPollToZero() {
    }

    @Test
    void getPoll() {
    }

    @Test
    void getIds() {
    }

    @Test
    void setId() {
    }

    @Test
    void getPollAnswer() {
    }
}