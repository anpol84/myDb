package org.example.parser;

import lombok.Getter;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Getter
public class DeleteParser extends SqlParser {
    private String tableName;
    private String whereClause;

    public DeleteParser(String query) {
        super(query);
    }

    @Override
    public void parse() {
        Pattern pattern = Pattern.compile(
                "DELETE FROM\\s+(\\w+)(?:\\s+WHERE\\s+(.+))?",
                Pattern.CASE_INSENSITIVE | Pattern.DOTALL
        );

        Matcher matcher = pattern.matcher(removeSemicolon(query));
        if (!matcher.find()) {
            throw new IllegalArgumentException("Неверный формат DELETE");
        }

        this.tableName = matcher.group(1);
        this.whereClause = matcher.group(2);
    }

}
