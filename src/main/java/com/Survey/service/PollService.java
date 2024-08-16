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
import java.util.HashMap;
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

    private HashMap<String, ApiPoll> polls = new HashMap<>();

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

    public Mono<ApiPoll> getPollById(String id) {
        return pollsOps.opsForValue().get("poll:" + id)
                .flatMapMany(poll -> Flux.range(0, poll.getOptions().size())
                        .flatMap(idx -> pollAnswerOps.opsForValue().get("pool-answer:" + id + ":" + idx))
                        .collect(Collectors.toList())
                        .map(answers -> ApiPoll.from(poll, answers.stream().toList()))).single();
    }

    private void chachingYou() {
        Flux.interval(Duration.ofMillis(1000))
                .map(tick -> {
                    //iterate on the ids and get all the polls
                    return idsOps.opsForSet().members("ids")
                            .flatMap(id -> pollsOps.opsForValue().get("poll:" + id)
                                    .flatMapMany(poll -> Flux.range(0, poll.getOptions().size())
                                            .flatMap(idx -> pollAnswerOps.opsForValue().get("pool-answer:" + id + ":" + idx))
                                            .collect(Collectors.toList())
                                            .map(answers ->{
                                                System.out.println("bla bla");
                                                return  ApiPoll.from(poll, answers.stream().toList());
                                            }))
                                             .map(apiPoll->polls.put(id,apiPoll))

                            );

                }).subscribe();
    }

    @Override
    public void run(String... args) throws Exception {
        chachingYou();
        Thread.sleep(4000);
        polls.forEach((key, value) -> System.out.println(key + " " + value));
    }

//    public static void main(String[] args) {
//        Mono.just("my name is john wick").subscribe(System.out::println);
//    }
}
