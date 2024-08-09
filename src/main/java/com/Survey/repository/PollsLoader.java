package com.Survey.repository;

import com.Survey.model.Poll;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.connection.ReactiveKeyCommands;
import org.springframework.data.redis.connection.ReactiveRedisConnectionFactory;
import org.springframework.data.redis.connection.ReactiveStringCommands;
import org.springframework.data.redis.core.ReactiveRedisOperations;
import org.springframework.data.redis.core.ReactiveRedisTemplate;

import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import java.util.List;
import java.util.UUID;

@Component
public class PollsLoader implements CommandLineRunner {

    @Autowired
    private  ReactiveRedisConnectionFactory factory;

    @Autowired
    private  ReactiveRedisOperations<String, Poll> pollOps;

    @Qualifier("reactiveRedisTemplateString")
    @Autowired
    private  ReactiveRedisOperations<String, String> stringOps;

    @Qualifier("reactiveRedisTemplateInteger")
    @Autowired
    private  ReactiveRedisOperations<String, Integer> integerOps;
    @Override
    public void run(String... args) throws Exception {
          Poll survey1 = new Poll("do you love me ", List.of("yes", "no", "sure", "maybe") ,1345619256 ,1345620000,1345719256);
          Poll survey2 = new Poll( "do you love me2 ", List.of("yes", "no", "sure", "maybe"),1345619256 ,1345620000,1345719256);
          Poll survey3 = new Poll( "do you love me3 ", List.of("yes", "no", "sure", "maybe"),1345619256 ,1345620000,1345719256);

        factory.getReactiveConnection().serverCommands().flushAll()
                .thenMany(
                        Flux.just(survey1 ,survey2 , survey3)
                                .flatMap(poll -> {
                                    String id = UUID.randomUUID().toString();

                                  return   pollOps.opsForValue().set("poll:" + id, poll)
                                          .doOnNext(i ->stringOps.opsForSet().add("ids", id).subscribe())
                                          .doOnNext(i -> integerOps.opsForValue().set("pool-answer:"+id+":0",0).subscribe())
                                          .doOnNext(i ->integerOps.opsForValue().set("pool-answer:"+id+":1",0).subscribe())
                                          .doOnNext(i ->integerOps.opsForValue().set("pool-answer:"+id+":2",0).subscribe())
                                          .doOnNext(i ->integerOps.opsForValue().set("pool-answer:"+id+":3",0).subscribe()).thenReturn(true);
                                })).subscribe();

        integerOps.opsForValue().set("1",2).subscribe();
//                .thenMany(surveyOps.keys("*")
//                        .flatMap(surveyOps.opsForValue()::get))
//                .subscribe(System.out::println);
    }
}
