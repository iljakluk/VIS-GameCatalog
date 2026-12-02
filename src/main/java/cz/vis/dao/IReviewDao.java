package cz.vis.dao;

import cz.vis.dao.model.ReviewDataModel;
import java.util.List;

public interface IReviewDao {

    List<ReviewDataModel> getReviewsByGameId(int gameId);

    ReviewDataModel getReviewByUserAndGame(int userId, int gameId);

    void createReview(ReviewDataModel review);

    void updateReview(ReviewDataModel review);

    void deleteReview(int id);

    Double getAverageRating(int gameId);
}
