package com.pollServer.service;

import com.pollServer.model.User;
import com.pollServer.repository.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import java.util.List;
import static com.pollServer.model.Role.USER;

@Service
public class UserService {

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private PasswordEncoder encoder;

    public Mono<User> save( User user){
        user.setRoles(List.of(USER));
        user.setPassword(encoder.encode(user.getPassword()));
        return userRepo.saverUser(user.getUsername(),user)
                .filter(aBoolean -> aBoolean.equals(true))
                .map(i-> user);
    }
}
