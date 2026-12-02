package cz.vis.ui;

import cz.vis.domain.model.Game;
import cz.vis.domain.model.GamePlatform;
import cz.vis.domain.model.Genre;
import cz.vis.domain.model.Platform;
import cz.vis.domain.model.Role;
import cz.vis.domain.model.User;
import cz.vis.domain.security.CurrentUser;
import cz.vis.service.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class MainForm extends JFrame {

    private final transient IAuthService authService;
    private final transient IGameService gameService;
    private final transient IReviewService reviewService;
    private final transient ICatalogService catalogService;
    private final transient IFavoriteService favoriteService;
    private final transient CurrentUser currentUser;
    private final transient Runnable onLogout;

    private final JTextField titleField = new JTextField(15);
    private final JComboBox<Genre> genreBox = new JComboBox<>();
    private final JComboBox<Platform> platformBox = new JComboBox<>();
    private final JComboBox<String> ratingBox = new JComboBox<>(new String[]{
            "Any", "1", "2", "3", "4", "5", "6", "7", "8", "9", "10"});
    private final JLabel resultLabel = new JLabel();
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"ID", "Title", "Developer", "Genres", "Platforms", "Rating / 10"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    public MainForm(IAuthService authService, IGameService gameService,
                    IReviewService reviewService, ICatalogService catalogService,
                    IFavoriteService favoriteService, CurrentUser currentUser, Runnable onLogout) {
        this.authService = authService;
        this.gameService = gameService;
        this.reviewService = reviewService;
        this.catalogService = catalogService;
        this.favoriteService = favoriteService;
        this.currentUser = currentUser;
        this.onLogout = onLogout;

        User user = currentUser.requireLoggedInUser();
        setTitle("GameCatalog");
        setSize(1100, 600);
        setMinimumSize(new Dimension(800, 450));
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        setContentPane(content);
        content.add(createTopPanel(user), BorderLayout.NORTH);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setMaxWidth(55);
        content.add(new JScrollPane(table), BorderLayout.CENTER);
        content.add(createButtonPanel(user), BorderLayout.SOUTH);

        loadFilters();
        loadGames();
    }

    private JPanel createTopPanel(User user) {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        JPanel header = new JPanel(new BorderLayout());
        header.add(new JLabel("Logged in: " + user.getUsername() + " (" + user.getRole() + ")"), BorderLayout.WEST);
        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(_ -> logout());
        header.add(logoutButton, BorderLayout.EAST);
        panel.add(header, BorderLayout.NORTH);

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filters.add(new JLabel("Title:"));
        filters.add(titleField);
        filters.add(new JLabel("Genre:"));
        filters.add(genreBox);
        filters.add(new JLabel("Platform:"));
        filters.add(platformBox);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.add(new JLabel("Min. rating:"));
        actions.add(ratingBox);
        JButton searchButton = new JButton("Search");
        searchButton.addActionListener(_ -> loadGames());
        actions.add(searchButton);
        JButton resetButton = new JButton("Reset");
        resetButton.addActionListener(_ -> resetFilters());
        actions.add(resetButton);
        titleField.addActionListener(_ -> loadGames());
        JPanel filterPanel = new JPanel(new GridLayout(2, 1));
        filterPanel.add(filters);
        filterPanel.add(actions);
        panel.add(filterPanel, BorderLayout.CENTER);
        panel.add(resultLabel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createButtonPanel(User user) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton detailButton = new JButton("View detail");
        detailButton.addActionListener(_ -> showDetail());
        JButton favoritesButton = new JButton("My favorites");
        favoritesButton.addActionListener(_ -> showFavorites());
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(_ -> loadGames());
        panel.add(detailButton);
        panel.add(favoritesButton);
        if (user.getRole() == Role.ADMIN) {
            JButton createButton = new JButton("Add game");
            createButton.addActionListener(_ -> showGameForm(false));
            JButton editButton = new JButton("Edit game");
            editButton.addActionListener(_ -> showGameForm(true));
            panel.add(createButton);
            panel.add(editButton);
        }
        panel.add(refreshButton);
        return panel;
    }

    private void loadFilters() {
        // ID 0 is only a UI placeholder for an unrestricted filter.
        Genre anyGenre = new Genre();
        anyGenre.setName("All genres");
        genreBox.addItem(anyGenre);
        for (Genre genre : catalogService.getAllGenres()) {
            genreBox.addItem(genre);
        }
        Platform anyPlatform = new Platform();
        anyPlatform.setName("All platforms");
        platformBox.addItem(anyPlatform);
        for (Platform platform : catalogService.getAllPlatforms()) {
            platformBox.addItem(platform);
        }
    }

    private void resetFilters() {
        titleField.setText("");
        genreBox.setSelectedIndex(0);
        platformBox.setSelectedIndex(0);
        ratingBox.setSelectedIndex(0);
        loadGames();
    }

    private void loadGames() {
        tableModel.setRowCount(0);
        resultLabel.setText(" ");
        try {
            Genre genre = (Genre) genreBox.getSelectedItem();
            Platform platform = (Platform) platformBox.getSelectedItem();
            Integer genreId = genre == null || genre.getId() == 0 ? null : genre.getId();
            Integer platformId = platform == null || platform.getId() == 0 ? null : platform.getId();
            Double rating = ratingBox.getSelectedIndex() == 0 ? null : (double) ratingBox.getSelectedIndex();
            List<Game> games = gameService.searchGames(titleField.getText(), genreId, platformId, rating);
            for (Game game : games) {
                addGameRow(game);
            }
            resultLabel.setText("Games found: " + games.size());
        } catch (RuntimeException e) {
            tableModel.setRowCount(0);
            showError(e);
        }
    }

    private void addGameRow(Game game) {
        String genres = game.getGenres().stream().map(Genre::getName).collect(Collectors.joining(", "));
        String platforms = game.getPlatforms().stream().map(GamePlatform::getPlatform)
                .map(Platform::getName).collect(Collectors.joining(", "));
        Double average = reviewService.getAverageRating(game.getId());
        String rating = average == null ? "Not rated" : String.format(Locale.ROOT, "%.1f", average);
        tableModel.addRow(new Object[]{game.getId(), game.getTitle(), game.getDeveloper().getName(),
                genres, platforms, rating});
    }

    private Integer getSelectedGameId() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a game first.");
            return null;
        }
        return (Integer) tableModel.getValueAt(row, 0);
    }

    private void showDetail() {
        Integer id = getSelectedGameId();
        if (id == null) {
            return;
        }
        try {
            new GameDetailForm(this, id, gameService, reviewService, favoriteService).setVisible(true);
            loadGames();
        } catch (RuntimeException e) {
            showError(e);
        }
    }

    private void showFavorites() {
        try {
            new FavoritesForm(this, favoriteService).setVisible(true);
        } catch (RuntimeException e) {
            showError(e);
        }
    }

    private void showGameForm(boolean edit) {
        try {
            currentUser.requireAdmin();
            Game game = null;
            if (edit) {
                Integer id = getSelectedGameId();
                if (id == null) {
                    return;
                }
                game = gameService.getGameById(id);
                if (game == null) {
                    throw new IllegalStateException("Game not found.");
                }
            }
            new GameForm(this, gameService, catalogService, game).setVisible(true);
            loadGames();
        } catch (RuntimeException e) {
            showError(e);
        }
    }

    private void logout() {
        authService.logout();
        dispose();
        onLogout.run();
    }

    private void showError(RuntimeException e) {
        JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}
