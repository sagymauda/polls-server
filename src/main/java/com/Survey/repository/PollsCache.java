package com.Survey.repository;

import com.Survey.model.ApiPoll;
import com.Survey.model.RedisPoll;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.redis.core.ReactiveRedisOperations;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import java.time.Duration;
import java.util.HashMap;
import java.util.stream.Collectors;

@Component
public class PollsCache implements CommandLineRunner {

    @Qualifier("reactiveRedisPoll")
    @Autowired
    private ReactiveRedisOperations<String, RedisPoll> pollsOps;

    @Qualifier("reactiveRedisTemplateString")
    @Autowired
    private ReactiveRedisOperations<String, String> idsOps;

    @Qualifier("reactiveRedisTemplateInteger")
    @Autowired
    private ReactiveRedisOperations<String, Integer> pollAnswerOps;

    public static HashMap<String, ApiPoll> polls = new HashMap<>();

    private void PollsCache() {
        Flux.interval(Duration.ofMillis(1000))
                .flatMap(tick -> {
                    //iterate on the ids and get all the polls
                    return idsOps.opsForSet().members("ids")
                            .flatMap(id -> pollsOps.opsForValue().get("poll:" + id)
                                    .flatMapMany(poll -> Flux.range(0, poll.getOptions().size())
                                            .flatMap(idx -> pollAnswerOps.opsForValue().get("pool-answer:" + id + ":" + idx))
                                            .collect(Collectors.toList())
                                            .map(answers -> {
                                                return ApiPoll.from(poll, answers.stream().toList());
                                            }))
                                    .doOnNext(apiPoll -> polls.put(id, apiPoll))
                            );
                }).subscribe();
    }

    @Override
    public void run(String... args) throws Exception {
        PollsCache();
    }
}
