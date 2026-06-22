package com.tola.rupp.kh.store.SkinCareStore.controller;

import com.tola.rupp.kh.store.SkinCareStore.data.SingleResponse;
import com.tola.rupp.kh.store.SkinCareStore.dto.OrderDto;
import com.tola.rupp.kh.store.SkinCareStore.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/order")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;
    @PostMapping
    public ResponseEntity<SingleResponse<List<OrderDto>>> orderProduct(@RequestBody OrderDto orderDto){
        return ResponseEntity.ok(SingleResponse.success("Order Product Successfully",null));
    }

    @GetMapping
    public ResponseEntity<SingleResponse<List<OrderDto>>> getOrderProduct(){
        return ResponseEntity.ok(SingleResponse.success("Order Product Successfully",null));
    }
}
