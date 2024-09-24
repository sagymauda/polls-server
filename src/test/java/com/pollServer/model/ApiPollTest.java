package com.pollServer.model;

import com.pollServer.ApiPollTestUtils;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;

class ApiPollTest {

    private final List<ApiPoll> apiPolls = ApiPollTestUtils.buildPolls();
    private final ApiPoll startedPoll = apiPolls.get(1);
    private final ApiPoll notActivePoll = apiPolls.getLast();

    private final RedisPoll redisPollToApiPoll = ApiPollTestUtils.buildRedisPolls().get(0);


    @Test
    void checkIfStarted() {
        var isStarted = startedPoll.checkIfStarted();
        assertThat(isStarted).isTrue();
    }

    @Test
    void isActivePoll() {
        var isActive1 = startedPoll.isActivePoll();
        assertThat(isActive1).isTrue();

    }

    @Test
    void isNotActivePoll() {
        var isActive1 = notActivePoll.isActivePoll();
        assertThat(isActive1).isFalse();

    }

    @Test
    void isActiveTillSuccess() {
        boolean before = Instant.now().isBefore(Instant.ofEpochMilli(notActivePoll.getActiveTill()));
        assertThat(before).isFalse();

    }
    @Test
    void isActiveTillFails() {
        boolean before = Instant.now().isAfter(Instant.ofEpochMilli(notActivePoll.getActiveTill()));
        assertThat(before).isTrue();

    }


    @Test
    void from() {
        var from = ApiPoll.from(redisPollToApiPoll);
        assertThat(from.getId()).isEqualTo(redisPollToApiPoll.getId());
        assertThat(from.getQuestion()).isEqualTo(redisPollToApiPoll.getQuestion());
        assertThat(from.getCreatedAt()).isEqualTo(redisPollToApiPoll.getCreatedAt());
        assertThat(from.getActiveFrom()).isEqualTo(redisPollToApiPoll.getActiveFrom());
        assertThat(from.getActiveTill()).isEqualTo(redisPollToApiPoll.getActiveTill());
        for (int i = 0; i < from.getAnswers().size(); i++) {
            assertThat(from.getAnswers().get(i).getAnswer()).isEqualTo(redisPollToApiPoll.getOptions().get(i));
        }
    }

    @Test
    void testFromWithAnswers() {
        List<Integer> answers = List.of(1, 1, 1);
        var from = ApiPoll.from(redisPollToApiPoll, answers);
        assertThat(from.getId()).isEqualTo(redisPollToApiPoll.getId());
        assertThat(from.getCreatedAt()).isEqualTo(redisPollToApiPoll.getCreatedAt());
        assertThat(from.getActiveFrom()).isEqualTo(redisPollToApiPoll.getActiveFrom());
        assertThat(from.getActiveTill()).isEqualTo(redisPollToApiPoll.getActiveTill());
        for (int i = 0; i < from.getAnswers().size(); i++) {
            assertThat(from.getAnswers().get(i).getCounter()).isEqualTo(answers.get(i));
        }
    }

    @Test
    void toRedisPoll() {
        var redisPoll = startedPoll.toRedisPoll();
        assertThat(redisPoll.getId()).isEqualTo(startedPoll.getId());
        assertThat(redisPoll.getQuestion()).isEqualTo(startedPoll.getQuestion());
        assertThat(redisPoll.getCreatedAt()).isEqualTo(startedPoll.getCreatedAt());
        assertThat(redisPoll.getActiveFrom()).isEqualTo(startedPoll.getActiveFrom());
        assertThat(redisPoll.getActiveTill()).isEqualTo(startedPoll.getActiveTill());
        for (int i = 0; i < redisPoll.getOptions().size(); i++) {
            assertThat(redisPoll.getOptions().get(i)).isEqualTo(startedPoll.getAnswers().get(i).getAnswer());
        }
    }
}