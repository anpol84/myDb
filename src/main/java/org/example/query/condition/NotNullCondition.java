package org.example.query.condition;

import lombok.RequiredArgsConstructor;
import org.example.types.Row;

@RequiredArgsConstructor
public class NotNullCondition implements Condition {
    private final String columnName;

    @Override
    public boolean check(Row row) {
        return row.get(columnName) != null;
    }
}
