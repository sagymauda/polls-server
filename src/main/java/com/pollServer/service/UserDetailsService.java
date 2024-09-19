package com.pollServer.service;

import com.pollServer.model.CustomeUserDetails;
import com.pollServer.repository.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.ReactiveUserDetailsService;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class UserDetailsService implements ReactiveUserDetailsService {

    @Autowired
    private UserRepo userRepo;
    @Override
    public Mono<UserDetails> findByUsername(String username) {
        return userRepo.getUser(username).map(CustomeUserDetails::new);
    }
}
