package com.pollServer.service;

import com.pollServer.ApiPollTestUtils;
import com.pollServer.config.TestConfig;
import com.pollServer.model.ApiPoll;
import com.pollServer.model.RedisPoll;
import com.pollServer.repository.PollRepo;
import com.pollServer.repository.PollsCache;
import org.junit.jupiter.api.Test;
import org.hibernate.validator.internal.constraintvalidators.bv.AssertTrueValidator;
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

//THIS IS THE BLUE PRINT FOR POLCACHE TEST , AND POLL REPO I NEED TO SEE THAT THE METHODS ARE BEEN CALLED WITH THE RIGHT PARAMETER
//added relevent tests in api poll tEst
//the two classes here are mock of the factory ,
// hes not really connecting into the redis and the second one is the service itself
@SpringBootTest(classes = {TestConfig.class, PollService.class})
class PollServiceTest {

    private ApiPollTestUtils utils = ApiPollTestUtils.getInstance();
    //i want to check here the poll service itself not to mock it
    @Autowired
    private PollService pollService;

    //this one is mocked because i dont need to check it
    @MockBean
    private PollsCache pollsCache;

    @MockBean
    private PollRepo pollRepo;

    private static List<ApiPoll> apiPolls = ApiPollTestUtils.buildPolls();

    @Test
    void getAll() {

        //.assertNext(i -> assertThat(i.getId()).isEqualTo(ApiPollTestUtils.buildPolls().get(0)))
        //ADD TEST TO THE REPO , IN SOME TEST I NEED TO SEE THAT METHOD AS BEEN CALLED WITH AN EXPECTED VALUE
        //first line i mock the poll cache and tell him when
        // i active the ppoll get all then return me a list of polls

        assertThat(apiPolls).hasSize(4);
        Mockito.when(pollsCache.getAll()).thenReturn(Flux.fromIterable(apiPolls));
        Flux<ApiPoll> polls = pollService.getAll();
        StepVerifier.create(polls)
                //first example of how to check
                .expectNext(apiPolls.get(0))
                .expectNext(apiPolls.get(1))
                .verifyComplete();

    }

    @Test
    void save() {

        ArgumentCaptor<String> id =  ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<RedisPoll> redisPoll = ArgumentCaptor.forClass(RedisPoll.class);;
        Mockito.when(pollRepo.save(id.capture(),redisPoll.capture())).thenReturn(Mono.just(apiPolls.get(0)));
        Mono<ApiPoll> savedPoll = pollService.save(apiPolls.get(0));
        StepVerifier.create(savedPoll)
                .expectNext(apiPolls.get(0))
                .verifyComplete();

        String expectedId= id.getValue();
        System.out.println("the expected is :" + expectedId);
        System.out.println("the api poll id  is :" + apiPolls.get(0).getId());
        RedisPoll redisPoll1= redisPoll.getValue();
        assertThat(expectedId).isEqualTo(apiPolls.get(0).getId());
        assertThat(redisPoll1).isEqualTo(apiPolls.get(0).toRedisPoll());
    }

    @Test
    void answerPoll() {

    }

    @Test
    void getPollById() {
    }
}