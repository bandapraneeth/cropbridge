package com.cropbridge.repository;

import com.cropbridge.entity.Crop;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CropRepository extends JpaRepository<Crop, Long> {
    List<Crop> findByActiveTrueOrderByNameAsc();
    List<Crop> findAllByOrderByNameAsc();
    boolean existsByNameIgnoreCase(String name);
}
