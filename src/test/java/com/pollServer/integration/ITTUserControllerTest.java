package com.pollServer.integration;

import com.pollServer.ApiUserTestUtils;
import com.pollServer.model.User;
import lombok.SneakyThrows;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.web.client.TestRestTemplate;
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
    @WithMockUser(username = "shahaf@gmail.com", roles = {"ADMIN"})
    public void save() {

        ResponseEntity<User> userResponseEntity = restTemplate.postForEntity(URL, users.getFirst(), User.class);
        assertThat(userResponseEntity.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(Objects.requireNonNull(userResponseEntity.getBody()).getRoles()).isEqualTo("USER");

    }

    @Test
    @SneakyThrows
    @WithMockUser(username = "shahaf@gmail.com", roles = {"ADMIN"})
    public void saveUserWithAdminRollReturnUserRoll() {

        ResponseEntity<User> userResponseEntity = restTemplate.postForEntity(URL, users.getLast(), User.class);
        assertThat(userResponseEntity.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(Objects.requireNonNull(userResponseEntity.getBody()).getRoles()).isEqualTo("USER");
    }
}
