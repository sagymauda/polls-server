package com.Survey.integration;

import com.Survey.model.ApiPoll;
import com.Survey.model.OptionToAnswer;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestTemplate;

import java.net.URI;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@Tag("integration-test")
public class ITTestSimple {

    private final RestTemplate restTemplate = new RestTemplate();

    ApiPoll poll = new ApiPoll("1","what if god was one of us ",List.of("yes", "sure", "maybe"),
            Instant.now().minus(1, ChronoUnit.HOURS).toEpochMilli(),
            Instant.now().minus(1, ChronoUnit.HOURS).toEpochMilli(),
            Instant.now().plus(1, ChronoUnit.HOURS).toEpochMilli());

    @Test
    public void getAll() {
        String body = restTemplate.getForEntity("http://localhost:8080/poll", String.class).getBody();
        Assertions.assertTrue(
                body.contains("is gal adrek ")&&
                         body.contains("is sagy a god ")&&
                         body.contains("is shahaf a skipper "));
        Assertions.assertFalse(
                body.contains("are you gonna failed")&&
                         body.contains("are you failing 2"));
    }


    @Test
    public void save(){

        String body = restTemplate.postForEntity("http://localhost:8080/poll", poll, String.class).getBody();
        System.out.println(body);
        assert body != null;
        Assertions.assertTrue(body.contains("what if god was one of us") );
        Assertions.assertTrue(body.contains("yes") );
        Assertions.assertTrue(body.contains("sure") );
        Assertions.assertTrue(body.contains("maybe") );
    }

    //yo big boss got a problem here every time i restart it i need a different id how would i fix it ?
    @Test
    public void getPollById(){
        String body = restTemplate.getForEntity("http://localhost:8080/poll/930511fb-f59b-4a8e-9fb4-2ef4a772f05d", String.class).getBody();
        System.out.println("get by id return"+ body);
        assert body != null;
        Assertions.assertTrue(body.contains("what if god was one of us"));
        Assertions.assertTrue(body.contains("930511fb-f59b-4a8e-9fb4-2ef4a772f05d"));

    }

    @Test
    public void answerPoll(){
        String body = restTemplate.postForEntity("http://localhost:8080/poll/930511fb-f59b-4a8e-9fb4-2ef4a772f05d?answerNumber=3",null, String.class).getBody();
        System.out.println("get by id return " + body);
        Assertions.assertTrue(body.contains("true"));

    }


}
