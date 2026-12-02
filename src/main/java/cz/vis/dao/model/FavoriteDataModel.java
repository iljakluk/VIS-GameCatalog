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
public class FavoriteDataModel {

    private int userId;
    private GameDataModel game;
    private LocalDateTime addedAt;
    private String personalNote;
}
