package com.ticketrush.jvm;

import java.lang.ref.WeakReference;
import java.util.List;
import java.util.ArrayList;

public class ObjectReachabilityExperiment {
    static class TicketData {
        private final long id;
        private final byte[] payload;

        TicketData(long id) {
            this.id = id;
            this.payload = new byte[1024];
        }
    }

    public static void main(String[] args) {
        List<TicketData> tickets = new ArrayList<>();
        TicketData ticket = new TicketData(101);
        tickets.add(ticket);
        WeakReference<TicketData> weak = new WeakReference<>(ticket);
        System.out.println("Initially reachable: " + (weak.get() != null));
        tickets.remove(ticket);
        ticket = null;
        System.out.println("After removing strong references: " + (weak.get() != null));
        System.gc();
        System.out.println("After requesting garbage collection: " + (weak.get() != null));
    }
}
