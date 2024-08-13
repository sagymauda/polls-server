package com.Survey.controller;

import com.Survey.model.ApiPoll;
import com.Survey.model.RedisPoll;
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

    @GetMapping
    public Flux<ApiPoll> all() {
        return pollService.getAll();
    }

    @PostMapping
    public Mono<Boolean> save(@RequestBody RedisPoll poll) {

        return pollService.save(poll);
    }

    @GetMapping("/{id}")
    public Mono<ApiPoll> getPollById(@PathVariable String id) {
        return pollService.getPollById(id);
    }

    @PostMapping("/{answerNumber}/{id}")
    public Mono<Boolean> answerPoll(@PathVariable String id,
                           @PathVariable Integer answerNumber) {
       return  pollService.answerPoll(id, answerNumber);
    }

    @GetMapping("/Results")
    public Mono<ApiPoll> showPollResult(@RequestParam String id) {
       // return pollService.showPollResult(id);
        return null;
    }

}
