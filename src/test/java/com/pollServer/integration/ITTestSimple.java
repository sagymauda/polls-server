package com.pollServer.integration;

import com.pollServer.ApiPollTestUtils;
import com.pollServer.model.ApiPoll;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestTemplate;
import java.util.List;

@Tag("integration-test")
public class ITTestSimple {

    private final RestTemplate restTemplate = new RestTemplate();

    private final ApiPollTestUtils apiPollTestUtils  =  new ApiPollTestUtils();

    ObjectMapper mapper = new ObjectMapper();

    @Test
    public void getAll() throws JsonProcessingException, InterruptedException {
        String body = restTemplate.getForEntity("http://localhost:8080/poll", String.class).getBody();
        assertThat(
                body.contains("is gal adrek ") &&
                        body.contains("is sagy a god ") &&
                        body.contains("is shahaf a skipper ")).isTrue();
        assertThat(
                body.contains("are you gonna failed") &&
                        body.contains("are you failing 2")).isTrue();


        List<ApiPoll> apiPolls = apiPollTestUtils.buildPolls();
        //save
        String apiPoll = restTemplate.postForEntity("http://localhost:8080/poll", apiPolls.getFirst(), String.class).getBody();
        String failingOne = restTemplate.postForEntity("http://localhost:8080/poll", apiPolls.getLast(), String.class).getBody();

        JsonNode rootNodeFailPoll = mapper.readTree(failingOne);
        JsonNode failPollId = rootNodeFailPoll.path("id");

        assertThat(failingOne.contains("fail poll")).isTrue();
        assertThat(apiPoll.contains("yes")).isTrue();
        assertThat(apiPoll.contains("no")).isTrue();
        assertThat(apiPoll.contains("maybe")).isTrue();

        JsonNode rootNode = mapper.readTree(apiPoll);
        JsonNode id = rootNode.path("id");

        assertThat(apiPoll.contains("good poll")).isTrue();
        assertThat(apiPoll.contains("yes")).isTrue();
        assertThat(apiPoll.contains("no")).isTrue();
        assertThat(apiPoll.contains("maybe")).isTrue();

        //getById
        Thread.sleep(1000);
        String failPoll = restTemplate.getForEntity("http://localhost:8080/poll/" + failPollId.asText(), String.class).getBody();
        String successPoll = restTemplate.getForEntity("http://localhost:8080/poll/" + id.asText(), String.class).getBody();

        String noSuchPoll = restTemplate.getForEntity("http://localhost:8080/poll/" + "notExistId", String.class).getBody();

        //failing because didn't start yet
        assertThat(failPoll).isNull();

        //failing because not exist
        assertThat(noSuchPoll).isNull();


        assertThat (successPoll.contains("good poll")).isTrue();
        assertThat(successPoll.contains(id.textValue())).isTrue();


        //answer poll
        String answer = restTemplate.postForEntity("http://localhost:8080/poll/" + id.asText() + "?answerNumber=2", null, String.class).getBody();
        assertThat(answer.contains("true")).isTrue();

        String falseAnswer = restTemplate.postForEntity("http://localhost:8080/poll/" + id.asText() + "?answerNumber=4", null, String.class).getBody();
        assertThat(falseAnswer.contains("false")).isTrue();
    }


}
