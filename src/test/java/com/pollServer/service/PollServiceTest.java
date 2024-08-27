package com.pollServer.service;

import com.pollServer.ApiPollTestUtils;
import com.pollServer.config.TestConfig;
import com.pollServer.model.ApiPoll;
import com.pollServer.model.RedisPoll;
import com.pollServer.repository.PollRepo;
import com.pollServer.repository.PollsCache;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;


@SpringBootTest(classes = {TestConfig.class, PollService.class})
class PollServiceTest {


    @Autowired
    private PollService pollService;

    @MockBean
    private PollsCache pollsCache;

    @MockBean
    private PollRepo pollRepo;

    private List<ApiPoll> utils = ApiPollTestUtils.buildPolls();

    @Test
    void getAll() {
        Mockito.when(pollsCache.getAll()).thenReturn(Flux.fromIterable(utils));
        Flux<ApiPoll> polls = pollService.getAll();
        StepVerifier.create(polls)
                //first example of how to check
                .expectNext(utils.get(0))
                .expectNext(utils.get(1))
                .verifyComplete();

    }

    @Test
    void save() {
        ArgumentCaptor<String> idCapture =  ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<RedisPoll> redisPollCapture = ArgumentCaptor.forClass(RedisPoll.class);;
        Mockito.when(pollRepo.save(idCapture.capture(),redisPollCapture.capture())).thenReturn(Mono.just(utils.getFirst().toRedisPoll()));
        Mono<ApiPoll> savedPoll = pollService.save(utils.getFirst());
        ApiPoll apiPollExpected = ApiPoll.from(redisPollCapture.getValue());
        System.out.println(idCapture.getValue());
        System.out.println(apiPollExpected.getId());
        String expectedId= idCapture.getValue();
        System.out.println("the expected is :" + expectedId);
        System.out.println("the api poll id  is :" + utils.getFirst().getId());
        RedisPoll redisPoll1= redisPollCapture.getValue();
        assertThat(expectedId).isEqualTo(utils.getFirst().getId());
        assertThat(redisPoll1).isEqualTo(utils.getFirst().toRedisPoll());
        //########################################################################
        //#######   help me fix it please                             ###########
        //###############    ^   ################################################
        //###############    |   ##################################################
        //###############    |    ##################################################
//        StepVerifier.create()
//                .expectNext(apiPollExpected)
//                .verifyComplete();


    }

    @Test
    void answerPoll() {
        ArgumentCaptor<String> id =  ArgumentCaptor.forClass(String.class);
        Mockito.when(pollsCache.get(id.capture())).thenReturn(Mono.just(utils.getFirst()));
        Mockito.when(pollRepo.answerPoll(id.capture(),eq(1))).thenReturn(Mono.just(true));
        Mono<Boolean> booleanMono = pollService.answerPoll(utils.getFirst().getId(), 1);
        StepVerifier.create(booleanMono)
                .expectNext(true)
                .verifyComplete();
    }
    @Test
    void answerPollWithNotActivePoll() {
        ArgumentCaptor<String> id =  ArgumentCaptor.forClass(String.class);
        Mockito.when(pollsCache.get(id.capture())).thenReturn(Mono.just(utils.get(2)));
        Mono<Boolean> booleanMono = pollService.answerPoll(utils.get(2).getId(), 1);
        StepVerifier.create(booleanMono)
                .expectNext(false)
                .verifyComplete();
        verify(pollRepo, never()).answerPoll(any(),any());
    }

    @Test
    void answerPollWithAnswerNumberOutOfRange() {
        ArgumentCaptor<String> id =  ArgumentCaptor.forClass(String.class);
        Mockito.when(pollsCache.get(id.capture())).thenReturn(Mono.just(utils.get(2)));
        Mono<Boolean> booleanMono = pollService.answerPoll(utils.get(2).getId(), 5);
        StepVerifier.create(booleanMono)
                .expectNext(false)
                .verifyComplete();
        verify(pollRepo, never()).answerPoll(any(),any());
    }

    @Test
    void getPollById() {
        ArgumentCaptor<String> id =  ArgumentCaptor.forClass(String.class);
        Mockito.when(pollsCache.get(id.capture())).thenReturn(Mono.just(utils.get(1)));
        Mono<ApiPoll> pollById = pollService.getPollById(utils.get(1).getId());
        StepVerifier.create(pollById)
                .expectNext(utils.get(1))
                .verifyComplete();
    }

    @Test
    void getPollByIdNotStarted() {
        ArgumentCaptor<String> id =  ArgumentCaptor.forClass(String.class);
        Mockito.when(pollsCache.get(id.capture())).thenReturn(Mono.just(utils.get(3)));
        Mono<ApiPoll> pollById = pollService.getPollById(utils.get(3).getId());
        StepVerifier.create(pollById)
                .verifyComplete();
    }

}