package com.Survey.service;

import com.Survey.model.Poll;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.redis.core.ReactiveRedisOperations;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service

public class SurveyService implements CommandLineRunner {


    @Autowired
    private  ReactiveRedisOperations<String, String> stringOps;
    @Autowired
    private  ReactiveRedisOperations<String, Poll> surveyOps;

    public Flux<Poll> getAll() {
        return  surveyOps.keys("*").flatMap(surveyOps.opsForValue()::get);
    }

    public Mono<Boolean> save(Poll poll, String id) {
        return  surveyOps.opsForValue().set(id,poll);
    }

    public Mono<Poll> getSurveyById(String id) {
        return surveyOps.opsForValue().get(id);
    }

    public void increaseBy(){
    stringOps.opsForValue().set("age", "40")
            .then(stringOps.opsForValue().increment("age"))
            .subscribe(i ->{
                System.out.println(i);
                stringOps.opsForValue().get("age").subscribe(System.out::println);
            });


    }

    public Mono<String> answerSurvey(String id, Integer answerNumber) {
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

    public Flux<Poll> showSurveyResults(String id) {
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
        increaseBy();
    }
}
