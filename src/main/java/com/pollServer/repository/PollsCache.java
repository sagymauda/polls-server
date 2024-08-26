package com.pollServer.repository;

import com.pollServer.model.ApiPoll;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.util.Pair;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

@Component
@Data
public class PollsCache implements CommandLineRunner {

    @Autowired
    private PollRepo pollRepo;

    private  HashMap<String, ApiPoll> polls = new HashMap<>();


    public Flux<ApiPoll> getAll(){
        return Flux.fromIterable(polls.values());
    }

    public Mono<ApiPoll> get(String id){
        return Mono.just(polls.get(id));
    }

    private void cachePolls() {
        Flux.interval(Duration.ofMillis(1000))
                .flatMap(tick -> {
                    return pollRepo.getIds()
                            .flatMap(id -> pollRepo.getPoll(id)
                                    .flatMapMany(poll -> Flux.range(0, poll.getOptions().size())
                                            .flatMap(idx ->pollRepo.getPollAnswer(id ,idx))
                                            .collect(Collectors.toList())
                                            .map(answers -> Pair.of(id, ApiPoll.from(poll,answers.stream().toList()))))
                            );
                }).subscribe(p -> polls.put(p.getFirst(), p.getSecond()));
    }

    @Override
    public void run(String... args) throws Exception {
        cachePolls();
    }
}
