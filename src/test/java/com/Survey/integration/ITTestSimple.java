package com.Survey.integration;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestTemplate;

@Tag("integration-test")
public class ITTestSimple {

    private final RestTemplate restTemplate = new RestTemplate();

    @Test
    public void foo() {
        // create polls
        // get polls
        // answer polls
        // get polls
        System.out.println(restTemplate.getForEntity("http://localhost:8081/survey/Surveys", String.class).getBody());
        Assertions.assertTrue(Boolean.FALSE);
    }
}
