package cz.vis.dao;

import cz.vis.dao.mapper.GameSQLMapper;
import cz.vis.dao.mapper.GenreSQLMapper;
import cz.vis.dao.model.DeveloperDataModel;
import cz.vis.dao.model.GameDataModel;
import cz.vis.dao.model.GamePlatformDataModel;
import cz.vis.dao.model.GenreDataModel;
import cz.vis.dao.model.PublisherDataModel;

import cz.vis.identitymap.IdentityMap;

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
    private final IdentityMap identityMap;
    private final IDeveloperDao developerDao;
    private final IPublisherDao publisherDao;
    private final IGamePlatformDao gamePlatformDao;

    public GameSQLDao(Connection connection, IdentityMap identityMap) {
        this.connection = connection;
        this.identityMap = identityMap;
        developerDao = new DeveloperSQLDao(connection, identityMap);
        publisherDao = new PublisherSQLDao(connection, identityMap);
        gamePlatformDao = new GamePlatformSQLDao(connection, identityMap);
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

        GameDataModel game = identityMap.get(GameDataModel.class, id);
        if (game != null) {
            return game;
        }

        game = loadGameById(id);
        if (game != null) {
            identityMap.put(GameDataModel.class, id, game);
        }
        return game;
    }

    private GameDataModel loadGameById(int id) {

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
                    int id = resultSet.getInt("id");
                    GenreDataModel genre = identityMap.get(GenreDataModel.class, id);
                    if (genre == null) {
                        genre = GenreSQLMapper.map(resultSet);
                        identityMap.put(GenreDataModel.class, id, genre);
                    }
                    genres.add(genre);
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

            insertRelations(id, game.getGenres(), game.getPlatforms());
            game.setId(id);
            refreshGame(game);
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

            List<GamePlatformDataModel> platforms = new ArrayList<>(game.getPlatforms());
            deleteRelations(game.getId());
            insertRelations(game.getId(), game.getGenres(), platforms);
            refreshGame(game);

        } catch (SQLException e) {
            throw new IllegalStateException("Unable to update game.", e);
        }
    }

    private void refreshGame(GameDataModel game) {

        GameDataModel loaded = loadGameById(game.getId());

        if (loaded == null) {
            throw new IllegalStateException("Game not found.");
        }

        GameDataModel cached = identityMap.get(GameDataModel.class, game.getId());

        if (cached == null) {
            cached = game;
            identityMap.put(GameDataModel.class, game.getId(), cached);
        }

        cached.setTitle(loaded.getTitle());
        cached.setDescription(loaded.getDescription());
        cached.setReleaseDate(loaded.getReleaseDate());
        cached.setDeveloper(loaded.getDeveloper());
        cached.setPublisher(loaded.getPublisher());
        cached.setAgeRating(loaded.getAgeRating());
        cached.setGameMode(loaded.getGameMode());
        cached.setCoverUrl(loaded.getCoverUrl());
        cached.setWebsiteUrl(loaded.getWebsiteUrl());
        cached.setCreatedAt(loaded.getCreatedAt());
        cached.setUpdatedAt(loaded.getUpdatedAt());
        cached.setGenres(loaded.getGenres());
        cached.setPlatforms(loaded.getPlatforms());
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

    private void insertRelations(int gameId, List<GenreDataModel> genres, List<GamePlatformDataModel> platforms) throws SQLException {

        String sql = "INSERT INTO game_genre (game_id, genre_id) VALUES (?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, gameId);

            for (GenreDataModel genre : genres) {
                statement.setInt(2, genre.getId());
                statement.executeUpdate();
            }
        }

        for (GamePlatformDataModel platform : platforms) {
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
            identityMap.remove(GameDataModel.class, id);
        } catch (SQLException e) {
            throw new IllegalStateException("Unable to delete game.", e);
        }
    }
}
