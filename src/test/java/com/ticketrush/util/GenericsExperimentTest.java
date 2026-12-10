package com.ticketrush.util;

import com.ticketrush.domain.EventId;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GenericsExperimentTest {

    @Test
    void copiesEventIdsIntoObjectListInOrder() {
        EventId first = EventId.random();
        EventId second = EventId.random();

        List<EventId> source = List.of(first, second);
        List<Object> destination = new ArrayList<>();
        destination.add("existing");

        GenericsExperiment.copyInto(source, destination);

        assertEquals(
                List.of("existing", first, second),
                destination);
    }

    @Test
    void doesNotModifySource() {
        List<EventId> source = new ArrayList<>(
                List.of(EventId.random(), EventId.random()));

        List<EventId> original = List.copyOf(source);
        List<Object> destination = new ArrayList<>();

        GenericsExperiment.copyInto(source, destination);

        assertEquals(original, source);
        assertEquals(original, destination);
    }

    @Test
    void acceptsDifferentCompatibleNumberTypes() {
        List<Integer> source = List.of(1, 2, 3);
        List<Number> destination = new ArrayList<>();

        GenericsExperiment.copyInto(source, destination);

        assertEquals(List.of(1, 2, 3), destination);
    }

    @Test
    void emptySourceLeavesDestinationUnchanged() {
        List<EventId> source = List.of();
        List<Object> destination = new ArrayList<>();
        destination.add("existing");

        GenericsExperiment.copyInto(source, destination);

        assertEquals(List.of("existing"), destination);
    }
}