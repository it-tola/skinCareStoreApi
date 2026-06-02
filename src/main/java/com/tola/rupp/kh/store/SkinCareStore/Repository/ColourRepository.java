package com.tola.rupp.kh.store.SkinCareStore.Repository;

import com.tola.rupp.kh.store.SkinCareStore.common.entity.Colour;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ColourRepository extends JpaRepository<Colour, UUID> {
    List<Colour> findByIsActiveTrue();
    List<Colour> findByIsActiveFalse();
}
