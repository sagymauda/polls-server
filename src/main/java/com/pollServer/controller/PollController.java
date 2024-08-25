package com.pollServer.controller;

import com.pollServer.model.ApiPoll;
import com.pollServer.service.PollService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/poll")
public class PollController {

    @Autowired
    private PollService pollService;

    @GetMapping
    public ResponseEntity<Flux<ApiPoll>> all() {
        return ResponseEntity.ok(pollService.getAll());
    }

    @PostMapping
    public ResponseEntity<Mono<ApiPoll>> save(@RequestBody ApiPoll poll) {
        return ResponseEntity.ok(pollService.save(poll));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Mono<ApiPoll>> getPollById(@PathVariable String id) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(pollService.getPollById(id));
        } catch (RuntimeException e) {
            System.out.println("put some suger on me"+ e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);

        }
    }

    @PostMapping("/{id}")
    public ResponseEntity<Mono<Boolean>> answerPoll(@PathVariable String id, @RequestParam Integer answerNumber) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(pollService.answerPoll(id, answerNumber));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Mono.just(false));

        }

    }
}
