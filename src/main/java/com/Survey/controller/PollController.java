package com.Survey.controller;

import com.Survey.model.Poll;
import com.Survey.service.PollService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;


@RestController
@RequestMapping("/poll")
public class PollController {

    @Autowired
    private PollService pollService;

    @GetMapping("/polls")
    public Flux<Poll> all() {
        return pollService.getAll();
    }
    @PostMapping("/create")
    public Mono<Boolean> save(@RequestBody Poll poll,@RequestParam String id ){

        return  pollService.save(poll ,id);
    }

   @GetMapping("/get")
   public Mono<Poll> getPollById (@RequestParam String id) {

        return  pollService.getPollById(id);
   }

    @GetMapping("/answer")
    public void answerPoll (@RequestParam String id,
                              @RequestParam Integer answerNumber) {
        pollService.answerPoll(id , answerNumber);
    }
    @GetMapping("/show_poll_results")
    public Flux<Poll> showPollResults (@RequestParam String id) {
       return pollService.showPollResults(id);
    }

}
