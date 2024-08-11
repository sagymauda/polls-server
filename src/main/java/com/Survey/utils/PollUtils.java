package com.Survey.utils;

import com.Survey.model.ApiPoll;
import com.Survey.model.RedisPoll;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class PollUtils {

    public ApiPoll createApiPoll(RedisPoll poll , List<Integer> answers ){

        return  new ApiPoll(poll.getQuestion(), poll.getOptions(), poll.getCreatedAt(), poll.getActiveFrom(), poll.getActiveTill(), answers);
    }


}
