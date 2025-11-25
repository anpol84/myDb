package org.example.parser;

import org.example.constants.DbConstants;
import org.example.metadata.Column;
import org.example.metadata.TableMetadata;
import org.example.query.condition.*;

public class WhereConditionParser {

    public static Condition parse(String whereClause, TableMetadata metadata) {
        if (whereClause == null || whereClause.trim().isEmpty()) {
            return null;
        }

        whereClause = whereClause.trim();

        String[] andParts = whereClause.split("\\s+AND\\s+");
        if (andParts.length > 1) {
            Condition result = parseSimpleCondition(andParts[0], metadata);
            for (int i = 1; i < andParts.length; i++) {
                result = new AndCondition(result, parseSimpleCondition(andParts[i], metadata));
            }
            return result;
        }

        String[] orParts = whereClause.split("\\s+OR\\s+");
        if (orParts.length > 1) {
            Condition result = parseSimpleCondition(orParts[0], metadata);
            for (int i = 1; i < orParts.length; i++) {
                result = new OrCondition(result, parseSimpleCondition(orParts[i], metadata));
            }
            return result;
        }

        return parseSimpleCondition(whereClause, metadata);
    }

    private static Condition parseSimpleCondition(String condition, TableMetadata metadata) {
        String[] operators = {"!=", ">=", "<=", "=", ">", "<"};

        for (String op : operators) {
            int pos = condition.indexOf(op);
            if (pos > 0) {
                String columnName = condition.substring(0, pos).trim();
                String valueStr = condition.substring(pos + op.length()).trim();

                Column column = metadata.getColumn(columnName);
                if (column == null) {
                    throw new IllegalArgumentException("Колонка не найдена: " + columnName);
                }

                Object value = parseValue(valueStr, column);

                switch (op) {
                    case "=": return new EqualsCondition(columnName, value);
                    case "!=": return new NotCondition(new EqualsCondition(columnName, value));
                    case ">": return new GreaterThanCondition(columnName, value);
                    case "<": return new LessThanCondition(columnName, value);
                    case ">=": return new NotCondition(new LessThanCondition(columnName, value));
                    case "<=": return new NotCondition(new GreaterThanCondition(columnName, value));
                }
            }
        }

        throw new IllegalArgumentException("Неверное условие WHERE: " + condition);
    }

    private static Object parseValue(String valueStr, Column column) {
        valueStr = valueStr.trim();

        if ("NULL".equalsIgnoreCase(valueStr)) return null;

        return switch (column.getType()) {
            case DbConstants.TYPE_INT -> {
                valueStr = valueStr.replaceAll("^'|'$", "");
                yield Integer.parseInt(valueStr);
            }
            case DbConstants.TYPE_VARCHAR -> {
                if (valueStr.startsWith("'") && valueStr.endsWith("'")) {
                    yield valueStr.substring(1, valueStr.length() - 1);
                }
                yield valueStr;
            }
            default -> throw new IllegalArgumentException("Неизвестный тип колонки");
        };
    }
}