package org.example.query.condition;

import org.example.types.Row;

public interface Condition {
    boolean check(Row row);
}
