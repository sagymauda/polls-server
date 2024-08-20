package com.Survey.controller;

import com.Survey.model.ApiPoll;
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
    public Mono<ApiPoll> save(@RequestBody ApiPoll poll) {
        return pollService.save(poll);
    }

    @GetMapping("/{id}")
    public Mono<ApiPoll> getPollById(@PathVariable String id) {
        return pollService.getPollById(id);
    }

    @PostMapping("/answer")
    public Mono<Boolean> answerPoll(@RequestParam String id,
                                    @RequestParam Integer answerNumber) {
        return pollService.answerPoll(id, answerNumber);
    }

}
