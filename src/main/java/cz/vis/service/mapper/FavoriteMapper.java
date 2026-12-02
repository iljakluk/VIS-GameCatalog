package cz.vis.service.mapper;

import cz.vis.dao.model.FavoriteDataModel;
import cz.vis.domain.model.Favorite;

public class FavoriteMapper {

    private FavoriteMapper() {
    }

    public static Favorite toDomain(FavoriteDataModel dataModel) {
        return new Favorite(
                dataModel.getUserId(),
                GameMapper.toDomain(dataModel.getGame()),
                dataModel.getAddedAt(),
                dataModel.getPersonalNote()
        );
    }
}
