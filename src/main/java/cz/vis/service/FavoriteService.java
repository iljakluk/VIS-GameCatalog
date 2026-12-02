package cz.vis.service;

import cz.vis.dao.IFavoriteDao;
import cz.vis.dao.model.FavoriteDataModel;
import cz.vis.dao.model.GameDataModel;
import cz.vis.domain.model.Favorite;
import cz.vis.domain.security.CurrentUser;
import cz.vis.service.mapper.FavoriteMapper;
import cz.vis.unitofwork.IUnitOfWork;
import cz.vis.unitofwork.IUnitOfWorkFactory;

import java.util.ArrayList;
import java.util.List;

public class FavoriteService implements IFavoriteService {

    private final IUnitOfWorkFactory unitOfWorkFactory;
    private final CurrentUser currentUser;

    public FavoriteService(IUnitOfWorkFactory unitOfWorkFactory, CurrentUser currentUser) {
        this.unitOfWorkFactory = unitOfWorkFactory;
        this.currentUser = currentUser;
    }

    @Override
    public List<Favorite> getMyFavorites() {

        int userId = currentUser.requireLoggedInUser().getId();

        try (IUnitOfWork unitOfWork = unitOfWorkFactory.createUnitOfWork()) {

            IFavoriteDao dao = unitOfWork.createFavoriteDao();
            List<Favorite> favorites = new ArrayList<>();

            for (FavoriteDataModel item : dao.getFavoritesByUserId(userId)) {
                favorites.add(FavoriteMapper.toDomain(item));
            }

            return favorites;
        }
    }

    @Override
    public void addFavorite(int gameId, String personalNote) {

        int userId = currentUser.requireLoggedInUser().getId();

        try (IUnitOfWork unitOfWork = unitOfWorkFactory.createUnitOfWork()) {
            try {
                GameDataModel game = unitOfWork.createGameDao().getGameById(gameId);
                if (game == null) {
                    throw new IllegalArgumentException("Game not found.");
                }

                IFavoriteDao dao = unitOfWork.createFavoriteDao();
                for (FavoriteDataModel item : dao.getFavoritesByUserId(userId)) {
                    if (item.getGame().getId() == gameId) {
                        throw new IllegalArgumentException("Game is already in favorites.");
                    }
                }

                dao.createFavorite(new FavoriteDataModel(userId, game, null, personalNote));
                unitOfWork.commit();
            } catch (RuntimeException e) {
                unitOfWork.rollback();
                throw e;
            }
        }
    }

    @Override
    public void removeFavorite(int gameId) {

        int userId = currentUser.requireLoggedInUser().getId();

        try (IUnitOfWork unitOfWork = unitOfWorkFactory.createUnitOfWork()) {
            try {
                unitOfWork.createFavoriteDao().deleteFavorite(userId, gameId);
                unitOfWork.commit();
            } catch (RuntimeException e) {
                unitOfWork.rollback();
                throw e;
            }
        }
    }
}
