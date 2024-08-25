package com.pollServer.service;

import com.pollServer.model.ApiPoll;
import com.pollServer.model.RedisPoll;
import com.pollServer.repository.PollRepo;
import com.pollServer.repository.PollsCache;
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
        return pollsCache.getAll().filter(ApiPoll::checkIfStarted);
    }

    public Mono<ApiPoll> save(ApiPoll poll) {
        String id = UUID.randomUUID().toString();
        poll.setId(id);
        RedisPoll redisPoll = poll.toRedisPoll();
        return pollRepo.save(id, redisPoll);
    }

    //NEED TO CHECK IF IT WORKS
    public Mono<Boolean> answerPoll(String id, Integer answerNumber) {
        Mono<ApiPoll> apiPoll = pollsCache.get(id);
//        return apiPoll.filter(poll -> poll.getAnswers().size() > answerNumber)
//                .doOnNext(p->System.out.println("the answer is : "+ answerNumber+"and the mf poll is "+p))
//                .filter(ApiPoll::isActivePoll)
//                .switchIfEmpty(false)
//                .doOnNext(p->System.out.println("ben shel zona"+p))
//                .then(pollRepo.answerPoll(id, answerNumber)).defaultIfEmpty(false);
return Mono.just(false);
    }

    public static void main(String[] args) {
        Flux.range(1,10).filter(n -> n%2==0)
                .doOnNext(p->System.out.println("first print"+p)).subscribe(p->System.out.println("second print"+p));
    }

    //NEED TO CHECK IF IT WORKS
    public Mono<ApiPoll> getPollById(String id) {
        Mono<ApiPoll> apiPoll = pollsCache.get(id);
        return apiPoll.filter(poll -> poll != null && poll.checkIfStarted());

    }

//    public Mono<Boolean> answerPoll(String id, Integer answerNumber) {
//        ApiPoll apiPoll = pollsCache.get(id);
//        if(apiPoll.getAnswers().size()<answerNumber || answerNumber<0){
//            return Mono.just(false);
//        }
//        return (apiPoll.isActivePoll() ? pollRepo.answerPoll(id, answerNumber) : Mono.just(false));
//    }
//
//    public Mono<ApiPoll> getPollById(String id) {
//        ApiPoll apiPoll = pollsCache.get(id);
//        return ((apiPoll != null&& apiPoll.checkIfStarted()) ? Mono.just(apiPoll) : Mono.empty());
//
//    }
}
