package com.Hospital.Management.BE.controller;

import com.Hospital.Management.BE.dto.BillResponseDTO;
import com.Hospital.Management.BE.dto.DischargeBillRequestDTO;
import com.Hospital.Management.BE.service.BillService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bills")
public class BillController {

    private final BillService billService;

    public BillController(BillService billService) {
        this.billService = billService;
    }

    // ✅ Generate bill for a patient discharge
    @PostMapping("/generate")
    public ResponseEntity<?> generateBill(@RequestBody DischargeBillRequestDTO requestDTO) {
        try {
            BillResponseDTO response = billService.generateBill(requestDTO);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            // Simple error handling
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Error generating bill: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Unexpected error: " + e.getMessage());
        }
    }
}
