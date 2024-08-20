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
        return Flux.fromIterable(pollsCache.polls.values().stream().filter(ApiPoll::checkIfStarted).toList());
    }

    public Mono<ApiPoll> save(ApiPoll poll) {
        String id = UUID.randomUUID().toString();
        poll.setId(id);
        RedisPoll redisPoll = poll.toRedisPoll();
        return pollRepo.saveRedisPoll(id, redisPoll).then(
                pollRepo.saveRedisId(id)).then(pollRepo.getPoll(id).map(ApiPoll::from));
    }

    public Mono<Boolean> answerPoll(String id, Integer answerNumber) {
        ApiPoll apiPoll = pollsCache.polls.get(id);
        return (apiPoll.isActivePoll() ? pollRepo.answerPoll(id, answerNumber) : Mono.just(false));
    }

    public Mono<ApiPoll> getPollById(String id) {
        ApiPoll apiPoll = pollsCache.polls.get(id);
        return ((apiPoll != null&& apiPoll.checkIfStarted()) ? Mono.just(apiPoll) : Mono.empty());

    }
}
