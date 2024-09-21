package com.pollServer.integration;

import com.pollServer.ApiPollTestUtils;
import com.pollServer.model.ApiPoll;

import static com.pollServer.model.Role.ADMIN;
import static com.pollServer.model.Role.USER;
import static org.assertj.core.api.Assertions.assertThat;

import com.pollServer.model.User;
import com.pollServer.service.UserService;
import lombok.SneakyThrows;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Tag("integration-test")
public class ITTestSimple {


    private static final TestRestTemplate restTemplate = new TestRestTemplate();
    private static final String URL = "http://localhost:8080/poll";
    private static final String URL2 = URL + "/";
//
//    @BeforeEach
//    public void flushAll() {
//        restTemplate.postForEntity(URL + "/flush", null, Void.class);
//
//    }

    @Test
    @SneakyThrows
    public void getAll() {

        List<ApiPoll> apiPolls = ApiPollTestUtils.buildPolls();

        ApiPoll goodPoll1 = makeRestCallSavePoll(apiPolls.get(0));
        ApiPoll goodPoll2 = makeRestCallSavePoll(apiPolls.get(1));
        ApiPoll notActive = makeRestCallSavePoll(apiPolls.getLast());

        Awaitility.await().atMost(Duration.of(5, ChronoUnit.SECONDS))
                .until(() -> makeRestCallGetPollWithEntity( goodPoll2.getId()).getStatusCode().is2xxSuccessful());

        ApiPoll getgoodPoll1 = makeRestCallGetPoll( goodPoll1.getId());
        ApiPoll getgoodPoll2 = makeRestCallGetPoll( goodPoll2.getId());

        ResponseEntity<ApiPoll> apiPollResponseEntity = makeRestCallGetPollWithEntity(notActive.getId());
        ResponseEntity<ApiPoll> apiPollGoodResponseEntity = makeRestCallGetPollWithEntity( goodPoll1.getId());

        assertThat(apiPollResponseEntity.getHeaders().getCacheControl()).isEqualTo(CacheControl.maxAge(31536000, TimeUnit.SECONDS).getHeaderValue());
        assertThat(apiPollGoodResponseEntity.getHeaders().getCacheControl()).isEqualTo(CacheControl.noCache().getHeaderValue());
        assertThat(apiPollResponseEntity.getBody()).isEqualTo(notActive);

        assertThat(goodPoll2).isEqualTo(getgoodPoll2);
        assertThat(goodPoll1).isEqualTo(getgoodPoll1);


        //edit poll taking Existing one and edit it the name
        //edit the poll
        goodPoll2.setQuestion("im editing the pool to a new one");
        goodPoll2.getAnswers().getFirst().setAnswer("changedAnswer");
        goodPoll2.setActiveTill(Instant.now().plus(5L, ChronoUnit.HOURS).toEpochMilli());


        ApiPoll editedPoll = makeRestCallSavePoll(goodPoll2);

        assertThat(editedPoll.getQuestion()).isEqualTo(goodPoll2.getQuestion());
        assertThat(editedPoll.getAnswers().getFirst().getAnswer()).isEqualTo(goodPoll2.getAnswers().getFirst().getAnswer());
        assertThat(editedPoll.getActiveTill()).isEqualTo(goodPoll2.getActiveTill());


        assertThat(makeRestCallGetPollWithEntity( "blablaid").getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(makeRestCallGetPollWithEntity( UUID.randomUUID().toString()).getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);

        ApiPoll[] lisOfApiPolls = makeRestCallGetAllPolls();
        List<ApiPoll> pollsList = Arrays.stream(lisOfApiPolls).toList();
        assertThat(pollsList).contains(goodPoll1);

        assertThat(makeRestCallAnswerPollWithEntity( goodPoll1.getId(), -5)
                .getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);

        Boolean answer = makeRestCallAnswerPoll( goodPoll1.getId(), 0);
        assertThat(answer).isTrue();

        Awaitility.await().atMost(Duration.of(3, ChronoUnit.SECONDS))
                .until(() -> makeRestCallGetPoll( goodPoll1.getId()).getAnswers().getFirst().getCounter() == 1);
        ApiPoll pollAfterAnswer = makeRestCallGetPoll(goodPoll1.getId());

        assertThat(pollAfterAnswer.getAnswers().get(1).getCounter()).isEqualTo(0);
        assertThat(pollAfterAnswer.getAnswers().get(2).getCounter()).isEqualTo(0);
        assertThat(pollAfterAnswer.getAnswers().get(0).getCounter()).isEqualTo(1);

        Boolean falseAnswer = makeRestCallAnswerPoll( goodPoll2.getId(), 15);
        assertThat(falseAnswer).isFalse();

        ApiPoll poll2AfterAnswer = makeRestCallGetPoll( goodPoll2.getId());

        for (int i = 0; i < poll2AfterAnswer.getAnswers().size(); i++) {
            assertThat(poll2AfterAnswer.getAnswers().get(i).getCounter()).isEqualTo(0);
        }

    }


    private static ApiPoll[] makeRestCallGetAllPolls() {
        return restTemplate.exchange(URL, HttpMethod.GET, setHeaders(), ApiPoll[].class).getBody();

    }

    private static ApiPoll makeRestCallGetPoll(String id) {
        return restTemplate.exchange(URL2 +id, HttpMethod.GET, setHeaders(), ApiPoll.class).getBody();

    }

    private static ResponseEntity<ApiPoll> makeRestCallGetPollWithEntity(String id) {
        return restTemplate.exchange(URL2 +id, HttpMethod.GET, setHeaders(), ApiPoll.class);

    }

    private static Boolean makeRestCallAnswerPoll(String id, Integer answerNumber) {
        String answerNum = "?answerNumber=" + answerNumber.toString();
        return restTemplate.postForObject(URL2 +id + answerNum, setHeaders(), Boolean.class);
    }

    private static ResponseEntity<String> makeRestCallAnswerPollWithEntity(String id, Integer answerNumber) {
        String answerNum = "?answerNumber=" + answerNumber.toString();
        return restTemplate.postForEntity(URL2 +id + answerNum, setHeaders(), String.class);
    }

    private static ApiPoll makeRestCallSavePoll(ApiPoll apiPoll) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBasicAuth("sagi@gmail.com", "1234");
        HttpEntity<ApiPoll> request = new HttpEntity<>(apiPoll, headers);
        return restTemplate.postForObject(URL, request, ApiPoll.class);

    }
    private static HttpEntity<Void> setHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setBasicAuth("sagi@gmail.com", "1234");
       return  new HttpEntity<>(headers);

    }

}
