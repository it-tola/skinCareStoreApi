package com.tola.rupp.kh.store.SkinCareStore.RepositoryTest;

import com.tola.rupp.kh.store.SkinCareStore.Repository.ColourRepository;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.Colour;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

public class ColourRepositoryTest {
    @Autowired
    private ColourRepository colourRepository;
    @Test
    public void TestFindByIsActiveTrue(){
        Colour colour = new Colour();
        colour.setIsActive(true);
        colour.setName("Colour 1");

        colourRepository.save(colour);

        List<Colour> byIsActiveTrue = colourRepository.findByIsActiveTrue();

        Assertions.assertEquals(1, byIsActiveTrue.size());
        Assertions.assertEquals(colour, byIsActiveTrue.getFirst());
        Assertions.assertEquals(colour, colourRepository.findByIsActiveTrue());

    }
}
