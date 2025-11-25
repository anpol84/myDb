package org.example.parser;

import lombok.Getter;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Getter
public class SelectParser extends SqlParser {
    private List<String> columns;
    private String tableName;
    private String whereClause;
    private Integer limit;

    public SelectParser(String query) {
        super(query);
    }

    @Override
    public void parse() {
        String cleanQuery = removeSemicolon(query);

        Pattern pattern = Pattern.compile(
                "SELECT\\s+(.+?)\\s+FROM\\s+(\\w+)(?:\\s+WHERE\\s+(.+?))?(?:\\s+LIMIT\\s+(\\d+))?$",
                Pattern.CASE_INSENSITIVE
        );

        Matcher matcher = pattern.matcher(cleanQuery);
        if (!matcher.find()) {
            throw new IllegalArgumentException("Неверный формат SELECT");
        }

        this.columns = parseColumns(matcher.group(1));
        this.tableName = matcher.group(2);
        this.whereClause = matcher.group(3);

        if (matcher.group(4) != null) {
            this.limit = Integer.parseInt(matcher.group(4));
        }

    }

    private List<String> parseColumns(String columnsStr) {
        return splitByCommasOutsideQuotes(columnsStr).stream()
                .map(String::trim)
                .collect(Collectors.toList());
    }

}
