package com.pollServer.repository;

import com.pollServer.model.ApiPoll;
import com.pollServer.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Scheduler;
import reactor.core.scheduler.Schedulers;

import java.time.Duration;
import java.util.HashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Slf4j
@Component
public class PollsCache implements CommandLineRunner {

    @Autowired
    private PollRepo pollRepo;

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private UserService userService;

    private Scheduler s = Schedulers.newParallel("parr", 10);


    private final HashMap<String, ApiPoll> polls = new HashMap<>();

    public Flux<ApiPoll> getAll() {
        return Flux.fromIterable(polls.values());
    }

    public Mono<ApiPoll> get(String id) {
        ApiPoll apiPoll = polls.get(id);
        return apiPoll == null ? Mono.empty() : Mono.just(apiPoll);
    }

    private void cachePolls() {
        AtomicLong start = new AtomicLong();
        Flux.interval(Duration.ofMillis(1000))
                .doOnNext( __ -> start.set(System.currentTimeMillis()))
                .flatMap(tick -> {
                    return pollRepo.getIds()
                            .flatMap(id -> pollRepo.getPoll(id)
                                    .flatMapMany(poll -> Flux.range(0, poll.getOptions().size())
                                            .flatMap(idx -> pollRepo.getPollAnswer(id, idx))
                                            .collect(Collectors.toList())
                                            .map(answers ->  ApiPoll.from(poll, answers.stream().toList()))))
                            .mapNotNull(p -> polls.put(p.getId(), p))
                            .collect(Collectors.counting())
                            .doOnNext(c -> log.info("cache refresh ({} polls) took {} ms", c, System.currentTimeMillis() - start.get()));
                }).subscribe();
    }

    @Override
    public void run(String... args) {
        cachePolls();
    }
}
