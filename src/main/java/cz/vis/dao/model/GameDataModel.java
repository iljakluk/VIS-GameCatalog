package cz.vis.dao.model;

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
public class GameDataModel {

    private int id;
    private String title;
    private String description;
    private LocalDate releaseDate;
    private DeveloperDataModel developer;
    private PublisherDataModel publisher;
    private Integer ageRating;
    private String gameMode;
    private String coverUrl;
    private String websiteUrl;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<GenreDataModel> genres = new ArrayList<>();
    private List<GamePlatformDataModel> platforms = new ArrayList<>();
}
