package com.Survey.service;

import com.Survey.model.RedisPoll;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.redis.core.ReactiveRedisOperations;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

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

    public Flux<RedisPoll>  getAll() {
        //first i iterate over the ids
       return idsOps.opsForSet().members("ids")
               //then im getting the poll using the id
               .flatMap(pollId -> pollsOps.opsForValue().get("poll:" + pollId)
                       //then for each poll i want to iterate the list of answers
                       .flatMapMany(redisPoll -> Flux.range(0,redisPoll.getOptions().size())
                                       .flatMap(index ->{
                                           pollAnswerOps.opsForValue().get("pool-answer:"+pollId+":"+index);
                                           System.out.println("the poll question is : "+ redisPoll.getQuestion()+"and the answers options are :"+redisPoll.getOptions().toString());
                                           return Flux.empty();
                                       })));


    }

    public Mono<Boolean> save(RedisPoll poll) {
        //need to save the id in the set ids
        String id = UUID.randomUUID().toString();
        idsOps.opsForSet().add("ids", id);
        //then i need to add the poll to the polls
      return   pollsOps.opsForValue().set("poll:"+id , poll);
    }

    public Mono<RedisPoll> getPollById(String id) {
        try {
            idsOps.opsForSet().isMember("ids", id);
        } catch (Exception e) {
            throw new RuntimeException("has  no key like this for a poll",e);
        }

        return pollsOps.opsForValue().get(id);

    }

    public void increaseBy() {
//        stringOps.opsForValue().set("age", "40")
//                .then(stringOps.opsForValue().increment("age"))
//                .subscribe(i -> {
//                    System.out.println(i);
//                    stringOps.opsForValue().get("age").subscribe(System.out::println);
//                });
//

    }

    public Mono<String> answerPoll(String id, Integer answerNumber) {
//       return   surveyOps.opsForValue().get(id)
//                .map(survey ->{
//                    survey.getPeopleAnswers().compute(answerNumber ,(key , val) -> (val == 0)? 1 : val+1);
//                    System.out.println(survey.toString());
//                    return survey;
//                }).map(survey -> {
//                   surveyOps.opsForValue().set(id, survey).subscribe();
//                   return new SurveyResult("survey with id : "+id +" received answer number " + answerNumber);
//                  });
////                .map(survey -> survey.getPeopleAnswers().compute(answerNumber ,(key , val) -> (val == 0)? 1 : val+1)).subscribe(survey -> surveyOps.opsForValue().set(id ,survey));
        return null;

    }

    public Flux<RedisPoll> showPollResults(String id) {
//
////        surveyOps.opsForValue().get(id)
////                .subscribe(survey -> survey.getPeopleAnswers().keySet()
////                        .forEach(key -> System.out.println(survey.getPeopleAnswers().get(key ) +" people answered choice number: "+ key + " with answer of : " +survey.getAnswers().get(key-1))));
//        // get by id return 1 value mono and i need flux so i use the flat map many
//        return surveyOps.opsForValue().get(id)
//                .flatMapMany(survey -> Flux.fromIterable(survey.getPeopleAnswers().keySet())
//                        .map(key -> new SurveyResult(survey.getPeopleAnswers().get(key) + " people answered choice number: " + key + " with answer of : " + survey.getAnswers().get(key - 1)))
//                );
        return null;
    }

    @Override
    public void run(String... args) throws Exception {
        doIt();
    }


    private void  doIt(){
        idsOps.opsForSet().members("ids")
                .flatMap(pollId -> pollsOps.opsForValue().get("poll:" + pollId)
                        .flatMapMany(poll ->Flux.range(0, poll.getOptions().size())
                                .flatMap(index ->{pollAnswerOps.opsForValue().get("pool-answer:"+pollId+":"+index);
                                    System.out.println("the poll question is : "+ poll.getQuestion()+"and the answers options are :"+poll.getOptions().toString());

                                   return Mono.empty(); })))
                .subscribe(System.out::println);
    }
//
//        .flatMap(poll -> {
//        String id = UUID.randomUUID().toString();
//        return pollOps.opsForValue().set("poll:" + id, poll)
//                .thenMany(Flux.range(0, poll.getOptions().size())
//                        .flatMap(i -> integerOps.opsForValue().set("pool-answer:" + id + ":" + i, 0)))
//                .collect(Collectors.toList())
//                .then(stringOps.opsForSet().add("ids", id));
//    })).subscribe();
}
