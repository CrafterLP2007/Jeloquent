package de.crafterlp.jeloquent.models;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Relationships {
    protected Connection connection;

    public void setConnection(Connection connection) {
        if (this.connection == null) {
            this.connection = connection;
        } else if (this.connection != connection) {
            throw new IllegalStateException("Connection is already set and cannot be changed.");
        }
    }

    /**
     * Returns the name of the table for this model.
     * Override this method to provide a specific table name.
     *
     * @return The name of the table
     */
    public <R extends Model> R hasOne(Class<R> relatedClass, String foreignKey) throws Exception {
        Field fkField = getClass().getDeclaredField(foreignKey);
        fkField.setAccessible(true);
        Object fkValue = fkField.get(this);
        if (fkValue == null) return null;
        Constructor<R> ctor = relatedClass.getConstructor(Connection.class);
        R instance = ctor.newInstance(connection);
        String sql = "SELECT * FROM " + instance.getTableName() + " WHERE id=?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setObject(1, fkValue);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                instance.load(this.connection, rs);
                return instance;
            }
        }
        return null;
    }

    /**
     * Returns the name of the table for this model.
     * Override this method to provide a specific table name.
     *
     * @return The name of the table
     */
    public <R extends Model> R belongsTo(Class<R> relatedClass, String localKey) throws Exception {
        return hasOne(relatedClass, localKey);
    }

    /**
     * Returns a list of related records for a one-to-many relationship.
     * Override this method to provide a specific table name.
     *
     * @param relatedClass The class of the related model
     * @param foreignKey   The foreign key in the related model
     * @param localId      The ID of the local record
     * @return List of related records
     */
    public <R extends Model> List<R> hasMany(Class<R> relatedClass, String foreignKey, Object localId) throws Exception {
        Constructor<R> ctor = relatedClass.getConstructor(Connection.class);
        R instance = ctor.newInstance(connection);
        String sql = "SELECT * FROM " + instance.getTableName() + " WHERE " + foreignKey + "=?";
        List<R> result = new ArrayList<>();
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setObject(1, localId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                R row = ctor.newInstance(connection);
                row.load(this.connection, rs);
                result.add(row);
            }
        }
        return result;
    }

    /**
     * Returns a list of related records for a one-to-many relationship
     * using a list of local IDs.
     *
     * @param relatedClass The class of the related model
     * @param foreignKey   The foreign key in the related model
     * @param localIds     The list of local IDs to filter by
     * @return List of related records
     */
    public <R extends Model> List<R> hasManyIn(Class<R> relatedClass, String foreignKey, List<?> localIds) throws Exception {
        if (localIds == null || localIds.isEmpty()) return Collections.emptyList();
        Constructor<R> ctor = relatedClass.getConstructor(Connection.class);
        R instance = ctor.newInstance(connection);
        String placeholders = String.join(",", Collections.nCopies(localIds.size(), "?"));
        String sql = "SELECT * FROM " + instance.getTableName() + " WHERE " + foreignKey + " IN (" + placeholders + ")";
        List<R> result = new ArrayList<>();
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            for (int i = 0; i < localIds.size(); i++) {
                stmt.setObject(i + 1, localIds.get(i));
            }
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                R row = ctor.newInstance(connection);
                row.load(this.connection, rs);
                result.add(row);
            }
        }
        return result;
    }
}
