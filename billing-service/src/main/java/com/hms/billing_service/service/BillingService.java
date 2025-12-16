package com.hms.billing_service.service;


import com.hms.billing_service.dto.BillingResponse;
import com.hms.billing_service.dto.GenerateBillRequest;
import com.hms.billing_service.dto.PayBillRequest;

import java.util.List;

public interface BillingService {
    BillingResponse generateBill(GenerateBillRequest req);
    BillingResponse payBill(Long billId, PayBillRequest req);
    List<BillingResponse> getBillsForPatient(Long patientId);
    BillingResponse getBill(Long billId);
}

