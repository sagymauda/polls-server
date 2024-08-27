package com.pollServer.controller;

import com.pollServer.model.ApiPoll;
import com.pollServer.repository.PollsCache;
import com.pollServer.service.PollService;
import jakarta.validation.constraints.Min;
import org.hibernate.validator.constraints.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.connection.ReactiveRedisConnectionFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/poll")
public class PollController {

    @Autowired
    private PollService pollService;

    @Autowired
    private ReactiveRedisConnectionFactory factory;

    @Autowired
    private PollsCache pollsCache;

    @PostMapping("/flush")
    public void flushAll() {
        factory.getReactiveConnection().serverCommands().flushAll()
                .subscribe(i -> pollsCache.getPolls().clear());
    }

    @GetMapping
    public ResponseEntity<Flux<ApiPoll>> all() {
        return ResponseEntity.ok(pollService.getAll());
    }

    @PostMapping
    public Mono<ResponseEntity<ApiPoll>> save(@RequestBody @Validated ApiPoll poll) {
        return pollService.save(poll)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/{id}")
    public Mono<ResponseEntity<ApiPoll>> getPollById(@PathVariable @UUID String id) {
        return pollService.getPollById(id)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build())
                .onErrorReturn(ResponseEntity.badRequest().build())
                .onErrorReturn(Exception.class,ResponseEntity.notFound().build());

    }

    @PostMapping("/{id}")
    public Mono<ResponseEntity<Boolean>> answerPoll(@PathVariable @UUID String id,
                                                    @RequestParam @Min(0) Integer answerNumber) {
        return pollService.answerPoll(id, answerNumber)
                .map(ResponseEntity::ok);


    }


}

