package cz.vis.service.mapper;

import cz.vis.dao.model.GameDataModel;
import cz.vis.dao.model.GamePlatformDataModel;
import cz.vis.dao.model.GenreDataModel;
import cz.vis.domain.model.Game;
import cz.vis.domain.model.GameMode;
import cz.vis.domain.model.GamePlatform;
import cz.vis.domain.model.Genre;

import java.util.ArrayList;
import java.util.List;

public class GameMapper {

    private GameMapper() {
    }

    public static Game toDomain(GameDataModel dataModel) {
        List<Genre> genres = new ArrayList<>();
        for (GenreDataModel item : dataModel.getGenres()) {
            genres.add(GenreMapper.toDomain(item));
        }

        List<GamePlatform> platforms = new ArrayList<>();
        for (GamePlatformDataModel item : dataModel.getPlatforms()) {
            platforms.add(GamePlatformMapper.toDomain(item));
        }

        return new Game(
                dataModel.getId(),
                dataModel.getTitle(),
                dataModel.getDescription(),
                dataModel.getReleaseDate(),
                DeveloperMapper.toDomain(dataModel.getDeveloper()),
                PublisherMapper.toDomain(dataModel.getPublisher()),
                dataModel.getAgeRating(),
                GameMode.valueOf(dataModel.getGameMode()),
                dataModel.getCoverUrl(),
                dataModel.getWebsiteUrl(),
                dataModel.getCreatedAt(),
                dataModel.getUpdatedAt(),
                genres,
                platforms
        );
    }

    public static GameDataModel toDataModel(Game model) {
        List<GenreDataModel> genres = new ArrayList<>();
        for (Genre item : model.getGenres()) {
            genres.add(GenreMapper.toDataModel(item));
        }

        List<GamePlatformDataModel> platforms = new ArrayList<>();
        for (GamePlatform item : model.getPlatforms()) {
            platforms.add(GamePlatformMapper.toDataModel(item));
        }

        return new GameDataModel(
                model.getId(),
                model.getTitle(),
                model.getDescription(),
                model.getReleaseDate(),
                DeveloperMapper.toDataModel(model.getDeveloper()),
                PublisherMapper.toDataModel(model.getPublisher()),
                model.getAgeRating(),
                model.getGameMode().name(),
                model.getCoverUrl(),
                model.getWebsiteUrl(),
                model.getCreatedAt(),
                model.getUpdatedAt(),
                genres,
                platforms
        );
    }
}
