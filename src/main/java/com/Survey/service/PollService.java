package com.Survey.service;

import com.Survey.model.ApiPoll;
import com.Survey.model.RedisPoll;
import com.Survey.repository.PollRepo;
import com.Survey.repository.PollsCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import java.util.UUID;

@Service
public class PollService {

    @Autowired
    private PollsCache pollsCache;

    @Autowired
    private PollRepo pollRepo;

    public Flux<ApiPoll> getAll() {
        return Flux.fromIterable(pollsCache.getAllCachePolls()).filter(ApiPoll::checkIfStarted);
    }

    public Mono<ApiPoll> save(ApiPoll poll) {
        String id = UUID.randomUUID().toString();
        poll.setId(id);
        RedisPoll redisPoll = poll.toRedisPoll();
        return pollRepo.save(id, redisPoll);
    }

    public Mono<Boolean> answerPoll(String id, Integer answerNumber) {
        ApiPoll apiPoll = pollsCache.getCachePoll(id);
        if(apiPoll.getAnswers().size()<answerNumber || answerNumber>0){
            return Mono.just(false);
        }
        return (apiPoll.isActivePoll() ? pollRepo.answerPoll(id, answerNumber) : Mono.just(false));
    }

    public Mono<ApiPoll> getPollById(String id) {
        ApiPoll apiPoll = pollsCache.getCachePoll(id);
        return ((apiPoll != null&& apiPoll.checkIfStarted()) ? Mono.just(apiPoll) : Mono.empty());

    }
}
