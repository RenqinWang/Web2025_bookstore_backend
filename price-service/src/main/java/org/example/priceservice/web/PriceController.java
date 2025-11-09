package org.example.priceservice.web;

import org.example.priceservice.dto.PriceRequest;
import org.example.priceservice.dto.PriceResponse;
import org.example.priceservice.service.PriceCalculationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;


@RestController
public class PriceController {

    private final PriceCalculationService service;

    public PriceController(PriceCalculationService service) {
        this.service = service;
    }

    @PostMapping("/api/prices/calc")
    public ResponseEntity<PriceResponse> calc(@RequestBody PriceRequest request) {
        PriceResponse resp = service.calculate(request);
        return ResponseEntity.ok(resp);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleBadRequest(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    }
}
