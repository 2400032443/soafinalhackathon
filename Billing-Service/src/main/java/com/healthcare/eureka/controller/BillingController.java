package com.healthcare.eureka.controller;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.healthcare.eureka.entity.Bill;
import com.healthcare.eureka.repository.BillRepository;

@RestController
@RequestMapping("/billing")
public class BillingController {

    private final BillRepository billRepository;

    public BillingController(BillRepository billRepository) {
        this.billRepository = billRepository;
    }

    @PostMapping
    public Bill createBill(@RequestBody Bill bill) {

        if (bill.getStatus() == null || bill.getStatus().isBlank()) {
            bill.setStatus("PENDING");
        }

        return billRepository.save(bill);
    }

    @GetMapping
    public List<Bill> getAllBills() {
        return billRepository.findAll();
    }

    @GetMapping("/{id}")
    public Bill getBillById(@PathVariable Long id) {

        return billRepository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("Bill not found"));
    }

    @PutMapping("/{id}")
    public Bill updateBill(
            @PathVariable Long id,
            @RequestBody Bill bill) {

        Bill existingBill =
                billRepository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("Bill not found"));

        existingBill.setPatientId(bill.getPatientId());
        existingBill.setAppointmentId(bill.getAppointmentId());
        existingBill.setAmount(bill.getAmount());
        existingBill.setStatus(bill.getStatus());

        return billRepository.save(existingBill);
    }

    @DeleteMapping("/{id}")
    public String deleteBill(@PathVariable Long id) {

        billRepository.deleteById(id);

        return "Bill deleted successfully";
    }
}