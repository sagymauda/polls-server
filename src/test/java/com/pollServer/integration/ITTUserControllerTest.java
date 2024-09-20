package com.pollServer.integration;

import com.pollServer.ApiUserTestUtils;
import com.pollServer.model.ApiPoll;
import com.pollServer.model.User;
import lombok.SneakyThrows;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.test.context.support.WithMockUser;

import java.util.List;
import java.util.Objects;

import static org.assertj.core.api.Assertions.assertThat;

@Tag("integration-test")
public class ITTUserControllerTest {

    private static final TestRestTemplate restTemplate = new TestRestTemplate();
    private static final String URL = "http://localhost:8080/user";

    private final List<User> users = ApiUserTestUtils.buildUsers();

    @Test
    @SneakyThrows
    public void save() {
        assertThat(Objects.requireNonNull(makeRestCallSaveUser(users.getFirst())).getRoles().getFirst()).isEqualTo("ROLE_USER");

    }

    @Test
    @SneakyThrows
    public void saveUserWithAdminRollReturnUserRoll() {
        assertThat(Objects.requireNonNull(makeRestCallSaveUser(users.getLast())).getRoles().getFirst()).isEqualTo("ROLE_USER");
    }

    private static User makeRestCallSaveUser(User user) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBasicAuth("sagi@gmail.com", "1234");
        HttpEntity<User> request = new HttpEntity<>(user, headers);
        return restTemplate.postForObject(URL, request, User.class);
    }
}
