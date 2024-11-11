package com.pollServer.service;

import com.pollServer.model.ApiPoll;
import com.pollServer.model.RedisPoll;
import com.pollServer.repository.PollRepo;
import com.pollServer.repository.PollsCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.UUID;

@Service
public class PollService {

    @Autowired
    private PollsCache pollsCache;

    @Autowired
    private PollRepo pollRepo;

    public Flux<ApiPoll> getAll(String name) {
        return pollsCache.getAll()
                .filter(ApiPoll::checkIfStarted)
                .filter(p ->p.getCreatedBy()!= null)
                .filter(p->p.getCreatedBy().equals(name));
    }

    public Flux<ApiPoll> getAllForAdmin() {
        return pollsCache.getAll();
    }

    public Mono<ApiPoll> saveWithCreatedBy(ApiPoll poll ,String createdBy) {
        return  newPoll(poll,createdBy);
    }
    public Mono<ApiPoll> edit(ApiPoll poll) {
        return  editPoll(poll);
    }

    public Mono<Boolean> answerPoll(String id, Integer answerNumber) {
        return pollsCache.get(id).filter(poll -> poll.getAnswers().size() > answerNumber)
                .log("thread in answer poll is from " )
                .filter(ApiPoll::isActivePoll)
                .flatMap(p -> pollRepo.answerPoll(id, answerNumber)).defaultIfEmpty(false);

    }

    public Mono<ApiPoll> getPollById(String id) {
        return pollsCache.get(id);

    }

    private Mono<ApiPoll> newPoll(ApiPoll poll ,String createdBy) {
        String id = UUID.randomUUID().toString();
        poll.setCreatedAt(Instant.now().toEpochMilli());
        poll.setActiveFrom(Instant.now().toEpochMilli());
        poll.setId(id);
        poll.setCreatedBy(createdBy);
        return editPoll(poll);
    }

    private Mono<ApiPoll> editPoll(ApiPoll poll) {
        RedisPoll redisPoll = poll.toRedisPoll();
        return pollRepo.save(poll.getId(), redisPoll).map(p -> poll);
    }
}
