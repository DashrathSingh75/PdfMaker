package com.pdfmaker.controller;

import com.pdfmaker.service.PhotoToPdfService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api")
public class PhotoToPdfController {

    private final PhotoToPdfService service;

    public PhotoToPdfController(PhotoToPdfService service) {
        this.service = service;
    }

    /**
     * POST /api/photo-to-pdf
     * Accepts one or more image files and returns a PDF document.
     */
    @PostMapping("/photo-to-pdf")
    public ResponseEntity<byte[]> convertImagesToPdf(
            @RequestParam("files") List<MultipartFile> files) throws IOException {

        byte[] pdf = service.convertImagesToPdf(files);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=images.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}
