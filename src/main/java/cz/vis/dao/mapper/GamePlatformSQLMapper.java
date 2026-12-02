package cz.vis.dao.mapper;

import cz.vis.dao.model.GamePlatformDataModel;
import cz.vis.dao.model.PlatformDataModel;
import java.time.LocalDate;
import java.sql.ResultSet;
import java.sql.SQLException;

public class GamePlatformSQLMapper {

    private GamePlatformSQLMapper() {
    }

    public static GamePlatformDataModel map(ResultSet resultSet, PlatformDataModel platform) throws SQLException {
        return new GamePlatformDataModel(
                platform,
                resultSet.getObject("game_release_date", LocalDate.class),
                resultSet.getBoolean("crossplay_supported")
        );
    }
}
