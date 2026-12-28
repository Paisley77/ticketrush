package com.ticketrush.concurrency;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.CompletableFuture;

public class AsyncEventDashboard {
    public record EventSummary(String title, int availableTickets) {
    }

    private static String fetchEventTitle() {
        return "Jazz Festival";
    }

    private static int fetchEventId() {
        // return 101;
        return 100;
    }

    private static int fetchAvailableTickets(int eventId) {
        if (eventId != 101)
            throw new IllegalArgumentException("Unknown event");
        return 30;
    }

    public static void main(String args[]) {
        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
            CompletableFuture<String> fetchTitle = CompletableFuture.supplyAsync(
                    AsyncEventDashboard::fetchEventTitle, executor);
            CompletableFuture<Integer> fetchId = CompletableFuture.supplyAsync(
                    AsyncEventDashboard::fetchEventId, executor);
            CompletableFuture<Integer> fetchTickets = fetchId.thenCompose(
                    eventId -> CompletableFuture.supplyAsync(
                            () -> fetchAvailableTickets(eventId),
                            executor));
            CompletableFuture<Integer> safeFetchTicketsExceptionally = fetchTickets.exceptionally(error -> -1);
            CompletableFuture<String> safeFetchTicketsHandle = fetchTickets.handle(
                    (ticket, error) -> {
                        if (error != null)
                            return "Cannot retrieve tickets:(";
                        return ticket + " tickets available:)";
                    });
            CompletableFuture<EventSummary> result = fetchTitle.thenCombine(
                    safeFetchTicketsExceptionally,
                    (title, tickets) -> new EventSummary(title, tickets));
            EventSummary summary = result.join();
            System.out.println("=".repeat(5) + " exceptionally " + "=".repeat(5));
            System.out.println("Title: " + summary.title());
            System.out.println("Tickets: " + summary.availableTickets());

            System.out.println("=".repeat(5) + " handle " + "=".repeat(5));
            CompletableFuture<String> stringResult = fetchTitle.thenCombine(
                    safeFetchTicketsHandle,
                    (title, ticketMsg) -> "Event: " + title + "\n" + ticketMsg);
            System.out.println(stringResult.join());
        }
    }
}
