package cz.vis.database;

import cz.vis.dao.*;
import cz.vis.dao.model.*;
import cz.vis.unitofwork.IUnitOfWork;
import cz.vis.unitofwork.IUnitOfWorkFactory;
import cz.vis.unitofwork.SQLUnitOfWorkFactory;

import java.sql.SQLException;
import java.util.Objects;

public class UnitOfWorkTest {

    static void main() throws SQLException {

        TestDatabase.initialize();

        run(new SQLUnitOfWorkFactory());
    }

    static void run(IUnitOfWorkFactory factory) {
        GameDataModel firstGame;
        int gameId;

        try (IUnitOfWork unitOfWork = factory.createUnitOfWork()) {
            IGameDao gameDao = unitOfWork.createGameDao();
            firstGame = gameDao.getAllGames().getFirst();
            gameId = firstGame.getId();

            check(firstGame == gameDao.getGameById(gameId), "Game identity");
            check(firstGame == unitOfWork.createGameDao().getGameById(gameId), "Identity across DAO instances");

            DeveloperDataModel developer = unitOfWork.createDeveloperDao()
                    .getDeveloperById(firstGame.getDeveloper().getId());
            check(firstGame.getDeveloper() == developer, "Shared developer identity");

            GenreDataModel genre = firstGame.getGenres().getFirst();
            check(genre == unitOfWork.createGenreDao().getGenreById(genre.getId()), "Shared genre identity");

            PlatformDataModel platform = firstGame.getPlatforms().getFirst().getPlatform();
            check(platform == unitOfWork.createPlatformDao().getPlatformById(platform.getId()), "Shared platform identity");

            check(firstGame.getPublisher() == unitOfWork.createPublisherDao()
                    .getPublisherById(firstGame.getPublisher().getId()), "Shared publisher identity");

            IUserDao userDao = unitOfWork.createUserDao();
            UserDataModel user = Objects.requireNonNull(userDao.getUserByUsername("user1"), "Test user not found.");
            check(user == userDao.getUserById(user.getId()), "Shared user identity");

            IReviewDao reviewDao = unitOfWork.createReviewDao();
            ReviewDataModel review = reviewDao.getReviewByUserAndGame(user.getId(), gameId);
            check(review != null && review.getUser() == user, "Shared review author");
            check(reviewDao.getReviewsByGameId(gameId).stream().anyMatch(item -> item == review), "Shared review identity");

            check(unitOfWork.createFavoriteDao().getFavoritesByUserId(user.getId()).stream()
                    .anyMatch(item -> item.getGame() == firstGame), "Shared favorite game identity");
        }

        try (IUnitOfWork unitOfWork = factory.createUnitOfWork()) {
            check(firstGame != unitOfWork.createGameDao().getGameById(gameId), "Separate Identity Maps");
        }

        int rolledBackId;
        try (IUnitOfWork unitOfWork = factory.createUnitOfWork()) {
            IGameDao gameDao = unitOfWork.createGameDao();
            GameDataModel game = testGame(firstGame);
            rolledBackId = gameDao.createGame(game);
            check(game == unitOfWork.createGameDao().getGameById(rolledBackId), "Shared uncommitted game");

            IUserDao userDao = unitOfWork.createUserDao();
            UserDataModel user = Objects.requireNonNull(userDao.getUserByUsername("user1"), "Test user not found.");
            IReviewDao reviewDao = unitOfWork.createReviewDao();
            ReviewDataModel review = new ReviewDataModel();
            review.setGameId(rolledBackId);
            review.setUser(user);
            review.setRating(8);
            reviewDao.createReview(review);
            check(review == reviewDao.getReviewByUserAndGame(user.getId(), rolledBackId), "Shared uncommitted review");

            unitOfWork.rollback();
            check(gameDao.getGameById(rolledBackId) == null, "Rollback clears cached game");
            check(reviewDao.getReviewsByGameId(rolledBackId).isEmpty(), "Rollback removes review");
        }

        try (IUnitOfWork unitOfWork = factory.createUnitOfWork()) {
            check(unitOfWork.createGameDao().getGameById(rolledBackId) == null, "Rollback persisted");
        }

        // Commit a temporary game, verify it in a separate transaction, then remove it.
        int committedId = 0;
        try {
            try (IUnitOfWork unitOfWork = factory.createUnitOfWork()) {
                committedId = unitOfWork.createGameDao().createGame(testGame(firstGame));
                unitOfWork.commit();
            }
            try (IUnitOfWork unitOfWork = factory.createUnitOfWork()) {
                IGameDao gameDao = unitOfWork.createGameDao();
                GameDataModel game = Objects.requireNonNull(gameDao.getGameById(committedId), "Committed game not found.");
                check(game.getId() == committedId, "Commit persisted game");
                check(game.getGenres().size() == firstGame.getGenres().size(), "Commit persisted genres");
                check(game.getPlatforms().size() == firstGame.getPlatforms().size(), "Commit persisted platforms");
                gameDao.deleteGame(committedId);
                check(gameDao.getGameById(committedId) == null, "Delete removes cached game");
                unitOfWork.commit();
            }
        } finally {
            if (committedId != 0) {
                try (IUnitOfWork unitOfWork = factory.createUnitOfWork()) {
                    unitOfWork.createGameDao().deleteGame(committedId);
                    unitOfWork.commit();
                }
            }
        }

        System.out.println("All Unit of Work tests passed.");
    }

    private static GameDataModel testGame(GameDataModel example) {
        GameDataModel game = new GameDataModel();
        game.setTitle("Unit of Work test game");
        game.setReleaseDate(example.getReleaseDate());
        game.setDeveloper(example.getDeveloper());
        game.setPublisher(example.getPublisher());
        game.setGameMode(example.getGameMode());
        game.setGenres(example.getGenres());
        game.setPlatforms(example.getPlatforms());
        return game;
    }

    private static void check(boolean condition, String name) {
        if (!condition) {
            throw new IllegalStateException(name + " failed.");
        }
        System.out.println(name + ": true");
    }
}
