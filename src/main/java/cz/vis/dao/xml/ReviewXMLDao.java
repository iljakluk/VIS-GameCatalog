package cz.vis.dao.xml;

import cz.vis.dao.IReviewDao;
import cz.vis.dao.model.*;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;

public class ReviewXMLDao implements IReviewDao {
    private final XMLData data;

    public ReviewXMLDao(XMLData data) {
        this.data = data;
    }

    @Override
    public List<ReviewDataModel> getReviewsByGameId(int gameId) {
        data.ensureOpen();
        return data.reviews.values().stream().filter(item -> item.getGameId() == gameId)
                .sorted(Comparator.comparing(ReviewDataModel::getCreatedAt)
                        .thenComparingInt(ReviewDataModel::getId).reversed()).toList();
    }

    @Override
    public ReviewDataModel getReviewByUserAndGame(int userId, int gameId) {
        data.ensureOpen();
        return data.reviews.values().stream().filter(item -> item.getGameId() == gameId
                && item.getUser().getId() == userId).findFirst().orElse(null);
    }

    @Override
    public void createReview(ReviewDataModel review) {
        data.ensureOpen();
        UserDataModel user = XMLData.require(data.users, review.getUser().getId());
        XMLData.require(data.games, review.getGameId());
        if (getReviewByUserAndGame(user.getId(), review.getGameId()) != null) {
            throw new IllegalStateException("Review already exists.");
        }
        validate(review);
        review.setUser(user);
        review.setId(data.nextReviewId++);
        review.setCreatedAt(LocalDateTime.now(ZoneId.systemDefault()));
        review.setUpdatedAt(review.getCreatedAt());
        data.reviews.put(review.getId(), review);
        data.changed();
    }

    @Override
    public void updateReview(ReviewDataModel review) {
        data.ensureOpen();
        ReviewDataModel cached = XMLData.require(data.reviews, review.getId());
        validate(review);
        cached.setRating(review.getRating());
        cached.setTitle(review.getTitle());
        cached.setReviewText(review.getReviewText());
        cached.setHoursPlayed(review.getHoursPlayed());
        cached.setContainsSpoilers(review.isContainsSpoilers());
        cached.setUpdatedAt(LocalDateTime.now(ZoneId.systemDefault()));
        data.changed();
    }

    private void validate(ReviewDataModel review) {
        if (review.getRating() < 1 || review.getRating() > 10
                || (review.getHoursPlayed() != null && review.getHoursPlayed() < 0)
                || (review.getTitle() != null && review.getTitle().length() > 150)) {
            throw new IllegalStateException("Invalid review.");
        }
    }

    @Override
    public void deleteReview(int id) {
        data.ensureOpen();
        data.reviews.remove(id);
        data.changed();
    }

    @Override
    public Double getAverageRating(int gameId) {
        data.ensureOpen();
        OptionalDouble average = data.reviews.values().stream().filter(item -> item.getGameId() == gameId)
                .mapToInt(ReviewDataModel::getRating).average();
        return average.isPresent() ? average.getAsDouble() : null;
    }
}
