package cz.vis.database;

import java.sql.SQLException;

public class TestDatabase {

    private TestDatabase() {
    }

    public static void initialize() throws SQLException {
        System.setProperty("vis.db.url", "jdbc:h2:mem:game_catalog_test;DB_CLOSE_DELAY=-1");
        DatabaseInitializer.initialize();
        DatabaseInitializer.insertTestData();
    }
}
