package org.example.types;

import org.example.constants.DbConstants;
import org.example.metadata.Column;

import java.util.*;

public class Row {
    private final Map<String, Object> values;
    private final List<Column> schema;

    public Row(List<Column> schema) {
        this.schema = schema;
        this.values = new HashMap<>();
    }

    public void setInt(String columnName, int value) {
        validateColumn(columnName, DbConstants.TYPE_INT);
        values.put(columnName, value);
    }

    public void setString(String columnName, String value) {
        validateColumn(columnName, DbConstants.TYPE_VARCHAR);

        Column column = getColumnByName(columnName);
        if (column.getLength() > 0 && value != null && value.length() > column.getLength()) {
            throw new IllegalArgumentException("String too long for column " + columnName +
                    ": " + value.length() + " > " + column.getLength());
        }
        if (value != null && value.length() > DbConstants.MAX_VARCHAR_LENGTH) {
            throw new IllegalArgumentException("String exceeds maximum length: " + value.length());
        }

        values.put(columnName, value);
    }

    public Object get(String columnName) {
        return values.get(columnName);
    }

    public Set<String> getColumnNames() {
        return values.keySet();
    }

    private Column getColumnByName(String columnName) {
        for (Column column : schema) {
            if (column.getName().equals(columnName)) {
                return column;
            }
        }
        throw new IllegalArgumentException("Column not found: " + columnName);
    }

    private void validateColumn(String columnName, int expectedType) {
        Column column = getColumnByName(columnName);
        if (column.getType() != expectedType) {
            throw new IllegalArgumentException("Column " + columnName +
                    " has type " + column.getType() + ", expected " + expectedType);
        }
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("Row{");
        for (Map.Entry<String, Object> entry : values.entrySet()) {
            sb.append(entry.getKey()).append("=");
            if (entry.getValue() instanceof String) {
                sb.append("'").append(entry.getValue()).append("'");
            } else {
                sb.append(entry.getValue());
            }
            sb.append(", ");
        }
        if (!values.isEmpty()) {
            sb.setLength(sb.length() - 2);
        }
        sb.append("}");
        return sb.toString();
    }
}