package com.pdfmaker.controller;

import com.pdfmaker.service.TextToPdfService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api")
public class TextToPdfController {

    private final TextToPdfService service;

    public TextToPdfController(TextToPdfService service) {
        this.service = service;
    }

    /**
     * POST /api/text-to-pdf
     * Accept a raw text string OR a .txt file and return a PDF.
     * Send text in the "text" field, or a file in the "file" field.
     */
    @PostMapping("/text-to-pdf")
    public ResponseEntity<byte[]> convertTextToPdf(
            @RequestParam(value = "text", required = false) String text,
            @RequestParam(value = "file", required = false) MultipartFile file) throws IOException {

        byte[] pdf;
        if (file != null && !file.isEmpty()) {
            pdf = service.convertFileToPdf(file);
        } else if (text != null && !text.isBlank()) {
            pdf = service.convertTextToPdf(text);
        } else {
            throw new IllegalArgumentException("Provide either a 'text' field or a 'file' upload.");
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=document.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}
