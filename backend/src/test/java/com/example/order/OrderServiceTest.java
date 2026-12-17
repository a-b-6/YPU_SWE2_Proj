package com.example.order;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

// Student: 202310255
@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private PaymentGateway gateway;

    private OrderService service;

    @BeforeEach
    void setUp() {
        service = new OrderService(gateway);
    }

    @Test
    void successfulCheckoutReturnsPaidAndCorrectTotal() {
        when(gateway.charge("C-1", 60.0)).thenReturn(true);

        Order order = service.checkout("C-1", 2, 30.0);

        assertEquals("PAID", order.getStatus());
        assertEquals(60.0, order.getTotal(), 0.0001);
        verify(gateway).charge("C-1", 60.0);
    }

    @Test
    void declinedPaymentReturnsFailed() {
        when(gateway.charge("C-1", 60.0)).thenReturn(false);

        Order order = service.checkout("C-1", 2, 30.0);

        assertEquals("FAILED", order.getStatus());
        verify(gateway).charge("C-1", 60.0);
    }

    @Test
    void missingCustomerIdIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> service.checkout(null, 1, 10.0));
        assertThrows(IllegalArgumentException.class, () -> service.checkout("", 1, 10.0));
        assertThrows(IllegalArgumentException.class, () -> service.checkout("   ", 1, 10.0));
        verifyNoInteractions(gateway);
    }

    @Test
    void quantityZeroIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> service.checkout("C-1", 0, 10.0));
        verifyNoInteractions(gateway);
    }

    @Test
    void negativeQuantityIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> service.checkout("C-1", -1, 10.0));
        verifyNoInteractions(gateway);
    }

    @Test
    void unitPriceZeroIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> service.checkout("C-1", 1, 0.0));
        verifyNoInteractions(gateway);
    }

    @Test
    void negativeUnitPriceIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> service.checkout("C-1", 1, -5.0));
        verifyNoInteractions(gateway);
    }

    @Test
    void subtotalExactlyOneHundredHasNoDiscount() {
        when(gateway.charge(anyString(), anyDouble())).thenReturn(true);

        Order order = service.checkout("C-1", 4, 25.0); // subtotal = 100

        assertEquals(100.0, order.getTotal(), 0.0001);
        verify(gateway).charge("C-1", 100.0);
    }

    @Test
    void subtotalJustAboveOneHundredGetsTenPercentDiscount() {
        when(gateway.charge(anyString(), anyDouble())).thenReturn(true);

        Order order = service.checkout("C-1", 1, 100.01); // subtotal just above 100

        assertEquals(100.01 * 0.90, order.getTotal(), 0.0001);
        verify(gateway).charge("C-1", order.getTotal());
    }

    @Test
    void createdOrderCanBeFoundById() {
        when(gateway.charge(anyString(), anyDouble())).thenReturn(true);

        Order order = service.checkout("C-1", 1, 10.0);

        assertTrue(service.findById(order.getId()).isPresent());
        assertTrue(service.findById("does-not-exist").isEmpty());
    }
}
