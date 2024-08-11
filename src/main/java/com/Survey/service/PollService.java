package com.Survey.service;

import com.Survey.model.ApiPoll;
import com.Survey.model.RedisPoll;
import com.Survey.utils.PollUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.redis.core.ReactiveRedisOperations;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class PollService implements CommandLineRunner {

    @Qualifier("reactiveRedisPoll")
    @Autowired
    private  ReactiveRedisOperations<String, RedisPoll> pollsOps;

    @Qualifier("reactiveRedisTemplateString")
    @Autowired
    private  ReactiveRedisOperations<String, String> idsOps;

    @Qualifier("reactiveRedisTemplateInteger")
    @Autowired
    private  ReactiveRedisOperations<String, Integer> pollAnswerOps;

    @Autowired
    private PollUtils pollUtils;

    public Flux<RedisPoll>  getAll() {
        //get all members of the set
        idsOps.opsForSet().members("ids")
                //iterate on the ids and get all the polls
                .flatMap(id -> pollsOps.opsForValue().get("poll:" + id)
                        .flatMapMany(poll -> Flux.range(0, poll.getOptions().size())
                                .flatMap(idx -> pollAnswerOps.opsForValue().get("pool-answer:" + id + ":" + idx))
                                .collect(Collectors.toList())
                                .map(answers -> {
                                    ApiPoll apiPoll = pollUtils.createApiPoll(poll, answers);
                                    System.out.println(poll);
                                    System.out.println(answers);
        //#######################################################################
        // i need to know how to collect all api pool to one flx od api polls####
        //######################################################################
                                    return null;
                                })
                        )
                );
return Flux.empty();

    }

    public Mono<Boolean> save(RedisPoll poll) {
        //##########################################
        //### need to add them all to one flow #####
        //#########################################
        //need to save the id in the set ids
        String id = UUID.randomUUID().toString();
         idsOps.opsForSet().add("ids", id);

        // i need to create all the poll answers with the id at the size of the options
        //  .flatMapMany(poll ->Flux.range(0, poll.getOptions().size())

        // i needto add the options to the pool answers
        //.flatMap(index ->{pollAnswerOps.opsForValue().set("pool-answer:"+pollId+":"+index,0);

        //then i need to add the poll to the polls
        System.out.println("got here nesana");
        return pollsOps.opsForValue().set("poll:" + id , poll);
    }

    public Mono<RedisPoll> getPollById(String id) {

        //#######################################################
        //### is it correct or i need to try and catch it ? #####
        //#######################################################
           return  idsOps.opsForSet().isMember("ids", id).doOnError(e -> {
                       new RuntimeException("has  no key like this for a poll", e);
                   })
                   .then(pollsOps.opsForValue().get(id));

    }

    public Mono<String> answerPoll(String id, Integer answerNumber) {
        //#############################################################################################
        //### do i need to check if its exsist first befor actully gonig and do stuff on it   ? #####
        //#############################################################################################

        Mono<Boolean> ids = idsOps.opsForSet().isMember("ids", id); // how i take the boolean off of it

        //after i got the value i need to bring the redis pool
        Mono<Long> increment = pollAnswerOps.opsForValue().increment("pool-answer:" + id + ":" + answerNumber);
        return Mono.empty();

        //#############################################################################################
        //### the long value that return to me how i will know how to change it to a mono string  ? #####
        //#############################################################################################

    }

    public Mono<ApiPoll> showPollResult(String id) {

        //#################################################################
        //###un comment it please boss and tell me what is missing  ? #####
        //#################################################################
//        return pollsOps.opsForValue().get("poll:" +id)
//                .flatMapMany(poll -> Flux.range(0, poll.getOptions().size())
//                        .flatMap(idx -> pollAnswerOps.opsForValue().get("pool-answer:" + id + ":" + idx))
//                                .collect(Collectors.toList())
//                                .map(answers -> {
//                                    //###############################################
//                                    //### how i return here mom of api poll  ? #####
//                                    //##############################################
//                                    ApiPoll apiPoll = pollUtils.createApiPoll(poll, answers);
//                                    return apiPoll;
//                                })
//                        )
//                )
        return Mono.empty();
    }

    @Override
    public void run(String... args) throws Exception {
        System.out.println("what if god was one of us ?");
    }


}
