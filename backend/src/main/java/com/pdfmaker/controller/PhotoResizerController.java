package com.pdfmaker.controller;

import com.pdfmaker.service.PhotoResizerService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api")
public class PhotoResizerController {

    private final PhotoResizerService service;

    public PhotoResizerController(PhotoResizerService service) {
        this.service = service;
    }

    /**
     * POST /api/resize-images
     *
     * Query params:
     *   mode       = "dimensions" (default) | "scale"
     *   width      = target width  (required when mode=dimensions)
     *   height     = target height (required when mode=dimensions)
     *   scale      = 0.01–10.0     (required when mode=scale)
     *   keepAspect = true (default) | false
     *   format     = jpg | png | bmp  (optional – defaults to source format)
     */
    @PostMapping("/resize-images")
    public ResponseEntity<byte[]> resizeImages(
            @RequestParam("files") List<MultipartFile> files,
            @RequestParam(value = "mode", defaultValue = "dimensions") String mode,
            @RequestParam(value = "width", defaultValue = "0") int width,
            @RequestParam(value = "height", defaultValue = "0") int height,
            @RequestParam(value = "scale", defaultValue = "1.0") double scale,
            @RequestParam(value = "keepAspect", defaultValue = "true") boolean keepAspect,
            @RequestParam(value = "format", required = false) String format) throws IOException {

        byte[] result;
        boolean multiFile = files.size() > 1;

        if ("scale".equalsIgnoreCase(mode)) {
            result = service.resizeByScale(files, scale, keepAspect, format);
        } else {
            if (width <= 0 || height <= 0) {
                throw new IllegalArgumentException(
                        "width and height are required positive integers when mode=dimensions.");
            }
            result = service.resizeByDimensions(files, width, height, keepAspect, format);
        }

        // Single image → return the image directly; multiple → ZIP archive
        String filename = multiFile ? "resized_images.zip" : "resized_image." + resolveExt(format, files.get(0));
        MediaType mediaType = multiFile
                ? MediaType.parseMediaType("application/zip")
                : MediaType.APPLICATION_OCTET_STREAM;

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                .contentType(mediaType)
                .body(result);
    }

    private String resolveExt(String format, MultipartFile file) {
        if (format != null && !format.isBlank()) return format.toLowerCase();
        String ct = file.getContentType();
        if (ct == null) return "jpg";
        return switch (ct.toLowerCase()) {
            case "image/png" -> "png";
            case "image/bmp" -> "bmp";
            case "image/gif" -> "gif";
            default -> "jpg";
        };
    }
}
