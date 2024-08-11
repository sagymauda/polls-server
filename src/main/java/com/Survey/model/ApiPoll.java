package com.Survey.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ApiPoll {

    private String question;

    private List<String> options;

    private Integer createdAt;

    private Integer activeFrom;

    private Integer activeTill;

    private List<Integer> answers;
}

