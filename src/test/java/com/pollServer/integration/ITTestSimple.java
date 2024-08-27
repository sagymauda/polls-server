package com.pollServer.integration;

import com.pollServer.ApiPollTestUtils;
import com.pollServer.model.ApiPoll;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.Assert.assertThrows;
import lombok.SneakyThrows;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Tag("integration-test")
public class ITTestSimple {

    private final RestTemplate restTemplate = new RestTemplate();
    private final TestRestTemplate testRestTemplate = new TestRestTemplate();
    //make it static


    private static final String URL = "http://localhost:8080/poll";
    private static final String URL_FOR_GET_by_ID = "http://localhost:8080/poll/";
    @BeforeEach
    public void flushAll(){
        restTemplate.postForEntity(URL+"/flush",null,void.class);
    }

    @Test
    @SneakyThrows
    public void getAll() {

        List<ApiPoll> apiPolls = ApiPollTestUtils.buildPolls();
        //save

        //create for loop
        ApiPoll goodPoll1 = restTemplate.postForEntity(URL, apiPolls.get(0), ApiPoll.class).getBody();
        ApiPoll goodPoll2 = restTemplate.postForEntity(URL, apiPolls.get(1), ApiPoll.class).getBody();
        ApiPoll notCreatedYetPoll = restTemplate.postForEntity(URL, apiPolls.get(2), ApiPoll.class).getBody();
        ApiPoll notActivePoll = restTemplate.postForEntity(URL, apiPolls.get(3), ApiPoll.class).getBody();

        Awaitility.await().atMost(Duration.of(3, ChronoUnit.SECONDS))
                .until(() -> testRestTemplate.getForEntity(URL_FOR_GET_by_ID + goodPoll1.getId(), ApiPoll.class).getStatusCode().is2xxSuccessful());
        ApiPoll getgoodPoll1 = restTemplate.getForEntity(URL_FOR_GET_by_ID + goodPoll1.getId(), ApiPoll.class).getBody();
        ApiPoll getgoodPoll2 = restTemplate.getForEntity(URL_FOR_GET_by_ID + goodPoll2.getId(), ApiPoll.class).getBody();

        assertThat(goodPoll1).isEqualTo(getgoodPoll1);
        assertThat(goodPoll2).isEqualTo(getgoodPoll2);

        assertThrows(
                HttpClientErrorException.NotFound.class,
                () -> restTemplate.getForEntity(URL_FOR_GET_by_ID + notCreatedYetPoll.getId(), ApiPoll.class));
        assertThrows(
                HttpClientErrorException.NotFound.class,
                () -> restTemplate.getForEntity(URL_FOR_GET_by_ID + notActivePoll.getId(), ApiPoll.class));
        assertThrows(

                HttpClientErrorException.BadRequest.class,
                () -> restTemplate.getForEntity(URL_FOR_GET_by_ID + "blablaid", ApiPoll.class));
        assertThrows(
                //this one needs to return not found
                HttpServerErrorException.InternalServerError.class,
                () -> restTemplate.getForEntity(URL_FOR_GET_by_ID + UUID.randomUUID(), ApiPoll.class));

        Thread.sleep(2000);
        ApiPoll[] lisOfApiPolls = restTemplate.getForEntity(URL, ApiPoll[].class).getBody();
        List<ApiPoll> pollsList = Arrays.stream(lisOfApiPolls).toList();
        assertThat(pollsList.size()).isEqualTo(2);
        assertThat(pollsList).contains(goodPoll1,goodPoll2);

        assertThrows(
                //this one need to return bad request
                HttpClientErrorException.BadRequest.class,
                () -> restTemplate.postForEntity(URL_FOR_GET_by_ID + goodPoll1.getId() + "?answerNumber=-5", null, Boolean.class));

        Boolean answer = restTemplate.postForEntity(URL_FOR_GET_by_ID + goodPoll1.getId() + "?answerNumber=0", null, Boolean.class).getBody();
        assertThat(answer).isTrue();

        Thread.sleep(2000);
        ApiPoll pollAfterAnswer = restTemplate.getForEntity(URL_FOR_GET_by_ID + goodPoll1.getId(), ApiPoll.class).getBody();

        assertThat(pollAfterAnswer.getAnswers().get(0).getCounter()).isEqualTo(1);
        assertThat(pollAfterAnswer.getAnswers().get(1).getCounter()).isEqualTo(0);
        assertThat(pollAfterAnswer.getAnswers().get(2).getCounter()).isEqualTo(0);

        Boolean falseAnswer = restTemplate.postForEntity(URL_FOR_GET_by_ID + goodPoll2.getId() + "?answerNumber=15", null, Boolean.class).getBody();
        assertThat(falseAnswer).isFalse();

        Thread.sleep(2000);
        ApiPoll poll2AfterAnswer = restTemplate.getForEntity(URL_FOR_GET_by_ID + goodPoll2.getId(), ApiPoll.class).getBody();

        assertThat(poll2AfterAnswer.getAnswers().get(0).getCounter()).isEqualTo(0);
        assertThat(poll2AfterAnswer.getAnswers().get(1).getCounter()).isEqualTo(0);
        assertThat(poll2AfterAnswer.getAnswers().get(2).getCounter()).isEqualTo(0);

    }

}
