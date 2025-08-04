package de.crafterlp.jeloquent;

import de.crafterlp.jeloquent.enums.ConnectionType;
import de.crafterlp.jeloquent.repository.Repository;
import de.crafterlp.jeloquent.models.Model;
import lombok.Getter;
import lombok.NonNull;

import java.sql.*;

/**
 * Main class for handling SQL database connections in a unified way.
 * <p>
 * This class provides static factory methods to create connections to
 * different types of databases (MySQL, PostgreSQL, SQLite) and manages
 * the underlying JDBC connection.
 */
@Getter
public class Jeloquent {
    /**
     * The JDBC driver prefix (e.g., "jdbc:mysql://").
     */
    protected final String driver;

    /**
     * The connection URL (without prefix).
     */
    protected final String url;

    /**
     * The username for the database connection.
     */
    protected final String user;

    /**
     * The password for the database connection.
     */
    protected final String password;

    /**
     * The underlying JDBC connection.
     */
    private final Connection connection;

    /**
     * Constructs a new Jeloquent instance with the given connection details.
     *
     * @param driver   The JDBC driver prefix.
     * @param url      The connection URL (without prefix).
     * @param user     The username.
     * @param password The password.
     * @throws SQLException If the connection attempt fails.
     */
    public Jeloquent(String driver, String url, String user, String password) throws SQLException {
        this.driver = driver;
        this.url = url;
        this.user = user;
        this.password = password;

        this.connection = DriverManager.getConnection(driver + url.replaceFirst("^/+", ""), user, password);
    }

    /**
     * Establishes a connection to a database using the specified driver, URL, user, and password.
     * This is the core method used by the specific database connection methods.
     *
     * @param driver   The JDBC URL prefix (e.g., "jdbc:mysql://").
     * @param url      The rest of the connection string (e.g., "localhost:3306/db").
     * @param user     The username for the database.
     * @param password The password for the database.
     * @return A new Jeloquent instance with an active connection.
     * @throws SQLException If the connection attempt fails.
     */
    public static Jeloquent connect(String driver, String url, String user, String password) throws SQLException {
        return new Jeloquent(driver, url, user, password);
    }

    /**
     * Establishes a connection to a database using the specified ConnectionType enum.
     * This method is a convenience wrapper around the connect method.
     *
     * @param driver   The ConnectionType enum representing the database type.
     * @param url      The rest of the connection string (e.g., "localhost:3306/db").
     * @param user     The username for the database.
     * @param password The password for the database.
     * @return A new Jeloquent instance with an active connection.
     * @throws SQLException If the connection attempt fails.
     */
    public static Jeloquent connect(ConnectionType driver, String url, String user, String password) throws SQLException {
        return new Jeloquent(driver.getType(), url, user, password);
    }

    /**
     * Creates a new Jeloquent instance connected to a MySQL database.
     *
     * @param host     The hostname or IP address of the MySQL server.
     * @param port     The port number of the MySQL server.
     * @param database The name of the database to connect to.
     * @param user     The username for authentication.
     * @param password The password for authentication.
     * @return A new Jeloquent instance with a MySQL connection.
     * @throws SQLException If the connection attempt fails.
     */
    public static Jeloquent connectMysql(String host, int port, String database, String user, String password) throws SQLException {
        String driver = ConnectionType.MYSQL.getType();
        String url = host + ":" + port + "/" + database + "?useSSL=false";
        return connect(driver, url, user, password);
    }

    /**
     * Creates a new Jeloquent instance connected to a PostgreSQL database.
     *
     * @param host     The hostname or IP address of the PostgreSQL server.
     * @param port     The port number of the PostgreSQL server.
     * @param database The name of the database to connect to.
     * @param user     The username for authentication.
     * @param password The password for authentication.
     * @return A new Jeloquent instance with a PostgreSQL connection.
     * @throws SQLException If the connection attempt fails.
     */
    public static Jeloquent connectPostgresql(String host, int port, String database, String user, String password) throws SQLException {
        String driver = ConnectionType.POSTGRESQL.getType();
        String url = host + ":" + port + "/" + database;
        return connect(driver, url, user, password);
    }

    /**
     * Creates a new Jeloquent instance connected to a SQLite database.
     *
     * @param filePath The file path to the SQLite database file.
     * @return A new Jeloquent instance with a SQLite connection.
     * @throws SQLException If the connection attempt fails.
     */
    public static Jeloquent connectSqlite(String filePath) throws SQLException {
        String driver = ConnectionType.SQLITE.getType();
        return connect(driver, filePath, "", "");
    }

    /**
     * Migrate tables with the database.
     *
     * @throws SQLException If the migration fails for any table.
     */
    @SafeVarargs
    public final void migrate(@NonNull Class<? extends Model>... tables) throws SQLException {
        for (Class<? extends Model> tableClass : tables) {
            try {
                this.repositoryOf(tableClass).createIfNotExists();
            } catch (Exception e) {
                throw new SQLException("Cannot migrate table: " + tableClass.getSimpleName(), e);
            }
        }
    }

    /**
     * Drops tables from the database if they exist.
     *
     * @throws SQLException If the rollback fails for any table.
     */
    @SafeVarargs
    public final void rollback(@NonNull Class<? extends Model>... tables) throws SQLException {
        for (Class<? extends Model> tableClass : tables) {
            try {
                this.repositoryOf(tableClass).dropIfExists();
            } catch (Exception e) {
                throw new SQLException("Cannot rollback table: " + tableClass.getSimpleName(), e);
            }
        }
    }

    /**
     * Creates a repository for the specified model class.
     *
     * @param clazz The model class for which to create the repository.
     * @param <T>   The type of the model.
     * @return A new Repository instance for the specified model class.
     */
    public <T extends Model> Repository<T> repositoryOf(Class<T> clazz) {
        return new Repository<>(this::getConnection, clazz);
    }

    /**
     * Checks if the current connection is open and valid.
     *
     * @return true if the connection is open, false otherwise.
     */
    public boolean isOpen() {
        try {
            return this.connection != null && !this.connection.isClosed();
        } catch (SQLException ignored) {
            return false;
        }
    }

    /**
     * Retrieves metadata about the connected database.
     *
     * @return A DatabaseInfo object containing details about the database.
     * @throws SQLException If retrieving metadata fails.
     */
    public DatabaseMetadata getMeta() throws SQLException {
        var meta = this.connection.getMetaData();
        return new DatabaseMetadata(
                meta.getDatabaseProductName(),
                meta.getDatabaseProductVersion(),
                meta.getDriverName(),
                meta.getDriverVersion()
        );
    }

    /**
     * Closes the database connection if it is open.
     *
     * @throws SQLException If closing the connection fails.
     */
    public void disconnect() throws SQLException {
        if (this.connection != null && !this.connection.isClosed()) {
            this.connection.close();
        }
    }
}