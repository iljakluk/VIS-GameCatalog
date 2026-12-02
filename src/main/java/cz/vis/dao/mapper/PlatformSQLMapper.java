package cz.vis.dao.mapper;

import cz.vis.dao.model.PlatformDataModel;
import java.time.LocalDate;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PlatformSQLMapper {

    private PlatformSQLMapper() {
    }

    public static PlatformDataModel map(ResultSet resultSet) throws SQLException {
        return new PlatformDataModel(
                resultSet.getInt("id"),
                resultSet.getString("name"),
                resultSet.getString("manufacturer"),
                resultSet.getObject("release_date", LocalDate.class),
                resultSet.getString("platform_type"),
                resultSet.getString("description")
        );
    }
}
