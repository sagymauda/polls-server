package com.pollServer.repository;

import com.pollServer.model.RedisPoll;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.ReactiveRedisOperations;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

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

    private static final String POLL_PREFIX = "poll";
    private static final String IDS_PREFIX = "ids";
    private static final String POLL_ANSWER_PREFIX = "poll-answer";
    private static final String SEPARATOR_PREFIX = ":";

    public Mono<RedisPoll> save(String id, RedisPoll redisPoll) {
        return pollsOps.opsForValue().set(POLL_PREFIX + SEPARATOR_PREFIX + id, redisPoll)
//                .filter(aBoolean -> aBoolean.equals(true))
//                .doOnSuccess(p->setId(id))
                .then(setId(id))
                .map(i -> redisPoll);

    }

    public Mono<Boolean> setPoll(String id, RedisPoll redisPoll) {
        return pollsOps.opsForValue().set(POLL_PREFIX + SEPARATOR_PREFIX + id, redisPoll);

    }

    public Mono<Boolean> answerPoll(String id, Integer answerNumber) {
        return pollAnswerOps.opsForValue().increment(POLL_ANSWER_PREFIX + SEPARATOR_PREFIX + id + SEPARATOR_PREFIX + answerNumber).map(i -> true);
    }

    public Mono<Boolean> setAnswerPollToZero(String id, Integer answerNumber) {
        return pollAnswerOps.opsForValue().set(POLL_ANSWER_PREFIX + SEPARATOR_PREFIX + id + SEPARATOR_PREFIX + answerNumber, 0);
    }

    public Mono<RedisPoll> getPoll(String id) {
        return pollsOps.opsForValue().get(POLL_PREFIX + SEPARATOR_PREFIX + id);
    }

    public Flux<String> getIds() {
        return idsOps.opsForSet().members(IDS_PREFIX);
    }

    public Mono<Long> setId(String id) {
        return idsOps.opsForSet().add(IDS_PREFIX, id);
    }

    public Mono<Integer> getPollAnswer(String id, Integer answerNumber) {
        return pollAnswerOps.opsForValue().get(POLL_ANSWER_PREFIX + SEPARATOR_PREFIX + id + SEPARATOR_PREFIX + answerNumber).defaultIfEmpty(0);
    }


}
