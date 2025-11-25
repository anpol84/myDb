package org.example.query.condition;

import org.example.types.Row;

public class LessThanCondition implements Condition {
    private final String columnName;
    private final Object value;

    public LessThanCondition(String columnName, Object value) {
        this.columnName = columnName;
        this.value = value;
    }

    @Override
    public boolean check(Row row) {
        Object rowValue = row.get(columnName);
        if (rowValue instanceof Integer && value instanceof Integer) {
            return (Integer) rowValue < (Integer) value;
        }
        return false;
    }
}

