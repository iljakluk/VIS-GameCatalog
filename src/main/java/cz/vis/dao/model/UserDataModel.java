package cz.vis.dao.model;

import lombok.Value;
import lombok.ToString;

import java.time.LocalDateTime;

@Value
public class UserDataModel {

    int id;
    String username;
    @ToString.Exclude
    String password;
    String role;
    String email;
    String displayName;
    String bio;
    LocalDateTime createdAt;
    boolean active;
}
