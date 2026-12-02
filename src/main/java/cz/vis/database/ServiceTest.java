package cz.vis.database;

import cz.vis.domain.model.*;
import cz.vis.domain.security.CurrentUser;
import cz.vis.dao.model.GameDataModel;
import cz.vis.service.*;
import cz.vis.service.mapper.GameMapper;
import cz.vis.unitofwork.IUnitOfWorkFactory;
import cz.vis.unitofwork.SQLUnitOfWorkFactory;

import java.sql.SQLException;
import java.util.List;

public class ServiceTest {

    static void main() throws SQLException {

        DatabaseInitializer.initialize();
        DatabaseInitializer.insertTestData();

        IUnitOfWorkFactory factory = new SQLUnitOfWorkFactory();
        CurrentUser currentUser = new CurrentUser();
        IAuthService authService = new AuthService(factory, currentUser);
        if (!authService.login("user1", "user123")) {
            throw new IllegalStateException("Test user login failed.");
        }

        IGameService gameService = new GameService(factory, currentUser);
        IReviewService reviewService = new ReviewService(factory, currentUser);
        ICatalogService catalogService = new CatalogService(factory, currentUser);

        List<Game> games = gameService.getAllGames();
        check(games.size() >= 3, "Games loaded");

        Game game = games.stream()
                .filter(item -> "Kingdom of Ashes".equals(item.getTitle()))
                .findFirst()
                .orElseThrow();
        Game detail = gameService.getGameById(game.getId());
        check(detail != null && game.getTitle().equals(detail.getTitle()), "Game detail");
        check(gameService.getGameById(-1) == null, "Missing game");
        check(game.getGameMode() == GameMode.SINGLEPLAYER, "Game mode enum");
        check("Northwind Studio".equals(game.getDeveloper().getName()), "Developer mapping");
        check("Aurora Publishing".equals(game.getPublisher().getName()), "Publisher mapping");
        check(game.getGenres().size() == 2, "Genres mapping");
        check(game.getPlatforms().size() == 2, "Platforms mapping");
        check(game.getPlatforms().stream().anyMatch(item -> item.getPlatform().getPlatformType() == PlatformType.CONSOLE), "Platform type enum");

        List<Review> reviews = reviewService.getReviewsByGameId(game.getId());
        check(reviews.size() == 2, "Reviews loaded");
        check(reviews.stream().anyMatch(item -> "user1".equals(item.getUser().getUsername()) && item.getUser().getRole() == Role.USER && item.getRating() == 9), "Review and user mapping");

        check(catalogService.getAllDevelopers().size() >= 2, "Developers loaded");
        check(catalogService.getAllPublishers().size() >= 2, "Publishers loaded");
        check(catalogService.getAllGenres().size() >= 4, "Genres loaded");
        check(catalogService.getAllPlatforms().size() >= 3, "Platforms loaded");

        GameDataModel data = GameMapper.toDataModel(game);
        Game mapped = GameMapper.toDomain(data);
        check(game.getId() == mapped.getId() && game.getTitle().equals(mapped.getTitle())
                && game.getGameMode() == mapped.getGameMode()
                && game.getGenres().size() == mapped.getGenres().size()
                && game.getPlatforms().size() == mapped.getPlatforms().size(), "Game mapper round trip");

        authService.logout();
        System.out.println("All Service Layer tests passed.");
    }

    private static void check(boolean condition, String name) {
        System.out.println(name + ": " + condition);
        if (!condition) {
            throw new IllegalStateException("Test failed: " + name);
        }
    }
}
