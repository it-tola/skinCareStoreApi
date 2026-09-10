package com.tola.rupp.kh.store.SkinCareStore.util;

import com.tola.rupp.kh.store.SkinCareStore.Repository.OrderRepository;
import com.tola.rupp.kh.store.SkinCareStore.Repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class GenerateCodeNumber {

    @Autowired
    private OrderRepository  orderRepository;

    @Autowired
    private PaymentRepository paymentRepository;
    public String getCodeNumber() {
        Long nextVal = orderRepository.getNextVal();
        return "TLK" + String.format("%06d",nextVal);
    }

    public String generateCodeGetWay(){
        Long nextVal = paymentRepository.getNextVal();
        return "TLK" + String.format("%06d",nextVal);
    }
}
