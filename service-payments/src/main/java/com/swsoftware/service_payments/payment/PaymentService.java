package com.swsoftware.service_payments.payment;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;

@Service
public class PaymentService {

    private static final BigDecimal APPROVAL_LIMIT = new BigDecimal("1000.00");

    private final PaymentRepository repository;

    public PaymentService(PaymentRepository repository){
        this.repository = repository;
    }

    public Payment create(Long orderId, BigDecimal amount) {
        PaymentStatus status = amount.compareTo(APPROVAL_LIMIT) <= 0 ? PaymentStatus.APPROVED : PaymentStatus.REJECTED;
        return repository.save(new  Payment(orderId, amount, status));
    } 
}
