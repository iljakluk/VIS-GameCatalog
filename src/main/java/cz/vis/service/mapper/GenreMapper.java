package cz.vis.service.mapper;

import cz.vis.dao.model.GenreDataModel;
import cz.vis.domain.model.Genre;

public class GenreMapper {

    private GenreMapper() {
    }

    public static Genre toDomain(GenreDataModel dataModel) {
        return new Genre(
                dataModel.getId(),
                dataModel.getName(),
                dataModel.getDescription()
        );
    }

    public static GenreDataModel toDataModel(Genre model) {
        return new GenreDataModel(
                model.getId(),
                model.getName(),
                model.getDescription()
        );
    }
}
