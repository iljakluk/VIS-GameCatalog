package cz.vis.ui;

import cz.vis.domain.model.Game;
import cz.vis.domain.model.GamePlatform;
import cz.vis.domain.model.Genre;
import cz.vis.domain.model.Review;
import cz.vis.service.IFavoriteService;
import cz.vis.service.IGameService;
import cz.vis.service.IReviewService;

import javax.swing.*;
import java.awt.*;
import java.util.Locale;
import java.util.stream.Collectors;

public class GameDetailForm extends JDialog {

    private final int gameId;
    private final transient IGameService gameService;
    private final transient IReviewService reviewService;
    private final transient IFavoriteService favoriteService;
    private final JTextArea details = new JTextArea();
    private final JTextArea reviews = new JTextArea();
    private final JButton reviewButton = new JButton("Write review");

    public GameDetailForm(JFrame owner, int gameId, IGameService gameService,
                          IReviewService reviewService, IFavoriteService favoriteService) {
        super(owner, "Game detail", true);
        this.gameId = gameId;
        this.gameService = gameService;
        this.reviewService = reviewService;
        this.favoriteService = favoriteService;

        setSize(760, 650);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(owner);
        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        setContentPane(content);

        configureTextArea(details);
        configureTextArea(reviews);
        JScrollPane detailPane = new JScrollPane(details);
        detailPane.setBorder(BorderFactory.createTitledBorder("Game information"));
        JScrollPane reviewPane = new JScrollPane(reviews);
        reviewPane.setBorder(BorderFactory.createTitledBorder("Reviews"));
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, detailPane, reviewPane);
        split.setResizeWeight(0.55);
        split.setDividerLocation(290);
        content.add(split, BorderLayout.CENTER);

        JPanel buttons = new JPanel();
        reviewButton.addActionListener(_ -> openReviewForm());
        JButton favoriteButton = new JButton("Add to favorites");
        favoriteButton.addActionListener(_ -> addFavorite());
        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(_ -> dispose());
        buttons.add(reviewButton);
        buttons.add(favoriteButton);
        buttons.add(closeButton);
        content.add(buttons, BorderLayout.SOUTH);
        loadDetails();
    }

    private void configureTextArea(JTextArea area) {
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setMargin(new Insets(8, 8, 8, 8));
    }

    private void loadDetails() {
        Game game = gameService.getGameById(gameId);
        if (game == null) {
            throw new IllegalStateException("Game not found.");
        }
        setTitle(game.getTitle());
        Double average = reviewService.getAverageRating(gameId);
        String rating = average == null ? "Not rated" : String.format(Locale.ROOT, "%.1f / 10", average);
        String genres = game.getGenres().stream().map(Genre::getName).collect(Collectors.joining(", "));

        StringBuilder text = new StringBuilder();
        text.append(game.getTitle()).append("\n\n");
        text.append("Average rating: ").append(rating).append('\n');
        text.append("Developer: ").append(game.getDeveloper().getName()).append('\n');
        text.append("Publisher: ").append(game.getPublisher().getName()).append('\n');
        text.append("Release date: ").append(game.getReleaseDate()).append('\n');
        text.append("Game mode: ").append(game.getGameMode()).append('\n');
        text.append("Age rating: ").append(game.getAgeRating() == null ? "Not specified" : game.getAgeRating()).append('\n');
        text.append("Genres: ").append(genres).append('\n');
        text.append("Platforms:\n");
        for (GamePlatform platform : game.getPlatforms()) {
            text.append("  ").append(platform.getPlatform().getName()).append(" - ")
                    .append(platform.getReleaseDate()).append(", crossplay: ")
                    .append(platform.isCrossplaySupported() ? "Yes" : "No").append('\n');
        }
        text.append("\nDescription:\n").append(value(game.getDescription())).append('\n');
        text.append("\nWebsite: ").append(value(game.getWebsiteUrl())).append('\n');
        text.append("Cover URL: ").append(value(game.getCoverUrl()));
        details.setText(text.toString());
        details.setCaretPosition(0);
        loadReviews();
        reviewButton.setText(reviewService.getMyReview(gameId) == null ? "Write review" : "Edit my review");
    }

    private void loadReviews() {
        StringBuilder text = new StringBuilder();
        for (Review review : reviewService.getReviewsByGameId(gameId)) {
            text.append(review.getUser().getUsername()).append(" - ").append(review.getRating()).append(" / 10\n");
            if (review.isContainsSpoilers()) {
                text.append("[Contains spoilers]\n");
            }
            text.append(value(review.getTitle())).append('\n');
            text.append(value(review.getReviewText())).append('\n');
            if (review.getHoursPlayed() != null) {
                text.append("Hours played: ").append(review.getHoursPlayed()).append('\n');
            }
            text.append("\n--------------------\n\n");
        }
        reviews.setText(text.isEmpty() ? "No reviews yet." : text.toString());
        reviews.setCaretPosition(0);
    }

    private String value(String text) {
        return text == null ? "" : text;
    }

    private void openReviewForm() {
        try {
            new ReviewForm(this, gameId, reviewService).setVisible(true);
            loadDetails();
        } catch (RuntimeException e) {
            showError(e);
        }
    }

    private void addFavorite() {
        String note = JOptionPane.showInputDialog(this, "Personal note (optional):");
        if (note == null) {
            return;
        }
        try {
            favoriteService.addFavorite(gameId, note.isBlank() ? null : note.trim());
            JOptionPane.showMessageDialog(this, "Game added to favorites.");
        } catch (RuntimeException e) {
            showError(e);
        }
    }

    private void showError(RuntimeException e) {
        JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}
