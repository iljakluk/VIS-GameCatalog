package cz.vis.dao;

import cz.vis.dao.mapper.GenreSQLMapper;
import cz.vis.dao.model.GenreDataModel;

import cz.vis.identitymap.IdentityMap;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class GenreSQLDao implements IGenreDao {

    private final Connection connection;
    private final IdentityMap identityMap;

    public GenreSQLDao(Connection connection, IdentityMap identityMap) {
        this.connection = connection;
        this.identityMap = identityMap;
    }

    @Override
    public List<GenreDataModel> getAllGenres() {

        List<GenreDataModel> items = new ArrayList<>();
        String sql = "SELECT * FROM genre ORDER BY name";

        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {

            while (resultSet.next()) {
                items.add(mapGenre(resultSet));
            }

        } catch (SQLException e) {
            throw new IllegalStateException("Unable to load genres.", e);
        }

        return items;
    }

    @Override
    public GenreDataModel getGenreById(int id) {

        GenreDataModel cached = identityMap.get(GenreDataModel.class, id);
        if (cached != null) {
            return cached;
        }

        String sql = "SELECT * FROM genre WHERE id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapGenre(resultSet);
                }
                return null;
            }

        } catch (SQLException e) {
            throw new IllegalStateException("Unable to load genre.", e);
        }
    }
    private GenreDataModel mapGenre(ResultSet resultSet) throws SQLException {

        int id = resultSet.getInt("id");
        GenreDataModel item = identityMap.get(GenreDataModel.class, id);

        if (item == null) {
            item = GenreSQLMapper.map(resultSet);
            identityMap.put(GenreDataModel.class, id, item);
        }

        return item;
    }
}
