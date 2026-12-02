package cz.vis.dao.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ReviewDataModel {

    private int id;
    private UserDataModel user;
    private int gameId;
    private int rating;
    private String reviewText;
    private LocalDateTime createdAt;
    private String title;
    private Integer hoursPlayed;
    private boolean containsSpoilers;
    private LocalDateTime updatedAt;
}
