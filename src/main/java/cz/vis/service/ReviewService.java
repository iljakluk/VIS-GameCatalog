package cz.vis.service;

import cz.vis.dao.IReviewDao;
import cz.vis.dao.model.ReviewDataModel;
import cz.vis.domain.model.Review;
import cz.vis.service.mapper.ReviewMapper;
import cz.vis.unitofwork.IUnitOfWork;
import cz.vis.unitofwork.IUnitOfWorkFactory;

import java.util.ArrayList;
import java.util.List;

public class ReviewService implements IReviewService {

    private final IUnitOfWorkFactory unitOfWorkFactory;

    public ReviewService(IUnitOfWorkFactory unitOfWorkFactory) {
        this.unitOfWorkFactory = unitOfWorkFactory;
    }

    @Override
    public List<Review> getReviewsByGameId(int gameId) {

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
