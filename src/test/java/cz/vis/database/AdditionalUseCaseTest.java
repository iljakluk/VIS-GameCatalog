package cz.vis.database;

import cz.vis.domain.model.*;
import cz.vis.domain.security.CurrentUser;
import cz.vis.service.*;
import cz.vis.unitofwork.IUnitOfWork;
import cz.vis.unitofwork.IUnitOfWorkFactory;
import cz.vis.unitofwork.SQLUnitOfWorkFactory;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class AdditionalUseCaseTest {

    static void main() throws SQLException {

        TestDatabase.initialize();

        run(new SQLUnitOfWorkFactory());
    }

    static void run(IUnitOfWorkFactory factory) {
        CurrentUser currentUser = new CurrentUser();
        IAuthService authService = new AuthService(factory, currentUser);
        IGameService gameService = new GameService(factory, currentUser);
        IReviewService reviewService = new ReviewService(factory, currentUser);
        ICatalogService catalogService = new CatalogService(factory, currentUser);
        IFavoriteService favoriteService = new FavoriteService(factory, currentUser);

        check(authService.login("admin", "admin123"), "Admin login");
        Game game = new Game();
        game.setTitle("AdditionalUseCaseTest " + UUID.randomUUID());
        game.setReleaseDate(LocalDate.of(2026, 1, 1));
        game.setGameMode(GameMode.BOTH);
        game.setDeveloper(catalogService.getAllDevelopers().getFirst());
        game.setPublisher(catalogService.getAllPublishers().getFirst());
        game.setGenres(List.of(catalogService.getAllGenres().getFirst()));
        game.setPlatforms(List.of(new GamePlatform(catalogService.getAllPlatforms().getFirst(), game.getReleaseDate(), false)));

        int id = gameService.createGame(game);
        try {
            testFavorites(authService, favoriteService, id);
            testUpdate(authService, gameService, reviewService, catalogService, id);

            authService.logout();
            expectFailure(SecurityException.class, favoriteService::getMyFavorites, "Guest cannot list favorites");
            expectFailure(SecurityException.class, () -> favoriteService.addFavorite(id, null), "Guest cannot add favorite");
            expectFailure(SecurityException.class, () -> favoriteService.removeFavorite(id), "Guest cannot remove favorite");
            expectFailure(SecurityException.class, () -> gameService.updateGame(game), "Guest cannot update game");
        } finally {
            try (IUnitOfWork unitOfWork = factory.createUnitOfWork()) {
                unitOfWork.createGameDao().deleteGame(id);
                unitOfWork.commit();
            }
        }

        System.out.println("All additional use case tests passed.");
    }

    private static void testFavorites(IAuthService auth, IFavoriteService favorites, int id) {

        check(auth.login("user1", "user123"), "First user login");
        favorites.addFavorite(id, "Play later");
        check(favorites.getMyFavorites().stream().anyMatch(f -> f.getGame().getId() == id && "Play later".equals(f.getPersonalNote())), "Favorite and note persisted");
        expectFailure(IllegalArgumentException.class, () -> favorites.addFavorite(id, "Duplicate"), "Duplicate favorite rejected");
        expectFailure(IllegalArgumentException.class, () -> favorites.addFavorite(-1, null), "Missing game rejected");
        check(auth.login("user2", "user123"), "Second user login");
        check(!hasFavorite(favorites, id), "Other user's favorite is hidden");
        favorites.removeFavorite(id);
        favorites.addFavorite(id, "Second user's note");
        check(hasFavorite(favorites, id), "Second user can add same game");
        favorites.removeFavorite(id);
        check(!hasFavorite(favorites, id), "Second user removed own favorite");
        check(auth.login("user1", "user123"), "First user re-login");
        check(hasFavorite(favorites, id), "First user's favorite unchanged");
        favorites.removeFavorite(id);
        check(!hasFavorite(favorites, id), "First user removed own favorite");
    }

    private static boolean hasFavorite(IFavoriteService favorites, int id) {
        return favorites.getMyFavorites().stream().anyMatch(f -> f.getGame().getId() == id);
    }

    private static void testUpdate(IAuthService auth, IGameService games, IReviewService reviews, ICatalogService catalog, int id) {

        Game game = Objects.requireNonNull(games.getGameById(id), "Game not found.");
        expectFailure(SecurityException.class, () -> games.updateGame(game), "User cannot update game");
        Review review = new Review();
        review.setGameId(id);
        review.setRating(8);
        int reviewId = reviews.saveReview(review).getId();

        check(auth.login("admin", "admin123"), "Admin re-login");
        String updatedTitle = game.getTitle() + " updated";
        game.setTitle(updatedTitle);
        game.setDescription("Updated description");
        List<Genre> genres = catalog.getAllGenres().subList(1, 3);
        List<GamePlatform> platforms = List.of(new GamePlatform(catalog.getAllPlatforms().getLast(), game.getReleaseDate().plusDays(1), true));
        game.setGenres(genres);
        game.setPlatforms(platforms);
        games.updateGame(game);

        Game saved = Objects.requireNonNull(games.getGameById(id), "Game not found.");
        check(updatedTitle.equals(saved.getTitle()) && "Updated description".equals(saved.getDescription()), "Game update committed");
        check(saved.getGenres().size() == 2 && saved.getGenres().stream().allMatch(g -> genres.stream().anyMatch(expected -> expected.getId() == g.getId())), "Updated genres committed");
        check(saved.getPlatforms().size() == 1 && saved.getPlatforms().getFirst().getPlatform().getId() == platforms.getFirst().getPlatform().getId() && saved.getPlatforms().getFirst().isCrossplaySupported() && saved.getPlatforms().getFirst().getReleaseDate().equals(platforms.getFirst().getReleaseDate()), "Updated platform committed");
        check(reviews.getReviewsByGameId(id).stream().anyMatch(r -> r.getId() == reviewId), "Existing review preserved");

        game.setTitle(updatedTitle + " invalid");
        game.setGenres(List.of(genres.getFirst(), new Genre(Integer.MAX_VALUE, "Invalid genre", null)));
        expectFailure(IllegalStateException.class, () -> games.updateGame(game), "Invalid update relation rejected");
        Game restored = Objects.requireNonNull(games.getGameById(id), "Game not found.");
        check(updatedTitle.equals(restored.getTitle()) && restored.getGenres().size() == 2 && restored.getPlatforms().size() == 1, "Game update rolled back");
        check(restored.getGenres().stream().allMatch(g -> genres.stream().anyMatch(expected -> expected.getId() == g.getId())), "Original genres preserved after rollback");

        game.setGenres(List.of());
        expectFailure(IllegalArgumentException.class, () -> games.updateGame(game), "Missing genres rejected");
        game.setGenres(genres);
        game.setId(Integer.MAX_VALUE);
        expectFailure(IllegalStateException.class, () -> games.updateGame(game), "Missing game update rejected");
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
