package com.bank.payment.service;

import com.bank.payment.command.InitiatePaymentCommand;
import com.bank.payment.dto.CreatePaymentRequest;
import com.bank.payment.model.Payment;
import com.bank.payment.model.PaymentStatus;
import com.bank.payment.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final CommandGateway commandGateway;

    @Transactional
    public Payment createPayment(CreatePaymentRequest request) {
        UUID paymentId = UUID.randomUUID();

        commandGateway.send(InitiatePaymentCommand.builder()
                .paymentId(paymentId)
                .fromAccountId(request.getFromAccountId())
                .toAccountId(request.getToAccountId())
                .amount(request.getAmount())
                .currency(request.getCurrency())
                .description(request.getDescription())
                .build());

        Payment payment = Payment.builder()
                .id(paymentId)
                .fromAccountId(request.getFromAccountId())
                .toAccountId(request.getToAccountId())
                .amount(request.getAmount())
                .currency(request.getCurrency())
                .status(PaymentStatus.INITIATED)
                .description(request.getDescription())
                .build();

        return paymentRepository.save(payment);
    }

    @Transactional(readOnly = true)
    public Payment getPayment(UUID id) {
        return paymentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Payment not found: " + id));
    }

    @Transactional(readOnly = true)
    public List<Payment> getPaymentsByAccount(UUID accountId) {
        return paymentRepository.findByFromAccountIdOrToAccountId(accountId, accountId);
    }

    @Transactional
    public Payment cancelPayment(UUID paymentId) {
        Payment payment = getPayment(paymentId);

        if (payment.getStatus() != PaymentStatus.INITIATED) {
            throw new IllegalStateException("Cannot cancel payment in status: " + payment.getStatus());
        }

        payment.setStatus(PaymentStatus.CANCELLED);
        return paymentRepository.save(payment);
    }

    @Transactional
    public void updatePaymentStatus(UUID paymentId, PaymentStatus status, String failureReason) {
        Payment payment = getPayment(paymentId);
        payment.setStatus(status);

        if (status == PaymentStatus.COMPLETED) {
            payment.setCompletedAt(LocalDateTime.now());
        } else if (status == PaymentStatus.FAILED) {
            payment.setFailedAt(LocalDateTime.now());
            payment.setFailureReason(failureReason);
        }

        paymentRepository.save(payment);
    }
}
