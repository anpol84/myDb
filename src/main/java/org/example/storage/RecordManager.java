package org.example.storage;

import org.example.query.condition.Condition;
import org.example.types.Row;
import org.example.metadata.TableMetadata;
import org.example.types.ValueSerializer;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class RecordManager {
    private final PageManager pageManager;
    private final ValueSerializer serializer;
    private final TableMetadata metadata;

    public RecordManager(PageManager pageManager, TableMetadata metadata) {
        this.pageManager = pageManager;
        this.metadata = metadata;
        this.serializer = new ValueSerializer();
    }

    public void insert(Row row) throws IOException {
        byte[] rowBytes = serializer.serialize(row, metadata);
        int rowSize = rowBytes.length;

        int pageNumber = pageManager.findPageWithFreeSpace(rowSize);
        Page page = pageManager.readPage(pageNumber);
        if (page == null) {
            page = new Page(pageNumber);
        }

        insertIntoPage(page, rowBytes, rowSize);
    }

    private void insertIntoPage(Page page, byte[] rowBytes, int rowSize) throws IOException {
        int recordOffset = page.getFreeSpaceEnd() - rowSize;

        System.arraycopy(rowBytes, 0, page.getData(), recordOffset, rowSize);

        Slot newSlot = new Slot(recordOffset, rowSize);
        newSlot.setXmin(1);
        page.addActiveSlot(newSlot);

        page.setFreeSpaceEnd(recordOffset);

        pageManager.writePage(page);
    }

    public List<Row> readAllRecords() throws IOException {
        List<Row> rows = new ArrayList<>();
        int pageNumber = 0;
        Page page;

        while ((page = pageManager.readPage(pageNumber)) != null) {
            for (Slot slot : page.getActiveSlots()) {
                byte[] rowBytes = new byte[slot.getLength()];
                System.arraycopy(page.getData(), slot.getOffset(), rowBytes, 0, slot.getLength());
                Row row = serializer.deserialize(rowBytes, metadata);
                rows.add(row);
            }
            pageNumber++;
        }

        return rows;
    }

    public int deleteRecords(Condition condition) throws IOException {
        int deletedCount = 0;
        int pageNumber = 0;
        Page page;

        while ((page = pageManager.readPage(pageNumber)) != null) {
            boolean pageModified = false;

            for (int i = 0; i < page.getSlots().size(); i++) {
                Slot slot = page.getSlots().get(i);
                if (slot.isDeleted()) continue;

                byte[] rowBytes = new byte[slot.getLength()];
                System.arraycopy(page.getData(), slot.getOffset(), rowBytes, 0, slot.getLength());
                Row row = serializer.deserialize(rowBytes, metadata);

                if (condition.check(row)) {
                    page.markSlotDeleted(i);
                    deletedCount++;
                    pageModified = true;
                }
            }

            if (pageModified) {
                pageManager.writePage(page);
            }
            pageNumber++;
        }

        return deletedCount;
    }
}
