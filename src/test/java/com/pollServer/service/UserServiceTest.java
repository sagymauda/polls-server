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

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = UserService.class)
public class UserServiceTest {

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
        final ArgumentCaptor<String> idCapture =  ArgumentCaptor.forClass(String.class);
        final ArgumentCaptor<User> userCapture = ArgumentCaptor.forClass(User.class);

        Mockito.when(userRepo.saverUser(idCapture.capture(),userCapture.capture()).thenReturn(Mono.just(Boolean.TRUE)));

        Predicate<String> testId = p -> p.equals(userCapture.capture().getUsername());
        Predicate<List<String>> testRoles = p -> p.equals(userCapture.getValue().getRoles());
        BiPredicate<String,List<String>> testIdAndRoles = (id, roles) ->
                testId.test(id) && testRoles.test(roles);

        Mono<User> savedUser = userService.save(user);
        StepVerifier.create(savedUser)
                .expectNextMatches(i->testIdAndRoles.test(i.getUsername(),i.getRoles()))
                .verifyComplete();

    }
}
