package cz.vis.service;

import cz.vis.dao.IGameDao;
import cz.vis.dao.model.GameDataModel;
import cz.vis.domain.model.Game;
import cz.vis.service.mapper.GameMapper;
import cz.vis.unitofwork.IUnitOfWork;
import cz.vis.unitofwork.IUnitOfWorkFactory;

import java.util.ArrayList;
import java.util.List;

public class GameService implements IGameService {

    private final IUnitOfWorkFactory unitOfWorkFactory;

    public GameService(IUnitOfWorkFactory unitOfWorkFactory) {
        this.unitOfWorkFactory = unitOfWorkFactory;
    }

    @Override
    public List<Game> getAllGames() {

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
