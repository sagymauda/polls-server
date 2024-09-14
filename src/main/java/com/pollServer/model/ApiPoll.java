package com.pollServer.model;

import jakarta.validation.constraints.*;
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
    @Size(min=2)
    @NotEmpty
    private List<OptionToAnswer> answers;

    private Long createdAt;
    @NotNull //need to validate that time is in the future
    private Long activeFrom;
    @NotNull
    private Long activeTill;

    private  String createdBy;


    public static ApiPoll from(RedisPoll poll) {
        List<OptionToAnswer> optionToAnswers = poll.getOptions().stream()
                .map(answer -> new OptionToAnswer(answer, 0))
                .collect(toList());
        return new ApiPoll(poll.getId(), poll.getQuestion(),optionToAnswers, poll.getCreatedAt(), poll.getActiveFrom(), poll.getActiveTill(), poll.getCreatedBy());
    }

    public static ApiPoll from(RedisPoll poll, List<Integer> answers) {
        List<OptionToAnswer> optionToAnswers = IntStream.rangeClosed(0, poll.getOptions().size()-1).boxed()
                .map(x -> new OptionToAnswer(poll.getOptions().get(x), answers.get(x)))
                .toList();
        System.out.println("jjjjjjjjjjjjjjjjjj"+poll.getCreatedBy());
        return new ApiPoll(poll.getId(), poll.getQuestion(),optionToAnswers, poll.getCreatedAt(), poll.getActiveFrom(), poll.getActiveTill(), poll.getCreatedBy());
    }

    public RedisPoll toRedisPoll() {
        List<String> options = this.getAnswers().stream().map(OptionToAnswer::getAnswer).toList();
        return new RedisPoll(this.getId(), this.getQuestion(), options, this.getCreatedAt(), this.getActiveFrom(), this.getActiveTill() ,this.getCreatedBy());
    }

    public boolean checkIfStarted() {
        return Instant.now().isAfter(Instant.ofEpochMilli(this.getActiveFrom()));

    }

    public boolean isActivePoll() {
        return Instant.now().isAfter(Instant.ofEpochMilli(this.getActiveFrom()))
                && Instant.now().isBefore(Instant.ofEpochMilli(this.getActiveTill()));
    }

}

