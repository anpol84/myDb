package org.example.vacuum;

import lombok.Data;

@Data
public class VacuumStats {
    private int pagesProcessed;
    private int deadTuplesRemoved;
    private int activeTuplesMoved;
    private int pagesFreed;
    private long durationMs;

    public VacuumStats() {}

    public VacuumStats(int pagesProcessed, int deadTuplesRemoved,
                       int activeTuplesMoved, int pagesFreed, long durationMs) {
        this.pagesProcessed = pagesProcessed;
        this.deadTuplesRemoved = deadTuplesRemoved;
        this.activeTuplesMoved = activeTuplesMoved;
        this.pagesFreed = pagesFreed;
        this.durationMs = durationMs;
    }

    @Override
    public String toString() {
        return String.format(
                "обработано %d страниц, удалено %d мертвых записей, " +
                        "перемещено %d активных записей, освобождено %d страниц, время: %d мс",
                pagesProcessed, deadTuplesRemoved, activeTuplesMoved, pagesFreed, durationMs
        );
    }
}
