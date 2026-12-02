package cz.vis;

import cz.vis.database.DatabaseInitializer;
import cz.vis.domain.security.CurrentUser;
import cz.vis.service.*;
import cz.vis.ui.LoginForm;
import cz.vis.ui.MainForm;
import cz.vis.unitofwork.IUnitOfWorkFactory;
import cz.vis.unitofwork.SQLUnitOfWorkFactory;

import javax.swing.*;
import java.sql.SQLException;

public class Main {

    static void main() throws SQLException {
        DatabaseInitializer.initialize();
        DatabaseInitializer.insertTestData();

        IUnitOfWorkFactory factory = new SQLUnitOfWorkFactory();
        CurrentUser currentUser = new CurrentUser();

        IAuthService authService = new AuthService(factory, currentUser);
        IGameService gameService = new GameService(factory, currentUser);
        IReviewService reviewService = new ReviewService(factory, currentUser);
        ICatalogService catalogService = new CatalogService(factory, currentUser);
        IFavoriteService favoriteService = new FavoriteService(factory, currentUser);

        SwingUtilities.invokeLater(() -> showLogin(authService, gameService,
                reviewService, catalogService, favoriteService, currentUser));
    }

    private static void showLogin(IAuthService authService, IGameService gameService,
                                  IReviewService reviewService, ICatalogService catalogService,
                                  IFavoriteService favoriteService, CurrentUser currentUser) {
        LoginForm loginForm = new LoginForm(authService, () -> {
            MainForm mainForm = new MainForm(authService, gameService, reviewService,
                    catalogService, favoriteService, currentUser,
                    () -> showLogin(authService, gameService, reviewService,
                            catalogService, favoriteService, currentUser));
            mainForm.setVisible(true);
        });
        loginForm.setVisible(true);
    }
}
