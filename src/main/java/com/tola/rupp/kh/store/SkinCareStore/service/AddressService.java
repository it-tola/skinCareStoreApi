package com.tola.rupp.kh.store.SkinCareStore.service;

import com.tola.rupp.kh.store.SkinCareStore.common.entity.Addresses;
import com.tola.rupp.kh.store.SkinCareStore.dto.AddressDto;

import java.util.List;

public interface AddressService {
    Addresses created(AddressDto addressDto);

    Addresses updated(AddressDto addressDto);

    List<Addresses> addressList();

}