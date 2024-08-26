package com.pollServer.integration;

import com.pollServer.ApiPollTestUtils;
import com.pollServer.model.ApiPoll;
import com.fasterxml.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatException;
import static org.awaitility.Awaitility.await;
import static org.junit.Assert.assertThrows;

import lombok.SneakyThrows;
import org.assertj.core.api.AbstractStringAssert;
import org.junit.Before;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.connection.ReactiveRedisConnectionFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Tag("integration-test")
public class ITTestSimple {

    private final RestTemplate restTemplate = new RestTemplate();
    //make it static
    private ApiPollTestUtils utils = ApiPollTestUtils.getInstance();

    @BeforeEach
    public void flushAll(){
        restTemplate.postForEntity("http://localhost:8080/poll/flush",null,void.class);
    }

    @Test
    @SneakyThrows
    public void getAll() {

        List<ApiPoll> apiPolls = utils.buildPolls();
        //save

        //create for loop
        ApiPoll goodPoll1 = restTemplate.postForEntity("http://localhost:8080/poll", apiPolls.get(0), ApiPoll.class).getBody();
        ApiPoll goodPoll2 = restTemplate.postForEntity("http://localhost:8080/poll", apiPolls.get(1), ApiPoll.class).getBody();
        ApiPoll notCreatedYetPoll = restTemplate.postForEntity("http://localhost:8080/poll", apiPolls.get(2), ApiPoll.class).getBody();
        ApiPoll notActivePoll = restTemplate.postForEntity("http://localhost:8080/poll", apiPolls.get(3), ApiPoll.class).getBody();



        Thread.sleep(2000);
        ApiPoll getgoodPoll1 = restTemplate.getForEntity("http://localhost:8080/poll/" + goodPoll1.getId(), ApiPoll.class).getBody();
        ApiPoll getgoodPoll2 = restTemplate.getForEntity("http://localhost:8080/poll/" + goodPoll2.getId(), ApiPoll.class).getBody();

        assertThat(goodPoll1).isEqualTo(getgoodPoll1);
        assertThat(goodPoll2).isEqualTo(getgoodPoll2);

        assertThrows(
                HttpClientErrorException.NotFound.class,
                () -> restTemplate.getForEntity("http://localhost:8080/poll/" + notCreatedYetPoll.getId(), ApiPoll.class));
        assertThrows(
                HttpClientErrorException.NotFound.class,
                () -> restTemplate.getForEntity("http://localhost:8080/poll/" + notActivePoll.getId(), ApiPoll.class));
        assertThrows(
                //this one need to return bad request
                HttpServerErrorException.InternalServerError.class,
                () -> restTemplate.getForEntity("http://localhost:8080/poll/" + "blablaid", ApiPoll.class));
        assertThrows(
                //this one needs to return not found
                HttpServerErrorException.InternalServerError.class,
                () -> restTemplate.getForEntity("http://localhost:8080/poll/" + UUID.randomUUID(), ApiPoll.class));


        //check as wellanswr
        //chexk answer with wrong poll id and wrong answer number


        Thread.sleep(2000);
        ApiPoll[] lisOfApiPolls = restTemplate.getForEntity("http://localhost:8080/poll", ApiPoll[].class).getBody();
        List<ApiPoll> pollsList = Arrays.stream(lisOfApiPolls).toList();
        assertThat(pollsList.size()).isEqualTo(2);
        assertThat(pollsList).contains(goodPoll1,goodPoll2);



//
        //answer poll
//        assertThrows(
//                //this one need to return bad request
//                HttpServerErrorException.InternalServerError.class,
//                () -> restTemplate.postForEntity("http://localhost:8080/poll/" + goodPoll1.getId() + "?answerNumber=-5", null, Boolean.class));

        Boolean answer = restTemplate.postForEntity("http://localhost:8080/poll/" + goodPoll1.getId() + "?answerNumber=0", null, Boolean.class).getBody();
        assertThat(answer).isTrue();

        Thread.sleep(2000);
        ApiPoll pollAfterAnswer = restTemplate.getForEntity("http://localhost:8080/poll/" + goodPoll1.getId(), ApiPoll.class).getBody();

        assertThat(pollAfterAnswer.getAnswers().get(0).getCounter()).isEqualTo(1);
        assertThat(pollAfterAnswer.getAnswers().get(1).getCounter()).isEqualTo(0);
        assertThat(pollAfterAnswer.getAnswers().get(2).getCounter()).isEqualTo(0);

        Boolean falseAnswer = restTemplate.postForEntity("http://localhost:8080/poll/" + goodPoll2.getId() + "?answerNumber=15", null, Boolean.class).getBody();
        assertThat(falseAnswer).isFalse();

        Thread.sleep(2000);
        ApiPoll poll2AfterAnswer = restTemplate.getForEntity("http://localhost:8080/poll/" + goodPoll2.getId(), ApiPoll.class).getBody();

        assertThat(poll2AfterAnswer.getAnswers().get(0).getCounter()).isEqualTo(0);
        assertThat(poll2AfterAnswer.getAnswers().get(1).getCounter()).isEqualTo(0);
        assertThat(poll2AfterAnswer.getAnswers().get(2).getCounter()).isEqualTo(0);

    }

    //add answer poll that dowsnt exsist
  // need to get 404 not found , wrong answer im getting bad request


}
