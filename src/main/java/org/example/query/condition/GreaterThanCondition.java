package org.example.query.condition;

import lombok.RequiredArgsConstructor;
import org.example.types.Row;

@RequiredArgsConstructor
public class GreaterThanCondition implements Condition {
    private final String columnName;
    private final Object value;

    @Override
    public boolean check(Row row) {
        Object rowValue = row.get(columnName);
        if (rowValue instanceof Integer && value instanceof Integer) {
            return (Integer) rowValue > (Integer) value;
        }
        return false;
    }
}
