package com.Survey.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class ApiPoll {

    private String question;

    private List<String> options;

    private Integer createdAt;

    private Integer activeFrom;

    private Integer activeTill;

    private List<OptionToAnswer> answers;

    public static ApiPoll from(RedisPoll poll ,List<Integer>answers){
        List<OptionToAnswer> answersAndNumbers = new ArrayList<>();
        for (int i = 0; i < answers.size(); i++) {
            answersAndNumbers.add(new OptionToAnswer(poll.getOptions().get(i),answers.get(i)));
        }
        return new ApiPoll(poll.getQuestion(), poll.getOptions(), poll.getCreatedAt(), poll.getActiveFrom(), poll.getActiveTill(),answersAndNumbers);
    }


}

