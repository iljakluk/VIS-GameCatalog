package cz.vis.dao;

import cz.vis.dao.mapper.UserSQLMapper;
import cz.vis.dao.model.UserDataModel;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserSQLDao implements IUserDao {

    private final Connection connection;

    public UserSQLDao(Connection connection) {
        this.connection = connection;
    }

    @Override
    public UserDataModel getUserById(int id) {
        return loadUser("SELECT * FROM app_user WHERE id = ?", id);
    }

    @Override
    public UserDataModel getUserByUsername(String username) {
        return loadUser("SELECT * FROM app_user WHERE username = ?", username);
    }

    private UserDataModel loadUser(String sql, Object value) {

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setObject(1, value);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return UserSQLMapper.map(resultSet);
                }
                return null;
            }

        } catch (SQLException e) {
            throw new IllegalStateException("Unable to load user.", e);
        }
    }
}
