package com.Survey.repository;

import com.Survey.model.RedisPoll;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.redis.connection.ReactiveRedisConnectionFactory;
import org.springframework.data.redis.core.ReactiveRedisOperations;

import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PollsLoader implements CommandLineRunner {

    @Autowired
    private  ReactiveRedisConnectionFactory factory;

    @Qualifier("reactiveRedisPoll")
    @Autowired
    private  ReactiveRedisOperations<String, RedisPoll> pollOps;

    @Qualifier("reactiveRedisTemplateString")
    @Autowired
    private  ReactiveRedisOperations<String, String> stringOps;

    @Qualifier("reactiveRedisTemplateInteger")
    @Autowired
    private  ReactiveRedisOperations<String, Integer> integerOps;
    @Override
    public void run(String... args) throws Exception {
          RedisPoll poll1 = new RedisPoll("do you love me ", List.of("yes", "sure", "maybe") ,1345619256 ,1345620000,1345719256);
          RedisPoll poll2 = new RedisPoll( "do you love me2 ", List.of("yes", "no"),1345619256 ,1345620000,1345719256);
          RedisPoll poll3 = new RedisPoll( "do you love me3 ", List.of("yes", "no", "sure", "maybe"),1345619256 ,1345620000,1345719256);

//
//        factory.getReactiveConnection().serverCommands().flushAll()
//                .thenMany(
//                        Flux.just(poll1 ,poll2 , poll3)
//                                .flatMap(poll -> {
//                                    String id = UUID.randomUUID().toString();
//
//                                  return   pollOps.opsForValue().set("poll:" + id, poll)
//                                          .doOnSubscribe(i ->stringOps.opsForSet().add("ids", id).subscribe())
//                                          .doOnSubscribe(i -> integerOps.opsForValue().set("pool-answer:"+id+":0",0).subscribe())
//                                          .doOnSubscribe(i ->integerOps.opsForValue().set("pool-answer:"+id+":1",0).subscribe())
//                                          .doOnSubscribe(i ->integerOps.opsForValue().set("pool-answer:"+id+":2",0).subscribe())
//                                          .doOnSubscribe(i ->integerOps.opsForValue().set("pool-answer:"+id+":3",0)).thenReturn(true);
//                                })).subscribe();
//
//        integerOps.opsForValue().set("1",2).subscribe();
//                .thenMany(surveyOps.keys("*")
//                        .flatMap(surveyOps.opsForValue()::get))
//                .subscribe(System.out::println);


//        factory.getReactiveConnection().serverCommands().flushAll()
//                .thenMany(Flux.just(poll1 ,poll2 , poll3)
//                        .flatMap(poll -> {
//                            String id = UUID.randomUUID().toString();
//                            return pollOps.opsForValue().set("poll:" + id, poll)
//                                    .thenMany(Flux.range(0, poll.getOptions().size())
//                                            .flatMap(i -> integerOps.opsForValue().set("pool-answer:" + id + ":" + i, 0)))
//                                    .collect(Collectors.toList())
//                                    .then(stringOps.opsForSet().add("ids", id));
//                            })).subscribe();

    }
}
