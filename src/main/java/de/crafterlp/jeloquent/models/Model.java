package de.crafterlp.jeloquent.models;

import de.crafterlp.jeloquent.annotations.Observe;
import de.crafterlp.jeloquent.observer.TableObserver;
import lombok.Getter;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.sql.*;
import java.util.*;

@Getter
public abstract class Model extends Relationships {
    protected Connection connection;

    public void setConnection(Connection connection) {
        if (this.connection == null || this.connection == connection) {
            this.connection = connection;
        }
    }

    /**
     * Returns a list of observers for this table.
     * Override this method to provide specific observers.
     *
     * @return List of TableObserver instances
     */
    public List<TableObserver<?>> observers() {
        return Collections.emptyList();
    }

    /**
     * Notifies all observers of a specific event type.
     * This method will invoke the methods annotated with @Observe on each observer.
     *
     * @param eventType The type of event to notify observers about
     */
    protected void notifyObservers(Observe.EventType eventType) {
        for (TableObserver<?> observer : observers()) {
            for (Method m : observer.getClass().getDeclaredMethods()) {
                Observe ann = m.getAnnotation(Observe.class);
                if (ann != null && ann.on() == eventType) {
                    try {
                        m.setAccessible(true);
                        m.invoke(observer, this);
                    } catch (Exception ignored) {}
                }
            }
        }
    }

    public abstract String getTableName();

    public void load(Connection connection, ResultSet rs) throws Exception {
        this.setConnection(connection);

        this.notifyObservers(Observe.EventType.BEFORE_BOOTED);

        Field[] fields = getClass().getDeclaredFields();
        for (Field field : fields) {
            if (field.getName().equals("connection")) continue;
            field.setAccessible(true);
            Object value = rs.getObject(field.getName());
            if (value != null) {
                if (field.getType().isEnum()) {
                    field.set(this, Enum.valueOf((Class<Enum>) field.getType(), value.toString()));
                } else if (field.getType() == boolean.class || field.getType() == Boolean.class) {
                    field.set(this, rs.getBoolean(field.getName()));
                } else if (field.getType() == int.class || field.getType() == Integer.class) {
                    field.set(this, rs.getInt(field.getName()));
                } else if (field.getType() == long.class || field.getType() == Long.class) {
                    field.set(this, rs.getLong(field.getName()));
                } else if (field.getType() == double.class || field.getType() == Double.class) {
                    field.set(this, rs.getDouble(field.getName()));
                } else if (field.getType() == float.class || field.getType() == Float.class) {
                    field.set(this, rs.getFloat(field.getName()));
                } else {
                    field.set(this, value);
                }
            }
        }

        this.notifyObservers(Observe.EventType.BOOTED);
    }

    public void bindValues(PreparedStatement stmt) throws Exception {
        int idx = 1;
        for (Field f : getClass().getDeclaredFields()) {
            if (f.getName().equals("connection")) continue;
            f.setAccessible(true);
            stmt.setObject(idx++, f.get(this));
        }
    }

    /**
     * Called before the table is booted.
     * Override this method to perform actions before the table is ready.
     */
    public void beforeBooted() {}

    /**
     * Called after the table is booted.
     * Override this method to perform actions after the table is ready.
     */
    public void booted() {}
}