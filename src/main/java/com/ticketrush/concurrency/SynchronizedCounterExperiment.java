package com.ticketrush.concurrency;

public class SynchronizedCounterExperiment {
    private int count = 0;

    public synchronized void increment() {
        count++;
    }

    public synchronized int getCount() {
        return count;
    }

    public static void main(String[] args) throws InterruptedException {
        SynchronizedCounterExperiment counter = new SynchronizedCounterExperiment();
        Runnable task = () -> {
            for (int i = 0; i < 100_000; ++i)
                counter.increment();
        };
        Thread worker_1 = new Thread(task, "worker-1");
        Thread worker_2 = new Thread(task, "worker-2");
        worker_1.start();
        worker_2.start();
        worker_1.join();
        worker_2.join();
        System.out.println("Expected output: 200_000");
        System.out.println("Actual output: " + counter.getCount());
    }
}
