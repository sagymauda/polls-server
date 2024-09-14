package com.pollServer.controller;

import com.pollServer.model.ApiPoll;
import com.pollServer.model.User;
import com.pollServer.repository.PollsCache;
import com.pollServer.service.PollService;
import jakarta.validation.constraints.Min;
import org.hibernate.validator.constraints.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.connection.ReactiveRedisConnectionFactory;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.security.Principal;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/poll")
public class PollController {

    @Autowired
    private PollService pollService;

    @Autowired
    private PollsCache pollsCache;


    @Autowired
    private ReactiveRedisConnectionFactory factory;

    @PostMapping("/flush")
    public Mono<String> flushAll() {
       return factory.getReactiveConnection().serverCommands().flushAll()
                .map(i-> pollsCache.clear()).then(Mono.just("ok"));
    }

    @GetMapping
    public ResponseEntity<Flux<ApiPoll>> all() {
        return ResponseEntity.ok(pollService.getAll());
    }

    @PostMapping
    public Mono<ResponseEntity<ApiPoll>> save(@RequestBody @Validated ApiPoll poll , Principal principal) {
        String name = principal.getName();
        if(poll.getId()==null){
            return pollService.saveWithCreatedBy(poll,name)
                    .map(ResponseEntity::ok);
        }else{
            return pollService.getPollById(poll.getId())
                    .filter(p->p.getCreatedBy().equals(name))
                    .flatMap(i->pollService.edit(poll))
                    .map(ResponseEntity::ok)
                    .defaultIfEmpty(ResponseEntity.notFound().build());



        }
    }

    @GetMapping("/{id}")
    public Mono<ResponseEntity<ApiPoll>> getPollById(@PathVariable @UUID String id) {
        return pollService.getPollById(id)
                .flatMap(p->{
                    if(p.isActivePoll()){
                        return Mono.just(ResponseEntity.ok().cacheControl(CacheControl.noCache()).body(p));
                    }else{
                        return Mono.just(ResponseEntity.ok().cacheControl(CacheControl.maxAge( 31536000, TimeUnit.SECONDS)).body(p));
                    }
                })
                .defaultIfEmpty(ResponseEntity.notFound().build())
                .onErrorReturn(ResponseEntity.badRequest().build());

    }

    @PostMapping("/{id}")
    public Mono<ResponseEntity<Boolean>> answerPoll(@PathVariable @UUID String id,
                                                    @RequestParam @Min(0) Integer answerNumber) {
        return pollService.answerPoll(id, answerNumber)
                .map(ResponseEntity::ok);

    }

}

