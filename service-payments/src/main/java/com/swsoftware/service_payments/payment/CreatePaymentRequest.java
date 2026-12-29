package com.swsoftware.service_payments.payment;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

public record CreatePaymentRequest(
    @NotNull @Positive @JsonProperty("order_id") Long orderId, 
    @NotNull @Pattern(regexp = "^(?!0+\\.00$)\\d{1,10}\\.\\d{2}$") String amount){

}
