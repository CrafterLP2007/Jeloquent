package de.crafterlp.jeloquent.repository;

import de.crafterlp.jeloquent.annotations.PrimaryKey;
import de.crafterlp.jeloquent.options.QueryOptions;
import de.crafterlp.jeloquent.models.Model;
import de.crafterlp.jeloquent.util.StatementHelper;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class Repository<T extends Model> {
    protected final Supplier<Connection> connectionSupplier;
    protected final Class<T> clazz;

    public Repository(Supplier<Connection> connectionSupplier, Class<T> clazz) {
        this.connectionSupplier = connectionSupplier;
        this.clazz = clazz;
    }

    public List<T> all() throws Exception {
        return query(options -> {
        });
    }

    public List<T> where(String column, Object value) throws Exception {
        return query(q -> q.where(column, value));
    }

    public List<T> query(Consumer<QueryOptions> optionsConsumer) throws Exception {
        Constructor<T> ctor = clazz.getConstructor();
        T instance = ctor.newInstance();

        QueryOptions options = new QueryOptions();
        optionsConsumer.accept(options);

        String order = options.getOrderBy() != null ? options.getOrderBy() + (options.getOrderDir() != null ? " " + options.getOrderDir() : "") : null;
        String sql = StatementHelper.select(
                instance.getTableName(),
                options.getSelectColumns().isEmpty() ? null : options.getSelectColumns(),
                options.getWhere(),
                order,
                options.getLimit(),
                options.getOffset()
        );

        List<T> result = new ArrayList<>();
        Connection connection = connectionSupplier.get();
        PreparedStatement stmt = connection.prepareStatement(sql);
        int idx = 1;
        for (Object param : options.getWhereParams()) {
            stmt.setObject(idx++, param);
        }
        ResultSet rs = stmt.executeQuery();
        while (rs.next()) {
            T row = ctor.newInstance();
            row.setConnection(connection);
            row.load(connection, rs);
            result.add(row);
        }
        rs.close();
        stmt.close();

        return result;
    }

    public T find(Object primaryKeyValue) throws Exception {
        Constructor<T> ctor = clazz.getConstructor();
        T instance = ctor.newInstance();

        Field pkField = null;
        for (Field f : clazz.getDeclaredFields()) {
            if (f.getAnnotation(PrimaryKey.class) != null) {
                pkField = f;
                break;
            }
        }
        if (pkField == null) throw new Exception("Primary key field not found in class: " + clazz.getName());

        String pkName = pkField.getName();
        String sql = "SELECT * FROM " + instance.getTableName() + " WHERE " + pkName + "=? LIMIT 1";
        try (Connection connection = connectionSupplier.get();
             PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setObject(1, primaryKeyValue);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    T row = ctor.newInstance();
                    row.setConnection(connection);
                    row.load(connection, rs);
                    return row;
                }
            }
        }
        return null;
    }

    public void insert(T model) throws Exception {
        List<String> columns = new ArrayList<>();
        List<Object> values = new ArrayList<>();
        Field pkField = null;
        for (Field f : clazz.getDeclaredFields()) {
            if (f.getName().equals("connection")) continue;
            f.setAccessible(true);
            PrimaryKey pk = f.getAnnotation(PrimaryKey.class);
            if (pk != null && pk.autoIncrement()) {
                pkField = f;
                continue;
            }
            columns.add(f.getName());
            values.add(f.get(model));
        }
        StringBuilder sql = new StringBuilder("INSERT INTO ").append(model.getTableName())
                .append(" (").append(String.join(", ", columns)).append(") VALUES (")
                .append("?,".repeat(values.size()));
        sql.setLength(sql.length() - 1);
        sql.append(")");
        try (Connection connection = connectionSupplier.get();
             PreparedStatement stmt = connection.prepareStatement(sql.toString(), Statement.RETURN_GENERATED_KEYS)) {
            for (int i = 0; i < values.size(); i++) {
                stmt.setObject(i + 1, values.get(i));
            }
            stmt.executeUpdate();
            if (pkField != null) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        pkField.setAccessible(true);
                        pkField.set(model, rs.getObject(1));
                    }
                }
            }
        }
    }

    public void create() throws Exception {
        Constructor<T> ctor = clazz.getConstructor();
        T instance = ctor.newInstance();

        String tableName = instance.getTableName();
        StringBuilder sb = new StringBuilder("CREATE TABLE ").append(tableName).append(" (");
        Field[] fields = clazz.getDeclaredFields();
        int col = 0;
        for (Field f : fields) {
            if (f.getName().equals("connection")) continue;
            f.setAccessible(true);
            sb.append(f.getName()).append(" ");
            Class<?> type = f.getType();
            // Simplify types for SQLite
            if (type == int.class || type == Integer.class || type == long.class || type == Long.class)
                sb.append("INTEGER");
            else if (type == boolean.class || type == Boolean.class) sb.append("INTEGER");
            else if (type == double.class || type == Double.class || type == float.class || type == Float.class)
                sb.append("REAL");
            else if (type == String.class || type.isArray() || java.util.Collection.class.isAssignableFrom(type))
                sb.append("TEXT");
            else sb.append("TEXT");

            PrimaryKey pk = f.getAnnotation(PrimaryKey.class);
            if (pk != null) {
                sb.append(" PRIMARY KEY");
                // AUTOINCREMENT only on INTEGER PRIMARY KEY
                if (pk.autoIncrement() && (type == int.class || type == Integer.class)) {
                    sb.append(" AUTOINCREMENT");
                }
            }
            sb.append(", ");
            col++;
        }
        if (col > 0) {
            sb.setLength(sb.length() - 2);
            sb.append(")");
            try (Connection connection = connectionSupplier.get();
                 Statement stmt = connection.createStatement()) {
                stmt.executeUpdate(sb.toString());
            }
        } else {
            throw new Exception("No columns found for table " + tableName + "!");
        }
    }

    public void createIfNotExists() throws Exception {
        Constructor<T> ctor = clazz.getConstructor();
        T instance = ctor.newInstance();

        String tableName = instance.getTableName();
        Connection connection = connectionSupplier.get();
        DatabaseMetaData meta = connection.getMetaData();
        try (ResultSet rs = meta.getTables(null, null, tableName, new String[]{"TABLE"})) {
            if (!rs.next()) {
                create();
            }
        }
    }

    public void drop() throws Exception {
        Constructor<T> ctor = clazz.getConstructor();
        T instance = ctor.newInstance();

        String tableName = instance.getTableName();
        try (Connection connection = connectionSupplier.get();
             Statement stmt = connection.createStatement()) {
            stmt.executeUpdate("DROP TABLE IF EXISTS " + tableName);
        }
    }

    public void dropIfExists() throws Exception {
        Constructor<T> ctor = clazz.getConstructor();
        T instance = ctor.newInstance();

        String tableName = instance.getTableName();
        Connection connection = connectionSupplier.get();
        DatabaseMetaData meta = connection.getMetaData();
        try (ResultSet rs = meta.getTables(null, null, tableName, new String[]{"TABLE"})) {
            if (rs.next()) {
                drop();
            }
        }
    }

    public void save() throws Exception {
        Constructor<T> ctor = clazz.getConstructor();
        T model = ctor.newInstance();

        Field pkField = null;
        Object pkValue = null;
        for (Field f : clazz.getDeclaredFields()) {
            if (f.getName().equals("connection")) continue;
            if (f.getAnnotation(de.crafterlp.jeloquent.annotations.PrimaryKey.class) != null) {
                pkField = f;
                f.setAccessible(true);
                pkValue = f.get(model);
                break;
            }
        }
        if (pkField == null) throw new Exception("No primary key field found");

        String sqlCheck = "SELECT COUNT(*) FROM " + model.getTableName() + " WHERE " + pkField.getName() + "=?";
        try (Connection connection = connectionSupplier.get();
             PreparedStatement stmt = connection.prepareStatement(sqlCheck)) {
            stmt.setObject(1, pkValue);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    List<String> sets = new ArrayList<>();
                    List<Object> values = new ArrayList<>();
                    for (Field f : clazz.getDeclaredFields()) {
                        if (f.getName().equals("connection")) continue;
                        if (f == pkField) continue;
                        f.setAccessible(true);
                        sets.add(f.getName() + "=?");
                        values.add(f.get(model));
                    }
                    String sql = "UPDATE " + model.getTableName() + " SET " + String.join(", ", sets) + " WHERE " + pkField.getName() + "=?";
                    try (PreparedStatement updateStmt = connection.prepareStatement(sql)) {
                        int i = 1;
                        for (Object v : values) updateStmt.setObject(i++, v);
                        updateStmt.setObject(i, pkValue);
                        updateStmt.executeUpdate();
                    }
                } else {
                    insert(model);
                }
            }
        }
    }

    private void update(T model) throws Exception {
        Field pkField = null;
        String pkName = null;
        Object pkValue = null;
        List<String> sets = new ArrayList<>();
        List<Object> values = new ArrayList<>();
        for (Field f : clazz.getDeclaredFields()) {
            if (f.getName().equals("connection")) continue;
            f.setAccessible(true);
            PrimaryKey pk = f.getAnnotation(PrimaryKey.class);
            if (pk != null) {
                pkField = f;
                pkName = f.getName();
                pkValue = f.get(model);
                continue;
            }
            sets.add(f.getName() + "=?");
            values.add(f.get(model));
        }
        if (pkField == null) throw new Exception("No primary key field found");
        String sql = "UPDATE " + model.getTableName() + " SET " + String.join(", ", sets) + " WHERE " + pkName + "=?";
        try (Connection connection = connectionSupplier.get();
             PreparedStatement stmt = connection.prepareStatement(sql)) {
            int i = 1;
            for (Object v : values) stmt.setObject(i++, v);
            stmt.setObject(i, pkValue);
            stmt.executeUpdate();
        }
    }
}