package com.pollServer.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import java.time.Instant;
import java.util.List;
import java.util.stream.IntStream;

import static java.util.stream.Collectors.toList;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class ApiPoll {

    private String id;

    private String question;

    private List<OptionToAnswer> answers;

    private Long createdAt;

    private Long activeFrom;

    private Long activeTill;


    public static ApiPoll from(RedisPoll poll) {
        List<OptionToAnswer> optionToAnswers = poll.getOptions().stream()
                .map(answer -> new OptionToAnswer(answer, 0))
                .collect(toList());
        return new ApiPoll(poll.getId(), poll.getQuestion(),optionToAnswers, poll.getCreatedAt(), poll.getActiveFrom(), poll.getActiveTill());
    }

    public static ApiPoll from(RedisPoll poll, List<Integer> answers) {
        List<OptionToAnswer> optionToAnswers = IntStream.rangeClosed(0, poll.getOptions().size()-1).boxed()
                .map(x -> new OptionToAnswer(poll.getOptions().get(x), answers.get(x)))
                .toList();
        return new ApiPoll(poll.getId(), poll.getQuestion(),optionToAnswers, poll.getCreatedAt(), poll.getActiveFrom(), poll.getActiveTill());
    }

    public RedisPoll toRedisPoll() {
        List<String> options = this.getAnswers().stream().map(OptionToAnswer::getAnswer).toList();
        return new RedisPoll(this.getId(), this.getQuestion(), options, this.getCreatedAt(), this.getActiveFrom(), this.getActiveTill());
    }

    public boolean checkIfStarted() {
        return Instant.now().isAfter(Instant.ofEpochMilli(this.getActiveFrom()));

    }

    public boolean isActivePoll() {
        return Instant.now().isAfter(Instant.ofEpochMilli(this.getActiveFrom()))
                && Instant.now().isBefore(Instant.ofEpochMilli(this.getActiveTill()));
    }

}

