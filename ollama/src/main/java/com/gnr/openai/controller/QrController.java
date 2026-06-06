package com.gnr.openai.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gnr.openai.service.PlayStoreBannerGenerator;
import com.gnr.openai.service.QrCodeService;

@RestController
public class QrController {

    private final QrCodeService qrCodeService;
    private final PlayStoreBannerGenerator generator;

    public QrController(QrCodeService qrCodeService, PlayStoreBannerGenerator generator) {
        this.qrCodeService = qrCodeService;
        this.generator = generator;
    }

    @GetMapping("/api/generate-playstore-qr")
    public ResponseEntity<String> generateQr() throws Exception {

        String filePath = qrCodeService.generatePlayStoreQrBanner();

        return ResponseEntity.ok(
                "Generated Successfully : " + filePath);
    }

    @GetMapping("/api/generate")
    public String generate() throws Exception {

        return generator.generateBanner();
    }
}