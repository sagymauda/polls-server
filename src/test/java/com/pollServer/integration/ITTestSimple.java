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
    //make it static
    private ApiPollTestUtils utils = ApiPollTestUtils.getInstance();


    @Test
    @SneakyThrows
    public void getAll() {

        List<ApiPoll> apiPolls = utils.buildPolls();
        //save

        //create for loop
        ApiPoll gooPoll1 = restTemplate.postForEntity("http://localhost:8080/poll", apiPolls.get(0), ApiPoll.class).getBody();
        ApiPoll goodPoll2 = restTemplate.postForEntity("http://localhost:8080/poll", apiPolls.get(1), ApiPoll.class).getBody();
        ApiPoll notCreatedYetPoll = restTemplate.postForEntity("http://localhost:8080/poll", apiPolls.get(2), ApiPoll.class).getBody();
        ApiPoll notActivePoll = restTemplate.postForEntity("http://localhost:8080/poll", apiPolls.get(3), ApiPoll.class).getBody();



        Thread.sleep(2000);
        //await().until(restTemplate.getForEntity("http://localhost:8080/poll/" + gooPoll1.getId(), ApiPoll.class).getBody());
        ApiPoll getgoodPoll1 = restTemplate.getForEntity("http://localhost:8080/poll/" + gooPoll1.getId(), ApiPoll.class).getBody();
        ApiPoll getgoodPoll2 = restTemplate.getForEntity("http://localhost:8080/poll/" + goodPoll2.getId(), ApiPoll.class).getBody();
        ApiPoll getnotCreatedYetPoll =  restTemplate.getForEntity("http://localhost:8080/poll/" + notCreatedYetPoll.getId(), ApiPoll.class).getBody();
        ApiPoll getActivePoll= restTemplate.getForEntity("http://localhost:8080/poll/" + notActivePoll.getId(), ApiPoll.class).getBody();

        //create get of each of the ids and se that it is saved , i need to see that get is not null
        //i need to compare the two objects
        //put thread sleep after each test
        //check as wellanswr
        //chexk answer with wrong poll id and wrong answer number
        assertThat(gooPoll1).isEqualTo(getgoodPoll1);
        assertThat(goodPoll2).isEqualTo(getgoodPoll2);
        assertThat(notCreatedYetPoll).isEqualTo(getnotCreatedYetPoll);
        assertThat(notActivePoll).isEqualTo(getActivePoll);

//        ApiPoll[] lisOfApiPolls = restTemplate.getForEntity("http://localhost:8080/poll", ApiPoll[].class).getBody();
//
//        //make sure that get all don't return me the bad polls who didn't start yet
//        List<ApiPoll> pollsList = Arrays.stream(lisOfApiPolls).toList();
//        assertThat(pollsList.size()).isEqualTo(2);
//
//
//        //getById
//        ApiPoll successPoll = restTemplate.getForEntity("http://localhost:8080/poll/" + pollsList.get(0).getId(), ApiPoll.class).getBody();
//        ApiPoll failPoll = restTemplate.getForEntity("http://localhost:8080/poll/" + notActivePoll.getId(), ApiPoll.class).getBody();
//
//       // ApiPoll noSuchPoll = restTemplate.getForEntity("http://localhost:8080/poll/" + "notExistId", ApiPoll.class).getBody();
//
//        //failing because didn't start yet
//        assertThat(failPoll).isNull();
//        //is null because there is no such id
//      //  assertThat(noSuchPoll).isNull();
//        //failing because not exist
//        assertThat(successPoll).isNotNull();
//
//
//        //answer poll
//        Boolean answer = restTemplate.postForEntity("http://localhost:8080/poll/" + successPoll.getId() + "?answerNumber=2", null, Boolean.class).getBody();
//        assertThat(answer).isTrue();
//        assertThat(successPoll.getAnswers().get(1).getCounter()).isEqualTo(1);
//
//        Boolean falseAnswer = restTemplate.postForEntity("http://localhost:8080/poll/" + successPoll.getId() + "?answerNumber=4", null, Boolean.class).getBody();
//        assertThat(falseAnswer).isFalse();

    }




}
