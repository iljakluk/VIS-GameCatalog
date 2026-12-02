package cz.vis.ui;

import cz.vis.domain.model.Developer;
import cz.vis.domain.model.Game;
import cz.vis.domain.model.GameMode;
import cz.vis.domain.model.GamePlatform;
import cz.vis.domain.model.Genre;
import cz.vis.domain.model.Platform;
import cz.vis.domain.model.Publisher;
import cz.vis.service.ICatalogService;
import cz.vis.service.IGameService;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class GameForm extends JDialog {

    private final transient IGameService gameService;
    private final transient Game existingGame;
    private final JTextField titleField = new JTextField();
    private final JTextField releaseDateField = new JTextField();
    private final JTextArea descriptionField = new JTextArea(4, 35);
    private final JTextField coverField = new JTextField();
    private final JTextField websiteField = new JTextField();
    private final JComboBox<Developer> developerBox = new JComboBox<>();
    private final JComboBox<Publisher> publisherBox = new JComboBox<>();
    private final JComboBox<GameMode> modeBox = new JComboBox<>(GameMode.values());
    private static final String NOT_SPECIFIED = "Not specified";
    private final JComboBox<String> ageBox = new JComboBox<>(new String[]{NOT_SPECIFIED, "3", "7", "12", "16", "18"});
    private final JList<Genre> genreList = new JList<>();
    private final List<PlatformRow> platformRows = new ArrayList<>();

    public GameForm(JFrame owner, IGameService gameService, ICatalogService catalogService, Game existingGame) {
        super(owner, existingGame == null ? "Add game" : "Edit game", true);
        this.gameService = gameService;
        this.existingGame = existingGame;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        for (Developer developer : catalogService.getAllDevelopers()) {
            developerBox.addItem(developer);
        }
        for (Publisher publisher : catalogService.getAllPublishers()) {
            publisherBox.addItem(publisher);
        }
        genreList.setListData(catalogService.getAllGenres().toArray(new Genre[0]));
        genreList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        genreList.setVisibleRowCount(5);

        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        setContentPane(content);
        JPanel fields = new JPanel();
        fields.setLayout(new BoxLayout(fields, BoxLayout.Y_AXIS));
        fields.add(createBasicPanel());
        fields.add(createDescriptionPanel());
        fields.add(createGenrePanel());
        fields.add(createPlatformPanel(catalogService.getAllPlatforms()));
        content.add(new JScrollPane(fields), BorderLayout.CENTER);

        JPanel buttons = new JPanel();
        JButton saveButton = new JButton("Save game");
        saveButton.addActionListener(_ -> saveGame());
        JButton cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(_ -> dispose());
        buttons.add(saveButton);
        buttons.add(cancelButton);
        content.add(buttons, BorderLayout.SOUTH);

        loadExistingGame();
        int screenHeight = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds().height;
        setSize(780, Math.min(760, screenHeight - 40));
        setMinimumSize(new Dimension(620, 480));
        setLocationRelativeTo(owner);
    }

    private JPanel createBasicPanel() {
        JPanel fields = new JPanel(new GridLayout(8, 2, 8, 8));
        fields.setBorder(BorderFactory.createTitledBorder("Basic information"));
        fields.add(new JLabel("Title:"));
        fields.add(titleField);
        fields.add(new JLabel("Release date (YYYY-MM-DD):"));
        fields.add(releaseDateField);
        fields.add(new JLabel("Developer:"));
        fields.add(developerBox);
        fields.add(new JLabel("Publisher:"));
        fields.add(publisherBox);
        fields.add(new JLabel("Game mode:"));
        fields.add(modeBox);
        fields.add(new JLabel("Age rating:"));
        fields.add(ageBox);
        fields.add(new JLabel("Cover URL (optional):"));
        fields.add(coverField);
        fields.add(new JLabel("Website URL (optional):"));
        fields.add(websiteField);
        return fields;
    }

    private JPanel createDescriptionPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Description (optional)"));
        descriptionField.setLineWrap(true);
        descriptionField.setWrapStyleWord(true);
        panel.add(new JScrollPane(descriptionField));
        return panel;
    }

    private JPanel createGenrePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Genres (Ctrl + click for multiple)"));
        panel.add(new JScrollPane(genreList));
        return panel;
    }

    private JPanel createPlatformPanel(List<Platform> platforms) {
        JPanel panel = new JPanel(new GridLayout(0, 3, 8, 6));
        panel.setBorder(BorderFactory.createTitledBorder("Platforms (check at least one)"));
        panel.add(new JLabel("Platform"));
        panel.add(new JLabel("Release date (YYYY-MM-DD)"));
        panel.add(new JLabel("Crossplay"));
        for (Platform platform : platforms) {
            JCheckBox selected = new JCheckBox(platform.getName());
            JTextField date = new JTextField();
            JCheckBox crossplay = new JCheckBox();
            platformRows.add(new PlatformRow(platform, selected, date, crossplay));
            panel.add(selected);
            panel.add(date);
            panel.add(crossplay);
        }
        return panel;
    }

    private void loadExistingGame() {
        if (existingGame == null) {
            return;
        }
        titleField.setText(existingGame.getTitle());
        releaseDateField.setText(existingGame.getReleaseDate().toString());
        descriptionField.setText(existingGame.getDescription());
        coverField.setText(existingGame.getCoverUrl());
        websiteField.setText(existingGame.getWebsiteUrl());
        modeBox.setSelectedItem(existingGame.getGameMode());
        ageBox.setSelectedItem(existingGame.getAgeRating() == null ? NOT_SPECIFIED : existingGame.getAgeRating().toString());
        selectDeveloperAndPublisher();
        selectGenres();
        selectPlatforms();
    }

    private void selectDeveloperAndPublisher() {
        for (int i = 0; i < developerBox.getItemCount(); i++) {
            if (developerBox.getItemAt(i).getId() == existingGame.getDeveloper().getId()) {
                developerBox.setSelectedIndex(i);
                break;
            }
        }
        for (int i = 0; i < publisherBox.getItemCount(); i++) {
            if (publisherBox.getItemAt(i).getId() == existingGame.getPublisher().getId()) {
                publisherBox.setSelectedIndex(i);
                break;
            }
        }
    }

    private void selectGenres() {
        for (int i = 0; i < genreList.getModel().getSize(); i++) {
            Genre genre = genreList.getModel().getElementAt(i);
            if (existingGame.getGenres().stream().anyMatch(item -> item.getId() == genre.getId())) {
                genreList.addSelectionInterval(i, i);
            }
        }
    }

    private void selectPlatforms() {
        for (PlatformRow row : platformRows) {
            for (GamePlatform item : existingGame.getPlatforms()) {
                if (item.getPlatform().getId() == row.platform().getId()) {
                    row.selected().setSelected(true);
                    row.date().setText(item.getReleaseDate().toString());
                    row.crossplay().setSelected(item.isCrossplaySupported());
                    break;
                }
            }
        }
    }

    private Game readGame() {
        Game game = new Game();
        if (existingGame != null) {
            game.setId(existingGame.getId());
            game.setCreatedAt(existingGame.getCreatedAt());
            game.setUpdatedAt(existingGame.getUpdatedAt());
        }
        game.setTitle(titleField.getText().trim());
        game.setReleaseDate(LocalDate.parse(releaseDateField.getText().trim()));
        game.setDescription(descriptionField.getText().trim());
        game.setCoverUrl(coverField.getText().trim());
        game.setWebsiteUrl(websiteField.getText().trim());
        game.setDeveloper((Developer) developerBox.getSelectedItem());
        game.setPublisher((Publisher) publisherBox.getSelectedItem());
        game.setGameMode((GameMode) modeBox.getSelectedItem());
        String age = (String) ageBox.getSelectedItem();
        game.setAgeRating(age == null || NOT_SPECIFIED.equals(age) ? null : Integer.valueOf(age));
        game.setGenres(new ArrayList<>(genreList.getSelectedValuesList()));
        game.setPlatforms(readPlatforms());
        return game;
    }

    private List<GamePlatform> readPlatforms() {
        List<GamePlatform> platforms = new ArrayList<>();
        for (PlatformRow row : platformRows) {
            if (row.selected().isSelected()) {
                LocalDate date = LocalDate.parse(row.date().getText().trim());
                platforms.add(new GamePlatform(row.platform(), date, row.crossplay().isSelected()));
            }
        }
        return platforms;
    }

    private void saveGame() {
        try {
            Game game = readGame();
            if (existingGame == null) {
                gameService.createGame(game);
            } else {
                gameService.updateGame(game);
            }
            dispose();
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, "Enter valid release dates in YYYY-MM-DD format: " + e.getParsedString(), "Error", JOptionPane.ERROR_MESSAGE);
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private record PlatformRow(Platform platform, JCheckBox selected, JTextField date, JCheckBox crossplay) {
    }
}
