package cz.vis.dao;

import cz.vis.dao.mapper.GameSQLMapper;
import cz.vis.dao.mapper.GenreSQLMapper;
import cz.vis.dao.model.DeveloperDataModel;
import cz.vis.dao.model.GameDataModel;
import cz.vis.dao.model.GamePlatformDataModel;
import cz.vis.dao.model.GenreDataModel;
import cz.vis.dao.model.PublisherDataModel;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class GameSQLDao implements IGameDao {

    private final Connection connection;
    private final IDeveloperDao developerDao;
    private final IPublisherDao publisherDao;
    private final IGamePlatformDao gamePlatformDao;

    public GameSQLDao(Connection connection) {
        this.connection = connection;
        developerDao = new DeveloperSQLDao(connection);
        publisherDao = new PublisherSQLDao(connection);
        gamePlatformDao = new GamePlatformSQLDao(connection);
    }

    @Override
    public List<GameDataModel> getAllGames() {

        List<Integer> ids = new ArrayList<>();
        List<GameDataModel> games = new ArrayList<>();
        String sql = "SELECT id FROM game ORDER BY title, id";

        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {

            while (resultSet.next()) {
                ids.add(resultSet.getInt("id"));
            }

        } catch (SQLException e) {
            throw new IllegalStateException("Unable to load games.", e);
        }

        for (int id : ids) {
            GameDataModel game = getGameById(id);
            if (game != null) {
                games.add(game);
            }
        }

        return games;
    }

    @Override
    public GameDataModel getGameById(int id) {

        String sql = "SELECT * FROM game WHERE id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    DeveloperDataModel developer = developerDao.getDeveloperById(resultSet.getInt("developer_id"));
                    PublisherDataModel publisher = publisherDao.getPublisherById(resultSet.getInt("publisher_id"));
                    List<GenreDataModel> genres = getGenresByGameId(id);
                    List<GamePlatformDataModel> platforms = gamePlatformDao.getPlatformsByGameId(id);

                    return GameSQLMapper.map(resultSet, developer, publisher, genres, platforms);
                }

                return null;
            }

        } catch (SQLException e) {
            throw new IllegalStateException("Unable to load game.", e);
        }
    }

    private List<GenreDataModel> getGenresByGameId(int gameId) throws SQLException {

        List<GenreDataModel> genres = new ArrayList<>();

        String sql = """
                SELECT ge.*
                FROM game_genre gg
                JOIN genre ge ON gg.genre_id = ge.id
                WHERE gg.game_id = ?
                ORDER BY ge.name
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, gameId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    genres.add(GenreSQLMapper.map(resultSet));
                }
            }
        }

        return genres;
    }

    @Override
    public int createGame(GameDataModel game) {

        String sql = """
                INSERT INTO game (title, description, release_date, developer_id,
                                  publisher_id, age_rating, game_mode, cover_url, website_url)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            requireTransaction();
            setGameValues(statement, game);
            statement.executeUpdate();

            int id;
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new IllegalStateException("Game ID was not generated.");
                }
                id = keys.getInt(1);
            }

            insertRelations(id, game);
            game.setId(id);
            return id;

        } catch (SQLException e) {
            throw new IllegalStateException("Unable to create game.", e);
        }
    }

    @Override
    public void updateGame(GameDataModel game) {

        String sql = """
                UPDATE game
                SET title = ?, description = ?, release_date = ?, developer_id = ?,
                    publisher_id = ?, age_rating = ?, game_mode = ?, cover_url = ?,
                    website_url = ?, updated_at = CURRENT_TIMESTAMP
                WHERE id = ?
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            requireTransaction();
            setGameValues(statement, game);
            statement.setInt(10, game.getId());

            if (statement.executeUpdate() == 0) {
                throw new IllegalStateException("Game not found.");
            }

            deleteRelations(game.getId());
            insertRelations(game.getId(), game);

        } catch (SQLException e) {
            throw new IllegalStateException("Unable to update game.", e);
        }
    }

    private void setGameValues(PreparedStatement statement, GameDataModel game) throws SQLException {

        statement.setString(1, game.getTitle());
        statement.setString(2, game.getDescription());
        statement.setObject(3, game.getReleaseDate());
        statement.setInt(4, game.getDeveloper().getId());
        statement.setInt(5, game.getPublisher().getId());
        statement.setObject(6, game.getAgeRating(), Types.INTEGER);
        statement.setString(7, game.getGameMode());
        statement.setString(8, game.getCoverUrl());
        statement.setString(9, game.getWebsiteUrl());
    }

    private void insertRelations(int gameId, GameDataModel game) throws SQLException {

        String sql = "INSERT INTO game_genre (game_id, genre_id) VALUES (?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, gameId);

            for (GenreDataModel genre : game.getGenres()) {
                statement.setInt(2, genre.getId());
                statement.executeUpdate();
            }
        }

        for (GamePlatformDataModel platform : game.getPlatforms()) {
            gamePlatformDao.createGamePlatform(gameId, platform);
        }
    }

    private void deleteRelations(int gameId) throws SQLException {

        String sql = "DELETE FROM game_genre WHERE game_id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, gameId);
            statement.executeUpdate();
        }

        gamePlatformDao.deletePlatformsByGameId(gameId);
    }

    private void requireTransaction() throws SQLException {
        if (connection.getAutoCommit()) {
            throw new IllegalStateException("Game creation and update require a transaction.");
        }
    }

    @Override
    public void deleteGame(int id) {

        String sql = "DELETE FROM game WHERE id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Unable to delete game.", e);
        }
    }
}
