package com.tracking.tracking.trolley.service;

import com.tracking.tracking.common.exception.NotFoundException;
import com.tracking.tracking.trolley.dto.TrolleyPositionDto;
import com.tracking.tracking.trolley.dto.TrolleyPositionResponse;
import com.tracking.tracking.trolley.entity.Trolley;
import com.tracking.tracking.trolley.entity.TrolleyPosition;
import com.tracking.tracking.trolley.repository.TrolleyPositionRepository;
import com.tracking.tracking.trolley.repository.TrolleyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TrolleyPositionService {
    private final TrolleyRepository trolleyRepository;
    private final TrolleyPositionRepository trolleyPositionRepository;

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
        return TrolleyPositionResponse.from(trolleyPositionRepository.save(position));

    }

    @Transactional(readOnly = true)
    public List<TrolleyPositionResponse> findLatest() {
        return trolleyPositionRepository.findLatest().stream()
                .map(TrolleyPositionResponse::from)
                .toList();
    }
}
