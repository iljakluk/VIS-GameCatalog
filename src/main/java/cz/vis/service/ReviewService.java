package cz.vis.service;

import cz.vis.dao.IReviewDao;
import cz.vis.dao.model.ReviewDataModel;
import cz.vis.domain.model.Review;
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
}
