package cz.vis.dao;

import cz.vis.dao.mapper.DeveloperSQLMapper;
import cz.vis.dao.model.DeveloperDataModel;

import cz.vis.identitymap.IdentityMap;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class DeveloperSQLDao implements IDeveloperDao {

    private final Connection connection;
    private final IdentityMap identityMap;

    public DeveloperSQLDao(Connection connection, IdentityMap identityMap) {
        this.connection = connection;
        this.identityMap = identityMap;
    }

    @Override
    public List<DeveloperDataModel> getAllDevelopers() {

        List<DeveloperDataModel> items = new ArrayList<>();
        String sql = "SELECT * FROM developer ORDER BY name";

        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {

            while (resultSet.next()) {
                items.add(mapDeveloper(resultSet));
            }

        } catch (SQLException e) {
            throw new IllegalStateException("Unable to load developers.", e);
        }

        return items;
    }

    @Override
    public DeveloperDataModel getDeveloperById(int id) {

        DeveloperDataModel cached = identityMap.get(DeveloperDataModel.class, id);
        if (cached != null) {
            return cached;
        }

        String sql = "SELECT * FROM developer WHERE id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapDeveloper(resultSet);
                }
                return null;
            }

        } catch (SQLException e) {
            throw new IllegalStateException("Unable to load developer.", e);
        }
    }
    private DeveloperDataModel mapDeveloper(ResultSet resultSet) throws SQLException {

        int id = resultSet.getInt("id");
        DeveloperDataModel item = identityMap.get(DeveloperDataModel.class, id);

        if (item == null) {
            item = DeveloperSQLMapper.map(resultSet);
            identityMap.put(DeveloperDataModel.class, id, item);
        }

        return item;
    }
}
