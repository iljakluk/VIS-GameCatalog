package cz.vis.service.mapper;

import cz.vis.dao.model.ReviewDataModel;
import cz.vis.domain.model.Review;

public class ReviewMapper {

    private ReviewMapper() {
    }

    public static Review toDomain(ReviewDataModel dataModel) {
        return new Review(
                dataModel.getId(),
                UserMapper.toDomain(dataModel.getUser()),
                dataModel.getGameId(),
                dataModel.getRating(),
                dataModel.getReviewText(),
                dataModel.getCreatedAt(),
                dataModel.getTitle(),
                dataModel.getHoursPlayed(),
                dataModel.isContainsSpoilers(),
                dataModel.getUpdatedAt()
        );
    }
}
