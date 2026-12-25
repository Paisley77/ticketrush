package com.ticketrush.concurrency;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Callable;
import java.util.concurrent.Future;
import java.util.concurrent.ExecutionException;
import java.util.List;
import java.util.ArrayList;

public class ExecutorReservationSimulator {
    private static final int INITIAL_TICKETS = 30;
    private static final int CUSTOMER_COUNT = 100;

    private static void run(
            String name,
            ExecutorService executor,
            TicketReservationStrategy simulator) throws ExecutionException, InterruptedException {
        List<Future<Boolean>> futures = new ArrayList<>();
        try (executor) {
            for (int i = 0; i < CUSTOMER_COUNT; i++) {
                Callable<Boolean> task;
                if (i % 13 == 0)
                    task = () -> {
                        Thread current = Thread.currentThread();
                        System.out.println(
                                current + " | virtual=" + current.isVirtual());
                        return simulator.reserve();
                    };
                else
                    task = simulator::reserve;
                futures.add(executor.submit(task));
            }
            int successCounter = 0;
            for (Future<Boolean> future : futures) {
                if (future.get())
                    successCounter++;
            }

            int failed = CUSTOMER_COUNT - successCounter;
            System.out.println();
            System.out.println("=".repeat(5) + " " + name + " " + "=".repeat(5));
            System.out.println("Successful reservations: " + successCounter);
            System.out.println("Failed reservations: " + failed);
            System.out.println("Remaining tickets: " + simulator.getAvailableTickets());
        }
    }

    public static void main(String[] args) throws ExecutionException, InterruptedException {
        // 100 Tasks using 4 platform threads
        run(
                "Fixed Thread Pool",
                Executors.newFixedThreadPool(4),
                new AtomicTicketSimulator(INITIAL_TICKETS));
        // One virtual thread per task
        run(
                "Virtual Thread",
                Executors.newVirtualThreadPerTaskExecutor(),
                new AtomicTicketSimulator(INITIAL_TICKETS));
    }
}
