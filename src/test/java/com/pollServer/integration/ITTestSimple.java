package com.pollServer.integration;

import com.pollServer.ApiPollTestUtils;
import com.pollServer.model.ApiPoll;
import com.fasterxml.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import lombok.SneakyThrows;
import org.assertj.core.api.AbstractStringAssert;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.connection.ReactiveRedisConnectionFactory;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Tag("integration-test")
public class ITTestSimple {

    private final RestTemplate restTemplate = new RestTemplate();
    private ApiPollTestUtils utils = ApiPollTestUtils.getInstance();

    @Test
    @SneakyThrows
    public void getAll() {

        List<ApiPoll> apiPolls = utils.buildPolls();
        //save
        ApiPoll gooPoll1 = restTemplate.postForEntity("http://localhost:8080/poll", apiPolls.get(0), ApiPoll.class).getBody();
        ApiPoll goodPoll2 = restTemplate.postForEntity("http://localhost:8080/poll", apiPolls.get(1), ApiPoll.class).getBody();
        ApiPoll notCreatedYetPoll = restTemplate.postForEntity("http://localhost:8080/poll", apiPolls.get(2), ApiPoll.class).getBody();
        ApiPoll notActivePoll = restTemplate.postForEntity("http://localhost:8080/poll", apiPolls.get(3), ApiPoll.class).getBody();

        assertThat(gooPoll1.getQuestion()).isEqualTo("good poll");
        assertThat(goodPoll2.getQuestion()).isEqualTo("good poll2");
        assertThat(notCreatedYetPoll.getQuestion()).isEqualTo("not created yet poll");
        assertThat(notActivePoll.getQuestion()).isEqualTo("not active poll");

        await().atMost(4, TimeUnit.SECONDS);
        ApiPoll[] lisOfApiPolls = restTemplate.getForEntity("http://localhost:8080/poll", ApiPoll[].class).getBody();

        //make sure that get all don't return me the bad polls who didn't start yet
        List<ApiPoll> pollsList = Arrays.stream(lisOfApiPolls).toList();
        assertThat(pollsList.size()).isEqualTo(2);


        //getById
        ApiPoll successPoll = restTemplate.getForEntity("http://localhost:8080/poll/" + pollsList.get(0).getId(), ApiPoll.class).getBody();
        ApiPoll failPoll = restTemplate.getForEntity("http://localhost:8080/poll/" + notActivePoll.getId(), ApiPoll.class).getBody();

       // ApiPoll noSuchPoll = restTemplate.getForEntity("http://localhost:8080/poll/" + "notExistId", ApiPoll.class).getBody();

        //failing because didn't start yet
        assertThat(failPoll).isNull();
        //is null because there is no such id
      //  assertThat(noSuchPoll).isNull();
        //failing because not exist
        assertThat(successPoll).isNotNull();


        //answer poll
        Boolean answer = restTemplate.postForEntity("http://localhost:8080/poll/" + successPoll.getId() + "?answerNumber=2", null, Boolean.class).getBody();
        assertThat(answer).isTrue();
        assertThat(successPoll.getAnswers().get(1).getCounter()).isEqualTo(1);

        Boolean falseAnswer = restTemplate.postForEntity("http://localhost:8080/poll/" + successPoll.getId() + "?answerNumber=4", null, Boolean.class).getBody();
        assertThat(falseAnswer).isFalse();

    }




}
