package cz.vis.dao;

import cz.vis.dao.mapper.PlatformSQLMapper;
import cz.vis.dao.model.PlatformDataModel;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class PlatformSQLDao implements IPlatformDao {

    private final Connection connection;

    public PlatformSQLDao(Connection connection) {
        this.connection = connection;
    }

    @Override
    public List<PlatformDataModel> getAllPlatforms() {

        List<PlatformDataModel> items = new ArrayList<>();
        String sql = "SELECT * FROM platform ORDER BY name";

        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {

            while (resultSet.next()) {
                items.add(PlatformSQLMapper.map(resultSet));
            }

        } catch (SQLException e) {
            throw new IllegalStateException("Unable to load platforms.", e);
        }

        return items;
    }

    @Override
    public PlatformDataModel getPlatformById(int id) {

        String sql = "SELECT * FROM platform WHERE id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return PlatformSQLMapper.map(resultSet);
                }
                return null;
            }

        } catch (SQLException e) {
            throw new IllegalStateException("Unable to load platform.", e);
        }
    }
}
