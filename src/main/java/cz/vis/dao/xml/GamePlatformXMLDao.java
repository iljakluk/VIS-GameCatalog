package cz.vis.dao.xml;

import cz.vis.dao.IGamePlatformDao;
import cz.vis.dao.model.*;
import java.util.*;

public class GamePlatformXMLDao implements IGamePlatformDao {
    private final XMLData data;

    public GamePlatformXMLDao(XMLData data) {
        this.data = data;
    }

    @Override
    public List<GamePlatformDataModel> getPlatformsByGameId(int gameId) {
        data.ensureOpen();
        GameDataModel game = data.games.get(gameId);
        return game == null ? List.of() : new ArrayList<>(game.getPlatforms());
    }

    @Override
    public void createGamePlatform(int gameId, GamePlatformDataModel item) {
        data.ensureOpen();
        GameDataModel game = XMLData.require(data.games, gameId);
        PlatformDataModel platform = XMLData.require(data.platforms, item.getPlatform().getId());
        if (item.getReleaseDate() == null || game.getPlatforms().stream().anyMatch(p -> p.getPlatform().getId() == platform.getId())) {
            throw new IllegalStateException("Invalid platform relation.");
        }
        game.getPlatforms().add(new GamePlatformDataModel(platform, item.getReleaseDate(), item.isCrossplaySupported()));
        game.getPlatforms().sort(Comparator.comparing(p -> p.getPlatform().getName()));
        data.changed();
    }

    @Override
    public void deletePlatformsByGameId(int gameId) {
        data.ensureOpen();
        GameDataModel game = data.games.get(gameId);
        if (game != null) {
            game.getPlatforms().clear();
            data.changed();
        }
    }
}
