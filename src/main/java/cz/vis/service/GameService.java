package cz.vis.service;

import cz.vis.dao.IGameDao;
import cz.vis.dao.model.GameDataModel;
import cz.vis.domain.model.Game;
import cz.vis.service.mapper.GameMapper;
import cz.vis.domain.security.CurrentUser;
import cz.vis.unitofwork.IUnitOfWork;
import cz.vis.unitofwork.IUnitOfWorkFactory;

import java.util.ArrayList;
import java.util.List;

public class GameService implements IGameService {

    private final IUnitOfWorkFactory unitOfWorkFactory;
    private final CurrentUser currentUser;

    public GameService(IUnitOfWorkFactory unitOfWorkFactory, CurrentUser currentUser) {
        this.unitOfWorkFactory = unitOfWorkFactory;
        this.currentUser = currentUser;
    }

    @Override
    public List<Game> getAllGames() {

        currentUser.requireLoggedInUser();

        try (IUnitOfWork unitOfWork = unitOfWorkFactory.createUnitOfWork()) {

            IGameDao dao = unitOfWork.createGameDao();

            List<GameDataModel> data = dao.getAllGames();
            List<Game> items = new ArrayList<>();

            for (GameDataModel item : data) {
                items.add(GameMapper.toDomain(item));
            }

            return items;
        }
    }

    @Override
    public Game getGameById(int id) {

        currentUser.requireLoggedInUser();

        try (IUnitOfWork unitOfWork = unitOfWorkFactory.createUnitOfWork()) {

            IGameDao dao = unitOfWork.createGameDao();

            GameDataModel data = dao.getGameById(id);

            if (data == null) {
                return null;
            }

            return GameMapper.toDomain(data);
        }
    }
}
