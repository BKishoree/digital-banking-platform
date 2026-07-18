package com.bank.payment.service;

import com.bank.payment.model.Payment;
import com.bank.payment.model.PaymentStatus;
import com.bank.payment.repository.PaymentRepository;
import com.bank.payment.saga.PaymentSaga;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Payment Service Tests")
class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private PaymentSaga paymentSaga;

    @InjectMocks
    private PaymentService paymentService;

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
    @DisplayName("Initiate Payment")
    class InitiatePayment {

        @Test
        @DisplayName("Should initiate payment successfully")
        void shouldInitiatePaymentSuccessfully() {
            // Given
            when(paymentRepository.save(any(Payment.class))).thenReturn(testPayment);
            doNothing().when(paymentSaga).startSaga(any(Payment.class));

            // When
            Payment result = paymentService.initiatePayment(
                    testPayment.getSourceAccountId(),
                    testPayment.getDestinationAccountId(),
                    testPayment.getAmount(),
                    testPayment.getCurrency()
            );

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getStatus()).isEqualTo(PaymentStatus.PENDING);
            verify(paymentRepository, times(1)).save(any(Payment.class));
            verify(paymentSaga, times(1)).startSaga(any(Payment.class));
        }

        @Test
        @DisplayName("Should save payment before starting saga")
        void shouldSavePaymentBeforeStartingSaga() {
            // Given
            when(paymentRepository.save(any(Payment.class))).thenReturn(testPayment);
            doNothing().when(paymentSaga).startSaga(any(Payment.class));

            // When
            paymentService.initiatePayment(
                    testPayment.getSourceAccountId(),
                    testPayment.getDestinationAccountId(),
                    testPayment.getAmount(),
                    testPayment.getCurrency()
            );

            // Then
            verify(paymentRepository, times(1)).save(any(Payment.class));
            verify(paymentSaga, times(1)).startSaga(any(Payment.class));
        }
    }

    @Nested
    @DisplayName("Process Payment")
    class ProcessPayment {

        @Test
        @DisplayName("Should process payment successfully")
        void shouldProcessPaymentSuccessfully() {
            // Given
            when(paymentRepository.findById(testPayment.getId())).thenReturn(Optional.of(testPayment));
            when(paymentRepository.save(any(Payment.class))).thenReturn(testPayment);

            // When
            Payment result = paymentService.processPayment(testPayment.getId());

            // Then
            assertThat(result).isNotNull();
            verify(paymentRepository, times(1)).save(any(Payment.class));
        }

        @Test
        @DisplayName("Should throw exception when payment not found")
        void shouldThrowExceptionWhenPaymentNotFound() {
            // Given
            UUID nonExistentId = UUID.randomUUID();
            when(paymentRepository.findById(nonExistentId)).thenReturn(Optional.empty());

            // When & Then
            assertThatThrownBy(() -> paymentService.processPayment(nonExistentId))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("Payment not found");
        }

        @Test
        @DisplayName("Should throw exception when payment already processed")
        void shouldThrowExceptionWhenPaymentAlreadyProcessed() {
            // Given
            Payment completedPayment = Payment.builder()
                    .id(UUID.randomUUID())
                    .status(PaymentStatus.COMPLETED)
                    .build();
            when(paymentRepository.findById(completedPayment.getId())).thenReturn(Optional.of(completedPayment));

            // When & Then
            assertThatThrownBy(() -> paymentService.processPayment(completedPayment.getId()))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("Payment already processed");
        }
    }

    @Nested
    @DisplayName("Complete Payment")
    class CompletePayment {

        @Test
        @DisplayName("Should complete payment successfully")
        void shouldCompletePaymentSuccessfully() {
            // Given
            when(paymentRepository.findById(testPayment.getId())).thenReturn(Optional.of(testPayment));
            when(paymentRepository.save(any(Payment.class))).thenReturn(testPayment);

            // When
            paymentService.completePayment(testPayment.getId());

            // Then
            assertThat(testPayment.getStatus()).isEqualTo(PaymentStatus.COMPLETED);
            verify(paymentRepository, times(1)).save(any(Payment.class));
        }
    }

    @Nested
    @DisplayName("Fail Payment")
    class FailPayment {

        @Test
        @DisplayName("Should fail payment successfully")
        void shouldFailPaymentSuccessfully() {
            // Given
            when(paymentRepository.findById(testPayment.getId())).thenReturn(Optional.of(testPayment));
            when(paymentRepository.save(any(Payment.class))).thenReturn(testPayment);

            // When
            paymentService.failPayment(testPayment.getId(), "Insufficient funds");

            // Then
            assertThat(testPayment.getStatus()).isEqualTo(PaymentStatus.FAILED);
            verify(paymentRepository, times(1)).save(any(Payment.class));
        }
    }

    @Nested
    @DisplayName("Cancel Payment")
    class CancelPayment {

        @Test
        @DisplayName("Should cancel payment successfully")
        void shouldCancelPaymentSuccessfully() {
            // Given
            when(paymentRepository.findById(testPayment.getId())).thenReturn(Optional.of(testPayment));
            when(paymentRepository.save(any(Payment.class))).thenReturn(testPayment);

            // When
            paymentService.cancelPayment(testPayment.getId());

            // Then
            assertThat(testPayment.getStatus()).isEqualTo(PaymentStatus.CANCELLED);
            verify(paymentRepository, times(1)).save(any(Payment.class));
        }

        @Test
        @DisplayName("Should throw exception when cancelling completed payment")
        void shouldThrowExceptionWhenCancellingCompletedPayment() {
            // Given
            Payment completedPayment = Payment.builder()
                    .id(UUID.randomUUID())
                    .status(PaymentStatus.COMPLETED)
                    .build();
            when(paymentRepository.findById(completedPayment.getId())).thenReturn(Optional.of(completedPayment));

            // When & Then
            assertThatThrownBy(() -> paymentService.cancelPayment(completedPayment.getId()))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("Cannot cancel completed payment");
        }
    }

    @Nested
    @DisplayName("Get Payment")
    class GetPayment {

        @Test
        @DisplayName("Should get payment by id")
        void shouldGetPaymentById() {
            // Given
            when(paymentRepository.findById(testPayment.getId())).thenReturn(Optional.of(testPayment));

            // When
            Payment result = paymentService.getPayment(testPayment.getId());

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(testPayment.getId());
        }

        @Test
        @DisplayName("Should throw exception when payment not found")
        void shouldThrowExceptionWhenPaymentNotFound() {
            // Given
            UUID nonExistentId = UUID.randomUUID();
            when(paymentRepository.findById(nonExistentId)).thenReturn(Optional.empty());

            // When & Then
            assertThatThrownBy(() -> paymentService.getPayment(nonExistentId))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("Payment not found");
        }
    }
}
