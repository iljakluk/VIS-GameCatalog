package cz.vis.service.mapper;

import cz.vis.dao.model.PlatformDataModel;
import cz.vis.domain.model.Platform;
import cz.vis.domain.model.PlatformType;

public class PlatformMapper {

    private PlatformMapper() {
    }

    public static Platform toDomain(PlatformDataModel dataModel) {
        return new Platform(
                dataModel.getId(),
                dataModel.getName(),
                dataModel.getManufacturer(),
                dataModel.getReleaseDate(),
                PlatformType.valueOf(dataModel.getPlatformType()),
                dataModel.getDescription()
        );
    }

    public static PlatformDataModel toDataModel(Platform model) {
        return new PlatformDataModel(
                model.getId(),
                model.getName(),
                model.getManufacturer(),
                model.getReleaseDate(),
                model.getPlatformType().name(),
                model.getDescription()
        );
    }
}
