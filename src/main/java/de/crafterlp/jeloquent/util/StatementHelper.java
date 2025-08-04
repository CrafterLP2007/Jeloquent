package de.crafterlp.jeloquent.util;

import java.util.Collection;
import java.util.StringJoiner;

public class StatementHelper {
    public static String select(String table, Collection<String> columns, String where, String orderBy, Integer limit, Integer offset) {
        String cols = (columns == null || columns.isEmpty()) ? "*" : String.join(", ", columns);
        StringBuilder sql = new StringBuilder("SELECT " + cols + " FROM " + table);
        if (where != null && !where.isBlank()) sql.append(" WHERE ").append(where);
        if (orderBy != null && !orderBy.isBlank()) sql.append(" ORDER BY ").append(orderBy);
        if (limit != null) sql.append(" LIMIT ").append(limit);
        if (offset != null) sql.append(" OFFSET ").append(offset);
        return sql.toString();
    }

    public static String count(String table, String where) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM " + table);
        if (where != null && !where.isBlank()) sql.append(" WHERE ").append(where);
        return sql.toString();
    }

    public static String exists(String table, String where) {
        StringBuilder sql = new StringBuilder("SELECT EXISTS(SELECT 1 FROM " + table);
        if (where != null && !where.isBlank()) sql.append(" WHERE ").append(where);
        sql.append(")");
        return sql.toString();
    }

    public static String insert(String table, Collection<String> columns) {
        StringJoiner placeholders = new StringJoiner(", ");
        columns.forEach(col -> placeholders.add("?"));
        return "INSERT INTO " + table + " (" + String.join(", ", columns) + ") VALUES (" + placeholders + ")";
    }

    public static String update(String table, Collection<String> columns, String where) {
        StringJoiner sets = new StringJoiner(", ");
        columns.forEach(col -> sets.add(col + "=?"));
        StringBuilder sql = new StringBuilder("UPDATE " + table + " SET " + sets);
        if (where != null && !where.isBlank()) sql.append(" WHERE ").append(where);
        return sql.toString();
    }

    public static String delete(String table, String where) {
        StringBuilder sql = new StringBuilder("DELETE FROM " + table);
        if (where != null && !where.isBlank()) sql.append(" WHERE ").append(where);
        return sql.toString();
    }

    public static String in(String column, int count) {
        StringJoiner placeholders = new StringJoiner(", ");
        for (int i = 0; i < count; i++) placeholders.add("?");
        return column + " IN (" + placeholders + ")";
    }

    public static String like(String column) {
        return column + " LIKE ?";
    }

    public static String notLike(String column) {
        return column + " NOT LIKE ?";
    }

    public static String isNull(String column) {
        return column + " IS NULL";
    }

    public static String isNotNull(String column) {
        return column + " IS NOT NULL";
    }

    public static String and(String... conditions) {
        return String.join(" AND ", conditions);
    }

    public static String or(String... conditions) {
        return String.join(" OR ", conditions);
    }
}
