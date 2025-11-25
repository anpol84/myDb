package org.example.metadata;

import java.io.File;
import java.io.IOException;
import java.util.List;

public class SchemaManager {

    public static TableMetadata createTable(String tableName, List<Column> columns) throws IOException {
        TableMetadata metadata = new TableMetadata(tableName, columns);
        metadata.saveToFile();
        return metadata;
    }

    public static TableMetadata loadTable(String tableName) throws IOException, ClassNotFoundException {
        return TableMetadata.loadFromFile(tableName);
    }

    public static boolean tableExists(String tableName) {
        File metaFile = new File(tableName + ".meta");
        File dataFile = new File(tableName + ".data");
        return metaFile.exists() && dataFile.exists();
    }

    public static void dropTable(String tableName) throws IOException {
        File metaFile = new File(tableName + ".meta");
        File dataFile = new File(tableName + ".data");

        if (!metaFile.delete()) {
            throw new IOException("Failed to delete metadata file");
        }
        if (!dataFile.delete()) {
            throw new IOException("Failed to delete data file");
        }
    }
}
