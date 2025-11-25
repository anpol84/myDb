package org.example.query.condition;

import org.example.types.Row;

import java.util.Arrays;
import java.util.List;

public class AndCondition implements Condition {
    private final List<Condition> conditions;

    public AndCondition(Condition... conditions) {
        this.conditions = Arrays.asList(conditions);
    }

    @Override
    public boolean check(Row row) {
        for (Condition condition : conditions) {
            if (!condition.check(row)) {
                return false;
            }
        }
        return true;
    }
}