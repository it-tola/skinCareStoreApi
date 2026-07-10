package com.tola.rupp.kh.store.SkinCareStore.controller;

import com.tola.rupp.kh.store.SkinCareStore.Mapper.OrderMapper;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.Order;
import com.tola.rupp.kh.store.SkinCareStore.data.SingleResponse;
import com.tola.rupp.kh.store.SkinCareStore.dto.OrderDto;
import com.tola.rupp.kh.store.SkinCareStore.dto.ReportOrderDto;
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
    public ResponseEntity<SingleResponse<OrderDto>> orderProduct(@RequestBody OrderDto orderDto) {
        OrderDto savedOrder = orderService.orderProduct(orderDto);
        return ResponseEntity.ok(SingleResponse.success("Order Product Successfully", savedOrder));
    }

    @GetMapping
    public ResponseEntity<SingleResponse<List<OrderDto>>> getOrderProduct(){
        return ResponseEntity.ok(SingleResponse.success("Order Product Successfully",null));
    }
    @GetMapping("/report")
    public ResponseEntity<SingleResponse<List<ReportOrderDto>>> getOrderReport(){
        List<ReportOrderDto> reports = orderService.getOrderReport();

        return ResponseEntity.ok(
                SingleResponse.<List<ReportOrderDto>>builder()
                        .success(true)
                        .message("Order report retrieved successfully.")
                        .data(reports)
                        .build()
        );
    }
}
