package com.Survey.service;

import com.Survey.model.ApiPoll;
import com.Survey.model.RedisPoll;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.redis.core.ReactiveRedisOperations;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import java.time.Duration;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class PollService implements CommandLineRunner {

    @Qualifier("reactiveRedisPoll")
    @Autowired
    private ReactiveRedisOperations<String, RedisPoll> pollsOps;

    @Qualifier("reactiveRedisTemplateString")
    @Autowired
    private ReactiveRedisOperations<String, String> idsOps;

    @Qualifier("reactiveRedisTemplateInteger")
    @Autowired
    private ReactiveRedisOperations<String, Integer> pollAnswerOps;

    public Flux<ApiPoll> getAll() {
        //get all members of the set
        return idsOps.opsForSet().members("ids")
                //iterate on the ids and get all the polls
                .flatMap(id -> pollsOps.opsForValue().get("poll:" + id)
                        .flatMapMany(poll -> Flux.range(0, poll.getOptions().size())
                                .flatMap(idx -> pollAnswerOps.opsForValue().get("pool-answer:" + id + ":" + idx))
                                .collect(Collectors.toList())
                                .map(answers -> {
                                    //                     ApiPoll apiPoll = pollUtils.createApiPoll(poll, answers);
                                    System.out.println("lllllllllll" + poll);
                                    System.out.println(answers);
                                    //create the answers object as well
                                    return ApiPoll.from(poll, answers);
                                })
                        )
                );
    }

    public Mono<Boolean> save(RedisPoll poll) {
        //need to save the id in the set ids
        String id = UUID.randomUUID().toString();
        return pollsOps.opsForValue().set("poll:" + id, poll).then(
                idsOps.opsForSet().add("ids", id).map(i -> true)
        );
    }

    public Mono<Boolean> answerPoll(String id, Integer answerNumber) {
        return pollAnswerOps.opsForValue().increment("pool-answer:" + id + ":" + answerNumber).map(i -> true);
    }

    //SAME THINGF LIKE showPollResult
    public Mono<ApiPoll> getPollById(String id) {
        Flux<ApiPoll> pollFlux =  pollsOps.opsForValue().get("poll:" + id)
                .flatMapMany(poll -> Flux.range(0, poll.getOptions().size())
                        .flatMap(idx -> pollAnswerOps.opsForValue().get("pool-answer:" + id + ":" + idx))
                                .collect(Collectors.toList())
                                .map(answers -> ApiPoll.from(poll, answers.stream().toList())));

        return Mono.from(pollFlux);
    }

    //33333333333333333333333333333333333333333333333
    //333333333 here 33333333333333333333333333333333
    //33333333333333333333333333333333333333333333333
//    public Mono<ApiPoll> showPollResult(String id) {
//        return pollsOps.opsForValue().get("poll:" +id)
//                .flatMapMany(poll -> Flux.range(0, poll.getOptions().size())
//                        .flatMap(idx -> pollAnswerOps.opsForValue().get("pool-answer:" + id + ":" + idx))
//                                .collect(Collectors.toList())
//                                .map(ApiPoll.from(poll,))
//
//                        );
//
//    }

    @Override
    public void run(String... args) throws Exception {
        Flux.interval(Duration.ofMillis(1000))
                .subscribe(tick -> {
                    //iterate on the ids and get all the polls
                    idsOps.opsForSet().members("ids")
                            .flatMap(id -> pollsOps.opsForValue().get("poll:" + id)
                                    .flatMapMany(poll -> Flux.range(0, poll.getOptions().size())
                                            .flatMap(idx -> pollAnswerOps.opsForValue().get("pool-answer:" + id + ":" + idx))
                                            //collect the answers to a list
                                            .collect(Collectors.toList())
                                            //for each answer i need to print the pool
                                            //and the number of answers for each option
                                            .map(answers -> {
                                                System.out.println(ApiPoll.from(poll, answers));
                                                return Mono.empty();
                                            })
                                    )

                            ).subscribe();

                });
    }
}
