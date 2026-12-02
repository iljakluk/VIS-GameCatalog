package cz.vis.dao;

import cz.vis.dao.model.GamePlatformDataModel;
import java.util.List;

public interface IGamePlatformDao {

    List<GamePlatformDataModel> getPlatformsByGameId(int gameId);

    void createGamePlatform(int gameId, GamePlatformDataModel gamePlatform);

    void deletePlatformsByGameId(int gameId);
}
