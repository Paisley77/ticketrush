package com.ticketrush.jvm;

import java.util.List;
import java.util.ArrayList;

public class GarbageCollectionExperiment {
    private static final int BATCH_SIZE = 10_000;
    private static final int ITERATIONS = 200;
    private static final int PAYLOAD_SIZE = 1024;
    private static final int CYCLE = 20;

    private static long usedMemoryMiB() {
        Runtime runtime = Runtime.getRuntime();
        long used = runtime.totalMemory() - runtime.freeMemory();
        return Math.round(used / (1024.0 * 1024));
    }

    static class TicketData {
        private final byte[] payload = new byte[PAYLOAD_SIZE];

        TicketData(int value) {
            payload[0] = (byte) value;
        }

        int firstByte() {
            return payload[0];
        }
    }

    public static void main(String[] args) {
        long start = System.nanoTime();
        int counter = 0;
        long checksum = 0;
        for (int iteration = 0; iteration < ITERATIONS; ++iteration) {
            List<TicketData> batch = new ArrayList<>();
            for (int i = 0; i < BATCH_SIZE; ++i)
                batch.add(new TicketData(2));
            counter += batch.size();
            for (TicketData ticket : batch)
                checksum += ticket.firstByte();
            if ((iteration + 1) % CYCLE == 0) {
                System.out.printf(
                        "Iteration %d - Heap memory used: %d MiB%n",
                        iteration + 1,
                        usedMemoryMiB());
            }
        }
        System.out.println("Total objects = " + counter);
        System.out.println("Checksum = " + checksum);
        long elapsed = System.nanoTime() - start;
        System.out.printf("Elapsed time = %.3f seconds", elapsed / 1_000_000_000.0);
    }

}
