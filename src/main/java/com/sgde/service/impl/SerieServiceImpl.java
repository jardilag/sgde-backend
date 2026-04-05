package com.sgde.service.impl;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sgde.dto.request.SerieFilterRequest;
import com.sgde.dto.request.SerieRequest;
import com.sgde.dto.response.SerieResponse;
import com.sgde.entity.Serie;
import com.sgde.exception.BusinessException;
import com.sgde.exception.ResourceNotFoundException;
import com.sgde.mapper.SerieMapper;
import com.sgde.repository.SerieRepository;
import com.sgde.service.SerieService;
import com.sgde.util.SerieSpecifications;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SerieServiceImpl implements SerieService {

    private final SerieRepository serieRepository;
    private final SerieMapper serieMapper;

    @Override
    public Page<SerieResponse> findAll(SerieFilterRequest filterRequest) {
        Specification<Serie> spec = Specification.where(SerieSpecifications.byQ(filterRequest.getQ()));
        Pageable pageable = PageRequest.of(filterRequest.getPage(), filterRequest.getPageSize());
        return serieRepository.findAll(spec, pageable).map(serieMapper::toResponse);
    }

    @Override
    @Transactional
    public SerieResponse create(SerieRequest request) {
        validateUniqueCodigo(request.getCodigo(), null);
        Serie entity = serieMapper.toEntity(request);
        Serie saved = serieRepository.save(entity);
        return serieMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public SerieResponse update(Long id, SerieRequest request) {
        Serie entity = getById(id);
        validateUniqueCodigo(request.getCodigo(), id);
        serieMapper.updateEntity(entity, request);
        Serie saved = serieRepository.save(entity);
        return serieMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Serie entity = getById(id);
        serieRepository.delete(entity);
    }

    private Serie getById(Long id) {
        return serieRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Serie no encontrada con id: " + id));
    }

    private void validateUniqueCodigo(String codigo, Long id) {
        boolean exists = id == null
                ? serieRepository.existsByCodigoIgnoreCase(codigo)
                : serieRepository.existsByCodigoIgnoreCaseAndIdNot(codigo, id);

        if (exists) {
            throw new BusinessException("Ya existe una serie con el código indicado");
        }
    }
}

