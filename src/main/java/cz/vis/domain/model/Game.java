package cz.vis.domain.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Game {

    private int id;
    private String title;
    private String description;
    private LocalDate releaseDate;
    private Developer developer;
    private Publisher publisher;
    private Integer ageRating;
    private GameMode gameMode;
    private String coverUrl;
    private String websiteUrl;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<Genre> genres = new ArrayList<>();
    private List<GamePlatform> platforms = new ArrayList<>();

    @Override
    public String toString() {
        return title;
    }
}
