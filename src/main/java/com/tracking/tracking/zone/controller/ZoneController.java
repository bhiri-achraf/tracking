package com.tracking.tracking.zone.controller;

import com.tracking.tracking.common.web.PageResponse;
import com.tracking.tracking.zone.dto.CreateZoneDto;
import com.tracking.tracking.zone.dto.UpdateZoneDto;
import com.tracking.tracking.zone.dto.ZoneResponse;
import com.tracking.tracking.zone.service.ZoneService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/zone")
@RequiredArgsConstructor
public class ZoneController {
    private final ZoneService zoneService;

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ZoneResponse createZone(@Valid @RequestBody CreateZoneDto request){
        return  zoneService.create(request);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ZoneResponse updateZone(@PathVariable long id, @Valid @RequestBody UpdateZoneDto request){
        return zoneService.update(id, request);
    }

    @GetMapping
    public PageResponse<ZoneResponse> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String sort
    ){
        return zoneService.findAll(page, size, sort);
    }

    @GetMapping("/{id}")
    public ZoneResponse findZoneById(@PathVariable long id){
        return zoneService.findById(id);
    }

}
