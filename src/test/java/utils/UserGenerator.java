package utils;

import stellarburgers.model.User;

import java.util.UUID;

public class UserGenerator {

    public static User getRandomUser() {
        String uniqueId = UUID.randomUUID().toString();

        return new User(
                "user-" + uniqueId + "@yandex.ru",
                "password-" + uniqueId,
                "User " + uniqueId
        );
    }
}