package com.tracking.tracking.trolley.controller;

import com.tracking.tracking.common.web.PageResponse;
import com.tracking.tracking.trolley.dto.CreateTrolleyRequest;
import com.tracking.tracking.trolley.dto.TrolleyResponse;
import com.tracking.tracking.trolley.service.TrolleyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/trolley")
@RequiredArgsConstructor
public class TrolleyController {

    private final TrolleyService trolleyService;

    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    public TrolleyResponse create(@Valid @RequestBody CreateTrolleyRequest request) {
        return trolleyService.create(request);
    }

    @GetMapping
    public PageResponse<TrolleyResponse> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String sort
    ) {
        return trolleyService.findAll(page, size, sort);
    }
}
