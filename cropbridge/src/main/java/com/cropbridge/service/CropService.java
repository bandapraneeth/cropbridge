package com.cropbridge.service;

import com.cropbridge.entity.Crop;
import com.cropbridge.repository.CropRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CropService {

    private final CropRepository cropRepository;

    public CropService(CropRepository cropRepository) {
        this.cropRepository = cropRepository;
    }

    public List<Crop> findActive() { return cropRepository.findByActiveTrueOrderByNameAsc(); }

    public List<Crop> findAll() { return cropRepository.findAllByOrderByNameAsc(); }

    public long count() { return cropRepository.count(); }

    public boolean nameExists(String name) { return cropRepository.existsByNameIgnoreCase(name.trim()); }

    public Crop get(Long id) {
        return cropRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Crop not found"));
    }

    @Transactional
    public Crop save(Crop crop) {
        crop.setName(crop.getName().trim());
        return cropRepository.save(crop);
    }

    @Transactional
    public void toggle(Long id) {
        Crop crop = get(id);
        crop.setActive(!crop.isActive());
        cropRepository.save(crop);
    }
}
