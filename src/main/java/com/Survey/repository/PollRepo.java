package com.Survey.repository;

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

    public Mono<Boolean> saveRedisPoll(String id , RedisPoll redisPoll){
       return pollsOps.opsForValue().set("poll:" + id, redisPoll);
    }

    public  Mono<Long>  saveRedisId(String id ){
       return idsOps.opsForSet().add("ids", id);
    }

    public  Mono<Boolean>  answerPoll(String id, Integer answerNumber){
        return pollAnswerOps.opsForValue().increment("poll-answer:" + id + ":" + answerNumber).map(i -> true);
    }

    public  Mono<RedisPoll>  getPoll(String id){
        return pollsOps.opsForValue().get("poll:" + id);
    }

    public Flux<String> getIds(){
        return idsOps.opsForSet().members("ids");
    }

    public Mono<Integer> getPollAnswer(String id , Integer answerNumber){
        return pollAnswerOps.opsForValue().get("poll-answer:" + id + ":" + answerNumber);
    }


}
