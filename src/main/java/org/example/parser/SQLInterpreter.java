package org.example.parser;

import org.example.constants.DbConstants;
import org.example.metadata.Column;
import org.example.metadata.SchemaManager;
import org.example.metadata.TableMetadata;
import org.example.query.Query;
import org.example.query.condition.*;
import org.example.storage.Table;
import org.example.types.Row;

import java.io.IOException;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class SQLInterpreter {
    private final Map<String, Table> tables = new HashMap<>();
    private boolean running = true;

    public void start() {
        System.out.println("Мини-СУБД запущена. Введите SQL команды (оканчивайте ;) или 'exit' для выхода");

        Scanner scanner = new Scanner(System.in);
        StringBuilder queryBuilder = new StringBuilder();

        while (running) {
            System.out.print("db> ");
            String line = scanner.nextLine().trim();

            if ("exit".equalsIgnoreCase(line)) {
                stop();
                break;
            }

            if (line.endsWith(";")) {
                queryBuilder.append(line, 0, line.length() - 1);
                String query = queryBuilder.toString().trim();
                queryBuilder.setLength(0);

                if (!query.isEmpty()) {
                    executeQuery(query);
                }
            } else {
                queryBuilder.append(line).append(" ");
            }
        }

        scanner.close();
    }

    public void stop() {
        running = false;
        for (Table table : tables.values()) {
            try {
                table.close();
            } catch (IOException e) {
                System.err.println("Ошибка при закрытии таблицы: " + e.getMessage());
            }
        }
        System.out.println("СУБД остановлена");
    }

    private void executeQuery(String query) {
        try {
            String upperQuery = query.toUpperCase();

            if (upperQuery.startsWith("CREATE TABLE")) {
                executeCreateTable(query);
            } else if (upperQuery.startsWith("INSERT INTO")) {
                executeInsert(query);
            } else if (upperQuery.startsWith("SELECT")) {
                executeSelect(query);
            } else if (upperQuery.startsWith("UPDATE")) {
                executeUpdate(query);
            } else if (upperQuery.startsWith("DELETE FROM")) {
                executeDelete(query);
            } else if (upperQuery.startsWith("DROP TABLE")) {
                executeDropTable(query);
            } else {
                System.out.println("Неизвестная команда: " + query);
            }

        } catch (Exception e) {
            System.err.println("Ошибка выполнения запроса: " + e.getMessage());
        }
    }

    private void executeCreateTable(String query) throws IOException {
        CreateTableParser parser = new CreateTableParser(query);
        parser.parse();

        Table table = new Table(parser.getTableName(), parser.getColumns());
        tables.put(parser.getTableName().toLowerCase(), table);
        System.out.println("Таблица '" + parser.getTableName() + "' создана");
    }

    private void executeInsert(String query) throws IOException {
        InsertParser parser = new InsertParser(query);
        parser.parse();

        Table table = getTable(parser.getTableName());
        Row row = createRowFromInsert(parser, table.getMetadata());
        table.insert(row);
        System.out.println("Запись вставлена в таблицу '" + parser.getTableName() + "'");
    }

    private Row createRowFromInsert(InsertParser parser, TableMetadata metadata) {
        Row row = new Row(metadata.getColumns());
        List<Object> values = parser.getValues();
        List<String> columnNames = parser.getColumnNames();

        if (columnNames != null) {
            if (columnNames.size() != values.size()) {
                throw new IllegalArgumentException("Количество колонок и значений не совпадает");
            }

            for (int i = 0; i < columnNames.size(); i++) {
                setRowValue(row, columnNames.get(i), values.get(i), metadata);
            }
        } else {
            List<Column> columns = metadata.getColumns();
            if (columns.size() != values.size()) {
                throw new IllegalArgumentException("Количество значений не совпадает с количеством колонок");
            }

            for (int i = 0; i < columns.size(); i++) {
                setRowValue(row, columns.get(i).getName(), values.get(i), metadata);
            }
        }

        return row;
    }

    private void setRowValue(Row row, String columnName, Object value, TableMetadata metadata) {
        Column column = metadata.getColumn(columnName);
        if (column == null) {
            throw new IllegalArgumentException("Колонка не найдена: " + columnName);
        }

        if (value == null) {
            return;
        }

        switch (column.getType()) {
            case DbConstants.TYPE_INT:
                if (value instanceof Integer) {
                    row.setInt(columnName, (Integer) value);
                } else {
                    row.setInt(columnName, Integer.parseInt(value.toString()));
                }
                break;
            case DbConstants.TYPE_VARCHAR:
                row.setString(columnName, value.toString());
                break;
        }
    }

    private void executeSelect(String query) throws IOException {
        SelectParser parser = new SelectParser(query);
        parser.parse();

        Table table = getTable(parser.getTableName());
        Query queryBuilder = Query.builder();

        if (!parser.getColumns().contains("*")) {
            queryBuilder.select(parser.getColumns().toArray(new String[0]));
        }

        Condition whereCondition = WhereConditionParser.parse(parser.getWhereClause(), table.getMetadata());
        if (whereCondition != null) {
            queryBuilder.where(whereCondition);
        }

        if (parser.getLimit() != null) {
            queryBuilder.limit(parser.getLimit());
        }

        List<Row> result = table.executeQuery(queryBuilder);
        printResult(result, table.getMetadata(), parser.getColumns());
    }

    private void executeUpdate(String query) throws IOException {
        UpdateParser parser = new UpdateParser(query);
        parser.parse();

        Table table = getTable(parser.getTableName());
        Condition whereCondition = WhereConditionParser.parse(parser.getWhereClause(), table.getMetadata());

        int updated = table.updateWhere(parser.getUpdates(), whereCondition);
        System.out.println("Обновлено записей: " + updated);
    }

    private void executeDelete(String query) throws IOException {
        DeleteParser parser = new DeleteParser(query);
        parser.parse();

        Table table = getTable(parser.getTableName());
        Condition whereCondition = WhereConditionParser.parse(parser.getWhereClause(), table.getMetadata());

        int deleted = table.deleteWhere(whereCondition);
        System.out.println("Удалено записей: " + deleted);
    }

    private void executeDropTable(String query) throws IOException {
        Pattern pattern = Pattern.compile("DROP TABLE\\s+(\\w+)", Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(query);

        if (!matcher.find()) {
            throw new IllegalArgumentException("Неверный формат DROP TABLE");
        }

        String tableName = matcher.group(1);
        Table table = tables.remove(tableName.toLowerCase());

        if (table != null) {
            table.close();
            SchemaManager.dropTable(tableName);
            System.out.println("Таблица '" + tableName + "' удалена");
        } else {
            throw new IllegalArgumentException("Таблица не найдена: " + tableName);
        }
    }

    private Table getTable(String tableName) {
        Table table = tables.get(tableName.toLowerCase());
        if (table == null) {
            try {
                table = Table.open(tableName);
                tables.put(tableName.toLowerCase(), table);
            } catch (Exception e) {
                throw new IllegalArgumentException("Таблица не найдена: " + tableName);
            }
        }
        return table;
    }

    private void printResult(List<Row> rows, TableMetadata metadata, List<String> columns) {
        if (rows.isEmpty()) {
            System.out.println("Нет данных");
            return;
        }

        List<Column> columnsToShow = columns.contains("*") ?
                metadata.getColumns() :
                columns.stream()
                        .map(metadata::getColumn)
                        .filter(Objects::nonNull)
                        .toList();

        System.out.println("| " + columnsToShow.stream()
                .map(Column::getName)
                .collect(Collectors.joining(" | ")) + " |");

        int lineLength = columnsToShow.stream().mapToInt(c -> c.getName().length()).sum() +
                (columnsToShow.size() * 3) + 1;
        System.out.println("|" + "-".repeat(Math.max(1, lineLength)) + "|");

        for (Row row : rows) {
            List<String> values = columnsToShow.stream()
                    .map(col -> {
                        Object value = row.get(col.getName());
                        return value != null ? value.toString() : "NULL";
                    })
                    .collect(Collectors.toList());

            System.out.println("| " + String.join(" | ", values) + " |");
        }

        System.out.println("Найдено записей: " + rows.size());
    }
}