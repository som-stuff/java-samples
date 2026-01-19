package com.ps.java_samples.features;

public class PatternMatchingExamples {
    public static String formatValue(Object obj) { 
        return switch (obj) {
            case String s -> s.toUpperCase();
            case Integer i -> String.format("Number: %d", i);
            case Point(int x, int y) -> String.format("coordinates are x=%d and y=%d", x, y);
            case null -> "null";
            default -> obj.toString();
        };
    }


    public static void main() {
        Object obj = new Point(10,20);
        System.out.println(formatValue("Hello World"));
        System.out.println(formatValue(2026));
        System.out.println(formatValue(null));
        System.out.println(formatValue(200l));
        System.out.println(formatValue(obj));

        if (obj instanceof Point(int x, int y)) {
            System.out.println("Point at: " + x + ", " + y);
        }
    }

    record Point(int x, int y) {}

}
