package com.Survey.controller;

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
    public Flux<RedisPoll> all() {
        return pollService.getAll();
    }

    @PostMapping
    public Mono<Boolean> save(@RequestBody RedisPoll poll, @RequestParam String id) {

        return pollService.save(poll, id);
    }

    @GetMapping("/{id}")
    public Mono<RedisPoll> getPollById(@RequestParam String id) {

        return pollService.getPollById(id);
    }

    @PostMapping("/options")
    public void answerPoll(@RequestParam String id,
                           @RequestParam Integer answerNumber) {
        pollService.answerPoll(id, answerNumber);
    }

    @GetMapping("/Results")
    public Flux<RedisPoll> showPollResults(@RequestParam String id) {
        return pollService.showPollResults(id);
    }

}
