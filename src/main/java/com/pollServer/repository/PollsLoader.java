package com.pollServer.repository;


import com.pollServer.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.connection.ReactiveRedisConnectionFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import java.util.List;


import static com.pollServer.model.Role.ADMIN;
import static com.pollServer.model.Role.USER;

@Component
@Profile("integration-test")
public class PollsLoader implements CommandLineRunner {

    @Autowired
    private ReactiveRedisConnectionFactory factory;

    @Autowired
    private UserRepo userRepo;


    @Autowired
    private PasswordEncoder encoder;

    public void createDataLoader(){
        User user1 = new User("sagi@gmail.com", encoder.encode("1234"), List.of(USER));
        User user2 = new User("shahaf@gmail.com", encoder.encode("1234"), List.of(ADMIN));

        factory.getReactiveConnection().serverCommands().flushAll()
                .thenMany(Flux.just(user2,user1)
                        .flatMap(userRepo::saveUser)).subscribe();
    }
    @Override
    public void run(String... args) throws Exception {
          createDataLoader();
    }
}