package com.pollServer;

import com.pollServer.model.ApiPoll;
import com.pollServer.model.OptionToAnswer;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;


public final class ApiPollTestUtils {

    private static  ApiPollTestUtils apiPollTestUtilsInstance = null;

    public static  ApiPollTestUtils getInstance()
    {
        if (apiPollTestUtilsInstance == null)
            apiPollTestUtilsInstance = new ApiPollTestUtils();

        return apiPollTestUtilsInstance;
    }
    private  ApiPollTestUtils() {
    }

    public static List<ApiPoll> buildPolls() {
        return List.of(

                new ApiPoll(null, "good poll",
                        List.of(new OptionToAnswer("yes", 0),
                                new OptionToAnswer("no", 0),
                                new OptionToAnswer("maybe", 0)),
                        Instant.now().minus(1L, ChronoUnit.HOURS).toEpochMilli(),
                        Instant.now().minus(1L, ChronoUnit.HOURS).toEpochMilli(),
                        Instant.now().plus(1L, ChronoUnit.HOURS).toEpochMilli()),

                new ApiPoll(null, "good poll2",
                        List.of(new OptionToAnswer("yes", 0),
                                new OptionToAnswer("no", 0),
                                new OptionToAnswer("maybe", 0)),
                        Instant.now().minus(1, ChronoUnit.HOURS).toEpochMilli(),
                        Instant.now().minus(1, ChronoUnit.HOURS).toEpochMilli(),
                        Instant.now().plus(1L, ChronoUnit.HOURS).toEpochMilli()),

                new ApiPoll(null, "not created yet poll",
                        List.of(new OptionToAnswer("yes", 0),
                                new OptionToAnswer("no", 0),
                                new OptionToAnswer("maybe", 0))
                        , Instant.now().minus(1,
                        ChronoUnit.HOURS).toEpochMilli(),
                        Instant.now().plus(5, ChronoUnit.DAYS).toEpochMilli(),
                        Instant.now().plus(3, ChronoUnit.DAYS).toEpochMilli()),

                new ApiPoll(null, "not active poll",
                        List.of(new OptionToAnswer("yes", 0),
                                new OptionToAnswer("no", 0),
                                new OptionToAnswer("maybe", 0)),
                        Instant.now().minus(1, ChronoUnit.HOURS).toEpochMilli(),
                        Instant.now().plus(10, ChronoUnit.HOURS).toEpochMilli(),
                        Instant.now().plus(1, ChronoUnit.HOURS).toEpochMilli())
        );
    }
}
