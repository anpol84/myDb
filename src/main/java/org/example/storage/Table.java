package org.example.storage;


import lombok.Getter;
import org.example.metadata.Column;
import org.example.metadata.TableMetadata;
import org.example.query.Query;
import org.example.query.QueryExecutor;
import org.example.query.condition.Condition;
import org.example.query.condition.ExactMatchCondition;
import org.example.types.Row;
import org.example.vacuum.VacuumStats;

import java.io.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import java.util.Map;

import static org.example.constants.DbConstants.*;

public class Table {
    @Getter
    private final TableMetadata metadata;
    private final PageManager pageManager;
    private final RecordManager recordManager;
    private final QueryExecutor queryExecutor;
    private final VacuumManager vacuumManager;

    public Table(String tableName, List<Column> columns) throws IOException {
        this.metadata = new TableMetadata(tableName, columns);
        File dataFile = new File(tableName + ".data");

        this.pageManager = new PageManager(metadata, dataFile);
        this.recordManager = new RecordManager(pageManager, metadata);
        this.queryExecutor = new QueryExecutor(recordManager, metadata);
        this.vacuumManager = new VacuumManager(this);

        metadata.saveToFile();
        vacuumManager.start();
    }

    private Table(TableMetadata metadata, PageManager pageManager) {
        this.metadata = metadata;
        this.pageManager = pageManager;
        this.recordManager = new RecordManager(pageManager, metadata);
        this.queryExecutor = new QueryExecutor(recordManager, metadata);
        this.vacuumManager = new VacuumManager(this);
        vacuumManager.start();
    }

    public static Table open(String tableName) throws IOException, ClassNotFoundException {
        TableMetadata metadata = TableMetadata.loadFromFile(tableName);
        File dataFile = new File(tableName + ".data");
        PageManager pageManager = new PageManager(metadata, dataFile);

        return new Table(metadata, pageManager);
    }

    public void insert(Row row) throws IOException {
        recordManager.insert(row);
    }

    public List<Row> executeQuery(Query query) throws IOException {
        return queryExecutor.executeQuery(query);
    }

    public List<Row> selectAll() throws IOException {
        return executeQuery(Query.builder());
    }

    public int deleteWhere(Condition condition) throws IOException {
        return recordManager.deleteRecords(condition);
    }

    public int updateWhere(Map<String, Object> updates, Condition condition) throws IOException {
        int updatedCount = 0;
        List<Row> rowsToUpdate = new ArrayList<>();

        for (Row row : recordManager.readAllRecords()) {
            if (condition.check(row)) {
                rowsToUpdate.add(row);
            }
        }

        for (Row oldRow : rowsToUpdate) {
            Row updatedRow = createUpdatedRow(oldRow, updates);
            recordManager.deleteRecords(new ExactMatchCondition(oldRow));
            recordManager.insert(updatedRow);
            updatedCount++;
        }

        return updatedCount;
    }

    public VacuumStats vacuum() throws IOException {
        long startTime = System.currentTimeMillis();
        VacuumStats stats = new VacuumStats();

        int pageNumber = 0;
        Page page;

        while (true) {
            page = pageManager.readPage(pageNumber);
            if (page == null) break;

            boolean pageModified = false;
            int deadTuplesBefore = countDeadTuples(page);

            if (needsVacuum(page)) {
                pageModified = reorganizePage(page);
                stats.setPagesProcessed(stats.getPagesProcessed() + 1);
            }

            if (pageModified) {
                pageManager.writePage(page);
                stats.setDeadTuplesRemoved(stats.getDeadTuplesRemoved() + deadTuplesBefore - countDeadTuples(page));
            }

            pageNumber++;
        }

        stats.setDurationMs(System.currentTimeMillis() - startTime);
        return stats;
    }

    public void close() throws IOException {
        vacuumManager.stop();
        pageManager.close();
    }

    private Row createUpdatedRow(Row originalRow, Map<String, Object> updates) {
        Row updatedRow = new Row(metadata.getColumns());

        for (String columnName : originalRow.getColumnNames()) {
            Object value = originalRow.get(columnName);
            if (value instanceof Integer) {
                updatedRow.setInt(columnName, (Integer) value);
            } else if (value instanceof String) {
                updatedRow.setString(columnName, (String) value);
            }
        }

        for (Map.Entry<String, Object> update : updates.entrySet()) {
            String columnName = update.getKey();
            Object value = update.getValue();

            if (value instanceof Integer) {
                updatedRow.setInt(columnName, (Integer) value);
            } else if (value instanceof String) {
                updatedRow.setString(columnName, (String) value);
            }
        }

        return updatedRow;
    }

    private int countDeadTuples(Page page) {
        return page.getSlotCount() - page.getActiveSlotCount();
    }

    private boolean needsVacuum(Page page) {
        int deadTuples = countDeadTuples(page);
        double fillRatio = (double) page.getUsedSpace() / PAGE_SIZE;
        return deadTuples >= DEAD_TUPLE_THRESHOLD || fillRatio < PAGE_FILL_THRESHOLD;
    }

    private boolean reorganizePage(Page page) {
        List<Slot> activeSlots = page.getActiveSlots();

        if (activeSlots.size() == page.getSlotCount() &&
                (double) page.getUsedSpace() / PAGE_SIZE >= PAGE_FILL_THRESHOLD) {
            return false;
        }

        List<byte[]> activeData = new ArrayList<>();
        for (Slot slot : activeSlots) {
            byte[] rowData = new byte[slot.getLength()];
            System.arraycopy(page.getData(), slot.getOffset(), rowData, 0, slot.getLength());
            activeData.add(rowData);
        }

        Arrays.fill(page.getData(), HEADER_SIZE, PAGE_SIZE, (byte) 0);
        page.getSlots().clear();
        page.setSlotCount(0);
        page.setActiveSlotCount(0);

        page.setFreeSpaceStart(HEADER_SIZE);
        page.setFreeSpaceEnd(PAGE_SIZE);

        for (byte[] rowData : activeData) {
            int recordOffset = page.getFreeSpaceEnd() - rowData.length;

            System.arraycopy(rowData, 0, page.getData(), recordOffset, rowData.length);

            Slot newSlot = new Slot(recordOffset, rowData.length);
            page.addActiveSlot(newSlot);

            page.setFreeSpaceEnd(recordOffset);
        }

        return true;
    }
}