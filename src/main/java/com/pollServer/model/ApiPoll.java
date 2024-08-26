package com.pollServer.model;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.Instant;
import java.util.List;
import java.util.stream.IntStream;

import static java.util.stream.Collectors.toList;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ApiPoll {

    private String id;
    @NotEmpty
    private String question;

    //annotation on list that i got at least 2 answers
    private List<OptionToAnswer> answers;
    @NotEmpty
    private Long createdAt;
    @NotEmpty //need to validate that time is in the future
    private Long activeFrom;
    @NotEmpty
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

