package org.example.parser;

import lombok.Getter;
import org.example.constants.DbConstants;
import org.example.metadata.Column;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Getter
public class CreateTableParser extends SqlParser {
    private String tableName;
    private List<Column> columns;

    public CreateTableParser(String query) {
        super(query);
    }

    @Override
    public void parse() {
        Pattern pattern = Pattern.compile(
                "CREATE TABLE\\s+(\\w+)\\s*\\((.+)\\)",
                Pattern.CASE_INSENSITIVE
        );

        Matcher matcher = pattern.matcher(query);
        if (!matcher.find()) {
            throw new IllegalArgumentException("Неверный формат CREATE TABLE");
        }

        this.tableName = matcher.group(1);
        String columnsStr = matcher.group(2);
        this.columns = parseColumns(columnsStr);
    }

    private List<Column> parseColumns(String columnsStr) {
        List<Column> columns = new ArrayList<>();
        List<String> columnDefs = splitByCommasOutsideQuotes(columnsStr);

        for (String columnDef : columnDefs) {
            Pattern colPattern = Pattern.compile("(\\w+)\\s+(\\w+)(?:\\((\\d+)\\))?");
            Matcher colMatcher = colPattern.matcher(columnDef.trim());

            if (!colMatcher.find()) {
                throw new IllegalArgumentException("Неверное определение колонки: " + columnDef);
            }

            String name = colMatcher.group(1);
            String type = colMatcher.group(2).toUpperCase();
            String lengthStr = colMatcher.group(3);

            switch (type) {
                case "INT":
                    columns.add(new Column(name, DbConstants.TYPE_INT));
                    break;
                case "VARCHAR":
                    if (lengthStr != null) {
                        columns.add(new Column(name, DbConstants.TYPE_VARCHAR, Integer.parseInt(lengthStr)));
                    } else {
                        columns.add(new Column(name, DbConstants.TYPE_VARCHAR));
                    }
                    break;
                default:
                    throw new IllegalArgumentException("Неизвестный тип: " + type);
            }
        }

        return columns;
    }

}
