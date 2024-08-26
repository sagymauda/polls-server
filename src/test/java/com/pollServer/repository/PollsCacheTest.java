package com.pollServer.repository;

import com.pollServer.ApiPollTestUtils;
import com.pollServer.model.ApiPoll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.util.HashMap;
import static org.assertj.core.api.Assertions.assertThat;


class PollsCacheTest {

    @MockBean
    private PollRepo pollRepo;


    ApiPollTestUtils utils = ApiPollTestUtils.getInstance();
    private final HashMap<String, ApiPoll> polls = new HashMap<>();


    @Test
    void getAllCachePolls() {
        polls.put(utils.buildPolls().getFirst().getId(),utils.buildPolls().getFirst());
        polls.put(utils.buildPolls().getLast().getId(),utils.buildPolls().getLast());

        assertThat(polls.size()==2).isTrue();

    }

    @Test
    void getCachePoll() {
        polls.put(utils.buildPolls().get(1).getId(),utils.buildPolls().get(1));
        assertThat(polls.size()==1).isTrue();
    }

}