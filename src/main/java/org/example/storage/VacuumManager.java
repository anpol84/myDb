package org.example.storage;

import org.example.vacuum.VacuumStats;

import java.io.IOException;

import static org.example.constants.DbConstants.VACUUM_INTERVAL_SECONDS;

public class VacuumManager implements Runnable {
    private final Table table;
    private volatile boolean running = true;
    private int vacuumCycle = 0;

    public VacuumManager(Table table) {
        this.table = table;
    }

    public void start() {
        Thread vacuumThread = new Thread(this, "vacuum-worker");
        vacuumThread.setDaemon(true);
        vacuumThread.start();
        //System.out.println("VACUUM manager запущен (интервал: " + VACUUM_INTERVAL_SECONDS + "s)");
    }

    public void stop() {
        running = false;
        //System.out.println("VACUUM manager остановлен");
    }

    public VacuumStats performVacuum() throws IOException {
        return table.vacuum();
    }

    @Override
    public void run() {
        while (running) {
            try {
                Thread.sleep(VACUUM_INTERVAL_SECONDS * 1000);

                if (running) {
                    vacuumCycle++;
//                    System.out.println("\n=== VACUUM Cycle #" + vacuumCycle + " ===");

                    VacuumStats stats = performVacuum();
//                    if (stats.getPagesProcessed() > 0) {
//                        System.out.println("VACUUM завершен: " + stats);
//                    } else {
//                        System.out.println("VACUUM: нечего очищать");
//                    }
                }

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                System.err.println("Ошибка при выполнении VACUUM: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
}
