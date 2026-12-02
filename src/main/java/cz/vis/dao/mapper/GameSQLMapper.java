package cz.vis.dao.mapper;

import cz.vis.dao.model.GameDataModel;
import cz.vis.dao.model.DeveloperDataModel;
import cz.vis.dao.model.PublisherDataModel;
import cz.vis.dao.model.GenreDataModel;
import cz.vis.dao.model.GamePlatformDataModel;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.sql.ResultSet;
import java.sql.SQLException;

public class GameSQLMapper {

    private GameSQLMapper() {
    }

    public static GameDataModel map(ResultSet resultSet,
                                    DeveloperDataModel developer,
                                    PublisherDataModel publisher,
                                    List<GenreDataModel> genres,
                                    List<GamePlatformDataModel> platforms) throws SQLException {
        return new GameDataModel(
                resultSet.getInt("id"),
                resultSet.getString("title"),
                resultSet.getString("description"),
                resultSet.getObject("release_date", LocalDate.class),
                developer,
                publisher,
                resultSet.getObject("age_rating", Integer.class),
                resultSet.getString("game_mode"),
                resultSet.getString("cover_url"),
                resultSet.getString("website_url"),
                resultSet.getObject("created_at", LocalDateTime.class),
                resultSet.getObject("updated_at", LocalDateTime.class),
                genres,
                platforms
        );
    }
}
