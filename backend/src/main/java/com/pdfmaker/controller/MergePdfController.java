package com.pdfmaker.controller;

import com.pdfmaker.service.MergePdfService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api")
public class MergePdfController {

    private final MergePdfService service;

    public MergePdfController(MergePdfService service) {
        this.service = service;
    }

    /**
     * POST /api/merge-pdfs
     * Accepts two or more PDF files and merges them into one.
     */
    @PostMapping("/merge-pdfs")
    public ResponseEntity<byte[]> mergePdfs(
            @RequestParam("files") List<MultipartFile> files) throws IOException {

        byte[] merged = service.mergePdfs(files);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=merged.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(merged);
    }
}
