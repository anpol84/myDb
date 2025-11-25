package org.example.parser;

import java.util.ArrayList;
import java.util.List;

public abstract class SqlParser {
    protected final String query;

    public SqlParser(String query) {
        this.query = query.trim();
    }

    public abstract void parse() throws IllegalArgumentException;

    protected String removeSemicolon(String str) {
        return str.replace(";", "").trim();
    }

    protected List<String> splitByCommasOutsideQuotes(String str) {
        List<String> result = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (char c : str.toCharArray()) {
            if (c == '\'') {
                inQuotes = !inQuotes;
                current.append(c);
            } else if (c == ',' && !inQuotes) {
                result.add(current.toString().trim());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }

        if (!current.isEmpty()) {
            result.add(current.toString().trim());
        }

        return result;
    }
}
