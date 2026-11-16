package com.tola.rupp.kh.store.SkinCareStore.service.serviceImpl;

import com.tola.rupp.kh.store.SkinCareStore.Mapper.AddressMapper;
import com.tola.rupp.kh.store.SkinCareStore.Repository.Addressrepository;
import com.tola.rupp.kh.store.SkinCareStore.Repository.UserRepository;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.Addresses;
import com.tola.rupp.kh.store.SkinCareStore.dto.AddressDto;
import com.tola.rupp.kh.store.SkinCareStore.exception.ResourceNotFoundException;
import com.tola.rupp.kh.store.SkinCareStore.service.AddressService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AddressServiceImpl implements AddressService {

    private final Addressrepository addressrepository;
    private final AddressMapper addressMapper;
    private final UserRepository userRepository;

    @Override
    public Addresses created(AddressDto addressDto) {
        userRepository.findById(addressDto.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("user not found"));
        Addresses entity = addressMapper.toEntity(addressDto);
        return addressrepository.save(entity);
    }

    @Override
    public Addresses updated(AddressDto addressDto) {
        return null;
    }

    @Override
    public List<Addresses> addressList() {
        return addressrepository.findAll();
    }
}
