package cz.vis.database;

import cz.vis.dao.*;
import cz.vis.dao.model.*;

import cz.vis.unitofwork.IUnitOfWork;
import cz.vis.unitofwork.SQLUnitOfWorkFactory;
import java.sql.SQLException;
import java.util.List;

public class DaoTest {

    static void main() throws SQLException {

        DatabaseInitializer.initialize();
        DatabaseInitializer.insertTestData();

        try (IUnitOfWork unitOfWork = new SQLUnitOfWorkFactory().createUnitOfWork()) {

            IGameDao gameDao = unitOfWork.createGameDao();
            IReviewDao reviewDao = unitOfWork.createReviewDao();
            IUserDao userDao = unitOfWork.createUserDao();
            IFavoriteDao favoriteDao = unitOfWork.createFavoriteDao();

            List<GameDataModel> games = gameDao.getAllGames();

            for (GameDataModel game : games) {
                System.out.println(game.getTitle() + " | " + game.getDeveloper().getName());

                for (GenreDataModel genre : game.getGenres()) {
                    System.out.println("  Genre: " + genre.getName());
                }

                for (GamePlatformDataModel platform : game.getPlatforms()) {
                    System.out.println("  Platform: " + platform.getPlatform().getName());
                }

                for (ReviewDataModel review : reviewDao.getReviewsByGameId(game.getId())) {
                    System.out.println("  Review: " + review.getUser().getUsername() + " - " + review.getRating());
                }
            }

            System.out.println("Games: " + games.size());
            System.out.println("Developers: " + unitOfWork.createDeveloperDao().getAllDevelopers().size());
            System.out.println("Publishers: " + unitOfWork.createPublisherDao().getAllPublishers().size());
            System.out.println("Genres: " + unitOfWork.createGenreDao().getAllGenres().size());
            System.out.println("Platforms: " + unitOfWork.createPlatformDao().getAllPlatforms().size());

            UserDataModel user = userDao.getUserByUsername("user1");
            if (user == null || games.isEmpty()) {
                throw new IllegalStateException("Test requires the initial demonstration data.");
            }
            System.out.println("Favorites of user1: " + favoriteDao.getFavoritesByUserId(user.getId()).size());

            // Test writes in one transaction without keeping the test records.
            int testId;

            try {
                GameDataModel example = games.getFirst();
                GameDataModel testGame = new GameDataModel();
                testGame.setTitle("DAO test game");
                testGame.setReleaseDate(example.getReleaseDate());
                testGame.setDeveloper(example.getDeveloper());
                testGame.setPublisher(example.getPublisher());
                testGame.setGameMode(example.getGameMode());
                testGame.setGenres(example.getGenres());
                testGame.setPlatforms(example.getPlatforms());

                testId = gameDao.createGame(testGame);
                GameDataModel loaded = gameDao.getGameById(testId);

                check(loaded != null && loaded.getGenres().size() == testGame.getGenres().size()
                        && loaded.getPlatforms().size() == testGame.getPlatforms().size(), "Game creation failed.");

                loaded.setTitle("DAO test updated");
                gameDao.updateGame(loaded);
                check("DAO test updated".equals(gameDao.getGameById(testId).getTitle()), "Game update failed.");

                ReviewDataModel review = new ReviewDataModel();
                review.setUser(user);
                review.setGameId(testId);
                review.setRating(8);
                reviewDao.createReview(review);
                review.setRating(9);
                reviewDao.updateReview(review);
                check(reviewDao.getReviewByUserAndGame(user.getId(), testId).getRating() == 9, "Review update failed.");

                FavoriteDataModel favorite = new FavoriteDataModel();
                favorite.setUserId(user.getId());
                favorite.setGame(loaded);
                favoriteDao.createFavorite(favorite);
                check(favoriteDao.getFavoritesByUserId(user.getId()).stream()
                        .anyMatch(item -> item.getGame().getId() == testId), "Favorite creation failed.");
                favoriteDao.deleteFavorite(user.getId(), testId);
                reviewDao.deleteReview(review.getId());
                check(reviewDao.getReviewsByGameId(testId).isEmpty(), "Review deletion failed.");
                System.out.println("DAO write tests passed.");

            } finally {
                unitOfWork.rollback();
            }

            check(gameDao.getGameById(testId) == null, "Rollback failed.");
            System.out.println("Rollback successful. DAO tests passed.");
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException(message);
        }
    }
}
