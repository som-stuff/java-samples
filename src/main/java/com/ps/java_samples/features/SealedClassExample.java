package com.ps.java_samples.features;

import java.time.Instant;

public class SealedClassExample {

    public sealed interface PaymentResult permits PaymentResult.Success,
            PaymentResult.Declined,
            PaymentResult.Error {

        Instant timestamp();

        record Success(String transactionId, Instant timestamp) implements PaymentResult {}

        record Declined(String reason, Instant timestamp) implements PaymentResult {}

        record Error(String message, Throwable cause, Instant timestamp) implements PaymentResult {}
    }

    public static PaymentResult process(String cardNumber, double amount) {

        if (cardNumber == null || cardNumber.isBlank()) {
            return new PaymentResult.Error("Invalid card number", null, Instant.now());
        }

        if (amount > 1000) {
            return new PaymentResult.Declined("Limit exceeded", Instant.now());
        }

        return new PaymentResult.Success("TXN-" + System.currentTimeMillis(), Instant.now());
    }

    public static void main(String[] args) {


        PaymentResult result = process("4111-1111-1111-1111", 1200);


        String message = switch (result) {
            case PaymentResult.Success s -> "Payment OK, ID=" + s.transactionId();
            case PaymentResult.Declined d -> "Declined: " + d.reason();
            case PaymentResult.Error e -> "Error: " + e.message();
        };

        System.out.println(message);
    }
}
