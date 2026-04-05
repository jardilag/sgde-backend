package com.sgde.service.impl;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sgde.dto.request.SubserieFilterRequest;
import com.sgde.dto.request.SubserieRequest;
import com.sgde.dto.response.SubserieResponse;
import com.sgde.entity.Serie;
import com.sgde.entity.Subserie;
import com.sgde.exception.BusinessException;
import com.sgde.exception.ResourceNotFoundException;
import com.sgde.mapper.SubserieMapper;
import com.sgde.repository.SerieRepository;
import com.sgde.repository.SubserieRepository;
import com.sgde.service.SubserieService;
import com.sgde.util.SubserieSpecifications;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SubserieServiceImpl implements SubserieService {

    private final SubserieRepository subserieRepository;
    private final SerieRepository serieRepository;
    private final SubserieMapper subserieMapper;

    @Override
    public Page<SubserieResponse> findAll(Long serieId, SubserieFilterRequest filterRequest) {
        verifySerieExists(serieId);

        Specification<Subserie> spec = Specification.where(SubserieSpecifications.bySerieId(serieId))
                .and(SubserieSpecifications.byQ(filterRequest.getQ()));
        Pageable pageable = PageRequest.of(filterRequest.getPage(), filterRequest.getPageSize());
        return subserieRepository.findAll(spec, pageable).map(subserieMapper::toResponse);
    }

    @Override
    @Transactional
    public SubserieResponse create(Long serieId, SubserieRequest request) {
        validatePathAndBodySerieId(serieId, request.getSerieId());
        Serie serie = verifySerieExists(serieId);
        validateUniqueCodigo(serieId, request.getCodigo(), null);
        Subserie entity = subserieMapper.toEntity(request, serie);
        Subserie saved = subserieRepository.save(entity);
        return subserieMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public SubserieResponse update(Long serieId, Long id, SubserieRequest request) {
        validatePathAndBodySerieId(serieId, request.getSerieId());
        Serie serie = verifySerieExists(serieId);
        Subserie entity = getById(id);
        validateSubserieBelongsToSerie(entity, serieId);
        validateUniqueCodigo(serieId, request.getCodigo(), id);
        subserieMapper.updateEntity(entity, request, serie);
        Subserie saved = subserieRepository.save(entity);
        return subserieMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void delete(Long serieId, Long id) {
        verifySerieExists(serieId);
        Subserie entity = getById(id);
        validateSubserieBelongsToSerie(entity, serieId);
        subserieRepository.delete(entity);
    }

    private Serie verifySerieExists(Long serieId) {
        return serieRepository.findById(serieId)
                .orElseThrow(() -> new ResourceNotFoundException("Serie no encontrada con id: " + serieId));
    }

    private Subserie getById(Long id) {
        return subserieRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subserie no encontrada con id: " + id));
    }

    private void validatePathAndBodySerieId(Long pathSerieId, Long bodySerieId) {
        if (bodySerieId == null || !pathSerieId.equals(bodySerieId)) {
            throw new BusinessException("El serieId del cuerpo debe coincidir con el de la ruta");
        }
    }

    private void validateSubserieBelongsToSerie(Subserie subserie, Long serieId) {
        if (subserie.getSerie() == null || subserie.getSerie().getId() == null || !serieId.equals(subserie.getSerie().getId())) {
            throw new BusinessException("La subserie no pertenece a la serie indicada");
        }
    }

    private void validateUniqueCodigo(Long serieId, String codigo, Long id) {
        boolean exists = id == null
                ? subserieRepository.existsBySerieIdAndCodigoIgnoreCase(serieId, codigo)
                : subserieRepository.existsBySerieIdAndCodigoIgnoreCaseAndIdNot(serieId, codigo, id);

        if (exists) {
            throw new BusinessException("Ya existe una subserie con el código indicado en esta serie");
        }
    }
}

