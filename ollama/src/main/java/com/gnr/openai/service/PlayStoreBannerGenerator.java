package com.gnr.openai.service;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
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
public class PlayStoreBannerGenerator {

    private static final String STORE_URL = "https://apps.apple.com/us/app/heart-thrive/id6753713343";
    // private static final String STORE_URL =
    // "https://play.google.com/store/apps/details?id=com.heartthrive.app";

    public String generateBanner() throws Exception {

        // ==========================
        // Canvas
        // ==========================
        int width = 500;
        int height = 800;

        BufferedImage banner = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = banner.createGraphics();

        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);

        // ==========================
        // White Rounded Card Background
        // ==========================
        g.setColor(Color.WHITE);
        g.fill(new RoundRectangle2D.Double(0, 0, width, height, 60, 60));

        g.setColor(new Color(210, 210, 215));
        g.setStroke(new BasicStroke(3));
        g.draw(new RoundRectangle2D.Double(3, 3, width - 6, height - 6, 60, 60));

        int currentY = 60; // running Y cursor

        // ==========================
        // 1. Title — "Heart Thrive on App Store"
        // ==========================
        g.setColor(new Color(20, 20, 20));
        g.setFont(new Font("SansSerif", Font.BOLD, 30));
        String title = "Heart Thrive on App Store";
        FontMetrics tm = g.getFontMetrics();
        g.drawString(title, (width - tm.stringWidth(title)) / 2, currentY + tm.getAscent());

        currentY += tm.getHeight() + 16;

        // ==========================
        // 2. Subtitle — "Scan to Download"
        // ==========================
        g.setColor(new Color(100, 100, 100));
        g.setFont(new Font("SansSerif", Font.PLAIN, 30));
        String scanText = "Scan to Download";
        FontMetrics sm = g.getFontMetrics();
        g.drawString(scanText, (width - sm.stringWidth(scanText)) / 2, currentY + sm.getAscent());

        currentY += sm.getHeight() + 36;

        // ==========================
        // 3. QR Code + Logo Overlay
        // ==========================
        int qrSize = 420;
        int qrX = (width - qrSize) / 2;

        BufferedImage qr = generateQrCode(STORE_URL, qrSize, qrSize);
        Graphics2D qrG = qr.createGraphics();
        qrG.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        qrG.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);

        // -- Logo centered on QR --
        BufferedImage logo = ImageIO.read(
                getClass().getResourceAsStream("/images/app_icon.png"));

        int logoSize = 120; // ≤ 30% of qrSize — safe for ErrorCorrectionLevel.H
        int logoX = (qrSize - logoSize) / 2;
        int logoY = (qrSize - logoSize) / 2;

        // White rounded backing so logo pops cleanly over QR modules
        qrG.setColor(Color.WHITE);
        qrG.fillRoundRect(logoX - 8, logoY - 8, logoSize + 16, logoSize + 16, 24, 24);

        // Clip logo to rounded rect
        qrG.setClip(new RoundRectangle2D.Double(logoX, logoY, logoSize, logoSize, 24, 24));
        qrG.drawImage(logo, logoX, logoY, logoSize, logoSize, null);
        qrG.setClip(null);

        qrG.dispose();

        // Draw the final composed QR onto banner
        g.drawImage(qr, qrX, currentY, null);

        currentY += qrSize + 36;

        // ==========================
        // 5. App Store Badge
        // ==========================
        // google-play_badge
        BufferedImage androidBadge = ImageIO.read(
                getClass().getResourceAsStream("/images/google-play_badge.png"));
        BufferedImage iosBadge = ImageIO.read(
                getClass().getResourceAsStream("/images/appstore-badge.png"));

        int badgeW = 260;
        int badgeH = 80;
        int badgeX = (width - badgeW) / 2;

        g.drawImage(iosBadge, badgeX, currentY, badgeW, badgeH, null);

        g.dispose();

        // ==========================
        // Save
        // ==========================
        Path outputDir = Path.of("generated-banner");
        Files.createDirectories(outputDir);

        File outputFile = outputDir.resolve("heart-thrive-banner-ios-v2.png").toFile();
        ImageIO.write(banner, "png", outputFile);

        return outputFile.getAbsolutePath();
    }

    private BufferedImage generateQrCode(String text, int width, int height) throws Exception {
        Map<EncodeHintType, Object> hints = new HashMap<>();
        hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H);
        hints.put(EncodeHintType.MARGIN, 2);

        BitMatrix matrix = new MultiFormatWriter()
                .encode(text, BarcodeFormat.QR_CODE, width, height, hints);

        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                image.setRGB(x, y, matrix.get(x, y) ? 0x000000 : 0xFFFFFF);
            }
        }
        return image;
    }
}