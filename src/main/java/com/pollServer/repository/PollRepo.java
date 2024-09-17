package com.pollServer.repository;

import com.pollServer.model.RedisPoll;
import com.pollServer.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.ReactiveRedisOperations;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@Repository
public class PollRepo {

    @Qualifier("reactiveRedisPoll")
    @Autowired
    private ReactiveRedisOperations<String, RedisPoll> pollsOps;

    @Qualifier("reactiveRedisTemplateString")
    @Autowired
    private ReactiveRedisOperations<String, String> idsOps;

    @Qualifier("reactiveRedisTemplateInteger")
    @Autowired
    private ReactiveRedisOperations<String, Integer> pollAnswerOps;

    @Qualifier("reactiveRedisTemplateUser")
    @Autowired
    private ReactiveRedisOperations<String, User> userOps;

    public static final String POLL_PREFIX = "poll";
    public static final String IDS_PREFIX = "ids";
    public static final String POLL_ANSWER_PREFIX = "poll-answer";
    public static final String SEPARATOR_PREFIX = ":";


    public Mono<Boolean> saverUser(String id , User user){
        return userOps.opsForValue().set(id, user);

    }

    public Mono<User> getUser(String id) {
        return userOps.opsForValue().get(id);
    }

    public Mono<RedisPoll> save(String id, RedisPoll redisPoll) {
        return pollsOps.opsForValue().set(POLL_PREFIX + SEPARATOR_PREFIX + id, redisPoll)
                .filter(aBoolean -> aBoolean.equals(true))
                .flatMap(__ -> idsOps.opsForSet().add(IDS_PREFIX, id))
                .map(__ -> redisPoll);

    }

    public Mono<Boolean> answerPoll(String id, Integer answerNumber) {
        return pollAnswerOps.opsForValue().increment(POLL_ANSWER_PREFIX + SEPARATOR_PREFIX + id + SEPARATOR_PREFIX + answerNumber).map(i -> true);
    }

    public Mono<RedisPoll> getPoll(String id) {
        return pollsOps.opsForValue().get(POLL_PREFIX + SEPARATOR_PREFIX + id);
    }

    public Flux<String> getIds() {
        return idsOps.opsForSet().members(IDS_PREFIX);
    }

    public Mono<Integer> getPollAnswer(String id, Integer answerNumber) {
        return pollAnswerOps.opsForValue().get(POLL_ANSWER_PREFIX + SEPARATOR_PREFIX + id + SEPARATOR_PREFIX + answerNumber).defaultIfEmpty(0);
    }


}
