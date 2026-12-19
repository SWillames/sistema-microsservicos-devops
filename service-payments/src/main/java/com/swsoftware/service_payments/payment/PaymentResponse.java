package com.swsoftware.service_payments.payment;

import com.fasterxml.jackson.annotation.JsonProperty;

public record PaymentResponse(
        Long id,
        @JsonProperty("order_id") Long orderId,
        String amount,
        PaymentStatus status) {

    static PaymentResponse from(Payment payment) {
        return new PaymentResponse(
                payment.getId(), 
                payment.getOrderId(),
                payment.getAmount().toPlainString(), 
                payment.getStatus());
    }

}
