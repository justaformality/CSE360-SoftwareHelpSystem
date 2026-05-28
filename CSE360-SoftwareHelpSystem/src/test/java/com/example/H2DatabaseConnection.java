package com.example;

import java.sql.Connection;
import java.sql.SQLException;

public class H2DatabaseConnection implements IDatabaseConnection {
    private Connection connection;

    public H2DatabaseConnection(Connection connection) {
        this.connection = connection;
    }

    @Override
    public Connection connect() throws SQLException {
        // Return the in-memory connection
        return connection;
    }
}