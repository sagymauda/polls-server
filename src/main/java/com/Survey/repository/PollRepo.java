package com.Survey.repository;

import com.Survey.model.ApiPoll;
import com.Survey.model.RedisPoll;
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

    //big letters
    private static final String pollPrefix = "poll:";
    private static final String idsPrefix = "ids";
    private static final String pollAnswerPrefix = "poll-Answer:";

    public Mono<ApiPoll> save(String id , RedisPoll redisPoll){
       return pollsOps.opsForValue().set(pollPrefix + id, redisPoll)
               .then(idsOps.opsForSet().add(idsPrefix, id)).then(getPoll(id).map(ApiPoll::from));

    }

    public  Mono<Boolean>  answerPoll(String id, Integer answerNumber){
        return pollAnswerOps.opsForValue().increment(pollAnswerPrefix + id + ":" + answerNumber).map(i -> true);
    }

    public  Mono<RedisPoll>  getPoll(String id){
        return pollsOps.opsForValue().get(pollPrefix + id);
    }

    public Flux<String> getIds(){
        return idsOps.opsForSet().members(idsPrefix);
    }

    public Mono<Integer> getPollAnswer(String id , Integer answerNumber){
        return pollAnswerOps.opsForValue().get(pollAnswerPrefix+ id + ":" + answerNumber);
    }


}
