package com.pollServer.model;

import com.pollServer.ApiPollTestUtils;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class ApiPollTest {

    private final ApiPollTestUtils apiPollTestUtils = new ApiPollTestUtils();

    private final ApiPoll poll = apiPollTestUtils.buildPolls().get(1);
    private final ApiPoll notStartedPoll = apiPollTestUtils.buildPolls().get(2);


    @Test
    void checkIfStarted() {
        boolean isStarted =   poll.checkIfStarted();
        boolean isStarted2 =  notStartedPoll.checkIfStarted();

        assertThat(  isStarted).isTrue();
        assertThat(isStarted2).isFalse();

    }

    @Test
    void isActivePoll() {

        boolean isActive1 = poll.isActivePoll();
        boolean isActive2 =   notStartedPoll.isActivePoll();

        assertThat(  isActive1).isTrue();
        assertThat(isActive2).isFalse();

    }
}