package com.example.order;

import org.springframework.stereotype.Component;

/**
 * Stand-in for a real payment provider. Always approves the charge so the
 * application can be started without external services.
 */
@Component
public class SimulatedPaymentGateway implements PaymentGateway {

    @Override
    public boolean charge(String customerId, double amount) {
        return customerId != null && !customerId.isBlank();
    }
}
