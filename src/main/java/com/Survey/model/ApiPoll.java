package com.Survey.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static java.util.stream.Collectors.toList;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class ApiPoll {

    private String id;

    private String question;

    private List<String> options;

    private Long createdAt;

    private Long activeFrom;

    private Long activeTill;

    private List<OptionToAnswer> answers;

    public ApiPoll(String id, String question, List<String> options, Long createdAt, Long activeFrom, Long activeTill) {
        this.id = id;
        this.question = question;
        this.options = options;
        this.createdAt = createdAt;
        this.activeFrom = activeFrom;
        this.activeTill = activeTill;
    }

    public ApiPoll(String id, String question, Long createdAt, Long activeFrom, Long activeTill, List<OptionToAnswer> answers) {
        this.id = id;
        this.question = question;
        this.createdAt = createdAt;
        this.activeFrom = activeFrom;
        this.activeTill = activeTill;
        this.answers = answers;
    }

    public static ApiPoll from(RedisPoll poll) {
        List<OptionToAnswer> collect = poll.getOptions().stream()
                .map(answer -> new OptionToAnswer(answer, 0))
                .collect(toList());
        return new ApiPoll(poll.getId(), poll.getQuestion(), poll.getCreatedAt(), poll.getActiveFrom(), poll.getActiveTill(), collect);
    }

    public static ApiPoll from(RedisPoll poll, List<Integer> answers) {

        System.out.println("kkkkkkkkkkkkkkkkkk"+poll);
        System.out.println("kkkkkkkkkkkkkkkkkk"+answers);
        List<OptionToAnswer> optionToAnswers = IntStream.rangeClosed(0, poll.getOptions().size()-1).boxed()
                .map(x ->{
//                    if(answers.size()>=x){
//                        new OptionToAnswer(poll.getOptions().get(x), 0);
//                    }else {
//                         new OptionToAnswer(poll.getOptions().get(x), answers.get(x));
//                    }
                   return new OptionToAnswer(poll.getOptions().get(x), 0);
                })
                .toList();
//        List<OptionToAnswer> optionToAnswers = poll.getOptions().stream().map(option -> new OptionToAnswer(option, null)).collect(Collectors.toList());
//        for (int i = 0; i < answers.size(); i++) {
//            optionToAnswers.get(i).setCounter(answers.get(i));
//        }
        return new ApiPoll(poll.getId(), poll.getQuestion(), poll.getCreatedAt(), poll.getActiveFrom(), poll.getActiveTill(), optionToAnswers);
    }

    public RedisPoll toRedisPoll() {
        return new RedisPoll(this.getId(), this.getQuestion(), this.getOptions(), this.getCreatedAt(), this.getActiveFrom(), this.getActiveTill());
    }

    public boolean checkIfStarted() {
        return Instant.now().isAfter(Instant.ofEpochMilli(this.getActiveFrom()));

    }

    public boolean isActivePoll() {
        return Instant.now().isAfter(Instant.ofEpochMilli(this.getActiveFrom()))
                && Instant.now().isBefore(Instant.ofEpochMilli(this.getActiveTill()));
    }

}

