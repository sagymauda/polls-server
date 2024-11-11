package com.pollServer.repository;

import com.pollServer.model.ApiPoll;
import com.pollServer.model.User;
import com.pollServer.service.UserService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Scheduler;
import reactor.core.scheduler.Schedulers;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.stream.Collectors;

import static com.pollServer.model.Role.ADMIN;
import static com.pollServer.model.Role.USER;

@Component
public class PollsCache implements CommandLineRunner {

    Logger logger = LogManager.getLogger(PollsCache.class);

    @Autowired
    private PollRepo pollRepo;

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private UserService userService;

    private  HashMap<String, ApiPoll> polls = new HashMap<>();

    public Flux<ApiPoll> getAll() {
        return Flux.fromIterable(polls.values());
    }

    public Mono<ApiPoll> get(String id) {
        return polls.get(id) == null ? Mono.empty() : Mono.just(polls.get(id));
    }

    // some operations

    private void cachePolls() {
        Flux.interval(Duration.ofMillis(1000))
                .flatMap(tick -> {
                    return pollRepo.getIds()
                            .flatMap(id -> pollRepo.getPoll(id)
                                    .flatMapMany(poll -> Flux.range(0, poll.getOptions().size())
                                            .flatMap(idx -> pollRepo.getPollAnswer(id, idx))
                                            .collect(Collectors.toList())
                                            .map(answers ->  ApiPoll.from(poll, answers.stream().toList())))
                            );
                })
                .subscribe(p -> polls.put(p.getId(), p));
    }

    @Override
    public void run(String... args) {
        cachePolls();
    }
}
