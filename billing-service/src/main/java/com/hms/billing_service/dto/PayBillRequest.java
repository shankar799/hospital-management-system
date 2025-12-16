package com.hms.billing_service.dto;

import com.hms.billing_service.entity.PaymentMethod;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PayBillRequest {
    @NotNull
    private PaymentMethod paymentMethod;

    // You can add fields for payment gateway transaction id, card details (token), etc.
    private String providerTxnId;
}
