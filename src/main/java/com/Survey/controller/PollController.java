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
//GET http://wiply.com/poll
//POST http://wiply.com/poll
//GET http://wiply.com/poll/id
    @Autowired
    private PollService pollService;

    @GetMapping()
    public Flux<Poll> all() {
        return pollService.getAll();
    }

    @PostMapping()
    public Mono<Boolean> save(@RequestBody Poll poll, @RequestParam String id) {

        return pollService.save(poll, id);
    }

    @GetMapping("/{id}")
    public Mono<Poll> getPollById(@RequestParam String id) {

        return pollService.getPollById(id);
    }

    @PostMapping("/options")
    public void answerPoll(@RequestParam String id,
                           @RequestParam Integer answerNumber) {
        pollService.answerPoll(id, answerNumber);
    }

    @GetMapping("/Results")
    public Flux<Poll> showPollResults(@RequestParam String id) {
        return pollService.showPollResults(id);
    }

}
