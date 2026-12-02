package cz.vis.dao;

import cz.vis.dao.mapper.GenreSQLMapper;
import cz.vis.dao.model.GenreDataModel;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class GenreSQLDao implements IGenreDao {

    private final Connection connection;

    public GenreSQLDao(Connection connection) {
        this.connection = connection;
    }

    @Override
    public List<GenreDataModel> getAllGenres() {

        List<GenreDataModel> items = new ArrayList<>();
        String sql = "SELECT * FROM genre ORDER BY name";

        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {

            while (resultSet.next()) {
                items.add(GenreSQLMapper.map(resultSet));
            }

        } catch (SQLException e) {
            throw new IllegalStateException("Unable to load genres.", e);
        }

        return items;
    }

    @Override
    public GenreDataModel getGenreById(int id) {

        String sql = "SELECT * FROM genre WHERE id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return GenreSQLMapper.map(resultSet);
                }
                return null;
            }

        } catch (SQLException e) {
            throw new IllegalStateException("Unable to load genre.", e);
        }
    }
}
