package cz.vis.dao.mapper;

import cz.vis.dao.model.DeveloperDataModel;

import java.sql.ResultSet;
import java.sql.SQLException;

public class DeveloperSQLMapper {

    private DeveloperSQLMapper() {
    }

    public static DeveloperDataModel map(ResultSet resultSet) throws SQLException {
        return new DeveloperDataModel(
                resultSet.getInt("id"),
                resultSet.getString("name"),
                resultSet.getString("description"),
                resultSet.getString("country"),
                resultSet.getObject("founded_year", Integer.class),
                resultSet.getString("website_url"),
                resultSet.getBoolean("active")
        );
    }
}
