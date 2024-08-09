package com.Survey.model;

import lombok.*;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Poll {

    private String question;

    private List<String> options;

    private Integer createdAt;

    private Integer activeFrom;

    private Integer activeTill;

}
