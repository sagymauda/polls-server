package com.pollServer.model;

import com.pollServer.ApiPollTestUtils;
import org.junit.jupiter.api.Test;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ApiPollTest {

    private final List<ApiPoll> apiPolls = ApiPollTestUtils.buildPolls();
    private final ApiPoll startedPoll = apiPolls.get(1);
    private final ApiPoll notStartedPoll = apiPolls.get(2);

    RedisPoll redisPollToApiPoll = new RedisPoll("1234-33333-44444", "is that your ocean eyes", List.of("yes", "sure", "maybe"), Instant.now().minus(1L, ChronoUnit.HOURS).toEpochMilli(), Instant.now().minus(1L, ChronoUnit.HOURS).toEpochMilli(), Instant.now().plus(1L, ChronoUnit.HOURS).toEpochMilli());

    List<Integer> answers = List.of(1, 1, 1);

    //add from check
    @Test
    void checkIfStarted() {
        var isStarted = startedPoll.checkIfStarted();
        var isStarted2 = notStartedPoll.checkIfStarted();

        assertThat(isStarted).isTrue();
        assertThat(isStarted2).isFalse();

    }

    @Test
    void isActivePoll() {

        var isActive1 = startedPoll.isActivePoll();
        var isActive2 = notStartedPoll.isActivePoll();

        assertThat(isActive1).isTrue();
        assertThat(isActive2).isFalse();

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
    void testFrom() {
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