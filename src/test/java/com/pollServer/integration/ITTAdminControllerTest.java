package com.pollServer.integration;

import com.pollServer.ApiPollTestUtils;
import com.pollServer.model.ApiPoll;
import lombok.SneakyThrows;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.security.test.context.support.WithMockUser;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@Tag("integration-test")
public class ITTAdminControllerTest {

    private static final TestRestTemplate restTemplate = new TestRestTemplate();
    private static final String URLAdmin = "http://localhost:8080/admin";
    private static final String URLPoll = "http://localhost:8080/poll";

    @Test
    @SneakyThrows
    @WithMockUser(username = "shahaf@gmail.com", roles = {"ADMIN"})
    public void getAll() {

        List<ApiPoll> apiPolls = ApiPollTestUtils.buildPolls();

        ApiPoll goodPoll1 = makeRestCallSavePoll(apiPolls.get(0));
        ApiPoll goodPoll2 = makeRestCallSavePoll(apiPolls.get(1));
        ApiPoll notActive = makeRestCallSavePoll(apiPolls.getLast());

        ApiPoll[] lisOfApiPolls = restTemplate.getForObject(URLAdmin, ApiPoll[].class);

        List<ApiPoll> pollsList = Arrays.stream(lisOfApiPolls).toList();
        assertThat(pollsList).contains(goodPoll1);
        assertThat(pollsList).contains(goodPoll2);
        assertThat(pollsList).contains(notActive);
    }

    private static ApiPoll makeRestCallSavePoll(ApiPoll apiPoll) {
        return restTemplate.postForObject(URLPoll, apiPoll, ApiPoll.class);

    }
}
