package com.Survey.model;

import org.junit.jupiter.api.Test;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;

class ApiPollTest {

   ApiPoll poll = new ApiPoll("id","is sagi a god",  Instant.now().minus(1,
           ChronoUnit.HOURS).toEpochMilli(),
           Instant.now().minus(1, ChronoUnit.HOURS).toEpochMilli(),
           Instant.now().plus(1L, ChronoUnit.HOURS).toEpochMilli(),
           List.of(new OptionToAnswer("yes", 0 ),
           new OptionToAnswer("no", 0 )));

    ApiPoll notStartedPoll = new ApiPoll("id2","is sagi a god",  Instant.now().minus(1,
            ChronoUnit.HOURS).toEpochMilli(),
            Instant.now().plus(5, ChronoUnit.DAYS).toEpochMilli(),
            Instant.now().plus(3, ChronoUnit.DAYS).toEpochMilli(),
            List.of(new OptionToAnswer("yes", 0 ),
                    new OptionToAnswer("no", 0 )));

    @Test
    void checkIfStarted() {
        boolean isStarted =   poll.checkIfStarted();
        boolean isStarted2 =   notStartedPoll.checkIfStarted();

        assertEquals("poll has started", true, isStarted);
        assertEquals("poll has not started",false, isStarted2);

    }

    @Test
    void isActivePoll() {

        boolean isActive1 = poll.isActivePoll();
        boolean isActive2 =   notStartedPoll.isActivePoll();

        assertEquals("poll is active",true, isActive1);
        assertEquals("poll is not active",false, isActive2);

    }
}