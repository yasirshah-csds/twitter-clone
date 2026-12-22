package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DBConnection {
    private DBConnection() {}

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException ex) {
            throw new SQLException("MySQL Connector/J is missing", ex);
        }
        var env = System.getenv();
        return DriverManager.getConnection(
            env.getOrDefault("TWITTER_DB_URL", "jdbc:mysql://localhost:3306/twitter_clone"),
            env.getOrDefault("TWITTER_DB_USER", "root"),
            env.getOrDefault("TWITTER_DB_PASSWORD", ""));
    }
}

