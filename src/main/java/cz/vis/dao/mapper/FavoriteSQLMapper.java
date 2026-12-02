package cz.vis.dao.mapper;

import cz.vis.dao.model.FavoriteDataModel;
import cz.vis.dao.model.GameDataModel;
import java.time.LocalDateTime;
import java.sql.ResultSet;
import java.sql.SQLException;

public class FavoriteSQLMapper {

    private FavoriteSQLMapper() {
    }

    public static FavoriteDataModel map(ResultSet resultSet, GameDataModel game) throws SQLException {
        return new FavoriteDataModel(
                resultSet.getInt("user_id"),
                game,
                resultSet.getObject("added_at", LocalDateTime.class),
                resultSet.getString("personal_note")
        );
    }
}
