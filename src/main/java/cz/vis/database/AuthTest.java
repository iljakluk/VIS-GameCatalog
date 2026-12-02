package cz.vis.database;

import cz.vis.domain.model.Role;
import cz.vis.domain.security.CurrentUser;
import cz.vis.service.*;
import cz.vis.unitofwork.IUnitOfWorkFactory;
import cz.vis.unitofwork.SQLUnitOfWorkFactory;

import java.sql.SQLException;

public class AuthTest {

    static void main() throws SQLException {

        DatabaseInitializer.initialize();
        DatabaseInitializer.insertTestData();

        IUnitOfWorkFactory factory = new SQLUnitOfWorkFactory();
        CurrentUser currentUser = new CurrentUser();
        IAuthService authService = new AuthService(factory, currentUser);
        IGameService gameService = new GameService(factory, currentUser);
        IReviewService reviewService = new ReviewService(factory, currentUser);
        ICatalogService catalogService = new CatalogService(factory, currentUser);

        check(!currentUser.isLoggedIn(), "Initially logged out");
        expectDenied(gameService::getAllGames, "Guest game access denied");
        expectDenied(() -> reviewService.getReviewsByGameId(1), "Guest review access denied");
        expectDenied(catalogService::getAllGenres, "Guest catalog access denied");
        expectDenied(currentUser::requireAdmin, "Guest admin access denied");

        check(!authService.login("missing-user", "user123"), "Unknown user rejected");
        check(!authService.login("user1", "wrong-password"), "Wrong login password rejected");
        check(!authService.login("", ""), "Empty login rejected");
        check(authService.login("user1", "user123"), "User login");
        check(currentUser.isLoggedIn() && currentUser.getUser().getRole() == Role.USER, "User role");
        check("user1".equals(currentUser.getUser().getUsername()), "Current user");
        check(!gameService.getAllGames().isEmpty(), "User game access");
        expectDenied(currentUser::requireAdmin, "User admin access denied");

        check(!authService.login("user1", "wrong-password") && !currentUser.isLoggedIn(), "Failed login clears session");
        check(authService.login("user2", "user123"), "Second user login");
        check("user2".equals(currentUser.getUser().getUsername()), "Current user changed");
        authService.logout();
        check(!currentUser.isLoggedIn() && currentUser.getUser() == null, "Logout");

        check(authService.login("admin", "admin123"), "Admin login");
        check(currentUser.getUser().getRole() == Role.ADMIN, "Admin role");
        currentUser.requireAdmin();
        check(true, "Admin access allowed");
        check(!gameService.getAllGames().isEmpty(), "Admin game access");
        authService.logout();
        expectDenied(gameService::getAllGames, "Access denied after logout");

        System.out.println("All authentication and authorization tests passed.");
    }

    private static void expectDenied(Runnable action, String name) {
        boolean denied = false;
        try {
            action.run();
        } catch (SecurityException _) {
            denied = true;
        }
        check(denied, name);
    }

    private static void check(boolean condition, String name) {
        System.out.println(name + ": " + condition);
        if (!condition) {
            throw new IllegalStateException("Test failed: " + name);
        }
    }
}
