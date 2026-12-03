package cz.vis.dao.xml;

import cz.vis.dao.model.*;
import java.nio.file.Path;
import java.util.*;

public class XMLData {
    final Map<Integer, UserDataModel> users = new LinkedHashMap<>();
    final Map<Integer, DeveloperDataModel> developers = new LinkedHashMap<>();
    final Map<Integer, PublisherDataModel> publishers = new LinkedHashMap<>();
    final Map<Integer, GenreDataModel> genres = new LinkedHashMap<>();
    final Map<Integer, PlatformDataModel> platforms = new LinkedHashMap<>();
    final Map<Integer, GameDataModel> games = new LinkedHashMap<>();
    final Map<Integer, ReviewDataModel> reviews = new LinkedHashMap<>();
    final List<FavoriteDataModel> favorites = new ArrayList<>();
    int nextGameId;
    int nextReviewId;
    private final Path path;
    private boolean dirty;
    private boolean closed;

    public XMLData(Path path) {
        this.path = path;
        XMLMapper.load(path, this);
    }

    void changed() {
        ensureOpen();
        dirty = true;
    }

    void ensureOpen() {
        if (closed) {
            throw new IllegalStateException("Unit of work is closed.");
        }
    }

    public void commit() {
        ensureOpen();
        if (dirty) {
            XMLMapper.save(path, this);
            dirty = false;
        }
    }

    public void rollback() {
        ensureOpen();
        clear();
        XMLMapper.load(path, this);
        dirty = false;
    }

    public void close() {
        clear();
        closed = true;
    }

    private void clear() {
        users.clear();
        developers.clear();
        publishers.clear();
        genres.clear();
        platforms.clear();
        games.clear();
        reviews.clear();
        favorites.clear();
    }

    static <T> T require(Map<Integer, T> map, int id) {
        T item = map.get(id);
        if (item == null) {
            throw new IllegalStateException("Referenced ID not found: " + id);
        }
        return item;
    }
}
