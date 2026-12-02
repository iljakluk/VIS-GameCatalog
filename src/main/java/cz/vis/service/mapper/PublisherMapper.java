package cz.vis.service.mapper;

import cz.vis.dao.model.PublisherDataModel;
import cz.vis.domain.model.Publisher;

public class PublisherMapper {

    private PublisherMapper() {
    }

    public static Publisher toDomain(PublisherDataModel dataModel) {
        return new Publisher(
                dataModel.getId(),
                dataModel.getName(),
                dataModel.getDescription(),
                dataModel.getCountry(),
                dataModel.getFoundedYear(),
                dataModel.getWebsiteUrl(),
                dataModel.isActive()
        );
    }

    public static PublisherDataModel toDataModel(Publisher model) {
        return new PublisherDataModel(
                model.getId(),
                model.getName(),
                model.getDescription(),
                model.getCountry(),
                model.getFoundedYear(),
                model.getWebsiteUrl(),
                model.isActive()
        );
    }
}
