package com.tola.rupp.kh.store.SkinCareStore.service.serviceImpl;

import com.tola.rupp.kh.store.SkinCareStore.Mapper.ColourMapper;
import com.tola.rupp.kh.store.SkinCareStore.Repository.ColourRepository;
import com.tola.rupp.kh.store.SkinCareStore.audit.annotation.Auditable;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.Colour;
import com.tola.rupp.kh.store.SkinCareStore.common.enums.AuditActions;
import com.tola.rupp.kh.store.SkinCareStore.dto.ColourDto;
import com.tola.rupp.kh.store.SkinCareStore.exception.ResourceNotFoundException;
import com.tola.rupp.kh.store.SkinCareStore.service.ColourService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ColourServiceImpl implements ColourService {
    private final ColourRepository colourRepository;
    private final ColourMapper colourMapper;

    @Override
    @Transactional
    @Auditable(actions = AuditActions.CREATE, module = "COLOUR", description = "Created Colour")
    public Colour create(Colour colour) {
        colour.setIsActive(true);
        return colourRepository.save(colour);
    }

    @Override
    public Colour findById(UUID id) {
        return colourRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Colour not found" + id));
    }

    @Override
    public List<ColourDto> getAll() {
        List<Colour> all = colourRepository.findByIsActiveTrue();
        return all.stream()
                .map(colourMapper::toDto)
                .toList();
    }

    @Override
    @Transactional
    @Auditable(actions = AuditActions.UPDATE, module = "COLOUR", description = "Updated Colour")
    public Colour update(UUID id, Colour colour) {
        Colour byId = findById(id);
        byId.setName(colour.getName());
        return colourRepository.save(byId);
    }

    @Override
    @Transactional
    @Auditable(actions = AuditActions.DELETE, module = "COLOUR", description = "Deleted/Toggled Colour")
    public void delete(UUID id) {
        Colour colour = colourRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Colour not found" + id));
        colour.setIsActive(!colour.getIsActive());
        colourRepository.save(colour);
    }
}
