package cz.vis.service;

import cz.vis.domain.model.Game;

import java.util.List;

public interface IGameService {

    List<Game> getAllGames();

    Game getGameById(int id);

    List<Game> searchGames(String title, Integer genreId, Integer platformId, Double minimumRating);

    int createGame(Game game);

    void updateGame(Game game);
}
