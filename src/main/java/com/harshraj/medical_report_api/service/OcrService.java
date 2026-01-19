package com.harshraj.medical_report_api.service;

import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

@Service
public class OcrService {

    public String extractText(MultipartFile imageFile) {

        try {
            BufferedImage image = ImageIO.read(imageFile.getInputStream());

            if (image == null) {
                throw new IllegalStateException("invalid image file");
            }

            // Preprocess image for better OCR results
            image = preprocessImage(image);

            Tesseract tesseract = new Tesseract();

            // Explicitly set datapath for Mac Homebrew users
            // In a real app, this should be configurable
            File tessDataFolder = new File("/opt/homebrew/share/tessdata");
            if (!tessDataFolder.exists()) {
                tessDataFolder = new File("/opt/homebrew/opt/tesseract/share/tessdata");
            }
            if (tessDataFolder.exists()) {
                tesseract.setDatapath(tessDataFolder.getAbsolutePath());
            }

            tesseract.setLanguage("eng");

            // Use system-installed tesseract
            return tesseract.doOCR(image);

        } catch (IOException | TesseractException e) {
            throw new IllegalStateException("failed to extract text from image", e);
        }
    }

    private BufferedImage preprocessImage(BufferedImage image) {
        // 1. Convert to Grayscale
        BufferedImage gray = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_BYTE_GRAY);
        java.awt.Graphics2D g = gray.createGraphics();
        g.drawImage(image, 0, 0, null);
        g.dispose();

        // 2. Rescale if too small (Tesseract needs ~300 DPI, so ~2000px width for A4)
        // If width is < 1500, scale it up.
        if (gray.getWidth() < 1500) {
            double scale = 2.0;
            int newWidth = (int) (gray.getWidth() * scale);
            int newHeight = (int) (gray.getHeight() * scale);

            BufferedImage scaled = new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_BYTE_GRAY);
            java.awt.Graphics2D g2 = scaled.createGraphics();

            // Better scaling hints
            g2.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION,
                    java.awt.RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g2.drawImage(gray, 0, 0, newWidth, newHeight, null);
            g2.dispose();

            return scaled;
        }

        return gray;
    }
}
