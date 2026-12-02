package cz.vis.dao;

import cz.vis.dao.model.FavoriteDataModel;
import java.util.List;

public interface IFavoriteDao {

    List<FavoriteDataModel> getFavoritesByUserId(int userId);

    void createFavorite(FavoriteDataModel favorite);

    void deleteFavorite(int userId, int gameId);
}
