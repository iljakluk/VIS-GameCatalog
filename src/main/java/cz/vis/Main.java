package cz.vis;

import cz.vis.database.DatabaseInitializer;

public class Main {

    static void main() throws Exception {

        DatabaseInitializer.initialize();
        DatabaseInitializer.insertTestData();

        System.out.println("Database initialized successfully.");
    }
}