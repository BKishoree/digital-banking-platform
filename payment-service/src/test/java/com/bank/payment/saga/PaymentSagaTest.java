package com.bank.payment.saga;

import com.bank.payment.event.PaymentCompletedEvent;
import com.bank.payment.event.PaymentFailedEvent;
import com.bank.payment.event.PaymentStartedEvent;
import com.bank.payment.model.Payment;
import com.bank.payment.model.PaymentStatus;
import com.bank.payment.repository.PaymentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Payment Saga Tests")
class PaymentSagaTest {

    @Mock
    private PaymentRepository paymentRepository;

    @InjectMocks
    private PaymentSaga paymentSaga;

    private Payment testPayment;

    @BeforeEach
    void setUp() {
        testPayment = Payment.builder()
                .id(UUID.randomUUID())
                .sourceAccountId(UUID.randomUUID())
                .destinationAccountId(UUID.randomUUID())
                .amount(BigDecimal.valueOf(500))
                .currency("USD")
                .status(PaymentStatus.PENDING)
                .build();
    }

    @Nested
    @DisplayName("Start Saga")
    class StartSaga {

        @Test
        @DisplayName("Should start payment saga successfully")
        void shouldStartPaymentSagaSuccessfully() {
            // Given
            when(paymentRepository.save(any(Payment.class))).thenReturn(testPayment);

            // When
            paymentSaga.startSaga(testPayment);

            // Then
            verify(paymentRepository, times(1)).save(any(Payment.class));
        }
    }

    @Nested
    @DisplayName("Handle Payment Started Event")
    class HandlePaymentStartedEvent {

        @Test
        @DisplayName("Should handle payment started event")
        void shouldHandlePaymentStartedEvent() {
            // Given
            PaymentStartedEvent event = PaymentStartedEvent.builder()
                    .paymentId(testPayment.getId())
                    .sourceAccountId(testPayment.getSourceAccountId())
                    .destinationAccountId(testPayment.getDestinationAccountId())
                    .amount(testPayment.getAmount())
                    .currency(testPayment.getCurrency())
                    .build();

            when(paymentRepository.save(any(Payment.class))).thenReturn(testPayment);

            // When
            paymentSaga.handlePaymentStarted(event);

            // Then
            verify(paymentRepository, times(1)).save(any(Payment.class));
        }
    }

    @Nested
    @DisplayName("Handle Payment Completed Event")
    class HandlePaymentCompletedEvent {

        @Test
        @DisplayName("Should handle payment completed event")
        void shouldHandlePaymentCompletedEvent() {
            // Given
            PaymentCompletedEvent event = PaymentCompletedEvent.builder()
                    .paymentId(testPayment.getId())
                    .build();

            when(paymentRepository.save(any(Payment.class))).thenReturn(testPayment);

            // When
            paymentSaga.handlePaymentCompleted(event);

            // Then
            verify(paymentRepository, times(1)).save(any(Payment.class));
        }
    }

    @Nested
    @DisplayName("Handle Payment Failed Event")
    class HandlePaymentFailedEvent {

        @Test
        @DisplayName("Should handle payment failed event")
        void shouldHandlePaymentFailedEvent() {
            // Given
            PaymentFailedEvent event = PaymentFailedEvent.builder()
                    .paymentId(testPayment.getId())
                    .reason("Insufficient funds")
                    .build();

            when(paymentRepository.save(any(Payment.class))).thenReturn(testPayment);

            // When
            paymentSaga.handlePaymentFailed(event);

            // Then
            verify(paymentRepository, times(1)).save(any(Payment.class));
        }
    }

    @Nested
    @DisplayName("Compensate Transaction")
    class CompensateTransaction {

        @Test
        @DisplayName("Should compensate transaction on failure")
        void shouldCompensateTransactionOnFailure() {
            // Given
            PaymentFailedEvent event = PaymentFailedEvent.builder()
                    .paymentId(testPayment.getId())
                    .reason("Insufficient funds")
                    .build();

            when(paymentRepository.save(any(Payment.class))).thenReturn(testPayment);

            // When
            paymentSaga.handlePaymentFailed(event);

            // Then
            verify(paymentRepository, times(1)).save(any(Payment.class));
        }
    }
}
