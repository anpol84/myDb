package org.example.parser;

import lombok.Getter;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Getter
public class InsertParser extends SqlParser {
    private String tableName;
    private List<String> columnNames;
    private List<Object> values;

    public InsertParser(String query) {
        super(query);
    }

    @Override
    public void parse() {
        // INSERT INTO table VALUES (...)
        Pattern pattern1 = Pattern.compile(
                "INSERT INTO\\s+(\\w+)\\s+VALUES\\s*\\((.+)\\)",
                Pattern.CASE_INSENSITIVE
        );

        // INSERT INTO table (col1, col2) VALUES (...)
        Pattern pattern2 = Pattern.compile(
                "INSERT INTO\\s+(\\w+)\\s*\\((.+?)\\)\\s+VALUES\\s*\\((.+)\\)",
                Pattern.CASE_INSENSITIVE
        );

        Matcher matcher = pattern2.matcher(query);
        if (matcher.find()) {
            this.tableName = matcher.group(1);
            String columnsStr = matcher.group(2);
            String valuesStr = matcher.group(3);

            this.columnNames = splitByCommasOutsideQuotes(columnsStr).stream()
                    .map(String::trim)
                    .collect(Collectors.toList());
            this.values = parseValues(valuesStr);
        } else {
            matcher = pattern1.matcher(query);
            if (matcher.find()) {
                this.tableName = matcher.group(1);
                String valuesStr = matcher.group(2);
                this.columnNames = null;
                this.values = parseValues(valuesStr);
            } else {
                throw new IllegalArgumentException("Неверный формат INSERT");
            }
        }
    }

    private List<Object> parseValues(String valuesStr) {
        List<Object> result = new ArrayList<>();
        List<String> valueStrings = splitByCommasOutsideQuotes(valuesStr);

        for (String valueStr : valueStrings) {
            valueStr = valueStr.trim();

            if ("NULL".equalsIgnoreCase(valueStr)) {
                result.add(null);
            } else if (valueStr.startsWith("'") && valueStr.endsWith("'")) {
                result.add(valueStr.substring(1, valueStr.length() - 1));
            } else {
                try {
                    result.add(Integer.parseInt(valueStr));
                } catch (NumberFormatException e) {
                    result.add(valueStr);
                }
            }
        }

        return result;
    }

}
