package com.gnr.openai.service;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import javax.imageio.ImageIO;

import org.springframework.stereotype.Service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

@Service
public class QrCodeService {

    private static final String PLAYSTORE_URL = "https://play.google.com/store/apps/details?id=com.heartthrive.app";

    public String generatePlayStoreQrBanner() throws Exception {

        BufferedImage background = ImageIO.read(
                new File("src/main/resources/images/heart_thrive_android.png"));

        int qrSize = 280;

        BufferedImage qrImage = generateQrCodeImage(PLAYSTORE_URL, qrSize, qrSize);

        Graphics2D graphics = background.createGraphics();

        graphics.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        /*
         * Adjust these values based on your banner design.
         */
        int qrX = 860;
        int qrY = 390;

        graphics.drawImage(qrImage, qrX, qrY, null);

        graphics.dispose();

        Path outputDir = Path.of("generated-qr");

        Files.createDirectories(outputDir);

        File outputFile = outputDir.resolve("heartthrive-playstore-banner.png")
                .toFile();

        ImageIO.write(background, "png", outputFile);

        return outputFile.getAbsolutePath();
    }

    private BufferedImage generateQrCodeImage(
            String text,
            int width,
            int height) throws Exception {

        Map<EncodeHintType, Object> hints = new HashMap<>();

        hints.put(
                EncodeHintType.ERROR_CORRECTION,
                ErrorCorrectionLevel.H);

        hints.put(
                EncodeHintType.MARGIN,
                2);

        BitMatrix matrix = new MultiFormatWriter()
                .encode(
                        text,
                        BarcodeFormat.QR_CODE,
                        width,
                        height,
                        hints);

        BufferedImage image = new BufferedImage(
                width,
                height,
                BufferedImage.TYPE_INT_RGB);

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {

                image.setRGB(
                        x,
                        y,
                        matrix.get(x, y)
                                ? 0xFF000000
                                : 0xFFFFFFFF);
            }
        }

        return image;
    }
}