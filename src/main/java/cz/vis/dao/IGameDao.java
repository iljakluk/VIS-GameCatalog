package cz.vis.dao;

import cz.vis.dao.model.GameDataModel;
import java.util.List;

public interface IGameDao {

    List<GameDataModel> getAllGames();

    GameDataModel getGameById(int id);

    int createGame(GameDataModel game);

    void updateGame(GameDataModel game);

    void deleteGame(int id);
}
