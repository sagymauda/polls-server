package com.pollServer.integration;

import com.pollServer.model.ApiPoll;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;

public final  class IntegrationUtils {

    private  IntegrationUtils() {
    }

    private static final TestRestTemplate restTemplate = new TestRestTemplate();
    private static final String URL = "http://localhost:8080/poll";
    private static final String URL2 = URL + "/";

    public  static HttpEntity<Void> setHeaders() {
        return  new HttpEntity<>(setPassword());

    }

   public  static HttpHeaders setPassword(){
        HttpHeaders headers = new HttpHeaders();
        headers.setBasicAuth("sagi@gmail.com", "1234");
        return headers;
    }

    public static ResponseEntity<ApiPoll> getPollWithEntity(String id) {
        return restTemplate.exchange(URL2 +id, HttpMethod.GET, setHeaders(), ApiPoll.class);

    }
}
