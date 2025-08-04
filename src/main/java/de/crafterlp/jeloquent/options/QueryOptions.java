package de.crafterlp.jeloquent.options;

import lombok.Getter;
import java.util.*;

@Getter
public class QueryOptions {
    public static final String ASC = "ASC";
    public static final String DESC = "DESC";

    private final List<String> selectColumns = new ArrayList<>();
    private String where;
    private final List<Object> whereParams = new ArrayList<>();
    private String orderBy;
    private String orderDir;
    private Integer limit;
    private Integer offset;

    public QueryOptions select(String... columns) {
        selectColumns.addAll(Arrays.asList(columns));
        return this;
    }

    public QueryOptions where(String where, Object... params) {
        this.where = where.replace("&&", "AND").replace("||", "OR");
        this.whereParams.addAll(Arrays.asList(params));
        return this;
    }

    public QueryOptions order(String column, String dir) {
        this.orderBy = column;
        this.orderDir = dir;
        return this;
    }

    public QueryOptions limit(int limit) {
        this.limit = limit;
        return this;
    }

    public QueryOptions offset(int offset) {
        this.offset = offset;
        return this;
    }
}