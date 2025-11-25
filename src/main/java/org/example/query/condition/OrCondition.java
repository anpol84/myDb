package org.example.query.condition;

import org.example.types.Row;

import java.util.Arrays;
import java.util.List;

public class OrCondition implements Condition {
    private final List<Condition> conditions;

    public OrCondition(Condition left, Condition right) {
        this.conditions = Arrays.asList(left, right);
    }

    @Override
    public boolean check(Row row) {
        for (Condition condition : conditions) {
            if (condition.check(row)) {
                return true;
            }
        }
        return false;
    }
}
