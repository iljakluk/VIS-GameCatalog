package cz.vis.service;

import cz.vis.domain.model.Review;

import java.util.List;

public interface IReviewService {

    List<Review> getReviewsByGameId(int gameId);
}
