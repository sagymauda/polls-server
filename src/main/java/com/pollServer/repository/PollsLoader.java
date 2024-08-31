package com.pollServer.repository;

import com.pollServer.model.RedisPoll;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.connection.ReactiveRedisConnectionFactory;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@Profile("integration-test")
public class PollsLoader implements CommandLineRunner {

    @Autowired
    private ReactiveRedisConnectionFactory factory;

    @Autowired
    private PollRepo pollRepo;

    public void createDataLoader(){
        RedisPoll poll1 = new RedisPoll(null,"is sagy a god ", List.of("yes", "sure", "maybe"),  Instant.now().minus(1L, ChronoUnit.HOURS).toEpochMilli(),   Instant.now().minus(1L, ChronoUnit.HOURS).toEpochMilli(),   Instant.now().plus(1L, ChronoUnit.HOURS).toEpochMilli());
        RedisPoll poll2 = new RedisPoll(null,"is shahaf a skipper ", List.of("yes", "no"),   Instant.now().minus(1L, ChronoUnit.HOURS).toEpochMilli(), Instant.now().minus(1L, ChronoUnit.HOURS).toEpochMilli(),   Instant.now().plus(1L, ChronoUnit.HOURS).toEpochMilli());
        RedisPoll poll3 = new RedisPoll(null,"is gal adrek ", List.of("yes", "no", "sure", "maybe"),   Instant.now().minus(1L, ChronoUnit.HOURS).toEpochMilli(),  Instant.now().minus(1L, ChronoUnit.HOURS).toEpochMilli(),   Instant.now().plus(1L, ChronoUnit.HOURS).toEpochMilli());
        RedisPoll poll4 = new RedisPoll(null,"are you gonna failed", List.of("yes", "no", "sure", "maybe"),   Instant.now().plus(5, ChronoUnit.DAYS).toEpochMilli(),  Instant.now().plus(10, ChronoUnit.DAYS).toEpochMilli(),   Instant.now().plus(30, ChronoUnit.DAYS).toEpochMilli());
        RedisPoll poll5 = new RedisPoll(null,"are you failing 2", List.of("yes", "no", "sure", "maybe"),   Instant.now().plus(5, ChronoUnit.DAYS).toEpochMilli(),  Instant.now().plus(15, ChronoUnit.DAYS).toEpochMilli(),   Instant.now().minus(10, ChronoUnit.DAYS).toEpochMilli());


        factory.getReactiveConnection().serverCommands().flushAll()
                .thenMany(Flux.just(poll1, poll2, poll3,poll4,poll5)
                        .flatMap(poll -> {
                            String id = UUID.randomUUID().toString();
                            //inserting every poll to the polls redis
                            poll.setId(id);
                            return pollRepo.setPoll(id,poll)
                                    //iterate over each options of a poll
                                    .thenMany(Flux.range(0, poll.getOptions().size())
                                            //inserting each option to redis with a number for count
                                            .flatMap(i -> pollRepo.setAnswerPollToZero(id,i)))
                                    //collect it to list
                                    .collect(Collectors.toList())
                                    //then insert it to a set of ids
                                    .then( pollRepo.setId(id));
                        })).thenMany(
                        //get all members of the set
                        pollRepo.getIds()
                                //iterate on the ids and get all the polls
                                .flatMap(id -> pollRepo.getPoll(id)
                                        //for each one of the polls i need to get the number of options
                                        .flatMapMany(poll -> Flux.range(0, poll.getOptions().size())
                                                //get for each option the index
                                                .flatMap(idx -> pollRepo.getPollAnswer(id ,idx))
                                                //collect the answers to a list
                                                .collect(Collectors.toList())
                                                //for each answer i need to print the pool
                                                //and the number of answers for each option
                                                .map(answers -> {
                                                    System.out.println(poll);
                                                    System.out.println(answers);
                                                    return Mono.empty();
                                                })
                                        )
                                )
                ).subscribe();
    }
    @Override
    public void run(String... args) throws Exception {
        // createDataLoader();
    }
}