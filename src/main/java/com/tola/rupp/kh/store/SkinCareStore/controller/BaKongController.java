package com.tola.rupp.kh.store.SkinCareStore.controller;

import com.tola.rupp.kh.store.SkinCareStore.dto.BaKongDto;
import com.tola.rupp.kh.store.SkinCareStore.service.BaKongService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/krqr")
@RequiredArgsConstructor
public class BaKongController {
    private final BaKongService baKongService;

    @PostMapping("/generateQrcode")
    public ResponseEntity<?> generateQrcode(@RequestBody BaKongDto baKongDto) {
        return ResponseEntity.ok().body(baKongService.generateQrCode(baKongDto));
    }

    @PostMapping("checkPayment")
    public ResponseEntity<?> checkPayment(@RequestBody Map<String , String> md5) {
        String md5Value = md5.get("md5");
        return ResponseEntity
                .ok()
                .body(baKongService.checkPayment(md5Value));
    }
}
