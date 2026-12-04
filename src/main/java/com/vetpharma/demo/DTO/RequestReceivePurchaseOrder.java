package com.vetpharma.demo.DTO;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data

// RequestReceivePurchaseOrder
public class RequestReceivePurchaseOrder {

    private LocalDate receivedDate;

    @NotEmpty(message = "Lines are required")
    @Valid
    private List<RequestReceiveLine> lines;
}
