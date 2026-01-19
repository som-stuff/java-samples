package com.ps.java_samples.features;

import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;


public class PanamaMemoryExample {
    public static void main(String[] args) {
        // Arena controls lifetime of off‑heap memory segments
        try (Arena arena = Arena.ofConfined()) {
            // Allocate space for 3 integers (4 bytes each)
            MemorySegment segment = arena.allocate(ValueLayout.JAVA_INT, 3);

            // Write integers into memory
            segment.setAtIndex(ValueLayout.JAVA_INT, 0, 10);
            segment.setAtIndex(ValueLayout.JAVA_INT, 1, 20);
            segment.setAtIndex(ValueLayout.JAVA_INT, 2, 30);

            // Read them back
            for (int i = 0; i < 3; i++) {
                int value = segment.getAtIndex(ValueLayout.JAVA_INT, i);
                System.out.println("Value at index " + i + " = " + value);
            }

            // Total sum calculation purely over off‑heap memory
            int sum = segment.getAtIndex(ValueLayout.JAVA_INT, 0)
                    + segment.getAtIndex(ValueLayout.JAVA_INT, 1)
                    + segment.getAtIndex(ValueLayout.JAVA_INT, 2);

            System.out.println("Sum = " + sum);
        }
    }
}