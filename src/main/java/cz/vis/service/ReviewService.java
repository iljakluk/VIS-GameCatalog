package cz.vis.service;

import cz.vis.dao.IReviewDao;
import cz.vis.dao.model.UserDataModel;
import cz.vis.dao.model.ReviewDataModel;
import cz.vis.domain.model.Review;
import cz.vis.domain.model.User;
import cz.vis.service.mapper.ReviewMapper;
import cz.vis.domain.security.CurrentUser;
import cz.vis.unitofwork.IUnitOfWork;
import cz.vis.unitofwork.IUnitOfWorkFactory;

import java.util.ArrayList;
import java.util.List;

public class ReviewService implements IReviewService {

    private final IUnitOfWorkFactory unitOfWorkFactory;
    private final CurrentUser currentUser;

    public ReviewService(IUnitOfWorkFactory unitOfWorkFactory, CurrentUser currentUser) {
        this.unitOfWorkFactory = unitOfWorkFactory;
        this.currentUser = currentUser;
    }

    @Override
    public List<Review> getReviewsByGameId(int gameId) {

        currentUser.requireLoggedInUser();

        try (IUnitOfWork unitOfWork = unitOfWorkFactory.createUnitOfWork()) {

            IReviewDao dao = unitOfWork.createReviewDao();

            List<ReviewDataModel> data = dao.getReviewsByGameId(gameId);
            List<Review> items = new ArrayList<>();

            for (ReviewDataModel item : data) {
                items.add(ReviewMapper.toDomain(item));
            }

            return items;
        }
    }

    @Override
    public Double getAverageRating(int gameId) {

        currentUser.requireLoggedInUser();

        try (IUnitOfWork unitOfWork = unitOfWorkFactory.createUnitOfWork()) {
            return unitOfWork.createReviewDao().getAverageRating(gameId);
        }
    }

    @Override
    public Review getMyReview(int gameId) {

        User user = currentUser.requireLoggedInUser();

        try (IUnitOfWork unitOfWork = unitOfWorkFactory.createUnitOfWork()) {
            IReviewDao reviewDao = unitOfWork.createReviewDao();
            ReviewDataModel review = reviewDao.getReviewByUserAndGame(user.getId(), gameId);
            return review == null ? null : ReviewMapper.toDomain(review);
        }
    }

    @Override
    public Review saveReview(Review review) {

        User user = currentUser.requireLoggedInUser();
        validateReview(review);

        try (IUnitOfWork unitOfWork = unitOfWorkFactory.createUnitOfWork()) {
            try {
                if (unitOfWork.createGameDao().getGameById(review.getGameId()) == null) {
                    throw new IllegalArgumentException("Game not found.");
                }

                IReviewDao reviewDao = unitOfWork.createReviewDao();
                ReviewDataModel data = reviewDao.getReviewByUserAndGame(user.getId(), review.getGameId());
                boolean newReview = data == null;

                if (newReview) {
                    UserDataModel author = unitOfWork.createUserDao().getUserById(user.getId());
                    if (author == null || !author.isActive()) {
                        throw new SecurityException("User is not active.");
                    }
                    data = new ReviewDataModel();
                    data.setUser(author);
                    data.setGameId(review.getGameId());
                }

                data.setRating(review.getRating());
                data.setTitle(review.getTitle());
                data.setReviewText(review.getReviewText());
                data.setHoursPlayed(review.getHoursPlayed());
                data.setContainsSpoilers(review.isContainsSpoilers());

                if (newReview) {
                    reviewDao.createReview(data);
                } else {
                    reviewDao.updateReview(data);
                }

                Review saved = ReviewMapper.toDomain(data);
                unitOfWork.commit();
                return saved;

            } catch (RuntimeException e) {
                unitOfWork.rollback();
                throw e;
            }
        }
    }

    private void validateReview(Review review) {
        if (review == null || review.getGameId() <= 0) {
            throw new IllegalArgumentException("Game is required.");
        }
        if (review.getRating() < 1 || review.getRating() > 10) {
            throw new IllegalArgumentException("Rating must be between 1 and 10.");
        }
        if (review.getTitle() != null && review.getTitle().length() > 150) {
            throw new IllegalArgumentException("Review title must not exceed 150 characters.");
        }
        if (review.getHoursPlayed() != null && review.getHoursPlayed() < 0) {
            throw new IllegalArgumentException("Hours played cannot be negative.");
        }
    }
}
