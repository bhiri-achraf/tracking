package com.tracking.tracking.trolley.service;

import com.tracking.tracking.common.exception.ConflictException;
import com.tracking.tracking.common.exception.NotFoundException;
import com.tracking.tracking.common.web.PageResponse;
import com.tracking.tracking.common.web.Paging;
import com.tracking.tracking.trolley.dto.CreateTrolleyRequest;
import com.tracking.tracking.trolley.dto.SetZonesRequest;
import com.tracking.tracking.trolley.dto.TrolleyResponse;
import com.tracking.tracking.trolley.dto.UpdateTrolleyRequest;
import com.tracking.tracking.trolley.entity.Trolley;
import com.tracking.tracking.trolley.repository.TrolleyRepository;
import com.tracking.tracking.zone.dto.ZoneResponse;
import com.tracking.tracking.zone.entity.Zone;
import com.tracking.tracking.zone.repository.ZoneRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class TrolleyService {
    private static final Map<String, String> SORTABLE = Map.of(
            "code", "code",
            "name", "name",
            "active", "active",
            "createdAt", "createdAt"
    );

    private final TrolleyRepository trolleyRepository;
    private final ZoneRepository zoneRepository;

    public PageResponse<TrolleyResponse> findAll(int page, int size, String sort) {
        Pageable pageable = Paging.of(page, size, sort, SORTABLE, Sort.by("name"));

        return PageResponse.from(trolleyRepository.findAll(pageable).map(TrolleyResponse::from));
    }

    public TrolleyResponse findById(long id) {
        return TrolleyResponse.from(getByIdOrThrow(id));
    }

    public List<ZoneResponse> findZones(long id) {
        return getByIdOrThrow(id).getZones().stream()
                .map(ZoneResponse::from)
                .sorted(Comparator.comparing(ZoneResponse::name))
                .toList();
    }


    @Transactional
    public TrolleyResponse create(CreateTrolleyRequest request) {
        String code = cleanCode(request.code());
        if (trolleyRepository.existsByCode(code)) {
            throw new ConflictException("Trolley with code " + code + " already exists");
        }
        Trolley trolley = new Trolley();
        trolley.setCode(code);
        trolley.setName(request.name().trim());
        trolley.setActive(true);
        return TrolleyResponse.from(trolleyRepository.save(trolley));
    }

    @Transactional
    public TrolleyResponse update(long id, UpdateTrolleyRequest request) {
        Trolley trolley = getByIdOrThrow(id);
        if (trolleyRepository.existsByCodeAndIdNot(cleanCode(request.code()), id)) {
            throw new ConflictException("Trolley with code " + request.code().trim().toUpperCase(Locale.ROOT) + " already exists");
        }
        trolley.setName(request.name().trim());
        trolley.setCode(cleanCode(request.code()));
        trolley.setActive(request.active());
        return TrolleyResponse.from(trolleyRepository.saveAndFlush(trolley));
    }
    @Transactional
    public List<ZoneResponse> setZones(long id, SetZonesRequest request) {
        Trolley trolley = getByIdOrThrow(id);
        List<Zone> zones = zoneRepository.findAllById(request.zoneIds());
        if (zones.size() != request.zoneIds().size()) {
            throw new NotFoundException("Zone not found");
        }
        trolley.setZones(new HashSet<>(zones));
        return zones.stream().map(ZoneResponse::from).toList();
    }




    private Trolley getByIdOrThrow(long id) {
        return trolleyRepository.findById(id).orElseThrow(() -> new NotFoundException("Trolley not found"));
    }

    private String cleanCode(String code) {
        return code.trim().toUpperCase(Locale.ROOT);
    }


}
