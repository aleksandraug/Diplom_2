package model;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserUpdateRequest {

    private String email;
    private String password;
    private String name;

    public UserUpdateRequest(String email, String password, String name) {
        this.email = email;
        this.password = password;
        this.name = name;
    }

    public UserUpdateRequest() {
    }

    public static UserUpdateRequest withEmail(String email) {
        return new UserUpdateRequest(email, null, null);
    }

    public static UserUpdateRequest withPassword(String password) {
        return new UserUpdateRequest(null, password, null);
    }

    public static UserUpdateRequest withName(String name) {
        return new UserUpdateRequest(null, null, name);
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public String getName() {
        return name;
    }
}