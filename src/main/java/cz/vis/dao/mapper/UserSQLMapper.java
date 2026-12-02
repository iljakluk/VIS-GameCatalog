package cz.vis.dao.mapper;

import cz.vis.dao.model.UserDataModel;
import java.time.LocalDateTime;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserSQLMapper {

    private UserSQLMapper() {
    }

    public static UserDataModel map(ResultSet resultSet) throws SQLException {
        return new UserDataModel(
                resultSet.getInt("id"),
                resultSet.getString("username"),
                resultSet.getString("password_hash"),
                resultSet.getString("role"),
                resultSet.getString("email"),
                resultSet.getString("display_name"),
                resultSet.getString("bio"),
                resultSet.getObject("created_at", LocalDateTime.class),
                resultSet.getBoolean("active")
        );
    }
}
