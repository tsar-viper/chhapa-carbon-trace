package com.artisaneco.trace.controller;

import com.artisaneco.trace.model.TraceEntry;
import com.artisaneco.trace.model.TraceRequest;
import com.artisaneco.trace.service.CarbonTraceService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/traces")
public class CarbonTraceController {

    private final CarbonTraceService service;

    public CarbonTraceController(CarbonTraceService service) {
        this.service = service;
    }

    // In CarbonTraceController.java
    @PostMapping
    public TraceEntry createTrace(@Valid @RequestBody TraceRequest request) {
        return service.calculateAndSave(request);
    }

    @GetMapping
    public List<TraceEntry> listTraces() {
        return service.recentEntries();
    }
}