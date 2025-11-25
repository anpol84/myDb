package org.example.storage;

import lombok.Data;

import static org.example.constants.DbConstants.*;

@Data
public class Slot {
    private int offset;
    private int length;
    private int flags;
    private int xmin;
    private int xmax;

    public Slot(int offset, int length) {
        this.offset = offset;
        this.length = length;
        this.flags = SLOT_ACTIVE;
        this.xmin = 1;
        this.xmax = 0;
    }

    public Slot(int offset, int length, int flags, int xmin, int xmax) {
        this.offset = offset;
        this.length = length;
        this.flags = flags;
        this.xmin = xmin;
        this.xmax = xmax;
    }

    public boolean isActive() {
        return flags == SLOT_ACTIVE;
    }

    public boolean isDeleted() {
        return flags == SLOT_DELETED;
    }

    public boolean isObsolete() {
        return flags == SLOT_OBSOLETE;
    }

    public void markDeleted() {
        this.flags = SLOT_DELETED;
        this.xmax = 1;
    }

    public void markObsolete() {
        this.flags = SLOT_OBSOLETE;
        this.xmax = 1;
    }


    @Override
    public String toString() {
        return String.format("Slot[offset=%d, length=%d, flags=%d, xmin=%d, xmax=%d]",
                offset, length, flags, xmin, xmax);
    }
}