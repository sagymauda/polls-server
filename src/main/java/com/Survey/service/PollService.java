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


    public Flux<ApiPoll> getAll() {
        return Flux.fromIterable(PollsCache.polls.values().stream().filter(ApiPoll::checkIfNotStarted).toList());
    }

    public Mono<Boolean> save(RedisPoll poll) {
        String id = UUID.randomUUID().toString();
        return pollsOps.opsForValue().set("poll:" + id, poll).then(
                idsOps.opsForSet().add("ids", id).map(i -> true)
        );
    }
//33333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333
    //shahaf can u tell me how i return the right thing here                                                                333333
    // i want to see if the poll is between start and end time and if so increment it                                       333333
    //but if not then should i return false  ' i cant seem to mape the map work here and how i wont return null at the end  333333
    //in the rest of the method i implemented wht u asked me to                                                             333333
    //3333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333
    public Mono<Boolean> answerPoll(String id, Integer answerNumber) {
        return pollsOps.opsForValue().get("poll:" + id).map(poll -> {
            if (Instant.now().isAfter(Instant.ofEpochMilli(poll.getActiveFrom()))
                    || Instant.now().isBefore(Instant.ofEpochMilli(poll.getActiveTill()))) {
                pollAnswerOps.opsForValue().increment("pool-answer:" + id + ":" + answerNumber).map(i -> true);
            } else {
                return false;
            }

            return null;
        });

    }

    public Mono<ApiPoll> getPollById(String id) {
        ApiPoll apiPoll = PollsCache.polls.get("poll:" + id);
        if (ApiPoll.checkIfNotStarted(apiPoll)) {
            return Mono.just(apiPoll);
        } else {
            return Mono.empty();
        }

    }
}
