package cz.vis.service;

import cz.vis.domain.model.Favorite;

import java.util.List;

public interface IFavoriteService {

    List<Favorite> getMyFavorites();

    void addFavorite(int gameId, String personalNote);

    void removeFavorite(int gameId);
}
