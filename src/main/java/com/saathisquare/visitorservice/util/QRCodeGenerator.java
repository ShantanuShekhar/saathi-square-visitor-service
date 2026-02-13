package com.saathisquare.visitorservice.util;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

/**
 * Utility class for QR code generation using ZXing library
 */
@Component
public class QRCodeGenerator {

    private static final Logger LOGGER = LoggerFactory.getLogger(QRCodeGenerator.class);
    private static final int QR_CODE_SIZE = 300;
    private static final String IMAGE_FORMAT = "PNG";

    /**
     * Generate QR code as Base64 encoded image string
     * 
     * @param data The data to encode in QR code
     * @return Base64 encoded image string (data:image/png;base64,...)
     */
    public String generateQRCodeBase64(String data) {
        try {
            QRCodeWriter qrCodeWriter = new QRCodeWriter();
            
            Map<EncodeHintType, Object> hints = new HashMap<>();
            hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H);
            hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
            hints.put(EncodeHintType.MARGIN, 1);
            
            BitMatrix bitMatrix = qrCodeWriter.encode(data, BarcodeFormat.QR_CODE, QR_CODE_SIZE, QR_CODE_SIZE, hints);
            
            BufferedImage qrImage = new BufferedImage(QR_CODE_SIZE, QR_CODE_SIZE, BufferedImage.TYPE_INT_RGB);
            qrImage.createGraphics();
            
            Graphics2D graphics = (Graphics2D) qrImage.getGraphics();
            graphics.setColor(Color.WHITE);
            graphics.fillRect(0, 0, QR_CODE_SIZE, QR_CODE_SIZE);
            graphics.setColor(Color.BLACK);
            
            for (int x = 0; x < QR_CODE_SIZE; x++) {
                for (int y = 0; y < QR_CODE_SIZE; y++) {
                    if (bitMatrix.get(x, y)) {
                        graphics.fillRect(x, y, 1, 1);
                    }
                }
            }
            
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            ImageIO.write(qrImage, IMAGE_FORMAT, outputStream);
            
            byte[] imageBytes = outputStream.toByteArray();
            String base64Image = Base64.getEncoder().encodeToString(imageBytes);
            
            return "data:image/png;base64," + base64Image;
            
        } catch (WriterException | IOException e) {
            LOGGER.error("Error generating QR code: {}", e.getMessage(), e);
            // Return simple text data if QR generation fails
            return data;
        }
    }

    /**
     * Generate QR code data string for visitor
     * Format: VISITOR_CODE|VISITOR_ID|SOCIETY_ID|TIMESTAMP
     * 
     * @param visitorCode Visitor code
     * @param visitorId Visitor ID
     * @param societyId Society ID
     * @return QR code data string
     */
    public String generateVisitorQRCodeData(String visitorCode, String visitorId, String societyId) {
        long timestamp = System.currentTimeMillis();
        return String.format("%s|%s|%s|%d", visitorCode, visitorId, societyId, timestamp);
    }
}

