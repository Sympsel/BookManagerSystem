package prev.sympsel.dadabase;

import prev.sympsel.entity.ConstValue;

import java.sql.*;

public class DatabaseManager {
    private static Connection connection;
    private static final String DB_URL = String.format(
            "jdbc:mysql://%s:%s/%s?characterEncoding=utf8&allowPublicKeyRetrieval=true&useSSL=false",
        ConstValue.HOST, ConstValue.PORT, ConstValue.DATABASE
    );
    private static final String DB_USER = ConstValue.USER;
    private static final String DB_PASSWORD = ConstValue.PASSWORD;
    private DatabaseManager() {}

    public static synchronized Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            } catch (ClassNotFoundException e) {
                throw new SQLException("加载MySQL驱动失败", e);
            }
        }
        return connection;
    }

    public static void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                connection = null;
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public static void initDatabase() {
        try {
            connection = DatabaseManager.getConnection();
            PreparedStatement statement = connection.prepareStatement(String.format(
                    "create database if not exists %s;", ConstValue.DATABASE
            ));
            statement.execute();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public static void initBookTable() {
        try {
            connection = DatabaseManager.getConnection();
            PreparedStatement statement = connection.prepareStatement(String.format("use %s", ConstValue.DATABASE));
            statement.execute();
            statement = connection.prepareStatement(String.format(
                    "create table if not exists %s (" +
                    "id varchar(%d) not null primary key," +
                    "title varchar(%d) not null," +
                    "price decimal(%d, 2) not null," +
                    "count bigint default 1);",
                    ConstValue.BOOKS_TABLE, ConstValue.ID_LENGTH,
                    ConstValue.TITLE_MAX_LENGTH, ConstValue.PRICE_MAX_LENGTH
            ));
            statement.execute();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
