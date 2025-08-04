package de.crafterlp.jeloquent.enums;

import lombok.Getter;

/**
 * Enum representing different types of database connections.
 * <p>
 * Each enum constant corresponds to a specific JDBC URL prefix used to connect
 * to a particular database type. These prefixes are required to establish a JDBC
 * connection properly.
 * <p>
 * Supported types:
 * <ul>
 *   <li>MYSQL: MySQL databases (<a href="https://dev.mysql.com/doc/connector-j/8.0/en/connector-j-reference-jdbc-url-format.html">MySQL JDBC URL Format</a>)</li>
 *   <li>POSTGRESQL: PostgreSQL databases (<a href="https://jdbc.postgresql.org/documentation/head/connect.html">PostgreSQL JDBC URL Format</a>)</li>
 *   <li>SQLITE: SQLite databases (<a href="https://github.com/xerial/sqlite-jdbc#usage">SQLite JDBC URL Format</a>)</li>
 *   <li>MONGODB: MongoDB databases (via JDBC adapter, see <a href="https://github.com/mongodb/mongo-jdbc-driver">MongoDB JDBC Driver</a>)</li>
 * </ul>
 * <p>
 * For more information of JDBC drivers, see:
 * <a href="https://en.wikipedia.org/wiki/JDBC_driver">here</a>
 */
@Getter
public enum ConnectionType {

    MYSQL("jdbc:mysql://"),
    POSTGRESQL("jdbc:postgresql://"),
    SQLITE("jdbc:sqlite:"),
    MONGODB("jdbc:mongodb://");

    private final String type;

    ConnectionType(String type) {
        this.type = type;
    }

    @Override
    public String toString() {
        return type;
    }
}
