package org.example.constants;

public interface DbConstants {
    int PAGE_SIZE = 8192;
    int SLOT_SIZE = 20;
    int HEADER_SIZE = 28;
    double FILL_FACTOR = 0.8;
    int FILL_THRESHOLD = (int) (PAGE_SIZE * FILL_FACTOR);

    int TYPE_INT = 1;
    int TYPE_VARCHAR = 2;
    int INT_SIZE = 4;
    int VARCHAR_LENGTH_SIZE = 4;
    int MAX_VARCHAR_LENGTH = PAGE_SIZE - 100;

    int SLOT_ACTIVE = 1;
    int SLOT_DELETED = 0;
    int SLOT_OBSOLETE = 2;

    int VACUUM_INTERVAL_SECONDS = 30;
    int DEAD_TUPLE_THRESHOLD = 10;
    double PAGE_FILL_THRESHOLD = 0.7;

}
