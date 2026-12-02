package cz.vis.domain.model;

import lombok.Value;

import java.time.LocalDateTime;

@Value
public class User {

    int id;
    String username;
    Role role;
    String email;
    String displayName;
    String bio;
    LocalDateTime createdAt;
    boolean active;
}
