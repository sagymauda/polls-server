package com.Survey.repository;

import com.Survey.model.Poll;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.redis.connection.ReactiveRedisConnectionFactory;
import org.springframework.data.redis.core.ReactiveRedisOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import java.util.List;
import java.util.UUID;

@Component
public class PollsLoader implements CommandLineRunner {

    @Autowired
    private  ReactiveRedisConnectionFactory factory;
    @Autowired
    private  ReactiveRedisOperations<String, Poll> surveyOps;
    @Autowired
    private StringRedisTemplate redisTmpl;

    @Override
    public void run(String... args) throws Exception {
          Poll survey1 = new Poll("do you love me ", List.of("yes", "no", "sure", "maybe") ,1345619256 ,1345620000,1345719256);
          Poll survey2 = new Poll( "do you love me2 ", List.of("yes", "no", "sure", "maybe"),1345619256 ,1345620000,1345719256);
          Poll survey3 = new Poll( "do you love me3 ", List.of("yes", "no", "sure", "maybe"),1345619256 ,1345620000,1345719256);

        redisTmpl.opsForSet().add("ids","start");
        factory.getReactiveConnection().serverCommands().flushAll()
                .thenMany(
                        Flux.just(survey1 ,survey2 , survey3)
                                .flatMap(poll -> {
                                    String id = UUID.randomUUID().toString();

                                  return   surveyOps.opsForValue().set("poll:" + id, poll).thenReturn(redisTmpl.opsForSet().add("ids", id));

                                }))
              //  .thenMany(surveyOps.opsForValue().get())
                .thenMany(surveyOps.keys("*")
                        .flatMap(surveyOps.opsForValue()::get))
                .subscribe(System.out::println);
    }
}
