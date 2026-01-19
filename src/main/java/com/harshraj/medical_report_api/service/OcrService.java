package com.harshraj.medical_report_api.service;

import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;

@Service
public class OcrService {

    public String extractText(MultipartFile imageFile) {

        try {
            BufferedImage image = ImageIO.read(imageFile.getInputStream());

            if (image == null) {
                throw new IllegalStateException("invalid image file");
            }

            Tesseract tesseract = new Tesseract();
            tesseract.setLanguage("eng");

            // Use system-installed tesseract
            return tesseract.doOCR(image);

        } catch (IOException | TesseractException e) {
            throw new IllegalStateException("failed to extract text from image");
        }
    }
}
