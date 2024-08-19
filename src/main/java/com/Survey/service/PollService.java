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

import java.time.Instant;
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

    @Autowired
    PollsCache pollsCache;


    public Flux<ApiPoll> getAll() {
        return Flux.fromIterable(pollsCache.polls.values().stream().filter(ApiPoll::checkIfStarted).toList());
    }

    //shshaf un comment it please , do i need to return redis poll because i dont have any answers yet ?
    public Mono<ApiPoll> save(RedisPoll poll) {
//        String id = UUID.randomUUID().toString();
//        return pollsOps.opsForValue().set("poll:" + id, poll).then(
//                idsOps.opsForSet().add("ids", id).map(i -> true));
        return Mono.empty();
    }

    //can u uncomment it and see how i fix it ?
    public Mono<Boolean> answerPoll(String id, Integer answerNumber) {
//        return pollsOps.opsForValue().get("poll:" + id).filter(ApiPoll::isActivePoll).map(
//                pollAnswerOps.opsForValue().increment("pool-answer:" + id + ":" + answerNumber).map(i -> true));
        return Mono.empty();

    }


    public Mono<ApiPoll> getPollById(String id) {
        ApiPoll apiPoll = pollsCache.polls.get("poll:" + id);
        if (apiPoll != null && ApiPoll.checkIfStarted(apiPoll)) {
            return Mono.just(apiPoll);
        }
        return Mono.empty();
    }
}
