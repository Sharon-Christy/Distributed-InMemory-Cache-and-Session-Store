
package com.sharon.distributedcache;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnectionDemo {

    public static void main(String[] args) {

        String url = "jdbc:sqlite:distributed_cache.db";

        try {
            Connection connection = DriverManager.getConnection(url);

            System.out.println("SQLite connection successful!");
            System.out.println("Database created successfully!");

            connection.close();

        } catch (SQLException e) {
            System.out.println("Database connection failed!");
            e.printStackTrace();
        }
    }
}
