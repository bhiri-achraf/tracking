package com.tracking.tracking.trolley.service;

import com.tracking.tracking.common.exception.BadRequestException;
import com.tracking.tracking.common.exception.NotFoundException;
import com.tracking.tracking.trolley.component.LatestPositionStore;
import com.tracking.tracking.trolley.dto.TrolleyPositionDto;
import com.tracking.tracking.trolley.dto.TrolleyPositionResponse;
import com.tracking.tracking.trolley.entity.Trolley;
import com.tracking.tracking.trolley.entity.TrolleyPosition;
import com.tracking.tracking.trolley.repository.TrolleyPositionRepository;
import com.tracking.tracking.trolley.repository.TrolleyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TrolleyPositionService {
    private final TrolleyRepository trolleyRepository;
    private final TrolleyPositionRepository trolleyPositionRepository;
    private static final Duration MAX_HISTORY = Duration.ofHours(24);
    private final LatestPositionStore latestPositionStore;

    @Transactional
    public TrolleyPositionResponse save(String code, TrolleyPositionDto request){
        Trolley trolley =trolleyRepository.findByCode(code)
                .orElseThrow(()->new NotFoundException("Trolley not found"));
        Instant now = Instant.now();
        TrolleyPosition position = new TrolleyPosition();
        position.setTrolley(trolley);
        position.setLatitude(request.latitude());
        position.setLongitude(request.longitude());
        position.setRecordedAt(request.recordedAt());
        position.setReceivedAt(now);

        trolley.setLastSeenAt(now);
        TrolleyPositionResponse saved = TrolleyPositionResponse.from(trolleyPositionRepository.save(position));
        // a late message must not replace a newer position
        if (!trolleyPositionRepository.existsByTrolleyIdAndRecordedAtAfter(trolley.getId(), request.recordedAt())) {
            latestPositionStore.update(saved);
        }
        return saved;

    }

    @Transactional(readOnly = true)
    public List<TrolleyPositionResponse> findLatest() {
        List<TrolleyPositionResponse> copy = latestPositionStore.findAll();
        if (!copy.isEmpty()) {
            return copy;
        }
        List<TrolleyPositionResponse> latest = trolleyPositionRepository.findLatest().stream()
                .map(TrolleyPositionResponse::from)
                .toList();
        latestPositionStore.fill(latest);
        return latest;
    }

    // where the trolley went between two times
    @Transactional(readOnly = true)
    public List<TrolleyPositionResponse> findHistory(long trolleyId, Instant from, Instant to) {
        if (!from.isBefore(to)) {
            throw new BadRequestException("The start must be before the end");
        }
        if (Duration.between(from, to).compareTo(MAX_HISTORY) > 0) {
            throw new BadRequestException("Choose 24 hours or less");
        }
        if (!trolleyRepository.existsById(trolleyId)) {
            throw new NotFoundException("Trolley not found");
        }
        return trolleyPositionRepository
                .findByTrolleyIdAndRecordedAtBetweenOrderByRecordedAtAscIdAsc(trolleyId, from, to)
                .stream()
                .map(TrolleyPositionResponse::from)
                .toList();
    }
}
