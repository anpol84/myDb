package org.example.query.condition;

import org.example.types.Row;

public class ExactMatchCondition implements Condition {
    private final Row targetRow;

    public ExactMatchCondition(Row targetRow) {
        this.targetRow = targetRow;
    }

    @Override
    public boolean check(Row row) {
        for (String columnName : targetRow.getColumnNames()) {
            Object targetValue = targetRow.get(columnName);
            Object rowValue = row.get(columnName);

            if (targetValue == null && rowValue != null) return false;
            if (targetValue != null && !targetValue.equals(rowValue)) return false;
        }
        return true;
    }
}