package com.pollServer;

import com.pollServer.model.ApiPoll;
import com.pollServer.model.OptionToAnswer;
import com.pollServer.model.RedisPoll;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;


public final class ApiPollTestUtils {

    private ApiPollTestUtils() {
    }


    public static List<RedisPoll> buildRedisPolls() {

        var redisPoll1 = new RedisPoll("1", "im on the edge of glory",
                List.of("yes", "sure", "maybe"),
                Instant.now().minus(1L, ChronoUnit.HOURS).toEpochMilli()
                , Instant.now().minus(1L, ChronoUnit.HOURS).toEpochMilli()
                , Instant.now().plus(1L, ChronoUnit.HOURS).toEpochMilli(), "user");

        var redisPoll2 = new RedisPoll("2", "i close my eyes only for a moment and th moment gone",
                List.of("yes", "sure", "maybe"),
                Instant.now().minus(1L, ChronoUnit.HOURS).toEpochMilli()
                , Instant.now().minus(1L, ChronoUnit.HOURS).toEpochMilli()
                , Instant.now().plus(1L, ChronoUnit.HOURS).toEpochMilli(), "User");

        var redisPoll3 = new RedisPoll("3", "put some suger on me in the name of love",
                List.of("yes", "sure", "maybe"),
                Instant.now().minus(1L, ChronoUnit.HOURS).toEpochMilli()
                , Instant.now().minus(1L, ChronoUnit.HOURS).toEpochMilli()
                , Instant.now().plus(1L, ChronoUnit.HOURS).toEpochMilli(), "user");

        return List.of(redisPoll1, redisPoll2, redisPoll3);
    }

    public static List<ApiPoll> buildPolls() {
        var apiPoll1 = new ApiPoll(null, "good poll",
                List.of(new OptionToAnswer("yes", 0),
                        new OptionToAnswer("no", 0),
                        new OptionToAnswer("maybe", 0)),
                Instant.now().minus(1L, ChronoUnit.HOURS).toEpochMilli(),
                Instant.now().minus(1L, ChronoUnit.HOURS).toEpochMilli(),
                Instant.now().plus(1L, ChronoUnit.HOURS).toEpochMilli(), "sagi@gmail.com");
        var apiPoll2 = new ApiPoll(null, "good poll2",
                List.of(new OptionToAnswer("yes", 0),
                        new OptionToAnswer("no", 0),
                        new OptionToAnswer("maybe", 0)),
                Instant.now().minus(1, ChronoUnit.HOURS).toEpochMilli(),
                Instant.now().minus(1, ChronoUnit.HOURS).toEpochMilli(),
                Instant.now().plus(1L, ChronoUnit.HOURS).toEpochMilli(), "sagi@gmail.com");

        var apiPoll3 = new ApiPoll(null, "not created yet poll",
                List.of(new OptionToAnswer("yes", 0),
                        new OptionToAnswer("no", 0),
                        new OptionToAnswer("maybe", 0))
                , Instant.now().minus(1,
                ChronoUnit.HOURS).toEpochMilli(),
                Instant.now().plus(5, ChronoUnit.DAYS).toEpochMilli(),
                Instant.now().plus(3, ChronoUnit.DAYS).toEpochMilli(), "sagi@gmail.com");
        var apiPoll4 = new ApiPoll(null, "not active poll",
                List.of(new OptionToAnswer("yes", 0),
                        new OptionToAnswer("no", 0),
                        new OptionToAnswer("maybe", 0)),
                Instant.now().toEpochMilli(),
                Instant.now().minus(2, ChronoUnit.HOURS).toEpochMilli(),
                Instant.now().minus(1, ChronoUnit.HOURS).toEpochMilli(), "sagi@gmail.com");

        return List.of(apiPoll1, apiPoll2, apiPoll3, apiPoll4);
    }
}
