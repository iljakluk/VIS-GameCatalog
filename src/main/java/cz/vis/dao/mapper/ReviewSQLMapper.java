package cz.vis.dao.mapper;

import cz.vis.dao.model.ReviewDataModel;
import cz.vis.dao.model.UserDataModel;
import java.time.LocalDateTime;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ReviewSQLMapper {

    private ReviewSQLMapper() {
    }

    public static ReviewDataModel map(ResultSet resultSet, UserDataModel user) throws SQLException {
        return new ReviewDataModel(
                resultSet.getInt("id"),
                user,
                resultSet.getInt("game_id"),
                resultSet.getInt("rating"),
                resultSet.getString("review_text"),
                resultSet.getObject("created_at", LocalDateTime.class),
                resultSet.getString("title"),
                resultSet.getObject("hours_played", Integer.class),
                resultSet.getBoolean("contains_spoilers"),
                resultSet.getObject("updated_at", LocalDateTime.class)
        );
    }
}
