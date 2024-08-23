package com.pollServer.integration;

import com.pollServer.model.ApiPoll;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Tag("integration-test")
public class ITTestSimple {

    private final RestTemplate restTemplate = new RestTemplate();

    private ApiPoll poll;
    private ApiPoll failPoll;

    @BeforeEach
    public void setup() {
        poll = new ApiPoll("1", "what if god was one of us ", null,
                Instant.now().minus(1L, ChronoUnit.HOURS).toEpochMilli(),
                Instant.now().minus(1L, ChronoUnit.HOURS).toEpochMilli(),
                Instant.now().plus(1L, ChronoUnit.HOURS).toEpochMilli());

        failPoll = new ApiPoll("1", "is it the sound of silence", null,
                Instant.now().plus(5, ChronoUnit.HOURS).toEpochMilli(),
                Instant.now().plus(10, ChronoUnit.HOURS).toEpochMilli(),
                Instant.now().plus(1, ChronoUnit.HOURS).toEpochMilli());
    }

    @Test
    public void getAll() throws JsonProcessingException, InterruptedException {
        String body = restTemplate.getForEntity("http://localhost:8080/poll", String.class).getBody();
        Assertions.assertTrue(
                body.contains("is gal adrek ") &&
                        body.contains("is sagy a god ") &&
                        body.contains("is shahaf a skipper "));
        Assertions.assertFalse(
                body.contains("are you gonna failed") &&
                        body.contains("are you failing 2"));


        //save
        String apiPoll = restTemplate.postForEntity("http://localhost:8080/poll", poll, String.class).getBody();
        String failingOne = restTemplate.postForEntity("http://localhost:8080/poll", failPoll, String.class).getBody();

        ObjectMapper mapper = new ObjectMapper();
        JsonNode rootNode = mapper.readTree(apiPoll);
        JsonNode id = rootNode.path("id");

        JsonNode rootNodeFailPoll = mapper.readTree(failingOne);
        JsonNode idFailPoll = rootNodeFailPoll.path("id");

        Assertions.assertTrue(apiPoll.contains("what if god was one of us"));
        Assertions.assertTrue(apiPoll.contains("yes"));
        Assertions.assertTrue(apiPoll.contains("sure"));
        Assertions.assertTrue(apiPoll.contains("maybe"));

        //getById
        Thread.sleep(1000);
        String failPoll = restTemplate.getForEntity("http://localhost:8080/poll/" + idFailPoll.asText(), String.class).getBody();
        String successPoll = restTemplate.getForEntity("http://localhost:8080/poll/" + id.asText(), String.class).getBody();
        Assertions.assertTrue(failPoll == null);

        Assertions.assertTrue(successPoll.contains("what if god was one of us"));
        Assertions.assertTrue(successPoll.contains(id.textValue()));


        //answer poll
        String answer = restTemplate.postForEntity("http://localhost:8080/poll/" + id.asText() + "?answerNumber=2", null, String.class).getBody();
        Assertions.assertTrue(answer.contains("true"));

    }


}
