package com.pollServer.service;

import com.pollServer.ApiPollTestUtils;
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

    @Test
    void getAll() {
        //ADD TEST TO THE REPO , IN SOME TEST I NEED TO SEE THAT METHOD AS BEEN CALLED WITH AN EXPECTED VALUE
        //first line i mock the poll cache and tell him when
        // i active the ppoll get all then return me a list of polls
        Mockito.when(pollsCache.getAll()).thenReturn(Flux.fromIterable(utils.buildPolls()));
        Flux<ApiPoll> polls = pollService.getAll();
        StepVerifier.create(polls)
                //first example of how to check
                .expectNext(ApiPollTestUtils.buildPolls().get(0))
                .expectNext(new ApiPoll())
                .expectNext(new ApiPoll())
                //second example of how to contione
                .assertNext(i -> assertThat(i.getId()).isEqualTo(ApiPollTestUtils.buildPolls().get(0)))
                .verifyComplete();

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