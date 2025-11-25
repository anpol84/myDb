package org.example.query.condition;

import lombok.RequiredArgsConstructor;
import org.example.types.Row;

@RequiredArgsConstructor
public class NotCondition implements Condition {

    private final Condition condition;

    @Override
    public boolean check(Row row) {
        return !condition.check(row);
    }
}