package cz.vis.dao;

import cz.vis.dao.mapper.DeveloperSQLMapper;
import cz.vis.dao.model.DeveloperDataModel;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class DeveloperSQLDao implements IDeveloperDao {

    private final Connection connection;

    public DeveloperSQLDao(Connection connection) {
        this.connection = connection;
    }

    @Override
    public List<DeveloperDataModel> getAllDevelopers() {

        List<DeveloperDataModel> items = new ArrayList<>();
        String sql = "SELECT * FROM developer ORDER BY name";

        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {

            while (resultSet.next()) {
                items.add(DeveloperSQLMapper.map(resultSet));
            }

        } catch (SQLException e) {
            throw new IllegalStateException("Unable to load developers.", e);
        }

        return items;
    }

    @Override
    public DeveloperDataModel getDeveloperById(int id) {

        String sql = "SELECT * FROM developer WHERE id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return DeveloperSQLMapper.map(resultSet);
                }
                return null;
            }

        } catch (SQLException e) {
            throw new IllegalStateException("Unable to load developer.", e);
        }
    }
}
