package com.Survey.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class ApiPoll {

    private String question;

    private Integer createdAt;

    private Integer activeFrom;

    private Integer activeTill;

    private List<OptionToAnswer> answers;

    public static ApiPoll from(RedisPoll poll, List<Integer> answers) {
        List<OptionToAnswer> answersAndNumbers = new ArrayList<>();
        answers.forEach(i -> answersAndNumbers.add(new OptionToAnswer(poll.getOptions().get(i), answers.get(i))));
        return new ApiPoll(poll.getQuestion(), poll.getCreatedAt(), poll.getActiveFrom(), poll.getActiveTill(), answersAndNumbers);
    }

    public static boolean checkIfStarted(ApiPoll apiPoll) {
        return Instant.now().isBefore(Instant.ofEpochMilli(apiPoll.getActiveFrom()));

    }

    public static boolean isActivePoll(RedisPoll poll) {
        return Instant.now().isAfter(Instant.ofEpochMilli(poll.getActiveFrom()))
                || Instant.now().isBefore(Instant.ofEpochMilli(poll.getActiveTill()));
    }


}

