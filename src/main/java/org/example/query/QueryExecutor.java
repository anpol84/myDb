package org.example.query;

import org.example.storage.RecordManager;
import org.example.types.Row;
import org.example.metadata.TableMetadata;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class QueryExecutor {
    private final RecordManager recordManager;
    private final TableMetadata metadata;

    public QueryExecutor(RecordManager recordManager, TableMetadata metadata) {
        this.recordManager = recordManager;
        this.metadata = metadata;
    }

    public List<Row> executeQuery(Query query) throws IOException {
        List<Row> result = new ArrayList<>();
        int count = 0;

        for (Row row : recordManager.readAllRecords()) {
            if (query.hasWhere() && !query.getWhereCondition().check(row)) {
                continue;
            }

            Row resultRow = row;
            if (query.hasColumnSelection()) {
                resultRow = projectRow(row, query.getSelectedColumns());
            }

            result.add(resultRow);
            count++;

            if (query.getLimit() != null && count >= query.getLimit()) {
                break;
            }
        }

        return result;
    }

    private Row projectRow(Row sourceRow, List<String> columns) {
        Row projectedRow = new Row(metadata.getColumns());
        for (String columnName : columns) {
            Object value = sourceRow.get(columnName);
            if (value instanceof Integer) {
                projectedRow.setInt(columnName, (Integer) value);
            } else if (value instanceof String) {
                projectedRow.setString(columnName, (String) value);
            }
        }
        return projectedRow;
    }
}
