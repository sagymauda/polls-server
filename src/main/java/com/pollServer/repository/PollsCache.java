package com.pollServer.repository;

import com.pollServer.model.ApiPoll;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.InjectionMetadata;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import java.time.Duration;
import java.util.HashMap;
import java.util.stream.Collectors;

@Component

public class PollsCache implements CommandLineRunner {

    @Autowired
    private PollRepo pollRepo;

    private  HashMap<String, ApiPoll> polls = new HashMap<>();

    public Mono<String> clear(){
         polls.clear();
         return Mono.empty();
    }

    public Flux<ApiPoll> getAll() {
        return Flux.fromIterable(polls.values());
    }

    public Mono<ApiPoll> get(String id) {
        return polls.get(id) == null ? Mono.empty() : Mono.just(polls.get(id));
    }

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
                }).subscribe(p -> polls.put(p.getId(), p));
    }

    @Override
    public void run(String... args) {
        cachePolls();
    }
}
