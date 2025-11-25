package org.example.parser;

import lombok.Getter;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Getter
public class UpdateParser extends SqlParser {
    private String tableName;
    private Map<String, Object> updates;
    private String whereClause;

    public UpdateParser(String query) {
        super(query);
    }

    @Override
    public void parse() {
        String cleanQuery = removeSemicolon(query);

        Pattern pattern = Pattern.compile(
                "UPDATE\\s+(\\w+)\\s+SET\\s+(.+?)(?:\\s+WHERE\\s+(.+))?$",
                Pattern.CASE_INSENSITIVE | Pattern.DOTALL
        );

        Matcher matcher = pattern.matcher(cleanQuery);
        if (!matcher.find()) {
            throw new IllegalArgumentException("Неверный формат UPDATE");
        }

        this.tableName = matcher.group(1);
        String setClause = matcher.group(2);
        this.whereClause = matcher.group(3);

        this.updates = parseSetClause(setClause);
    }

    private Map<String, Object> parseSetClause(String setClause) {
        Map<String, Object> result = new HashMap<>();
        List<String> assignments = splitByCommasOutsideQuotes(setClause);

        for (String assignment : assignments) {
            assignment = assignment.trim();

            int equalsIndex = assignment.indexOf('=');
            if (equalsIndex == -1) {
                throw new IllegalArgumentException("Неверное присваивание: " + assignment);
            }

            String columnName = assignment.substring(0, equalsIndex).trim();
            String valueStr = assignment.substring(equalsIndex + 1).trim();

            if ("NULL".equalsIgnoreCase(valueStr)) {
                result.put(columnName, null);
            } else if (valueStr.startsWith("'") && valueStr.endsWith("'")) {
                result.put(columnName, valueStr.substring(1, valueStr.length() - 1));
            } else {
                try {
                    result.put(columnName, Integer.parseInt(valueStr));
                } catch (NumberFormatException e) {
                    result.put(columnName, valueStr);
                }
            }
        }

        return result;
    }

}
