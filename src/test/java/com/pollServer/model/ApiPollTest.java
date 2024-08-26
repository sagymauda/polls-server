package com.pollServer.model;

import com.pollServer.ApiPollTestUtils;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class ApiPollTest {

    //only check all the methods
    ApiPollTestUtils utils = ApiPollTestUtils.getInstance();

    private final ApiPoll poll = utils.buildPolls().get(1);
    private final ApiPoll notStartedPoll = utils.buildPolls().get(2);


    //add from check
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