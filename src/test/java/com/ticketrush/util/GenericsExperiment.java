package com.ticketrush.util;

import java.util.List;

public class GenericsExperiment {
    public static <T> void copyInto(
            List<? extends T> source,
            List<? super T> destination) {
        for (T e : source) {
            destination.add(e);
        }
    }
}
