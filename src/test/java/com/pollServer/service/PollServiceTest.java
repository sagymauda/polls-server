package com.pollServer.service;

import com.pollServer.config.TestConfig;
import com.pollServer.model.ApiPoll;
import com.pollServer.repository.PollRepo;
import com.pollServer.repository.PollsCache;
import org.junit.jupiter.api.Test;
import org.hibernate.validator.internal.constraintvalidators.bv.AssertTrueValidator;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = {TestConfig.class, PollService.class})
class PollServiceTest {

    @Autowired
    private PollService pollService;

    @MockBean
    private PollsCache pollsCache;

    @MockBean
    private PollRepo pollRepo;

    @Test
    void getAll() {
   //     Mockito.when(pollsCache.getAllCachePolls()).thenReturn(List.of());
//        Flux<ApiPoll> polls = pollService.getAll();
//        StepVerifier.create(polls)
//                .expectNext(new ApiPoll())
//                .expectNext(new ApiPoll())
//                .expectNext(new ApiPoll())
//                .assertNext(i -> assertThat(i).isEqualTo(true))
//                .verifyComplete();

    }

    @Test
    void save() {
    }

    @Test
    void answerPoll() {
    }

    @Test
    void getPollById() {
    }
}