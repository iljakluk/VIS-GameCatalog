package cz.vis.dao;

import cz.vis.dao.mapper.PlatformSQLMapper;
import cz.vis.dao.model.PlatformDataModel;

import cz.vis.identitymap.IdentityMap;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class PlatformSQLDao implements IPlatformDao {

    private final Connection connection;
    private final IdentityMap identityMap;

    public PlatformSQLDao(Connection connection, IdentityMap identityMap) {
        this.connection = connection;
        this.identityMap = identityMap;
    }

    @Override
    public List<PlatformDataModel> getAllPlatforms() {

        List<PlatformDataModel> items = new ArrayList<>();
        String sql = "SELECT * FROM platform ORDER BY name";

        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {

            while (resultSet.next()) {
                items.add(mapPlatform(resultSet));
            }

        } catch (SQLException e) {
            throw new IllegalStateException("Unable to load platforms.", e);
        }

        return items;
    }

    @Override
    public PlatformDataModel getPlatformById(int id) {

        PlatformDataModel cached = identityMap.get(PlatformDataModel.class, id);
        if (cached != null) {
            return cached;
        }

        String sql = "SELECT * FROM platform WHERE id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapPlatform(resultSet);
                }
                return null;
            }

        } catch (SQLException e) {
            throw new IllegalStateException("Unable to load platform.", e);
        }
    }
    private PlatformDataModel mapPlatform(ResultSet resultSet) throws SQLException {

        int id = resultSet.getInt("id");
        PlatformDataModel item = identityMap.get(PlatformDataModel.class, id);

        if (item == null) {
            item = PlatformSQLMapper.map(resultSet);
            identityMap.put(PlatformDataModel.class, id, item);
        }

        return item;
    }
}
