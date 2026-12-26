package com.tracking.tracking.alert.controller;

import com.tracking.tracking.alert.dto.AlertResponse;
import com.tracking.tracking.alert.service.AlertService;
import com.tracking.tracking.common.web.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/alert")
@RequiredArgsConstructor
public class AlertController {

    private final AlertService alertService;

    @GetMapping
    public PageResponse<AlertResponse> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "false") boolean open
    ) {
        return alertService.findAll(page, size, open);
    }
}