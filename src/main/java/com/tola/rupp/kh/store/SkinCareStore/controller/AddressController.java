package com.tola.rupp.kh.store.SkinCareStore.controller;

import com.tola.rupp.kh.store.SkinCareStore.Mapper.AddressMapper;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.Addresses;
import com.tola.rupp.kh.store.SkinCareStore.data.SingleResponse;
import com.tola.rupp.kh.store.SkinCareStore.dto.AddressDto;
import com.tola.rupp.kh.store.SkinCareStore.service.AddressService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/address")
@RequiredArgsConstructor
public class AddressController {

    private final AddressService addressService;
    private final AddressMapper addressMapper;

    @PostMapping
    public ResponseEntity<SingleResponse<AddressDto>> create(AddressDto addressDto){
        Addresses created = addressService.created(addressDto);
        AddressDto toresponse = addressMapper.toresponse(created);
        return ResponseEntity.ok(SingleResponse.success("បញ្ចូលទីតាំងបានជោគជ័យ",toresponse));
    }

    @GetMapping
    public ResponseEntity<SingleResponse<List<AddressDto>>> addressList(){
        List<Addresses> addresses = addressService.addressList();
        List<AddressDto> addressDtos = addresses.stream().map(addressMapper::toresponse).toList();
        return ResponseEntity.ok(SingleResponse.success("ទាញយកទីតាំងបានជោគជ័យ",addressDtos));
    }

}
