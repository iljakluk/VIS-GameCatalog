package cz.vis.service.mapper;

import cz.vis.dao.model.GamePlatformDataModel;
import cz.vis.domain.model.GamePlatform;

public class GamePlatformMapper {

    private GamePlatformMapper() {
    }

    public static GamePlatform toDomain(GamePlatformDataModel dataModel) {
        return new GamePlatform(
                PlatformMapper.toDomain(dataModel.getPlatform()),
                dataModel.getReleaseDate(),
                dataModel.isCrossplaySupported()
        );
    }

    public static GamePlatformDataModel toDataModel(GamePlatform model) {
        return new GamePlatformDataModel(
                PlatformMapper.toDataModel(model.getPlatform()),
                model.getReleaseDate(),
                model.isCrossplaySupported()
        );
    }
}
