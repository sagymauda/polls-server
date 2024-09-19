package com.pollServer.service;

import com.pollServer.ApiPollTestUtils;
import com.pollServer.config.TestConfig;
import com.pollServer.model.ApiPoll;
import com.pollServer.model.RedisPoll;
import com.pollServer.repository.PollRepo;
import com.pollServer.repository.PollsCache;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;
import java.util.UUID;
import java.util.function.BiPredicate;
import java.util.function.Predicate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;


@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = PollService.class)
class PollServiceTest {

    @Autowired
    private PollService pollService;

    @MockBean
    private PollsCache pollsCache;

    @MockBean
    private PollRepo pollRepo;

    private final List<ApiPoll> apiPolls = ApiPollTestUtils.buildPolls();

    @Test
    void getAll() {
        Mockito.when(pollsCache.getAll()).thenReturn(Flux.fromIterable(apiPolls));
        Flux<ApiPoll> polls = pollService.getAll("sagi@gmail.com");
        StepVerifier.create(polls)
                .expectNext(apiPolls.get(0))
                .expectNext(apiPolls.get(1))
                .verifyComplete();
    }

    @Test
    void saveNewPoll() {
        var firstPoll = apiPolls.getFirst();

        final ArgumentCaptor<String> idCapture =  ArgumentCaptor.forClass(String.class);
        final ArgumentCaptor<RedisPoll> redisPollCapture = ArgumentCaptor.forClass(RedisPoll.class);

        Mockito.when(pollRepo.save(idCapture.capture(),redisPollCapture.capture())).thenReturn(Mono.just(firstPoll.toRedisPoll()));

        Predicate<String> testId = p -> p.equals(idCapture.getValue());
        Predicate<Long> testCreatedAt = p -> p.equals(redisPollCapture.getValue().getCreatedAt());
        BiPredicate<String,Long> testIdAndCreatedAt = (id, createdAt) ->
                testId.test(id) && testCreatedAt.test(createdAt);

        assertThat(firstPoll.getId()).isNull();
        Mono<ApiPoll> savedPoll = pollService.saveWithCreatedBy(firstPoll,"sagi@gmail.com");
        StepVerifier.create(savedPoll)
                .expectNextMatches(i -> testIdAndCreatedAt.test(i.getId(), i.getCreatedAt()))
                .verifyComplete();
    }

    @Test
    void saveExistingPoll() {
        var id = UUID.randomUUID().toString();
        var firstPoll = apiPolls.getFirst();
        firstPoll.setId(id);

        Mockito.when(pollRepo.save(eq(id),eq(firstPoll.toRedisPoll()))).thenReturn(Mono.just(firstPoll.toRedisPoll()));

        Mono<ApiPoll> editedPoll = pollService.edit(firstPoll);
        StepVerifier.create(editedPoll)
                .expectNext(firstPoll)
                .verifyComplete();
    }

    @Test
    void answerPoll() {
        var id = UUID.randomUUID().toString();
        apiPolls.getFirst().setId(id);

        Mockito.when(pollsCache.get(eq(id))).thenReturn(Mono.just(apiPolls.getFirst()));
        Mockito.when(pollRepo.answerPoll(eq(id),eq(1))).thenReturn(Mono.just(true));

        Mono<Boolean> booleanMono = pollService.answerPoll(apiPolls.getFirst().getId(), 1);
        StepVerifier.create(booleanMono)
                .expectNext(true)
                .verifyComplete();
    }
    @Test
    void answerPollWithNotActivePoll() {
        var id = UUID.randomUUID().toString();
        apiPolls.get(2).setId(id);

        Mockito.when(pollsCache.get(eq(id))).thenReturn(Mono.just(apiPolls.get(2)));

        Mono<Boolean> booleanMono = pollService.answerPoll(id, 1);
        StepVerifier.create(booleanMono)
                .expectNext(false)
                .verifyComplete();

        verify(pollRepo, never()).answerPoll(any(),any());
    }

    @Test
    void answerPollWithAnswerNumberOutOfRange() {
        var id = UUID.randomUUID().toString();
        apiPolls.get(2).setId(id);

        Mockito.when(pollsCache.get(eq(id))).thenReturn(Mono.just(apiPolls.get(2)));

        Mono<Boolean> booleanMono = pollService.answerPoll(id, 5);
        StepVerifier.create(booleanMono)
                .expectNext(false)
                .verifyComplete();

        verify(pollRepo, never()).answerPoll(any(),any());
    }

    @Test
    void getPollById() {
        var id = UUID.randomUUID().toString();
        apiPolls.get(1).setId(id);

        Mockito.when(pollsCache.get(eq(id))).thenReturn(Mono.just(apiPolls.get(1)));

        Mono<ApiPoll> pollById = pollService.getPollById(id);
        StepVerifier.create(pollById)
                .expectNext(apiPolls.get(1))
                .verifyComplete();
    }

}