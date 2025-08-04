package de.crafterlp.jeloquent;

import lombok.NonNull;

/**
 * Represents information about a database connection.
 * This record holds details such as product name, version, driver name, driver version
 */
public record DatabaseMetadata(
        @NonNull String productName,
        @NonNull String productVersion,
        @NonNull String driverName,
        @NonNull String driverVersion
) {
    @Override
    public String toString() {
        return "DatabaseMetadata{" +
                "productName='" + productName + '\'' +
                ", productVersion='" + productVersion + '\'' +
                ", driverName='" + driverName + '\'' +
                ", driverVersion='" + driverVersion + '\'' +
                '}';
    }
}