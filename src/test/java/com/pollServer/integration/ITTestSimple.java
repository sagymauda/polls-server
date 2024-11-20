package com.pollServer.integration;

import com.pollServer.ApiPollTestUtils;
import com.pollServer.model.ApiPoll;
import static org.assertj.core.api.Assertions.assertThat;
import lombok.SneakyThrows;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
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


    @Test
    @SneakyThrows
    public void getAll() {

        List<ApiPoll> apiPolls = ApiPollTestUtils.buildPolls();


        ApiPoll goodPoll1 = savePollEntity(apiPolls.get(0)).getBody();
        ApiPoll goodPoll2 = savePollEntity(apiPolls.get(1)).getBody();
        ApiPoll notActive = savePollEntity(apiPolls.getLast()).getBody();


        Awaitility.await().atMost(Duration.of(6, ChronoUnit.SECONDS))
                .until(() -> getPollWithEntity( goodPoll2.getId()).getStatusCode().is2xxSuccessful());
         Awaitility.await().atMost(Duration.of(6, ChronoUnit.SECONDS))
                .until(() -> getPollWithEntity( goodPoll1.getId()).getStatusCode().is2xxSuccessful());
         Awaitility.await().atMost(Duration.of(6, ChronoUnit.SECONDS))
                .until(() -> getPollWithEntity( notActive.getId()).getStatusCode().is2xxSuccessful());

        ApiPoll getgoodPoll1 = getPoll( goodPoll1.getId());
        ApiPoll getgoodPoll2 = getPoll( goodPoll2.getId());

        ResponseEntity<ApiPoll> apiPollResponseEntity = getPollWithEntity(notActive.getId());
        ResponseEntity<ApiPoll> apiPollGoodResponseEntity = getPollWithEntity( goodPoll1.getId());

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

        ApiPoll editedPoll = savePoll(goodPoll2);

        assertThat(editedPoll.getQuestion()).isEqualTo(goodPoll2.getQuestion());
        assertThat(editedPoll.getAnswers().getFirst().getAnswer()).isEqualTo(goodPoll2.getAnswers().getFirst().getAnswer());
        assertThat(editedPoll.getActiveTill()).isEqualTo(goodPoll2.getActiveTill());

        assertThat(getPollWithEntity( "blablaid").getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(getPollWithEntity( UUID.randomUUID().toString()).getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);

        ApiPoll[] lisOfApiPolls = makeRestCallGetAllPolls();
        List<ApiPoll> pollsList = Arrays.stream(lisOfApiPolls).toList();
        assertThat(pollsList).contains(goodPoll1);

        assertThat(answerPollWithEntity( goodPoll1.getId(), -5)
                .getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);

        Boolean answer = answerPoll( goodPoll1.getId(), 0);
        assertThat(answer).isTrue();

        Awaitility.await().atMost(Duration.of(3, ChronoUnit.SECONDS))
                .until(() -> getPoll( goodPoll1.getId()).getAnswers().getFirst().getCounter() == 1);
        ApiPoll pollAfterAnswer = getPoll(goodPoll1.getId());

        assertThat(pollAfterAnswer.getAnswers().get(1).getCounter()).isEqualTo(0);
        assertThat(pollAfterAnswer.getAnswers().get(2).getCounter()).isEqualTo(0);
        assertThat(pollAfterAnswer.getAnswers().get(0).getCounter()).isEqualTo(1);

        Boolean falseAnswer = answerPoll( goodPoll2.getId(), 15);
        assertThat(falseAnswer).isTrue();

        ApiPoll poll2AfterAnswer = getPoll( goodPoll2.getId());

        for (int i = 0; i < poll2AfterAnswer.getAnswers().size(); i++) {
            assertThat(poll2AfterAnswer.getAnswers().get(i).getCounter()).isEqualTo(0);
        }

    }


    private static ApiPoll[] makeRestCallGetAllPolls() {
        return restTemplate.exchange(URL, HttpMethod.GET, setHeaders(), ApiPoll[].class).getBody();

    }

    private static ApiPoll getPoll(String id) {
        return restTemplate.exchange(URL2 +id, HttpMethod.GET, setHeaders(), ApiPoll.class).getBody();

    }

    private static ResponseEntity<ApiPoll> getPollWithEntity(String id) {
        return restTemplate.exchange(URL2 +id, HttpMethod.GET, setHeaders(), ApiPoll.class);

    }

    private static Boolean answerPoll(String id, Integer answerNumber) {
        String answerNum = "?answerNumber=" + answerNumber.toString();
        return restTemplate.postForObject(URL2 +id + answerNum, setHeaders(), Boolean.class);
    }

    private static ResponseEntity<String> answerPollWithEntity(String id, Integer answerNumber) {
        String answerNum = "?answerNumber=" + answerNumber.toString();
        return restTemplate.postForEntity(URL2 +id + answerNum, setHeaders(), String.class);
    }

    private static ApiPoll savePoll(ApiPoll apiPoll) {
        HttpEntity<ApiPoll> request = new HttpEntity<>(apiPoll, setPassword());
        return restTemplate.postForObject(URL, request, ApiPoll.class);

    }
    private static ResponseEntity<ApiPoll> savePollEntity(ApiPoll apiPoll) {

        HttpEntity<ApiPoll> request = new HttpEntity<>(apiPoll, setPassword());
        return restTemplate.postForEntity(URL, request, ApiPoll.class);

    }
    private static HttpEntity<Void> setHeaders() {
       return  new HttpEntity<>(setPassword());

    }

    static HttpHeaders setPassword(){
        HttpHeaders headers = new HttpHeaders();
        headers.setBasicAuth("sagi@gmail.com", "1234");
      return headers;
    }

}
