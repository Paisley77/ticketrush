package com.ticketrush.jvm;

public class StackOverflowExperiment {
    private static long depth = 0;

    private static void recurse() {
        depth++;
        recurse();
    }

    public static void main(String[] args) {
        try {
            recurse();
        } catch (StackOverflowError error) {
            System.out.println("Recursion depth reached: " + depth);
            System.out.println("Infinite recursion calls will accumulate frames on the thread stack.");
        }
    }
}
