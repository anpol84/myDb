package org.example.query.condition;

import lombok.RequiredArgsConstructor;
import org.example.types.Row;


@RequiredArgsConstructor
public class EqualsCondition implements Condition {
    private final String columnName;
    private final Object value;

    @Override
    public boolean check(Row row) {
        return value.equals(row.get(columnName));
    }
}
