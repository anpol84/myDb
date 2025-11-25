package org.example.storage;

import org.example.metadata.TableMetadata;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;

import static org.example.constants.DbConstants.*;

public class PageManager {
    private final RandomAccessFile raf;
    private final FileChannel channel;
    private final TableMetadata metadata;
    private int lastPageNumber;

    public PageManager(TableMetadata metadata, File dataFile) throws IOException {
        this.metadata = metadata;
        this.raf = new RandomAccessFile(dataFile, "rw");
        this.channel = raf.getChannel();
        this.lastPageNumber = -1;

        if (raf.length() == 0) {
            initializeFirstPage();
            lastPageNumber = 0;
        } else {
            lastPageNumber = (int) (raf.length() / PAGE_SIZE) - 1;
        }
    }

    private void initializeFirstPage() throws IOException {
        Page page = new Page(0);
        writePage(page);
    }

    public Page readPage(int pageNumber) throws IOException {
        long position = (long) pageNumber * PAGE_SIZE;
        if (position >= raf.length()) {
            return null;
        }

        ByteBuffer buffer = ByteBuffer.allocate(PAGE_SIZE);
        int bytesRead = channel.read(buffer, position);
        if (bytesRead != PAGE_SIZE) {
            return null;
        }

        Page page = new Page(pageNumber);
        buffer.flip();
        buffer.get(page.getData());

        ByteBuffer headerBuffer = ByteBuffer.wrap(page.getData(), 0, HEADER_SIZE);
        page.setFreeSpaceStart(headerBuffer.getInt());
        page.setFreeSpaceEnd(headerBuffer.getInt());
        page.setActiveSlotCount(headerBuffer.getInt());
        page.setSlotCount(headerBuffer.getInt());

        for (int i = 0; i < page.getSlotCount(); i++) {
            int slotPos = HEADER_SIZE + i * SLOT_SIZE;
            ByteBuffer slotBuffer = ByteBuffer.wrap(page.getData(), slotPos, SLOT_SIZE);
            int offset = slotBuffer.getInt();
            int length = slotBuffer.getInt();
            int flags = slotBuffer.getInt();
            int xmin = slotBuffer.getInt();
            int xmax = slotBuffer.getInt();
            var slot = new Slot(offset, length, flags, xmin, xmax);
            page.getSlots().add(slot);
        }

        return page;
    }

    public void writePage(Page page) throws IOException {
        updatePageData(page);
        long position = (long) page.getPageNumber() * PAGE_SIZE;
        ByteBuffer buffer = ByteBuffer.wrap(page.getData());
        channel.write(buffer, position);
        channel.force(false);
    }

    private void updatePageData(Page page) {
        writeHeaderToPageData(page);
        for (int i = 0; i < page.getSlots().size(); i++) {


            Slot slot = page.getSlots().get(i);
            int slotPos = HEADER_SIZE + i * SLOT_SIZE;

            ByteBuffer buffer = ByteBuffer.wrap(page.getData(), slotPos, SLOT_SIZE);
            buffer.putInt(slot.getOffset());
            buffer.putInt(slot.getLength());
            buffer.putInt(slot.getFlags());
            buffer.putInt(slot.getXmin());
            buffer.putInt(slot.getXmax());
        }
    }

    private void writeHeaderToPageData(Page page) {
        ByteBuffer buffer = ByteBuffer.allocate(HEADER_SIZE);
        buffer.putInt(page.getFreeSpaceStart());
        buffer.putInt(page.getFreeSpaceEnd());
        buffer.putInt(page.getActiveSlotCount());
        buffer.putInt(page.getSlotCount());

        while (buffer.position() < HEADER_SIZE) {
            buffer.put((byte) 0);
        }

        buffer.flip();
        buffer.get(page.getData(), 0, HEADER_SIZE);
    }

    public int findPageWithFreeSpace(int requiredSpace) throws IOException {
        if (lastPageNumber >= 0) {
            Page lastPage = readPage(lastPageNumber);
            if (lastPage != null && lastPage.hasSpaceForRecord(requiredSpace)) {
                return lastPageNumber;
            }
        }

        for (int pageNumber = 0; pageNumber <= lastPageNumber; pageNumber++) {
            Page page = readPage(pageNumber);
            if (page != null && page.hasSpaceForRecord(requiredSpace)) {
                return pageNumber;
            }
        }

        return lastPageNumber + 1;
    }

    public void close() throws IOException {
        if (channel != null) channel.close();
        if (raf != null) raf.close();
    }
}
