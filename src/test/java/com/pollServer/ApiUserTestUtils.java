package com.pollServer;

import com.pollServer.model.User;
import java.util.List;

import static com.pollServer.model.Role.ADMIN;
import static com.pollServer.model.Role.USER;

public class ApiUserTestUtils {

    private ApiUserTestUtils(){};

    public static List<User> buildUsers() {
        return List.of(
                new User("user1@gmail.com" ,"1234",List.of(USER)),
                new User("user2@gmail.com","2345",List.of(USER)),
                new User("admin1@gmail.com","3456",List.of(ADMIN))
        );
    }
}
