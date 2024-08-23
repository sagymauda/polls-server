package com.pollServer.repository;

import com.pollServer.model.ApiPoll;
import com.pollServer.model.OptionToAnswer;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PollsCacheTest {

    ApiPoll poll = new ApiPoll("id","is sagi a god",  Instant.now().minus(1,
            ChronoUnit.HOURS).toEpochMilli(),
            Instant.now().minus(1, ChronoUnit.HOURS).toEpochMilli(),
            Instant.now().plus(1L, ChronoUnit.HOURS).toEpochMilli(),
            List.of(new OptionToAnswer("yes", 0 ),
                    new OptionToAnswer("no", 0 )));

    ApiPoll poll2 = new ApiPoll("id2","is sagi a god",  Instant.now().minus(1,
            ChronoUnit.HOURS).toEpochMilli(),
            Instant.now().plus(5, ChronoUnit.DAYS).toEpochMilli(),
            Instant.now().plus(3, ChronoUnit.DAYS).toEpochMilli(),
            List.of(new OptionToAnswer("yes", 0 ),
                    new OptionToAnswer("no", 0 )));

    private HashMap<String, ApiPoll> polls = new HashMap<>();

    @Test
    void getAllCachePolls() {
        polls.put(poll.getId(),poll);
        polls.put(poll2.getId(),poll2);

        assertEquals(2,polls.size());
    }

    @Test
    void getCachePoll() {
        polls.put(poll.getId(),poll);
        assertEquals(poll,polls.get(poll.getId()));
    }

}