package cz.vis.database;

import cz.vis.configuration.Config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Database {

    private Database() {
    }

    public static Connection connect() throws SQLException {

        return DriverManager.getConnection(
                System.getProperty("vis.db.url", Config.get("db.url")),
                Config.get("db.user"),
                Config.get("db.password")
        );
    }
}
