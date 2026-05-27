package com.tola.rupp.kh.store.SkinCareStore.controller;

import com.tola.rupp.kh.store.SkinCareStore.Mapper.BrandMapper;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.Brand;
import com.tola.rupp.kh.store.SkinCareStore.data.SingleResponse;
import com.tola.rupp.kh.store.SkinCareStore.dto.BrandDto;
import com.tola.rupp.kh.store.SkinCareStore.service.BrandService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Repository;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;


@RestController
@RequestMapping("/brand")
@RequiredArgsConstructor
public class BrandController {

    private final BrandService brandService;
    @PostMapping
    public ResponseEntity<SingleResponse<BrandDto>> create(@RequestBody @Validated BrandDto brandDto){

        Brand request = BrandMapper.INSTANCE.toRequest(brandDto);
              request = brandService.create(request);
        BrandDto response = BrandMapper.INSTANCE.toResponse(request);
        return ResponseEntity
                 .ok(SingleResponse
                 .success("Create Brand Successfully"
                         ,response));
    }

    @GetMapping
    public ResponseEntity<SingleResponse<BrandDto>> retrieved(){
        List<Brand> brands = brandService.findAll();
        BrandDto response = BrandMapper.INSTANCE.toResponse((Brand) brands);
        return ResponseEntity
                .ok(SingleResponse
                        .success("Retrieved Data Successfully"
                                ,response));
    }

    @PutMapping("{id}")
    public ResponseEntity<SingleResponse<BrandDto>> update(@RequestParam UUID id, @RequestBody BrandDto brandDto){

        Brand request = BrandMapper.INSTANCE.toRequest(brandDto);
        request = brandService.update(id, request);
        BrandDto response = BrandMapper.INSTANCE.toResponse(request);
        return ResponseEntity
                .ok(SingleResponse
                        .success("Update brand Successfully",response));

    }

    @PutMapping("/deleted/{id}")
    public ResponseEntity<SingleResponse<BrandDto>> deleteById(@PathVariable UUID id){
        brandService.delete(id);
        return ResponseEntity.ok()
                .body(SingleResponse.success("Delete Brand Successfully",null));
    }

}
