package org.example.query;

import lombok.Getter;
import org.example.query.condition.Condition;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Getter
public class Query {
    private List<String> selectedColumns;
    private Condition whereCondition;
    private Integer limit;

    public Query() {
        this.selectedColumns = new ArrayList<>();
    }

    public static Query builder() {
        return new Query();
    }

    public Query select(String... columns) {
        this.selectedColumns = Arrays.asList(columns);
        return this;
    }

    public Query where(Condition condition) {
        this.whereCondition = condition;
        return this;
    }

    public Query limit(int limit) {
        this.limit = limit;
        return this;
    }

    public boolean hasWhere() {
        return whereCondition != null;
    }

    public boolean hasColumnSelection() {
        return selectedColumns != null && !selectedColumns.isEmpty();
    }
}