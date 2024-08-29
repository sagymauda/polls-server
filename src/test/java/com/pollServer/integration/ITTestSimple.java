package com.pollServer.integration;

import com.pollServer.ApiPollTestUtils;
import com.pollServer.model.ApiPoll;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.Assert.assertNull;

import lombok.SneakyThrows;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Tag("integration-test")
public class ITTestSimple {

    private static final TestRestTemplate restTemplate = new TestRestTemplate();
    private static final String URL = "http://localhost:8080/poll";
    private static final String URL2 = URL + "/";


    @BeforeEach
    public void flushAll() {
        restTemplate.postForEntity(URL + "/flush", null, void.class);
    }

    @Test
    @SneakyThrows
    public void getAll() {

        List<ApiPoll> apiPolls = ApiPollTestUtils.buildPolls();

        ApiPoll goodPoll1 = makeRestCallSavePoll(URL, apiPolls.get(0));
        ApiPoll goodPoll2 = makeRestCallSavePoll(URL, apiPolls.get(1));
        ApiPoll notActivePoll = makeRestCallSavePoll(URL, apiPolls.get(3));

        Awaitility.await().atMost(Duration.of(3, ChronoUnit.SECONDS))
                .until(() -> makeRestCallGetPollWithEntity(URL2 + goodPoll2.getId()).getStatusCode().is2xxSuccessful());
        ApiPoll getgoodPoll1 = makeRestCallGetPoll(URL2 + goodPoll1.getId());
        ApiPoll getgoodPoll2 = makeRestCallGetPoll(URL2 + goodPoll2.getId());

        assertThat(goodPoll2).isEqualTo(getgoodPoll2);
        assertThat(goodPoll1).isEqualTo(getgoodPoll1);


        assertNull(makeRestCallGetPoll(URL2 + notActivePoll.getId()));

        //change to entity
        assertThat(makeRestCallGetPollWithEntity(URL2 + "blablaid").getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);


        assertThat(makeRestCallGetPollWithEntity(URL2 + UUID.randomUUID()).getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);


        ApiPoll[] lisOfApiPolls = makeRestCallGetAllPolls(URL);
        List<ApiPoll> pollsList = Arrays.stream(lisOfApiPolls).toList();
        assertThat(pollsList.size()).isEqualTo(2);
        assertThat(pollsList).contains(goodPoll1, goodPoll2);

        assertThat(makeRestCallAnswerPollWithEntity(URL2 + goodPoll1.getId(), -5)
                .getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);

        Boolean answer = makeRestCallAnswerPoll(URL2 + goodPoll1.getId(), 0);
        assertThat(answer).isTrue();


        // can you check it out it still doesnt work !!!!!!!!!!!!!!!!!!!!!!!!!!!!
//        Awaitility.await().atMost(Duration.of(3, ChronoUnit.SECONDS))
//                .until(() -> makeRestCallGetPollWithEntity(URL2 + goodPoll1.getId()).getStatusCode().is2xxSuccessful());

        Thread.sleep(2000);
        ApiPoll pollAfterAnswer = makeRestCallGetPoll(URL2 + goodPoll1.getId());

        assertThat(pollAfterAnswer.getAnswers().get(0).getCounter()).isEqualTo(1);
        assertThat(pollAfterAnswer.getAnswers().get(1).getCounter()).isEqualTo(0);
        assertThat(pollAfterAnswer.getAnswers().get(2).getCounter()).isEqualTo(0);

        Boolean falseAnswer = makeRestCallAnswerPoll(URL2 + goodPoll2.getId(), 15);
        assertThat(falseAnswer).isFalse();


        ApiPoll poll2AfterAnswer = makeRestCallGetPoll(URL2 + goodPoll2.getId());

        for (int i = 0; i < poll2AfterAnswer.getAnswers().size(); i++) {
            assertThat(poll2AfterAnswer.getAnswers().get(i).getCounter()).isEqualTo(0);
        }

    }

    public static ApiPoll makeRestCallSavePoll(String URL, ApiPoll apiPoll) {
        return restTemplate.postForObject(URL, apiPoll, ApiPoll.class);

    }

    public static ApiPoll[] makeRestCallGetAllPolls(String URL) {
        return restTemplate.getForObject(URL, ApiPoll[].class);
    }

    public static ApiPoll makeRestCallGetPoll(String URL) {
        return restTemplate.getForObject(URL, ApiPoll.class);

    }

    public static ResponseEntity<ApiPoll> makeRestCallGetPollWithEntity(String URL) {
        return restTemplate.getForEntity(URL, ApiPoll.class);
    }

    public static Boolean makeRestCallAnswerPoll(String URL, Integer answerNumber) {
        String answerNum = "?answerNumber=" + answerNumber.toString();
        return restTemplate.postForObject(URL + answerNum, null, Boolean.class);
    }

    public static ResponseEntity<String> makeRestCallAnswerPollWithEntity(String URL, Integer answerNumber) {
        String answerNum = "?answerNumber=" + answerNumber.toString();
        return restTemplate.postForEntity(URL + answerNum, null, String.class);
    }

}
