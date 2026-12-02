package cz.vis.dao;

import cz.vis.dao.mapper.GamePlatformSQLMapper;
import cz.vis.dao.mapper.PlatformSQLMapper;
import cz.vis.dao.model.GamePlatformDataModel;
import cz.vis.dao.model.PlatformDataModel;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class GamePlatformSQLDao implements IGamePlatformDao {

    private final Connection connection;

    public GamePlatformSQLDao(Connection connection) {
        this.connection = connection;
    }

    @Override
    public List<GamePlatformDataModel> getPlatformsByGameId(int gameId) {

        List<GamePlatformDataModel> platforms = new ArrayList<>();

        String sql = """
                SELECT p.*, gp.release_date AS game_release_date, gp.crossplay_supported
                FROM game_platform gp
                JOIN platform p ON gp.platform_id = p.id
                WHERE gp.game_id = ?
                ORDER BY p.name
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, gameId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    PlatformDataModel platform = PlatformSQLMapper.map(resultSet);
                    platforms.add(GamePlatformSQLMapper.map(resultSet, platform));
                }
            }

        } catch (SQLException e) {
            throw new IllegalStateException("Unable to load game platforms.", e);
        }

        return platforms;
    }

    @Override
    public void createGamePlatform(int gameId, GamePlatformDataModel gamePlatform) {

        String sql = """
                INSERT INTO game_platform (game_id, platform_id, release_date, crossplay_supported)
                VALUES (?, ?, ?, ?)
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, gameId);
            statement.setInt(2, gamePlatform.getPlatform().getId());
            statement.setObject(3, gamePlatform.getReleaseDate());
            statement.setBoolean(4, gamePlatform.isCrossplaySupported());
            statement.executeUpdate();

        } catch (SQLException e) {
            throw new IllegalStateException("Unable to create game platform.", e);
        }
    }

    @Override
    public void deletePlatformsByGameId(int gameId) {

        String sql = "DELETE FROM game_platform WHERE game_id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, gameId);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Unable to delete game platforms.", e);
        }
    }
}
