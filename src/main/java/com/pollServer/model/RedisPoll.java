package com.pollServer.model;

import lombok.*;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RedisPoll {

    private String id;

    private String question;

    private List<String> options;

    private Long createdAt;

    private Long activeFrom;

    private Long activeTill;

    private  String createdBy;

    public RedisPoll(String question, List<String> options, Long createdAt, Long activeFrom, Long activeTill,String createdBy) {
        this.question = question;
        this.options = options;
        this.createdAt = createdAt;
        this.activeFrom = activeFrom;
        this.activeTill = activeTill;
        this.createdBy = createdBy;
    }
}
