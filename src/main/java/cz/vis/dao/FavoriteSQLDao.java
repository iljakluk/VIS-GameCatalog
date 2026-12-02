package cz.vis.dao;

import cz.vis.dao.mapper.FavoriteSQLMapper;
import cz.vis.dao.model.FavoriteDataModel;
import cz.vis.dao.model.GameDataModel;

import cz.vis.identitymap.IdentityMap;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class FavoriteSQLDao implements IFavoriteDao {

    private final Connection connection;
    private final IGameDao gameDao;

    public FavoriteSQLDao(Connection connection, IdentityMap identityMap) {
        this.connection = connection;
        gameDao = new GameSQLDao(connection, identityMap);
    }

    @Override
    public List<FavoriteDataModel> getFavoritesByUserId(int userId) {

        List<FavoriteDataModel> favorites = new ArrayList<>();
        String sql = "SELECT * FROM favorite WHERE user_id = ? ORDER BY added_at DESC, game_id";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    GameDataModel game = gameDao.getGameById(resultSet.getInt("game_id"));
                    favorites.add(FavoriteSQLMapper.map(resultSet, game));
                }
            }

        } catch (SQLException e) {
            throw new IllegalStateException("Unable to load favorites.", e);
        }

        return favorites;
    }

    @Override
    public void createFavorite(FavoriteDataModel favorite) {

        String sql = "INSERT INTO favorite (user_id, game_id, personal_note) VALUES (?, ?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, favorite.getUserId());
            statement.setInt(2, favorite.getGame().getId());
            statement.setString(3, favorite.getPersonalNote());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Unable to create favorite.", e);
        }
    }

    @Override
    public void deleteFavorite(int userId, int gameId) {

        String sql = "DELETE FROM favorite WHERE user_id = ? AND game_id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            statement.setInt(2, gameId);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Unable to delete favorite.", e);
        }
    }
}
