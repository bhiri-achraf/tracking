package com.tracking.tracking.alert.service;

import com.tracking.tracking.alert.dto.AlertResponse;
import com.tracking.tracking.alert.entity.Alert;
import com.tracking.tracking.alert.repository.AlertRepository;
import com.tracking.tracking.common.exception.NotFoundException;
import com.tracking.tracking.common.web.PageResponse;
import com.tracking.tracking.common.web.Paging;
import com.tracking.tracking.trolley.dto.TrolleyPositionDto;
import com.tracking.tracking.trolley.entity.Trolley;
import com.tracking.tracking.trolley.repository.TrolleyPositionRepository;
import com.tracking.tracking.trolley.repository.TrolleyRepository;
import com.tracking.tracking.zone.entity.Zone;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AlertService {
    private static final Logger log = LoggerFactory.getLogger(AlertService.class);
    private final TrolleyRepository trolleyRepository;
    private final TrolleyPositionRepository trolleyPositionRepository;
    private final AlertRepository alertRepository;

    // opens an alert when the trolley leaves its zones, closes it when it comes back
// opens an alert when the trolley leaves its zones, closes it when it comes back
    @Transactional
    public Optional<AlertResponse> check(String code, TrolleyPositionDto position) {
        Trolley trolley = trolleyRepository.findByCode(code)
                .orElseThrow(() -> new NotFoundException("Trolley not found"));
        // a late message: we already know a newer position
        if (trolleyPositionRepository.existsByTrolleyIdAndRecordedAtAfter(trolley.getId(), position.recordedAt())) {
            return Optional.empty();
        }

        boolean outside = isOutside(trolley, position);
        Optional<Alert> open = alertRepository.findByTrolleyIdAndReturnedAtIsNull(trolley.getId());

        if (outside && open.isEmpty()) {
            Alert alert = new Alert();
            alert.setTrolley(trolley);
            alert.setLatitude(position.latitude());
            alert.setLongitude(position.longitude());
            alert.setLeftAt(position.recordedAt());
            alertRepository.save(alert);
            log.info("{} left its zones", code);
            return Optional.of(AlertResponse.from(alert));
        }
        if (!outside && open.isPresent()) {
            open.get().setReturnedAt(position.recordedAt());
            log.info("{} is back", code);
            return Optional.of(AlertResponse.from(open.get()));
        }
        return Optional.empty(); // nothing changed
    }

    // the newest first
    @Transactional(readOnly = true)
    public PageResponse<AlertResponse> findAll(int page, int size, boolean open) {
        Pageable pageable = Paging.of(page, size, null, Map.of(), Sort.by("leftAt").descending());
        Page<Alert> alerts = open
                ? alertRepository.findByReturnedAtIsNull(pageable)
                : alertRepository.findAll(pageable);
        return PageResponse.from(alerts.map(AlertResponse::from));
    }


    // no active zone = the trolley may go everywhere
    private boolean isOutside(Trolley trolley, TrolleyPositionDto position) {
        List<Zone> zones = trolley.getZones().stream().filter(Zone::isActive).toList();
        return !zones.isEmpty() && zones.stream()
                .noneMatch(zone -> zone.contains(position.latitude(), position.longitude()));
    }
}