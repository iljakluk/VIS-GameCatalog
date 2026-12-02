package cz.vis.database;

import cz.vis.dao.IGameDao;
import cz.vis.dao.model.GameDataModel;
import cz.vis.domain.model.*;
import cz.vis.domain.security.CurrentUser;
import cz.vis.service.*;
import cz.vis.unitofwork.IUnitOfWork;
import cz.vis.unitofwork.IUnitOfWorkFactory;
import cz.vis.unitofwork.SQLUnitOfWorkFactory;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class UseCaseTest {

    static void main() throws SQLException {

        DatabaseInitializer.initialize();
        DatabaseInitializer.insertTestData();

        IUnitOfWorkFactory factory = new SQLUnitOfWorkFactory();
        CurrentUser currentUser = new CurrentUser();
        IAuthService authService = new AuthService(factory, currentUser);
        IGameService gameService = new GameService(factory, currentUser);
        IReviewService reviewService = new ReviewService(factory, currentUser);
        ICatalogService catalogService = new CatalogService(factory, currentUser);

        check(authService.login("user1", "user123"), "User login");

        // UC1: Search and filter the catalog.
        List<Game> results = gameService.searchGames("KINGDOM OF ASHES", null, null, null);
        check(results.size() == 1, "Search by title");
        Game seed = results.getFirst();
        int genreId = seed.getGenres().getFirst().getId();
        int platformId = seed.getPlatforms().getFirst().getPlatform().getId();
        check(gameService.searchGames(seed.getTitle(), genreId, platformId, 8.0).size() == 1, "Combined filters");
        check(gameService.searchGames(seed.getTitle(), Integer.MAX_VALUE, null, null).isEmpty(), "Genre filter");
        check(gameService.searchGames(seed.getTitle(), null, Integer.MAX_VALUE, null).isEmpty(), "Platform filter");
        check(gameService.searchGames(seed.getTitle(), null, null, 9.0).isEmpty(), "Rating filter");
        check(gameService.searchGames("Neon Frontier", null, null, 1.0).isEmpty(), "Unrated games excluded by rating filter");
        check(Double.valueOf(8.0).equals(reviewService.getAverageRating(seed.getId())), "Average rating");
        check(gameService.searchGames("Nonexistent " + UUID.randomUUID(), null, null, null).isEmpty(), "No search results");

        // UC3: Create a game, including its relations, in one transaction.
        String title = "UseCaseTest " + UUID.randomUUID();
        Game game = new Game();
        game.setTitle(title);
        game.setReleaseDate(LocalDate.of(2026, 1, 1));
        game.setGameMode(GameMode.BOTH);
        game.setDeveloper(catalogService.getAllDevelopers().getFirst());
        game.setPublisher(catalogService.getAllPublishers().getFirst());
        game.setGenres(new ArrayList<>(catalogService.getAllGenres().subList(0, 2)));
        game.setPlatforms(new ArrayList<>());
        for (Platform platform : catalogService.getAllPlatforms().subList(0, 2)) {
            game.getPlatforms().add(new GamePlatform(platform, game.getReleaseDate(), false));
        }

        expectFailure(SecurityException.class, () -> gameService.createGame(game), "User cannot create game");
        check(authService.login("admin", "admin123"), "Admin login");
        List<Genre> genres = game.getGenres();
        game.setGenres(List.of());
        expectFailure(IllegalArgumentException.class, () -> gameService.createGame(game), "Missing genres rejected");
        game.setGenres(genres);

        String invalidTitle = title + " invalid";
        try {
            int id = gameService.createGame(game);
            Game saved = gameService.getGameById(id);

            if (saved == null) {
                throw new IllegalStateException("Game not found.");
            }

            check(title.equals(saved.getTitle()), "Game committed");
            check(saved.getGenres().size() == 2, "Genres committed");
            check(saved.getPlatforms().size() == 2, "Platforms committed");
            check(reviewService.getAverageRating(id) == null, "No rating for new game");

            // Valid positive ID but no such genre: the game INSERT succeeds,
            // then the relation INSERT fails, so the entire transaction must roll back.
            game.setTitle(invalidTitle);
            game.setGenres(List.of(genres.getFirst(), new Genre(Integer.MAX_VALUE, "Invalid genre", null)));
            expectFailure(IllegalStateException.class, () -> gameService.createGame(game), "Invalid relation rejected");
            check(gameService.searchGames(invalidTitle, null, null, null).isEmpty(), "Game creation rolled back");

            // UC2: A user creates and updates only their own review.
            check(authService.login("user1", "user123"), "First reviewer login");
            check(reviewService.getMyReview(id) == null, "No own review yet");
            Review review = new Review();
            review.setGameId(id);
            review.setRating(8);
            review.setTitle("Test review");
            review.setReviewText("First review.");
            review.setHoursPlayed(5);
            Review created = reviewService.saveReview(review);
            check(created.getId() > 0 && "user1".equals(created.getUser().getUsername()), "Own review created");
            review.setRating(9);
            Review updated = reviewService.saveReview(review);
            check(updated.getId() == created.getId() && updated.getRating() == 9, "Own review updated");
            check(reviewService.getReviewsByGameId(id).size() == 1, "Only one review per user and game");

            review.setRating(11);
            expectFailure(IllegalArgumentException.class, () -> reviewService.saveReview(review), "Invalid rating rejected");
            Review own = reviewService.getMyReview(id);
            check(own != null && own.getRating() == 9, "Invalid review did not change data");
            review.setRating(8);
            review.setHoursPlayed(-1);
            expectFailure(IllegalArgumentException.class, () -> reviewService.saveReview(review), "Negative hours rejected");
            review.setHoursPlayed(5);

            check(authService.login("user2", "user123"), "Second reviewer login");
            // Even when the form supplies another author's review ID and User,
            // saveReview uses the logged-in user and the game ID instead.
            updated.setRating(8);
            Review second = reviewService.saveReview(updated);
            check(second.getId() != created.getId() && "user2".equals(second.getUser().getUsername()), "Review owner comes from session");
            check(reviewService.getReviewsByGameId(id).size() == 2, "Separate reviews by two users");
            check(Double.valueOf(8.5).equals(reviewService.getAverageRating(id)), "Fractional average rating");
            check(authService.login("user1", "user123"), "First reviewer re-login");
            own = reviewService.getMyReview(id);
            check(own != null && own.getRating() == 9, "Other user's review unchanged");

            authService.logout();
            expectFailure(SecurityException.class, () -> reviewService.saveReview(review), "Guest cannot save review");
            expectFailure(SecurityException.class, () -> gameService.searchGames(null, null, null, null), "Guest cannot search");
            expectFailure(SecurityException.class, () -> gameService.createGame(game), "Guest cannot create game");

        } finally {
            // Only temporary test games are deleted, with their reviews and relations.
            try (IUnitOfWork unitOfWork = factory.createUnitOfWork()) {
                IGameDao dao = unitOfWork.createGameDao();
                for (GameDataModel item : dao.getAllGames()) {
                    if (title.equals(item.getTitle()) || invalidTitle.equals(item.getTitle())) {
                        dao.deleteGame(item.getId());
                    }
                }
                unitOfWork.commit();
            }
        }

        System.out.println("All use case tests passed.");
    }

    private static void check(boolean condition, String name) {
        System.out.println(name + ": " + condition);
        if (!condition) {
            throw new IllegalStateException("Test failed: " + name);
        }
    }

    private static void expectFailure(Class<? extends RuntimeException> type, Runnable action, String name) {
        try {
            action.run();
        } catch (RuntimeException e) {
            if (!type.isInstance(e)) {
                throw e;
            }
            check(true, name);
            return;
        }
        check(false, name);
    }
}
