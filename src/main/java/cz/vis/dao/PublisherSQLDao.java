package cz.vis.dao;

import cz.vis.dao.mapper.PublisherSQLMapper;
import cz.vis.dao.model.PublisherDataModel;

import cz.vis.identitymap.IdentityMap;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class PublisherSQLDao implements IPublisherDao {

    private final Connection connection;
    private final IdentityMap identityMap;

    public PublisherSQLDao(Connection connection, IdentityMap identityMap) {
        this.connection = connection;
        this.identityMap = identityMap;
    }

    @Override
    public List<PublisherDataModel> getAllPublishers() {

        List<PublisherDataModel> items = new ArrayList<>();
        String sql = "SELECT * FROM publisher ORDER BY name";

        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {

            while (resultSet.next()) {
                items.add(mapPublisher(resultSet));
            }

        } catch (SQLException e) {
            throw new IllegalStateException("Unable to load publishers.", e);
        }

        return items;
    }

    @Override
    public PublisherDataModel getPublisherById(int id) {

        PublisherDataModel cached = identityMap.get(PublisherDataModel.class, id);
        if (cached != null) {
            return cached;
        }

        String sql = "SELECT * FROM publisher WHERE id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapPublisher(resultSet);
                }
                return null;
            }

        } catch (SQLException e) {
            throw new IllegalStateException("Unable to load publisher.", e);
        }
    }
    private PublisherDataModel mapPublisher(ResultSet resultSet) throws SQLException {

        int id = resultSet.getInt("id");
        PublisherDataModel item = identityMap.get(PublisherDataModel.class, id);

        if (item == null) {
            item = PublisherSQLMapper.map(resultSet);
            identityMap.put(PublisherDataModel.class, id, item);
        }

        return item;
    }
}
