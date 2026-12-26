package com.tracking.tracking.trolley.controller;

import com.tracking.tracking.common.web.PageResponse;
import com.tracking.tracking.trolley.dto.*;
import com.tracking.tracking.trolley.service.TrolleyPositionService;
import com.tracking.tracking.trolley.service.TrolleyService;
import com.tracking.tracking.zone.dto.ZoneResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/trolley")
@RequiredArgsConstructor
public class TrolleyController {

    private final TrolleyService trolleyService;
    private final TrolleyPositionService trolleyPositionService;


    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)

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

    @GetMapping("/{id}")
    public TrolleyResponse findById(@PathVariable long id) {
        return trolleyService.findById(id);
    }
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public TrolleyResponse update(@PathVariable long id, @Valid @RequestBody UpdateTrolleyRequest request) {
        return trolleyService.update(id, request);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR')")
    @PutMapping("/{id}/zones")
    public List<ZoneResponse> setZones(@PathVariable long id, @Valid @RequestBody SetZonesRequest request) {
        return trolleyService.setZones(id, request);
    }

    @GetMapping("/positions")
    public List<TrolleyPositionResponse> findLatestPositions() {
        return trolleyPositionService.findLatest();
    }

    @GetMapping("/{id}/zones")
    public List<ZoneResponse> findZones(@PathVariable long id) {
        return trolleyService.findZones(id);
    }
    @GetMapping("/{id}/positions")
    public List<TrolleyPositionResponse> findHistory(
            @PathVariable long id,
            @RequestParam Instant from,
            @RequestParam Instant to
    ) {
        return trolleyPositionService.findHistory(id, from, to);
    }
}
