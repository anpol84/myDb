package org.example.metadata;


import lombok.Getter;

import java.io.*;
import java.util.*;

@Getter
public class TableMetadata implements Serializable {
    private final String tableName;
    private final List<Column> columns;
    private final Map<String, Column> columnMap;

    public TableMetadata(String tableName, List<Column> columns) {
        this.tableName = tableName;
        this.columns = new ArrayList<>(columns);
        this.columnMap = new HashMap<>();

        for (Column column : columns) {
            columnMap.put(column.getName(), column);
        }
    }

    public void saveToFile() throws IOException {
        File metaFile = new File(tableName + ".meta");
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(metaFile))) {
            oos.writeObject(this);
        }
    }

    public static TableMetadata loadFromFile(String tableName) throws IOException, ClassNotFoundException {
        File metaFile = new File(tableName + ".meta");
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(metaFile))) {
            return (TableMetadata) ois.readObject();
        }
    }

    public Column getColumn(String name) {
        return columnMap.get(name);
    }
}