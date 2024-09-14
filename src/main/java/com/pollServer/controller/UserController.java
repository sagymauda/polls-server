package com.pollServer.controller;

import com.pollServer.model.ApiPoll;
import com.pollServer.model.User;
import com.pollServer.repository.PollRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private PollRepo pollRepo;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Mono<User> save(@RequestBody @Validated User user) {
        return pollRepo.saverUser(user.getUsername(),user)
                .filter(aBoolean -> aBoolean.equals(true))
                .map(i-> user);
    }
}
