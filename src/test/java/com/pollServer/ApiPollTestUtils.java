package com.pollServer;

import com.pollServer.model.ApiPoll;
import com.pollServer.model.OptionToAnswer;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;


public class ApiPollTestUtils {

    public List<ApiPoll> buildPolls() {
        return List.of(

                new ApiPoll("1", "good poll ",
                        List.of(new OptionToAnswer("yes", 0),
                                new OptionToAnswer("no", 0),
                                new OptionToAnswer("maybe", 0)),
                        Instant.now().minus(1L, ChronoUnit.HOURS).toEpochMilli(),
                        Instant.now().minus(1L, ChronoUnit.HOURS).toEpochMilli(),
                        Instant.now().plus(1L, ChronoUnit.HOURS).toEpochMilli()),

                new ApiPoll("2", "good poll 2 ",
                        List.of(new OptionToAnswer("yes", 0),
                                new OptionToAnswer("no", 0),
                                new OptionToAnswer("maybe", 0)),
                        Instant.now().minus(1, ChronoUnit.HOURS).toEpochMilli(),
                        Instant.now().minus(1, ChronoUnit.HOURS).toEpochMilli(),
                        Instant.now().plus(1L, ChronoUnit.HOURS).toEpochMilli()),

                new ApiPoll("3", "poll not started yet",
                        List.of(new OptionToAnswer("yes", 0),
                                new OptionToAnswer("no", 0),
                                new OptionToAnswer("maybe", 0))
                        , Instant.now().minus(1,
                        ChronoUnit.HOURS).toEpochMilli(),
                        Instant.now().plus(5, ChronoUnit.DAYS).toEpochMilli(),
                        Instant.now().plus(3, ChronoUnit.DAYS).toEpochMilli()),

                new ApiPoll("4", "fail poll",
                        List.of(new OptionToAnswer("yes", 0),
                                new OptionToAnswer("no", 0),
                                new OptionToAnswer("maybe", 0)),
                        Instant.now().minus(1, ChronoUnit.HOURS).toEpochMilli(),
                        Instant.now().plus(10, ChronoUnit.HOURS).toEpochMilli(),
                        Instant.now().plus(1, ChronoUnit.HOURS).toEpochMilli())
        );
    }
}
