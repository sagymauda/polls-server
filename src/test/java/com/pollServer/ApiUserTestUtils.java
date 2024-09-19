package com.pollServer;

import com.pollServer.model.User;
import java.util.List;

public class ApiUserTestUtils {

    private ApiUserTestUtils(){};

    public static List<User> buildUsers() {
        return List.of(
                new User("sagiTest@gmail.com" ,"1234",List.of("USER")),

                new User("sahahfTest@gmail.com","1234",List.of("USER")),
                new User("galTest@gmail.com","1234",List.of("ADMIN"))
        );
    }
}
