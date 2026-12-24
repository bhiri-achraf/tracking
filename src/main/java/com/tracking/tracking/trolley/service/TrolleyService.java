package com.tracking.tracking.trolley.service;

import com.tracking.tracking.common.exception.ConflictException;
import com.tracking.tracking.common.exception.NotFoundException;
import com.tracking.tracking.common.web.PageResponse;
import com.tracking.tracking.common.web.Paging;
import com.tracking.tracking.trolley.dto.CreateTrolleyRequest;
import com.tracking.tracking.trolley.dto.TrolleyResponse;
import com.tracking.tracking.trolley.entity.Trolley;
import com.tracking.tracking.trolley.repository.TrolleyRepository;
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
public class TrolleyService {
    private static final Map<String,String> SORTABLE = Map.of(
            "code","code",
            "name", "name",
            "active","active",
            "createdAt","createdAt"
    );

    private final TrolleyRepository trolleyRepository;

    public PageResponse<TrolleyResponse> findAll(int page, int size,String sort){
        Pageable pageable = Paging.of(page,size,sort,SORTABLE, Sort.by("name"));

        return PageResponse.from(trolleyRepository.findAll(pageable).map(TrolleyResponse::from));
    }



    public TrolleyResponse findByCode(String code) {
        return TrolleyResponse.from(getIdByCodeOrThrow(code));
    }

    Trolley getIdByCodeOrThrow(String code){
        return trolleyRepository.findByCode(code).orElseThrow(()->new NotFoundException("Trolley not found"));
    }

    @Transactional
    public TrolleyResponse create(CreateTrolleyRequest request){
        String code = request.code().trim().toUpperCase(Locale.ROOT);
        if(trolleyRepository.existsByCode(code)){
            throw new ConflictException("Trolley with code " + code + " already exists");
        }
        Trolley trolley = new Trolley();
        trolley.setCode(code);
        trolley.setName(request.name().trim());
        trolley.setActive(true);
        return TrolleyResponse.from(trolleyRepository.save(trolley));
    }



}
