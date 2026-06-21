package com.tola.rupp.kh.store.SkinCareStore.RepositoryTest;

import com.tola.rupp.kh.store.SkinCareStore.Repository.ColourRepository;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.Colour;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.util.List;

@DataJpaTest
class ColourRepositoryTest {

    @Autowired
    private ColourRepository colourRepository;

    @Test
    void testFindByIsActiveTrue() {

        Colour colour = new Colour();
        colour.setIsActive(true);
        colour.setName("Colour 1");

        colourRepository.save(colour);

        List<Colour> result = colourRepository.findByIsActiveTrue();

        Assertions.assertEquals(1, result.size());
        Assertions.assertEquals("Colour 1", result.getFirst().getName());
    }
}