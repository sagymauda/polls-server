package com.pollServer.integration;

import com.pollServer.ApiPollTestUtils;
import com.pollServer.model.ApiPoll;
import lombok.SneakyThrows;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;


import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.not;

@Tag("integration-test")
public class ITTAdminController {

    private static final TestRestTemplate restTemplate = new TestRestTemplate();
    private static final String URL_ADMIN = "http://localhost:8080/admin";
    private static final String URL_POLL = "http://localhost:8080/poll";

    @Test
    @SneakyThrows
    public void getAll() {
        List<ApiPoll> apiPolls = ApiPollTestUtils.buildPolls();

        ApiPoll goodPoll1 = SavePoll(apiPolls.get(0));
        ApiPoll goodPoll2 = SavePoll(apiPolls.get(1));
        ApiPoll notActive = SavePoll(apiPolls.getLast());
        boolean activePoll = notActive.isActivePoll();

        ResponseEntity<ApiPoll[]> answer = GetPolls();
        List<ApiPoll> pollsList = Arrays.stream(Objects.requireNonNull(answer.getBody())).toList();

        Awaitility.await().atMost(Duration.of(8, ChronoUnit.SECONDS))
                .until(() -> GetPolls().getStatusCode().is2xxSuccessful());
        assertThat(pollsList).contains(goodPoll1);
        assertThat(pollsList).contains(goodPoll2);
        assertThat(pollsList).contains(notActive);
    }

    private static  ResponseEntity<ApiPoll[]>GetPolls() {
        HttpEntity<Void> requestEntity = new HttpEntity<>(setHeaders());
        ResponseEntity<ApiPoll[]> response = restTemplate.exchange(URL_ADMIN, HttpMethod.GET, requestEntity, ApiPoll[].class);
        return response;
    }

    private static ApiPoll SavePoll(ApiPoll apiPoll) {
        HttpEntity<ApiPoll> request = new HttpEntity<>(apiPoll, setHeaders());
        return restTemplate.postForObject(URL_POLL, request, ApiPoll.class);

    }

    private static HttpHeaders setHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setBasicAuth("sagi@gmail.com", "1234");
        return headers;
    }
}
