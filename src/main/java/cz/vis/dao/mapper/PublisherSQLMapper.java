package cz.vis.dao.mapper;

import cz.vis.dao.model.PublisherDataModel;

import java.sql.ResultSet;
import java.sql.SQLException;

public class PublisherSQLMapper {

    private PublisherSQLMapper() {
    }

    public static PublisherDataModel map(ResultSet resultSet) throws SQLException {
        return new PublisherDataModel(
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
