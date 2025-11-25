package org.example.metadata;


import lombok.Data;

import java.io.Serializable;

import static org.example.constants.DbConstants.*;

@Data
public class Column implements Serializable {
    private final String name;
    private final int type;
    private final int length;

    public Column(String name, int type) {
        this(name, type, 0);
    }

    public Column(String name, int type, int length) {
        this.name = name;
        this.type = type;
        this.length = length;

        if (type == TYPE_VARCHAR && length > MAX_VARCHAR_LENGTH) {
            throw new IllegalArgumentException("VARCHAR length exceeds maximum: " + length);
        }
    }
}
