package cz.vis.dao;

import cz.vis.dao.mapper.ReviewSQLMapper;
import cz.vis.dao.model.ReviewDataModel;
import cz.vis.dao.model.UserDataModel;

import cz.vis.identitymap.IdentityMap;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class ReviewSQLDao implements IReviewDao {

    private final Connection connection;
    private final IdentityMap identityMap;
    private final IUserDao userDao;

    public ReviewSQLDao(Connection connection, IdentityMap identityMap) {
        this.connection = connection;
        this.identityMap = identityMap;
        userDao = new UserSQLDao(connection, identityMap);
    }

    @Override
    public List<ReviewDataModel> getReviewsByGameId(int gameId) {

        List<ReviewDataModel> reviews = new ArrayList<>();
        String sql = "SELECT * FROM review WHERE game_id = ? ORDER BY created_at DESC, id DESC";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, gameId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    reviews.add(mapReview(resultSet));
                }
            }

        } catch (SQLException e) {
            throw new IllegalStateException("Unable to load reviews.", e);
        }

        return reviews;
    }

    @Override
    public ReviewDataModel getReviewByUserAndGame(int userId, int gameId) {

        String sql = "SELECT * FROM review WHERE user_id = ? AND game_id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);
            statement.setInt(2, gameId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapReview(resultSet);
                }
                return null;
            }

        } catch (SQLException e) {
            throw new IllegalStateException("Unable to load review.", e);
        }
    }

    private ReviewDataModel mapReview(ResultSet resultSet) throws SQLException {
        int id = resultSet.getInt("id");
        ReviewDataModel review = identityMap.get(ReviewDataModel.class, id);
        if (review == null) {
            UserDataModel user = userDao.getUserById(resultSet.getInt("user_id"));
            review = ReviewSQLMapper.map(resultSet, user);
            identityMap.put(ReviewDataModel.class, id, review);
        }
        return review;
    }

    @Override
    public void createReview(ReviewDataModel review) {

        String sql = """
                INSERT INTO review (rating, review_text, title, hours_played, contains_spoilers, user_id, game_id)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            setReviewValues(statement, review);
            statement.setInt(6, review.getUser().getId());
            statement.setInt(7, review.getGameId());
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    review.setId(id);
                    refreshReview(review);
                    return;
                }
            }

            throw new IllegalStateException("Review ID was not generated.");

        } catch (SQLException e) {
            throw new IllegalStateException("Unable to create review.", e);
        }
    }

    @Override
    public void updateReview(ReviewDataModel review) {

        String sql = """
                UPDATE review
                SET rating = ?, review_text = ?, title = ?, hours_played = ?,
                    contains_spoilers = ?, updated_at = CURRENT_TIMESTAMP
                WHERE id = ?
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            setReviewValues(statement, review);
            statement.setInt(6, review.getId());

            if (statement.executeUpdate() == 0) {
                throw new IllegalStateException("Review not found.");
            }

            refreshReview(review);

        } catch (SQLException e) {
            throw new IllegalStateException("Unable to update review.", e);
        }
    }

    private void refreshReview(ReviewDataModel review) throws SQLException {

        String sql = "SELECT * FROM review WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, review.getId());
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new IllegalStateException("Review not found.");
                }
                UserDataModel user = userDao.getUserById(resultSet.getInt("user_id"));
                ReviewDataModel loaded = ReviewSQLMapper.map(resultSet, user);
                ReviewDataModel cached = identityMap.get(ReviewDataModel.class, review.getId());
                if (cached == null) {
                    cached = review;
                    identityMap.put(ReviewDataModel.class, review.getId(), cached);
                }
                cached.setUser(loaded.getUser());
                cached.setGameId(loaded.getGameId());
                cached.setRating(loaded.getRating());
                cached.setReviewText(loaded.getReviewText());
                cached.setCreatedAt(loaded.getCreatedAt());
                cached.setTitle(loaded.getTitle());
                cached.setHoursPlayed(loaded.getHoursPlayed());
                cached.setContainsSpoilers(loaded.isContainsSpoilers());
                cached.setUpdatedAt(loaded.getUpdatedAt());
            }
        }
    }

    private void setReviewValues(PreparedStatement statement, ReviewDataModel review) throws SQLException {

        statement.setInt(1, review.getRating());
        statement.setString(2, review.getReviewText());
        statement.setString(3, review.getTitle());
        statement.setObject(4, review.getHoursPlayed(), Types.INTEGER);
        statement.setBoolean(5, review.isContainsSpoilers());
    }

    @Override
    public void deleteReview(int id) {

        String sql = "DELETE FROM review WHERE id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            statement.executeUpdate();
            identityMap.remove(ReviewDataModel.class, id);
        } catch (SQLException e) {
            throw new IllegalStateException("Unable to delete review.", e);
        }
    }

    @Override
    public Double getAverageRating(int gameId) {

        String sql = "SELECT AVG(CAST(rating AS DOUBLE PRECISION)) FROM review WHERE game_id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, gameId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    double average = resultSet.getDouble(1);
                    return resultSet.wasNull() ? null : average;
                }
                return null;
            }

        } catch (SQLException e) {
            throw new IllegalStateException("Unable to load average rating.", e);
        }
    }
}
