package cz.vis.dao.xml;

import cz.vis.dao.IGameDao;
import cz.vis.dao.model.*;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;

public class GameXMLDao implements IGameDao {
    private final XMLData data;

    public GameXMLDao(XMLData data) {
        this.data = data;
    }

    @Override
    public List<GameDataModel> getAllGames() {
        data.ensureOpen();
        return data.games.values().stream().sorted(Comparator.comparing(GameDataModel::getTitle)
                .thenComparingInt(GameDataModel::getId)).toList();
    }

    @Override
    public GameDataModel getGameById(int id) {
        data.ensureOpen();
        return data.games.get(id);
    }

    @Override
    public int createGame(GameDataModel game) {
        data.ensureOpen();
        copyValues(game, game);
        game.setId(data.nextGameId++);
        game.setCreatedAt(LocalDateTime.now(ZoneId.systemDefault()));
        game.setUpdatedAt(game.getCreatedAt());
        data.games.put(game.getId(), game);
        data.changed();
        return game.getId();
    }

    @Override
    public void updateGame(GameDataModel game) {
        data.ensureOpen();
        GameDataModel cached = XMLData.require(data.games, game.getId());
        copyValues(game, cached);
        cached.setUpdatedAt(LocalDateTime.now(ZoneId.systemDefault()));
        data.changed();
    }

    private void copyValues(GameDataModel source, GameDataModel target) {
        DeveloperDataModel developer = XMLData.require(data.developers, source.getDeveloper().getId());
        PublisherDataModel publisher = XMLData.require(data.publishers, source.getPublisher().getId());
        List<GenreDataModel> genres = new ArrayList<>();
        for (GenreDataModel genre : source.getGenres()) {
            GenreDataModel item = XMLData.require(data.genres, genre.getId());
            if (genres.contains(item)) {
                throw new IllegalStateException("Duplicate genre.");
            }
            genres.add(item);
        }
        List<GamePlatformDataModel> platforms = new ArrayList<>();
        Set<Integer> ids = new HashSet<>();
        for (GamePlatformDataModel item : source.getPlatforms()) {
            PlatformDataModel platform = XMLData.require(data.platforms, item.getPlatform().getId());
            if (!ids.add(platform.getId()) || item.getReleaseDate() == null) {
                throw new IllegalStateException("Invalid platform relation.");
            }
            platforms.add(new GamePlatformDataModel(platform, item.getReleaseDate(), item.isCrossplaySupported()));
        }
        genres.sort(Comparator.comparing(GenreDataModel::getName));
        platforms.sort(Comparator.comparing(item -> item.getPlatform().getName()));
        target.setTitle(source.getTitle());
        target.setDescription(source.getDescription());
        target.setReleaseDate(source.getReleaseDate());
        target.setDeveloper(developer);
        target.setPublisher(publisher);
        target.setAgeRating(source.getAgeRating());
        target.setGameMode(source.getGameMode());
        target.setCoverUrl(source.getCoverUrl());
        target.setWebsiteUrl(source.getWebsiteUrl());
        target.setGenres(genres);
        target.setPlatforms(platforms);
    }

    @Override
    public void deleteGame(int id) {
        data.ensureOpen();
        data.games.remove(id);
        data.reviews.values().removeIf(review -> review.getGameId() == id);
        data.favorites.removeIf(favorite -> favorite.getGame().getId() == id);
        data.changed();
    }
}
