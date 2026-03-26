package com.pdfmaker.service;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Set;

/**
 * Converts one or more images into a PDF document.
 * Each image is placed on its own page, auto-scaled to fit while
 * preserving its aspect ratio.  Landscape images are auto-rotated
 * by using a landscape page orientation.
 */
@Service
public class PhotoToPdfService {

    private static final Set<String> SUPPORTED_TYPES = Set.of(
            "image/jpeg", "image/png", "image/bmp", "image/webp",
            "image/gif", "image/tiff"
    );

    /**
     * Convert uploaded images to a single PDF.
     *
     * @param files one or more image files
     * @return PDF bytes ready to stream back to the client
     */
    public byte[] convertImagesToPdf(List<MultipartFile> files) throws IOException {
        if (files == null || files.isEmpty()) {
            throw new IllegalArgumentException("At least one image file is required.");
        }

        try (PDDocument document = new PDDocument();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            for (MultipartFile file : files) {
                validateImageType(file);

                byte[] imageBytes = file.getBytes();
                BufferedImage bufferedImage = ImageIO.read(file.getInputStream());
                if (bufferedImage == null) {
                    throw new IllegalArgumentException(
                            "Cannot read image: " + file.getOriginalFilename());
                }

                // Choose portrait or landscape page based on image orientation
                float imgWidth = bufferedImage.getWidth();
                float imgHeight = bufferedImage.getHeight();
                PDRectangle pageSize = (imgWidth > imgHeight)
                        ? new PDRectangle(PDRectangle.A4.getHeight(), PDRectangle.A4.getWidth())   // landscape
                        : PDRectangle.A4;                                                           // portrait

                PDPage page = new PDPage(pageSize);
                document.addPage(page);

                PDImageXObject pdImage = PDImageXObject.createFromByteArray(
                        document, imageBytes, file.getOriginalFilename());

                // Scale image to fit inside the page with a small margin
                float margin = 36f; // 0.5 inch
                float availableWidth = pageSize.getWidth() - 2 * margin;
                float availableHeight = pageSize.getHeight() - 2 * margin;
                float scale = Math.min(availableWidth / imgWidth, availableHeight / imgHeight);
                float drawWidth = imgWidth * scale;
                float drawHeight = imgHeight * scale;

                // Centre the image on the page
                float x = (pageSize.getWidth() - drawWidth) / 2;
                float y = (pageSize.getHeight() - drawHeight) / 2;

                try (PDPageContentStream cs = new PDPageContentStream(document, page)) {
                    cs.drawImage(pdImage, x, y, drawWidth, drawHeight);
                }
            }

            document.save(out);
            return out.toByteArray();
        }
    }

    private void validateImageType(MultipartFile file) {
        String contentType = file.getContentType();
        if (contentType == null || !SUPPORTED_TYPES.contains(contentType.toLowerCase())) {
            throw new IllegalArgumentException(
                    "Unsupported image format: " + file.getOriginalFilename()
                    + ". Supported: JPG, PNG, BMP, WEBP, GIF, TIFF.");
        }
    }
}
