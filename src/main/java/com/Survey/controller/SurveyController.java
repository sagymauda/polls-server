package com.Survey.controller;

import com.Survey.model.Poll;
import com.Survey.service.SurveyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;


@RestController
@RequestMapping("/survey")
public class SurveyController {

    @Autowired
    SurveyService surveyService;

    @GetMapping("/Surveys")
    public Flux<Poll> all() {
        return surveyService.getAll();
    }
    @PostMapping("/create")
    public Mono<Boolean> save(@RequestBody Poll poll,@RequestParam String id ){
        return  surveyService.save(poll ,id);
    }

   @GetMapping("/get")
   public Mono<Poll> getSurveyById (@RequestParam String id) {
        return  surveyService.getSurveyById(id);
   }

    @GetMapping("/answer")
    public void answerSurvey (@RequestParam String id,
                              @RequestParam Integer answerNumber) {
       surveyService.answerSurvey(id , answerNumber);
    }
    @GetMapping("/show_survey_results")
    public Flux<Poll> showSurveyResults (@RequestParam String id) {
       return surveyService.showSurveyResults(id);
    }

}
