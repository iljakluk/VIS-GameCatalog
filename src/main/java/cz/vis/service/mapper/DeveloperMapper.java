package cz.vis.service.mapper;

import cz.vis.dao.model.DeveloperDataModel;
import cz.vis.domain.model.Developer;

public class DeveloperMapper {

    private DeveloperMapper() {
    }

    public static Developer toDomain(DeveloperDataModel dataModel) {
        return new Developer(
                dataModel.getId(),
                dataModel.getName(),
                dataModel.getDescription(),
                dataModel.getCountry(),
                dataModel.getFoundedYear(),
                dataModel.getWebsiteUrl(),
                dataModel.isActive()
        );
    }

    public static DeveloperDataModel toDataModel(Developer model) {
        return new DeveloperDataModel(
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
