package com.ticketrush.concurrency;

public class TicketRequestSimulator {
    public static void main(String[] args) throws InterruptedException {
        Runnable a = () -> {
            System.out.println("Customer A processed by " + Thread.currentThread().getName());
        };
        Runnable b = () -> {
            System.out.println("Customer B processed by " + Thread.currentThread().getName());
        };
        Runnable c = () -> {
            System.out.println("Customer C processed by " + Thread.currentThread().getName());
        };

        Thread ta = new Thread(a, "worker-A");
        Thread tb = new Thread(b, "worker-B");
        Thread tc = new Thread(c, "worker-C");

        ta.start();
        tb.start();
        tc.start();

        ta.join();
        tb.join();
        tc.join();

        System.out.println(Thread.currentThread().getName() + ": All ticket requests processed.");
    }
}
