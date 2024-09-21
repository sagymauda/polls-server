package com.pollServer.service;

import com.pollServer.ApiUserTestUtils;
import com.pollServer.model.User;
import com.pollServer.repository.UserRepo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;
import java.util.List;
import java.util.function.BiPredicate;
import java.util.function.Predicate;
import static com.pollServer.model.Role.ADMIN;
import static com.pollServer.model.Role.USER;
import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = UserService.class)
class UserServiceTest {

    private final List<User> users = ApiUserTestUtils.buildUsers();

    @Autowired
    private UserService userService;

    @MockBean
    private UserRepo userRepo;
    @MockBean
    private PasswordEncoder encoder;

    @Test
    void save() {

        var user = users.getLast();
        final ArgumentCaptor<User> userCapture = ArgumentCaptor.forClass(User.class);

        Mockito.when(userRepo.saveUser(userCapture.capture())).thenReturn(Mono.just(Boolean.TRUE));

        Predicate<String> testUserName = p -> p.equals(userCapture.getValue().getUsername());
        Predicate<List<String>> testRole = p -> p.contains(USER);
        BiPredicate<String,List<String>> testUsernameAndRole = (username, roles) ->
                testUserName.test(username) && testRole.test(roles);
        assertThat(user.getRoles()).contains(ADMIN);

        Mono<User> savedUser = userService.save(user);
        StepVerifier.create(savedUser)
                .expectNextMatches(i->testUsernameAndRole.test(i.getUsername(), i.getRoles()))
                .verifyComplete();

    }
}
