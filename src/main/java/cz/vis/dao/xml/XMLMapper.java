package cz.vis.dao.xml;

import cz.vis.dao.model.*;
import org.w3c.dom.*;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.*;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.xml.sax.SAXException;
import java.io.IOException;
import java.nio.file.*;
import java.time.*;
import java.util.*;

public final class XMLMapper {
    private static final String USER_ID = "userId";
    private static final String ACTIVE = "active";
    private static final String RELEASE_DATE = "releaseDate";
    private static final String GAME_ID = "gameId";
    private static final String WEBSITE_URL = "websiteUrl";
    private static final String UPDATED_AT = "updatedAt";
    private static final String CREATED_AT = "createdAt";
    private static final String FOUNDED_YEAR = "foundedYear";
    private static final String TITLE = "title";
    private static final String DESCRIPTION = "description";
    private static final String COUNTRY = "country";

    private XMLMapper() {
    }

    public static void load(Path path, XMLData data) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
            Element root = factory.newDocumentBuilder().parse(path.toFile()).getDocumentElement();
            if (!"gameCatalog".equals(root.getTagName())) {
                throw new IllegalStateException("Invalid XML catalog.");
            }
            readEntities(root, data);
            readRelations(root, data);
            data.nextGameId = integer(root, "nextGameId");
            data.nextReviewId = integer(root, "nextReviewId");
        } catch (ParserConfigurationException | SAXException | IOException e) {
            throw new IllegalStateException("Unable to load XML catalog.", e);
        }
    }

    private static void readEntities(Element root, XMLData data) {
        readUsers(root, data);
        readDevelopers(root, data);
        readPublishers(root, data);
        readGenres(root, data);
        readPlatforms(root, data);
        readGames(root, data);
        readReviews(root, data);
    }

    private static void readUsers(Element root, XMLData data) {
        for (Element row : rows(root, "user")) {
            UserDataModel item = new UserDataModel(
                    integer(row, "id"),
                    value(row, "username"),
                    value(row, "password"),
                    value(row, "role"),
                    value(row, "email"),
                    value(row, "displayName"),
                    value(row, "bio"),
                    time(row, CREATED_AT),
                    Boolean.parseBoolean(value(row, ACTIVE)));
            data.users.put(item.getId(), item);
        }
    }

    private static void readDevelopers(Element root, XMLData data) {
        for (Element row : rows(root, "developer")) {
            DeveloperDataModel item = new DeveloperDataModel(
                    integer(row, "id"),
                    value(row, "name"),
                    value(row, DESCRIPTION),
                    value(row, COUNTRY),
                    optionalInt(row, FOUNDED_YEAR),
                    value(row, WEBSITE_URL),
                    Boolean.parseBoolean(value(row, ACTIVE)));
            data.developers.put(item.getId(), item);
        }
    }

    private static void readPublishers(Element root, XMLData data) {
        for (Element row : rows(root, "publisher")) {
            PublisherDataModel item = new PublisherDataModel(
                    integer(row, "id"),
                    value(row, "name"),
                    value(row, DESCRIPTION),
                    value(row, COUNTRY),
                    optionalInt(row, FOUNDED_YEAR),
                    value(row, WEBSITE_URL),
                    Boolean.parseBoolean(value(row, ACTIVE)));
            data.publishers.put(item.getId(), item);
        }
    }

    private static void readGenres(Element root, XMLData data) {
        for (Element row : rows(root, "genre")) {
            GenreDataModel item = new GenreDataModel(
                    integer(row, "id"),
                    value(row, "name"),
                    value(row, DESCRIPTION));
            data.genres.put(item.getId(), item);
        }
    }

    private static void readPlatforms(Element root, XMLData data) {
        for (Element row : rows(root, "platform")) {
            PlatformDataModel item = new PlatformDataModel(
                    integer(row, "id"),
                    value(row, "name"),
                    value(row, "manufacturer"),
                    date(row),
                    value(row, "platformType"),
                    value(row, DESCRIPTION));
            data.platforms.put(item.getId(), item);
        }
    }

    private static void readGames(Element root, XMLData data) {
        for (Element row : rows(root, "game")) {
            GameDataModel item = new GameDataModel(
                    integer(row, "id"),
                    value(row, TITLE),
                    value(row, DESCRIPTION),
                    date(row),
                    XMLData.require(data.developers, integer(row, "developerId")),
                    XMLData.require(data.publishers, integer(row, "publisherId")),
                    optionalInt(row, "ageRating"),
                    value(row, "gameMode"),
                    value(row, "coverUrl"),
                    value(row, WEBSITE_URL),
                    time(row, CREATED_AT),
                    time(row, UPDATED_AT),
                    new ArrayList<>(),
                    new ArrayList<>());
            data.games.put(item.getId(), item);
        }
    }

    private static void readReviews(Element root, XMLData data) {
        for (Element row : rows(root, "review")) {
            ReviewDataModel item = new ReviewDataModel(
                    integer(row, "id"),
                    XMLData.require(data.users, integer(row, USER_ID)),
                    integer(row, GAME_ID),
                    integer(row, "rating"),
                    value(row, "reviewText"),
                    time(row, CREATED_AT),
                    value(row, TITLE),
                    optionalInt(row, "hoursPlayed"),
                    Boolean.parseBoolean(value(row, "containsSpoilers")),
                    time(row, UPDATED_AT));
            data.reviews.put(item.getId(), item);
        }
    }

    private static void readRelations(Element root, XMLData data) {
        for (Element row : rows(root, "gameGenre")) {
            GameDataModel game = XMLData.require(data.games, integer(row, GAME_ID));
            game.getGenres().add(XMLData.require(data.genres, integer(row, "genreId")));
        }
        for (Element row : rows(root, "gamePlatform")) {
            GameDataModel game = XMLData.require(data.games, integer(row, GAME_ID));
            PlatformDataModel platform = XMLData.require(data.platforms, integer(row, "platformId"));
            game.getPlatforms().add(new GamePlatformDataModel(platform, date(row),
                    Boolean.parseBoolean(value(row, "crossplaySupported"))));
        }
        for (Element row : rows(root, "favorite")) {
            int userId = integer(row, USER_ID);
            XMLData.require(data.users, userId);
            GameDataModel game = XMLData.require(data.games, integer(row, GAME_ID));
            data.favorites.add(new FavoriteDataModel(userId, game, time(row, "addedAt"), value(row, "personalNote")));
        }
        for (GameDataModel game : data.games.values()) {
            game.getGenres().sort(Comparator.comparing(GenreDataModel::getName));
            game.getPlatforms().sort(Comparator.comparing(item -> item.getPlatform().getName()));
        }
    }

    public static void save(Path path, XMLData data) {
        Path target = path.toAbsolutePath();
        Path temporary = null;
        try {
            Document document = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
            Element root = document.createElement("gameCatalog");
            document.appendChild(root);
            set(root, "nextGameId", data.nextGameId);
            set(root, "nextReviewId", data.nextReviewId);
            writeEntities(root, data);
            writeRelations(root, data);
            TransformerFactory factory = TransformerFactory.newInstance();
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            Transformer transformer = factory.newTransformer();
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
            temporary = Files.createTempFile(target.getParent(), "game-catalog-", ".tmp");
            transformer.transform(new DOMSource(document), new StreamResult(temporary.toFile()));
            Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (ParserConfigurationException | TransformerException | IOException e) {
            throw new IllegalStateException("Unable to save XML catalog.", e);
        } finally {
            if (temporary != null) {
                try {
                    Files.deleteIfExists(temporary);
                } catch (IOException _) {
                    // The original catalog is not affected by a leftover temporary file.
                }
            }
        }
    }

    private static void writeEntities(Element root, XMLData data) {
        writeUsers(root, data);
        writeDevelopers(root, data);
        writePublishers(root, data);
        writeGenres(root, data);
        writePlatforms(root, data);
        writeGames(root, data);
        writeReviews(root, data);
    }

    private static void writeUsers(Element root, XMLData data) {
        for (UserDataModel item : data.users.values()) {
            Element row = append(root, "user");
            set(row, "id", item.getId());
            set(row, "username", item.getUsername());
            set(row, "password", item.getPassword());
            set(row, "role", item.getRole());
            set(row, "email", item.getEmail());
            set(row, "displayName", item.getDisplayName());
            set(row, "bio", item.getBio());
            set(row, CREATED_AT, item.getCreatedAt());
            set(row, ACTIVE, item.isActive());
        }
    }

    private static void writeDevelopers(Element root, XMLData data) {
        for (DeveloperDataModel item : data.developers.values()) {
            Element row = append(root, "developer");
            set(row, "id", item.getId());
            set(row, "name", item.getName());
            set(row, DESCRIPTION, item.getDescription());
            set(row, COUNTRY, item.getCountry());
            set(row, FOUNDED_YEAR, item.getFoundedYear());
            set(row, WEBSITE_URL, item.getWebsiteUrl());
            set(row, ACTIVE, item.isActive());
        }
    }

    private static void writePublishers(Element root, XMLData data) {
        for (PublisherDataModel item : data.publishers.values()) {
            Element row = append(root, "publisher");
            set(row, "id", item.getId());
            set(row, "name", item.getName());
            set(row, DESCRIPTION, item.getDescription());
            set(row, COUNTRY, item.getCountry());
            set(row, FOUNDED_YEAR, item.getFoundedYear());
            set(row, WEBSITE_URL, item.getWebsiteUrl());
            set(row, ACTIVE, item.isActive());
        }
    }

    private static void writeGenres(Element root, XMLData data) {
        for (GenreDataModel item : data.genres.values()) {
            Element row = append(root, "genre");
            set(row, "id", item.getId());
            set(row, "name", item.getName());
            set(row, DESCRIPTION, item.getDescription());
        }
    }

    private static void writePlatforms(Element root, XMLData data) {
        for (PlatformDataModel item : data.platforms.values()) {
            Element row = append(root, "platform");
            set(row, "id", item.getId());
            set(row, "name", item.getName());
            set(row, "manufacturer", item.getManufacturer());
            set(row, RELEASE_DATE, item.getReleaseDate());
            set(row, "platformType", item.getPlatformType());
            set(row, DESCRIPTION, item.getDescription());
        }
    }

    private static void writeGames(Element root, XMLData data) {
        for (GameDataModel item : data.games.values()) {
            Element row = append(root, "game");
            set(row, "id", item.getId());
            set(row, TITLE, item.getTitle());
            set(row, DESCRIPTION, item.getDescription());
            set(row, RELEASE_DATE, item.getReleaseDate());
            set(row, "developerId", item.getDeveloper().getId());
            set(row, "publisherId", item.getPublisher().getId());
            set(row, "ageRating", item.getAgeRating());
            set(row, "gameMode", item.getGameMode());
            set(row, "coverUrl", item.getCoverUrl());
            set(row, WEBSITE_URL, item.getWebsiteUrl());
            set(row, CREATED_AT, item.getCreatedAt());
            set(row, UPDATED_AT, item.getUpdatedAt());
        }
    }

    private static void writeReviews(Element root, XMLData data) {
        for (ReviewDataModel item : data.reviews.values()) {
            Element row = append(root, "review");
            set(row, "id", item.getId());
            set(row, USER_ID, item.getUser().getId());
            set(row, GAME_ID, item.getGameId());
            set(row, "rating", item.getRating());
            set(row, "reviewText", item.getReviewText());
            set(row, CREATED_AT, item.getCreatedAt());
            set(row, TITLE, item.getTitle());
            set(row, "hoursPlayed", item.getHoursPlayed());
            set(row, "containsSpoilers", item.isContainsSpoilers());
            set(row, UPDATED_AT, item.getUpdatedAt());
        }
    }

    private static void writeRelations(Element root, XMLData data) {
        for (GameDataModel game : data.games.values()) {
            for (GenreDataModel genre : game.getGenres()) {
                Element row = append(root, "gameGenre");
                set(row, GAME_ID, game.getId());
                set(row, "genreId", genre.getId());
            }
            for (GamePlatformDataModel platform : game.getPlatforms()) {
                Element row = append(root, "gamePlatform");
                set(row, GAME_ID, game.getId());
                set(row, "platformId", platform.getPlatform().getId());
                set(row, RELEASE_DATE, platform.getReleaseDate());
                set(row, "crossplaySupported", platform.isCrossplaySupported());
            }
        }
        for (FavoriteDataModel favorite : data.favorites) {
            Element row = append(root, "favorite");
            set(row, USER_ID, favorite.getUserId());
            set(row, GAME_ID, favorite.getGame().getId());
            set(row, "addedAt", favorite.getAddedAt());
            set(row, "personalNote", favorite.getPersonalNote());
        }
    }

    private static List<Element> rows(Element root, String tag) {
        List<Element> items = new ArrayList<>();
        NodeList nodes = root.getElementsByTagName(tag);
        for (int i = 0; i < nodes.getLength(); i++) {
            items.add((Element) nodes.item(i));
        }
        return items;
    }

    private static Element append(Element root, String tag) {
        Element row = root.getOwnerDocument().createElement(tag);
        root.appendChild(row);
        return row;
    }

    private static void set(Element row, String name, Object value) {
        if (value != null) {
            row.setAttribute(name, value.toString());
        }
    }

    private static String value(Element row, String name) {
        return row.hasAttribute(name) ? row.getAttribute(name) : null;
    }

    private static int integer(Element row, String name) {
        return Integer.parseInt(row.getAttribute(name));
    }

    private static Integer optionalInt(Element row, String name) {
        return row.hasAttribute(name) ? integer(row, name) : null;
    }

    private static LocalDate date(Element row) {
        return row.hasAttribute(RELEASE_DATE) ? LocalDate.parse(row.getAttribute(RELEASE_DATE)) : null;
    }

    private static LocalDateTime time(Element row, String name) {
        return row.hasAttribute(name) ? LocalDateTime.parse(row.getAttribute(name)) : null;
    }
}
