package com.pdfmaker.service;

import net.coobird.thumbnailator.Thumbnails;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Resizes one or more images to a target resolution or percentage scale.
 * If a single image is provided, the resized image bytes are returned directly.
 * For multiple images, a ZIP archive is returned containing all resized images.
 */
@Service
public class PhotoResizerService {

    private static final Set<String> SUPPORTED_TYPES = Set.of(
            "image/jpeg", "image/png", "image/bmp", "image/webp", "image/gif"
    );

    /**
     * Resize images by absolute pixel dimensions.
     *
     * @param files       images to resize
     * @param width       target width in pixels
     * @param height      target height in pixels
     * @param keepAspect  if true, scale uniformly; dimensions become maximums
     * @param outputFormat output format (jpg, png, etc.) – null = keep original
     */
    public byte[] resizeByDimensions(List<MultipartFile> files,
                                     int width, int height,
                                     boolean keepAspect,
                                     String outputFormat) throws IOException {
        validateDimensions(width, height);
        validateFiles(files);

        if (files.size() == 1) {
            return resizeSingle(files.get(0), width, height, keepAspect, outputFormat);
        }
        return resizeMultiple(files, width, height, keepAspect, outputFormat);
    }

    /**
     * Resize images by a percentage scale factor (e.g. 0.50 = 50 %).
     */
    public byte[] resizeByScale(List<MultipartFile> files,
                                double scale,
                                boolean keepAspect,
                                String outputFormat) throws IOException {
        if (scale <= 0 || scale > 10) {
            throw new IllegalArgumentException("Scale must be between 0 (exclusive) and 10.");
        }
        validateFiles(files);

        if (files.size() == 1) {
            return resizeSingleByScale(files.get(0), scale, outputFormat);
        }
        return resizeMultipleByScale(files, scale, outputFormat);
    }

    // --------- Single-image helpers ---------

    private byte[] resizeSingle(MultipartFile file, int w, int h,
                                boolean keepAspect, String format) throws IOException {
        format = resolveFormat(file, format);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        var builder = Thumbnails.of(file.getInputStream()).size(w, h);
        if (!keepAspect) builder.keepAspectRatio(false);
        builder.outputFormat(format).toOutputStream(out);

        return out.toByteArray();
    }

    private byte[] resizeSingleByScale(MultipartFile file, double scale,
                                       String format) throws IOException {
        format = resolveFormat(file, format);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        Thumbnails.of(file.getInputStream())
                  .scale(scale)
                  .outputFormat(format)
                  .toOutputStream(out);

        return out.toByteArray();
    }

    // --------- Multi-image → ZIP ---------

    private byte[] resizeMultiple(List<MultipartFile> files, int w, int h,
                                  boolean keepAspect, String format) throws IOException {
        ByteArrayOutputStream zipOut = new ByteArrayOutputStream();
        try (ZipOutputStream zos = new ZipOutputStream(zipOut)) {
            int index = 0;
            for (MultipartFile file : files) {
                String fmt = resolveFormat(file, format);
                ByteArrayOutputStream imgOut = new ByteArrayOutputStream();

                var builder = Thumbnails.of(file.getInputStream()).size(w, h);
                if (!keepAspect) builder.keepAspectRatio(false);
                builder.outputFormat(fmt).toOutputStream(imgOut);

                zos.putNextEntry(new ZipEntry("resized_" + (++index) + "." + fmt));
                zos.write(imgOut.toByteArray());
                zos.closeEntry();
            }
        }
        return zipOut.toByteArray();
    }

    private byte[] resizeMultipleByScale(List<MultipartFile> files, double scale,
                                         String format) throws IOException {
        ByteArrayOutputStream zipOut = new ByteArrayOutputStream();
        try (ZipOutputStream zos = new ZipOutputStream(zipOut)) {
            int index = 0;
            for (MultipartFile file : files) {
                String fmt = resolveFormat(file, format);
                ByteArrayOutputStream imgOut = new ByteArrayOutputStream();

                Thumbnails.of(file.getInputStream())
                          .scale(scale)
                          .outputFormat(fmt)
                          .toOutputStream(imgOut);

                zos.putNextEntry(new ZipEntry("resized_" + (++index) + "." + fmt));
                zos.write(imgOut.toByteArray());
                zos.closeEntry();
            }
        }
        return zipOut.toByteArray();
    }

    // --------- Validation / utility ---------

    private void validateFiles(List<MultipartFile> files) {
        if (files == null || files.isEmpty()) {
            throw new IllegalArgumentException("At least one image file is required.");
        }
        for (MultipartFile f : files) {
            String ct = f.getContentType();
            if (ct == null || !SUPPORTED_TYPES.contains(ct.toLowerCase())) {
                throw new IllegalArgumentException(
                        "Unsupported image format: " + f.getOriginalFilename());
            }
        }
    }

    private void validateDimensions(int width, int height) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Width and height must be positive integers.");
        }
        if (width > 10000 || height > 10000) {
            throw new IllegalArgumentException("Maximum supported dimension is 10 000 px.");
        }
    }

    /**
     * If no output format was requested, derive it from the file's content-type.
     */
    private String resolveFormat(MultipartFile file, String requested) {
        if (requested != null && !requested.isBlank()) {
            return requested.toLowerCase().replace("jpeg", "jpg");
        }
        String ct = file.getContentType();
        if (ct == null) return "jpg";
        return switch (ct.toLowerCase()) {
            case "image/png"  -> "png";
            case "image/bmp"  -> "bmp";
            case "image/webp" -> "png"; // WEBP output not widely supported; fall back to PNG
            case "image/gif"  -> "gif";
            default           -> "jpg";
        };
    }
}
