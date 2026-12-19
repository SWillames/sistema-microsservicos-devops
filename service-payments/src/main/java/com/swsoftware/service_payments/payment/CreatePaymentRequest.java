package com.swsoftware.service_payments.payment;

import com.fasterxml.jackson.annotation.JsonProperty;

public record CreatePaymentRequest(
    @JsonProperty("order_id") Long orderId, 
    String amount){

}
