package com.tracking.tracking.zone.service;

import com.tracking.tracking.common.exception.ConflictException;
import com.tracking.tracking.common.exception.NotFoundException;
import com.tracking.tracking.common.web.PageResponse;
import com.tracking.tracking.common.web.Paging;
import com.tracking.tracking.trolley.dto.TrolleyResponse;
import com.tracking.tracking.zone.dto.CreateZoneDto;
import com.tracking.tracking.zone.dto.UpdateZoneDto;
import com.tracking.tracking.zone.dto.ZoneResponse;
import com.tracking.tracking.zone.entity.Zone;
import com.tracking.tracking.zone.repository.ZoneRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Map;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ZoneService {
    private static final Map<String,String> SORTABLE =Map.of(
            "name","name",
            "centerLatitude","centerLatitude",
            "centerLongitude","centerLongitude",
            "radiusMeters","radiusMeters",
            "active","active",
            "createdAt","createdAt"
    );

    private final ZoneRepository zoneRepository;

    public PageResponse<ZoneResponse> findAll(int page,int size, String sort){
        Pageable pageable = Paging.of(page,size,sort,SORTABLE, Sort.by("name"));
        return PageResponse.from(zoneRepository.findAll(pageable).map(ZoneResponse::from));
    }

    public ZoneResponse findById(long id){
        return ZoneResponse.from(findOrThrow(id));
    }

    @Transactional
    public ZoneResponse create(CreateZoneDto request){
        String name = cleanName(request.name());
        if(zoneRepository.existsByName(name)){
            throw new ConflictException("Zone already exists");
        }
        Zone zone = new Zone();
        zone.setName(name);
        zone.setCenterLatitude(request.centerLatitude());
        zone.setCenterLongitude(request.centerLongitude());
        zone.setRadiusMeters(request.radiusMeters());
        zone.setActive(true);
        return ZoneResponse.from(zoneRepository.save(zone));
    }

    @Transactional
    public ZoneResponse update(Long id, UpdateZoneDto request){
        Zone zone = findOrThrow(id);
        if(zoneRepository.existsByNameAndIdNot(cleanName(request.name()),id)){
            throw new ConflictException("Zone already exists");
        }
        zone.setName(cleanName(request.name()));
        zone.setCenterLatitude(request.centerLatitude());
        zone.setCenterLongitude(request.centerLongitude());
        zone.setRadiusMeters(request.radiusMeters());
        zone.setActive(request.active());
        return ZoneResponse.from(zoneRepository.saveAndFlush(zone));
    }

    private Zone findOrThrow(long id){
        return zoneRepository.findById(id).orElseThrow(()->new NotFoundException("Zone not found"));
    }

    private String cleanName(String name){
        return name.trim().toLowerCase(Locale.ROOT);
    }


}
