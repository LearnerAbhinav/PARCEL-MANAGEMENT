package com.parcelmanagement.customer.controller;

import com.parcelmanagement.customer.dto.ApiResponse;
import com.parcelmanagement.customer.dto.SupportContactDto;
import com.parcelmanagement.customer.service.SupportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/support")
@Tag(name = "Customer Support", description = "Customer Support Contact Information APIs (US-14)")
public class SupportController {

    private final SupportService supportService;

    public SupportController(SupportService supportService) {
        this.supportService = supportService;
    }

    @GetMapping("/contact")
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "Get Customer Support Contact Details", description = "Returns contact number, mail id, and address for queries and complaints (US-14).")
    public ResponseEntity<ApiResponse<SupportContactDto>> getSupportContact() {
        SupportContactDto contact = supportService.getSupportContact();
        return ResponseEntity.ok(ApiResponse.success("Support contact retrieved", contact));
    }
}
