package com.Survey.service;

import com.Survey.model.ApiPoll;
import com.Survey.model.RedisPoll;
import com.Survey.repository.PollsCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.ReactiveRedisOperations;
import org.springframework.data.util.Pair;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import java.util.UUID;

@Service
public class PollService {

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
        return Flux.fromIterable(PollsCache.polls.values());
    }

    public Mono<Boolean> save(RedisPoll poll) {
        String id = UUID.randomUUID().toString();
        return pollsOps.opsForValue().set("poll:" + id, poll).then(
                idsOps.opsForSet().add("ids", id).map(i -> true)
        );
    }

    public Mono<Boolean> answerPoll(String id, Integer answerNumber) {
        return pollAnswerOps.opsForValue().increment("pool-answer:" + id + ":" + answerNumber).map(i -> true);
    }

    public Mono<ApiPoll> getPollById(String id) {
       return Mono.just(PollsCache.polls.get("poll:" + id)); 
    }

    private void chachingYou() {
        Flux.interval(Duration.ofMillis(1000))
                .flatMap(tick -> {
                    //iterate on the ids and get all the polls
                    return idsOps.opsForSet().members("ids")
                            .flatMap(id -> pollsOps.opsForValue().get("poll:" + id)
                                    .flatMapMany(poll -> Flux.range(0, poll.getOptions().size())
                                            .flatMap(idx -> pollAnswerOps.opsForValue().get("pool-answer:" + id + ":" + idx))
                                            .collect(Collectors.toList())
                                            .map(answers -> Pair.of(id, ApiPoll.from(poll, answers.stream().toList()))))
                            );
                }).subscribe(p -> polls.put(p.getFirst(), p.getSecond()));
    }

    @Override
    public void run(String... args) throws Exception {
        chachingYou();
        Thread.sleep(4000);
        polls.forEach((key, value) -> System.out.println(key + " " + value));
    }

}
