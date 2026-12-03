package cz.vis.dao.xml;

import cz.vis.dao.IFavoriteDao;
import cz.vis.dao.model.*;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;

public class FavoriteXMLDao implements IFavoriteDao {
    private final XMLData data;

    public FavoriteXMLDao(XMLData data) {
        this.data = data;
    }

    @Override
    public List<FavoriteDataModel> getFavoritesByUserId(int userId) {
        data.ensureOpen();
        return data.favorites.stream().filter(item -> item.getUserId() == userId)
                .sorted(Comparator.comparing(FavoriteDataModel::getAddedAt).reversed()
                        .thenComparingInt(item -> item.getGame().getId())).toList();
    }

    @Override
    public void createFavorite(FavoriteDataModel favorite) {
        data.ensureOpen();
        XMLData.require(data.users, favorite.getUserId());
        GameDataModel game = XMLData.require(data.games, favorite.getGame().getId());
        if (getFavoritesByUserId(favorite.getUserId()).stream().anyMatch(item -> item.getGame().getId() == game.getId())) {
            throw new IllegalStateException("Favorite already exists.");
        }
        data.favorites.add(new FavoriteDataModel(favorite.getUserId(), game, LocalDateTime.now(ZoneId.systemDefault()), favorite.getPersonalNote()));
        data.changed();
    }

    @Override
    public void deleteFavorite(int userId, int gameId) {
        data.ensureOpen();
        if (data.favorites.removeIf(item -> item.getUserId() == userId && item.getGame().getId() == gameId)) {
            data.changed();
        }
    }
}
