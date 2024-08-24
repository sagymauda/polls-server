package com.pollServer.repository;

import com.pollServer.ApiPollTestUtils;
import com.pollServer.model.ApiPoll;
import org.junit.jupiter.api.Test;
import java.util.HashMap;
import static org.assertj.core.api.Assertions.assertThat;


class PollsCacheTest {

    private final ApiPollTestUtils apiPollTestUtils = new ApiPollTestUtils();
    private final HashMap<String, ApiPoll> polls = new HashMap<>();


    @Test
    void getAllCachePolls() {
        polls.put(apiPollTestUtils.buildPolls().getFirst().getId(),apiPollTestUtils.buildPolls().getFirst());
        polls.put(apiPollTestUtils.buildPolls().getLast().getId(),apiPollTestUtils.buildPolls().getLast());

        assertThat(polls.size()==2).isTrue();

    }

    @Test
    void getCachePoll() {
        polls.put(apiPollTestUtils.buildPolls().get(1).getId(),apiPollTestUtils.buildPolls().get(1));
        assertThat(polls.size()==1).isTrue();
    }

}