package com.ticketrush.concurrency;

public class VisibilityExperiment {
    private volatile boolean running = true;

    public void work() {
        while (running) {
        }
        System.out.println(Thread.currentThread().getName() + " detected shutdown");
    }

    public void stop() {
        running = false;
    }

    public static void main(String[] args) throws InterruptedException {
        VisibilityExperiment experiment = new VisibilityExperiment();

        Thread worker = new Thread(experiment::work, "honeybee");

        worker.start();

        Thread.sleep(100);

        experiment.stop();

        worker.join();

        System.out.println("Worker finished. Returning to " + Thread.currentThread().getName());
    }
}
