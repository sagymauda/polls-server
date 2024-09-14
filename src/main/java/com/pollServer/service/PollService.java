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

    public Flux<ApiPoll> getAll() {
        return pollsCache.getAll()
                .filter(ApiPoll::checkIfStarted);
    }

    public Mono<ApiPoll> save(ApiPoll poll,String userName) {
        return (poll.getId() == null) ? newPoll(poll,userName) : editPoll(poll,userName);
    }

    public Mono<Boolean> answerPoll(String id, Integer answerNumber) {
        return pollsCache.get(id).filter(poll -> poll.getAnswers().size() > answerNumber)
                .filter(ApiPoll::isActivePoll)
                .flatMap(p -> pollRepo.answerPoll(id, answerNumber)).defaultIfEmpty(false);

    }

    public Mono<ApiPoll> getPollById(String id) {
        return pollsCache.get(id);

    }

    private Mono<ApiPoll> newPoll(ApiPoll poll,String userName) {
        String id = UUID.randomUUID().toString();
        poll.setCreatedAt(Instant.now().toEpochMilli());
        poll.setId(id);
        return editPoll(poll,userName);
    }

    private Mono<ApiPoll> editPoll(ApiPoll poll,String userName) {
        RedisPoll redisPoll = poll.toRedisPoll(userName);
        return pollRepo.save(poll.getId(), redisPoll).map(p -> poll);
    }
}
