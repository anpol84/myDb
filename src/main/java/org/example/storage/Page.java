package org.example.storage;

import lombok.Data;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static org.example.constants.DbConstants.*;

@Data
public class Page {
    private int pageNumber;
    private int freeSpaceStart;
    private int freeSpaceEnd;
    private int slotCount;
    private int activeSlotCount;
    private List<Slot> slots;
    private byte[] data;

    public Page(int pageNumber) {
        this.pageNumber = pageNumber;
        this.slots = new ArrayList<>();
        this.data = new byte[PAGE_SIZE];
        this.freeSpaceStart = HEADER_SIZE;
        this.freeSpaceEnd = PAGE_SIZE;
        this.slotCount = 0;
        this.activeSlotCount = 0;

        Arrays.fill(this.data, (byte) 0);
    }

    public int getUsedSpace() {
        int slotsSize = slotCount * SLOT_SIZE;
        int dataSize = PAGE_SIZE - freeSpaceEnd;
        return HEADER_SIZE + slotsSize + dataSize;
    }

    public boolean isAlmostFull() {
        return getUsedSpace() >= FILL_THRESHOLD;
    }

    public boolean hasSpaceForRecord(int recordSize) {
        int spaceNeeded = SLOT_SIZE + recordSize;
        int availableSpace = freeSpaceEnd - freeSpaceStart;
        return availableSpace >= spaceNeeded && !isAlmostFull();
    }

    public void addActiveSlot(Slot slot) {
        slots.add(slot);
        slotCount++;
        activeSlotCount++;
        freeSpaceStart += SLOT_SIZE;
    }

    public void markSlotObsolete(int slotIndex) {
        if (slotIndex >= 0 && slotIndex < slots.size()) {
            Slot slot = slots.get(slotIndex);
            if (slot.isActive()) {
                slot.markObsolete();
                activeSlotCount--;
            }
        }
    }

    public List<Slot> getActiveSlots() {
        return slots.stream()
                .filter(Slot::isActive)
                .collect(Collectors.toList());
    }

    public void markSlotDeleted(int slotIndex) {
        if (slotIndex >= 0 && slotIndex < slots.size()) {
            Slot slot = slots.get(slotIndex);
            if (slot.isActive()) {
                slot.markDeleted();
                activeSlotCount--;
            }
        }
    }
}