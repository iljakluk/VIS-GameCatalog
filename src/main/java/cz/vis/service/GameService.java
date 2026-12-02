package cz.vis.service;

import cz.vis.dao.IGameDao;
import cz.vis.dao.IReviewDao;
import cz.vis.dao.model.GameDataModel;
import cz.vis.domain.model.Game;
import cz.vis.domain.model.GamePlatform;
import cz.vis.domain.model.Genre;
import cz.vis.service.mapper.GameMapper;
import cz.vis.domain.security.CurrentUser;
import cz.vis.unitofwork.IUnitOfWork;
import cz.vis.unitofwork.IUnitOfWorkFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public class GameService implements IGameService {

    private final IUnitOfWorkFactory unitOfWorkFactory;
    private final CurrentUser currentUser;

    public GameService(IUnitOfWorkFactory unitOfWorkFactory, CurrentUser currentUser) {
        this.unitOfWorkFactory = unitOfWorkFactory;
        this.currentUser = currentUser;
    }

    @Override
    public List<Game> getAllGames() {

        currentUser.requireLoggedInUser();

        try (IUnitOfWork unitOfWork = unitOfWorkFactory.createUnitOfWork()) {

            IGameDao dao = unitOfWork.createGameDao();

            List<GameDataModel> data = dao.getAllGames();
            List<Game> items = new ArrayList<>();

            for (GameDataModel item : data) {
                items.add(GameMapper.toDomain(item));
            }

            return items;
        }
    }

    @Override
    public Game getGameById(int id) {

        currentUser.requireLoggedInUser();

        try (IUnitOfWork unitOfWork = unitOfWorkFactory.createUnitOfWork()) {

            IGameDao dao = unitOfWork.createGameDao();

            GameDataModel data = dao.getGameById(id);

            if (data == null) {
                return null;
            }

            return GameMapper.toDomain(data);
        }
    }

    @Override
    public List<Game> searchGames(String title, Integer genreId, Integer platformId, Double minimumRating) {

        currentUser.requireLoggedInUser();

        if (minimumRating != null && (!Double.isFinite(minimumRating) || minimumRating < 1 || minimumRating > 10)) {
            throw new IllegalArgumentException("Minimum rating must be between 1 and 10.");
        }

        String query = title == null ? "" : title.trim().toLowerCase(Locale.ROOT);

        try (IUnitOfWork unitOfWork = unitOfWorkFactory.createUnitOfWork()) {

            IGameDao gameDao = unitOfWork.createGameDao();
            IReviewDao reviewDao = unitOfWork.createReviewDao();
            List<Game> games = new ArrayList<>();

            for (GameDataModel data : gameDao.getAllGames()) {
                Game game = GameMapper.toDomain(data);

                if (matchesFilters(game, query, genreId, platformId)
                        && matchesRating(game, minimumRating, reviewDao)) {
                    games.add(game);
                }
            }

            return games;
        }
    }

    private boolean matchesFilters(Game game, String query, Integer genreId, Integer platformId) {

        boolean matchesTitle = game.getTitle().toLowerCase(Locale.ROOT).contains(query);
        boolean matchesGenre = genreId == null || game.getGenres().stream()
                .anyMatch(genre -> genre.getId() == genreId);
        boolean matchesPlatform = platformId == null || game.getPlatforms().stream()
                .anyMatch(platform -> platform.getPlatform().getId() == platformId);

        return matchesTitle && matchesGenre && matchesPlatform;
    }

    private boolean matchesRating(Game game, Double minimumRating, IReviewDao reviewDao) {

        if (minimumRating == null) {
            return true;
        }

        Double average = reviewDao.getAverageRating(game.getId());
        return average != null && average >= minimumRating;
    }

    @Override
    public int createGame(Game game) {

        currentUser.requireAdmin();
        validateGame(game);

        GameDataModel data = GameMapper.toDataModel(game);

        try (IUnitOfWork unitOfWork = unitOfWorkFactory.createUnitOfWork()) {
            try {
                IGameDao gameDao = unitOfWork.createGameDao();
                int id = gameDao.createGame(data);
                unitOfWork.commit();
                return id;
            } catch (RuntimeException e) {
                unitOfWork.rollback();
                throw e;
            }
        }
    }

    @Override
    public void updateGame(Game game) {

        currentUser.requireAdmin();
        validateGame(game);

        if (game.getId() <= 0) {
            throw new IllegalArgumentException("Game ID is required.");
        }

        GameDataModel data = GameMapper.toDataModel(game);

        try (IUnitOfWork unitOfWork = unitOfWorkFactory.createUnitOfWork()) {
            try {
                IGameDao gameDao = unitOfWork.createGameDao();
                gameDao.updateGame(data);
                unitOfWork.commit();
            } catch (RuntimeException e) {
                unitOfWork.rollback();
                throw e;
            }
        }
    }

    private void validateGame(Game game) {

        if (game == null) {
            throw new IllegalArgumentException("Game is required.");
        }
        validateBasicDetails(game);
        validateOptionalDetails(game);
        validateRelations(game);
    }

    private void validateBasicDetails(Game game) {
        if (game.getTitle() == null || game.getTitle().isBlank() || game.getTitle().length() > 150) {
            throw new IllegalArgumentException("Game title must contain 1 to 150 characters.");
        }
        if (game.getReleaseDate() == null || game.getGameMode() == null) {
            throw new IllegalArgumentException("Release date and game mode are required.");
        }
        if (game.getDeveloper() == null || game.getDeveloper().getId() <= 0
                || game.getPublisher() == null || game.getPublisher().getId() <= 0) {
            throw new IllegalArgumentException("Developer and publisher are required.");
        }
    }

    private void validateOptionalDetails(Game game) {
        if (game.getAgeRating() != null && !List.of(3, 7, 12, 16, 18).contains(game.getAgeRating())) {
            throw new IllegalArgumentException("Invalid age rating.");
        }
        if ((game.getCoverUrl() != null && game.getCoverUrl().length() > 500)
                || (game.getWebsiteUrl() != null && game.getWebsiteUrl().length() > 500)) {
            throw new IllegalArgumentException("URL must not exceed 500 characters.");
        }
    }

    private void validateRelations(Game game) {
        if (game.getGenres() == null || game.getGenres().isEmpty()) {
            throw new IllegalArgumentException("Select at least one genre.");
        }
        if (game.getPlatforms() == null || game.getPlatforms().isEmpty()) {
            throw new IllegalArgumentException("Select at least one platform.");
        }

        validateGenres(game.getGenres());
        validatePlatforms(game.getPlatforms());
    }

    private void validateGenres(List<Genre> genres) {
        Set<Integer> genreIds = new HashSet<>();
        for (Genre genre : genres) {
            if (genre == null || genre.getId() <= 0 || !genreIds.add(genre.getId())) {
                throw new IllegalArgumentException("Invalid or duplicate genre.");
            }
        }
    }

    private void validatePlatforms(List<GamePlatform> platforms) {
        Set<Integer> platformIds = new HashSet<>();
        for (GamePlatform platform : platforms) {
            if (platform == null || platform.getPlatform() == null || platform.getPlatform().getId() <= 0
                    || platform.getReleaseDate() == null || platform.getPlatform().getPlatformType() == null
                    || !platformIds.add(platform.getPlatform().getId())) {
                throw new IllegalArgumentException("Invalid or duplicate platform, or missing release date.");
            }
        }
    }
}
