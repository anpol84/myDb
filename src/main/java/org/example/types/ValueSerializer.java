package org.example.types;

import org.example.constants.DbConstants;
import org.example.metadata.Column;
import org.example.metadata.TableMetadata;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.example.constants.DbConstants.TYPE_INT;
import static org.example.constants.DbConstants.TYPE_VARCHAR;

public class ValueSerializer {

    public byte[] serialize(Row row, TableMetadata metadata) {
        int totalSize = 0;
        List<byte[]> columnData = new ArrayList<>();

        for (Column column : metadata.getColumns()) {
            Object value = row.get(column.getName());
            if (value == null) {
                byte[] nullMarker = new byte[DbConstants.VARCHAR_LENGTH_SIZE];
                ByteBuffer.wrap(nullMarker).putInt(-1);
                columnData.add(nullMarker);
                totalSize += DbConstants.VARCHAR_LENGTH_SIZE;
            } else {
                switch (column.getType()) {
                    case TYPE_INT:
                        byte[] intBytes = new byte[DbConstants.INT_SIZE];
                        ByteBuffer.wrap(intBytes).putInt((Integer) value);
                        columnData.add(intBytes);
                        totalSize += DbConstants.INT_SIZE;
                        break;
                    case TYPE_VARCHAR:
                        byte[] strBytes = getStrBytes(column, (String) value);
                        byte[] lengthAndData = new byte[DbConstants.VARCHAR_LENGTH_SIZE + strBytes.length];
                        ByteBuffer buffer = ByteBuffer.wrap(lengthAndData);
                        buffer.putInt(strBytes.length);
                        buffer.put(strBytes);
                        columnData.add(lengthAndData);
                        totalSize += lengthAndData.length;
                        break;
                }
            }
        }

        ByteBuffer result = ByteBuffer.allocate(totalSize);
        for (byte[] data : columnData) {
            result.put(data);
        }

        return result.array();
    }

    private byte[] getStrBytes(Column column, String value) {
        byte[] strBytes = value.getBytes(StandardCharsets.UTF_8);

        if (column.getLength() > 0 && strBytes.length > column.getLength()) {
            throw new IllegalArgumentException("String too long for column " + column.getName() +
                    ": " + value.length() + " > " + column.getLength());
        }

        if (strBytes.length > DbConstants.MAX_VARCHAR_LENGTH) {
            throw new IllegalArgumentException("String exceeds maximum length: " + value.length());
        }
        return strBytes;
    }

    public Row deserialize(byte[] bytes, TableMetadata metadata) {
        ByteBuffer buffer = ByteBuffer.wrap(bytes);
        Row row = new Row(metadata.getColumns());

        for (Column column : metadata.getColumns()) {
            switch (column.getType()) {
                case TYPE_INT:
                    row.setInt(column.getName(), buffer.getInt());
                    break;
                case TYPE_VARCHAR:
                    int length = buffer.getInt();
                    if (length == -1) {
                        row.setString(column.getName(), null);
                    } else {
                        byte[] strBytes = new byte[length];
                        buffer.get(strBytes);
                        String str = new String(strBytes, StandardCharsets.UTF_8);
                        row.setString(column.getName(), str);
                    }
                    break;
            }
        }

        return row;
    }
}