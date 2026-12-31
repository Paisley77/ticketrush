package com.ticketrush.jvm;

import java.util.List;
import java.util.ArrayList;

public class MemoryAllocationExperiment {
    private static final int OBJECT_COUNT = 100_000;

    static class TicketData {
        private final long id;
        private final byte[] payload;

        TicketData(long id) {
            this.id = id;
            this.payload = new byte[1024];
        }
    }

    private static long usedMemory() {
        Runtime runtime = Runtime.getRuntime();
        return runtime.totalMemory() - runtime.freeMemory();
    }

    private static long byteToMiB(long bytes) {
        return Math.round(bytes / (1024.0 * 1024));
    }

    public static void main(String[] args) {
        List<TicketData> tickets = new ArrayList<>();
        long before = usedMemory();
        long beforeMiB = byteToMiB(before);
        for (int i = 0; i < OBJECT_COUNT; ++i) {
            tickets.add(new TicketData(i));
        }
        long after = usedMemory();
        long afterMiB = byteToMiB(after);
        System.out.println("Before: " + before + " bytes (" + beforeMiB + " MiB)");
        System.out.println("After: " + after + " bytes (" + afterMiB + " MiB)");
        long consumed = after - before;
        long consumedMiB = byteToMiB(consumed);
        System.out.println("Consumed approx " + consumed + " bytes (" + consumedMiB + " MiB) of heap memory");
        System.out.println("Number of tickets: " + tickets.size());
    }
}
