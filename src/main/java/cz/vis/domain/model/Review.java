package cz.vis.domain.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Review {

    private int id;
    private User user;
    private int gameId;
    private int rating;
    private String reviewText;
    private LocalDateTime createdAt;
    private String title;
    private Integer hoursPlayed;
    private boolean containsSpoilers;
    private LocalDateTime updatedAt;
}
