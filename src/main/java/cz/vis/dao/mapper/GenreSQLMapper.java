package cz.vis.dao.mapper;

import cz.vis.dao.model.GenreDataModel;

import java.sql.ResultSet;
import java.sql.SQLException;

public class GenreSQLMapper {

    private GenreSQLMapper() {
    }

    public static GenreDataModel map(ResultSet resultSet) throws SQLException {
        return new GenreDataModel(
                resultSet.getInt("id"),
                resultSet.getString("name"),
                resultSet.getString("description")
        );
    }
}
