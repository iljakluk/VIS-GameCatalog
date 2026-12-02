package cz.vis.dao;

import cz.vis.dao.mapper.UserSQLMapper;
import cz.vis.dao.model.UserDataModel;

import cz.vis.identitymap.IdentityMap;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserSQLDao implements IUserDao {

    private final Connection connection;
    private final IdentityMap identityMap;

    public UserSQLDao(Connection connection, IdentityMap identityMap) {
        this.connection = connection;
        this.identityMap = identityMap;
    }

    @Override
    public UserDataModel getUserById(int id) {
        UserDataModel cached = identityMap.get(UserDataModel.class, id);
        if (cached != null) {
            return cached;
        }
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
                    int id = resultSet.getInt("id");
                    UserDataModel user = identityMap.get(UserDataModel.class, id);
                    if (user == null) {
                        user = UserSQLMapper.map(resultSet);
                        identityMap.put(UserDataModel.class, id, user);
                    }
                    return user;
                }
                return null;
            }

        } catch (SQLException e) {
            throw new IllegalStateException("Unable to load user.", e);
        }
    }
}
