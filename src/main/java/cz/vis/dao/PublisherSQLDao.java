package cz.vis.dao;

import cz.vis.dao.mapper.PublisherSQLMapper;
import cz.vis.dao.model.PublisherDataModel;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class PublisherSQLDao implements IPublisherDao {

    private final Connection connection;

    public PublisherSQLDao(Connection connection) {
        this.connection = connection;
    }

    @Override
    public List<PublisherDataModel> getAllPublishers() {

        List<PublisherDataModel> items = new ArrayList<>();
        String sql = "SELECT * FROM publisher ORDER BY name";

        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {

            while (resultSet.next()) {
                items.add(PublisherSQLMapper.map(resultSet));
            }

        } catch (SQLException e) {
            throw new IllegalStateException("Unable to load publishers.", e);
        }

        return items;
    }

    @Override
    public PublisherDataModel getPublisherById(int id) {

        String sql = "SELECT * FROM publisher WHERE id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return PublisherSQLMapper.map(resultSet);
                }
                return null;
            }

        } catch (SQLException e) {
            throw new IllegalStateException("Unable to load publisher.", e);
        }
    }
}
