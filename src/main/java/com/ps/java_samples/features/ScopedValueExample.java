package com.ps.java_samples.features;

import java.lang.ScopedValue;
import java.util.concurrent.StructuredTaskScope;

public class ScopedValueExample {

    private static final ScopedValue<String> REQUEST_ID = ScopedValue.newInstance();

    public static void main(String[] args) throws Exception {
        ScopedValue.where(REQUEST_ID, "REQ-12345").run(() -> {
            System.out.println("Main scope value: " + REQUEST_ID.get());

            try (var scope = StructuredTaskScope.open(
                    StructuredTaskScope.Joiner.<String>awaitAllSuccessfulOrThrow())) {

                var t1 = scope.fork(() -> "Child1 sees " + REQUEST_ID.get());
                var t2 = scope.fork(() -> "Child2 sees " + REQUEST_ID.get());

                scope.join(); // throws if either fails

                System.out.println(t1.get());
                System.out.println(t2.get());
            } catch (Exception e) {
                System.err.println("Encountered an error joining");
            }

            System.out.println("Still bound to REQUEST_ID: " + REQUEST_ID.get());
        });

        System.out.println("Outside scope bound? " + REQUEST_ID.isBound());
    }
}