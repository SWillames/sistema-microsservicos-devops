package com.swsoftware.service_payments.payment;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.Pattern;

public record CreatePaymentRequest(
    @JsonProperty("order_id") Long orderId, 
    @Pattern(regexp = "^(?!0+\\.00$)\\d+\\.\\d{2}$") String amount){

}
