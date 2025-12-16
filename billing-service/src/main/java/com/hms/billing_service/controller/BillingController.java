package com.hms.billing_service.controller;

import com.hms.billing_service.dto.BillingResponse;
import com.hms.billing_service.dto.GenerateBillRequest;
import com.hms.billing_service.dto.PayBillRequest;
import com.hms.billing_service.service.BillingService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/billing")
public class BillingController {
    private final BillingService billingService;

    public BillingController(BillingService billingService) { this.billingService = billingService; }

    @PostMapping("/generate")
    public ResponseEntity<BillingResponse> generate(@Valid @RequestBody GenerateBillRequest req) {
        BillingResponse resp = billingService.generateBill(req);
        return ResponseEntity.ok(resp);
    }

    @PostMapping("/pay/{billId}")
    public ResponseEntity<BillingResponse> pay(@PathVariable Long billId, @Valid @RequestBody PayBillRequest req) {
        BillingResponse resp = billingService.payBill(billId, req);
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/patient/{patientId}")
    public ResponseEntity<List<BillingResponse>> getBills(@PathVariable Long patientId) {
        return ResponseEntity.ok(billingService.getBillsForPatient(patientId));
    }

    @GetMapping("/{billId}")
    public ResponseEntity<BillingResponse> getBill(@PathVariable Long billId) {
        return ResponseEntity.ok(billingService.getBill(billId));
    }
}