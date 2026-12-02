package cz.vis.service;

import cz.vis.domain.model.Game;

import java.util.List;

public interface IGameService {

    List<Game> getAllGames();

    Game getGameById(int id);
}
