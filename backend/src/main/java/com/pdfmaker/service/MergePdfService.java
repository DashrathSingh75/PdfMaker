package com.pdfmaker.service;

import org.apache.pdfbox.io.RandomAccessReadBuffer;
import org.apache.pdfbox.multipdf.PDFMergerUtility;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

/**
 * Merges multiple PDF files into a single output PDF,
 * preserving the original page order and content.
 */
@Service
public class MergePdfService {

    /**
     * Merge two or more PDF files into one.
     *
     * @param files the PDF files to merge (order is preserved)
     * @return merged PDF bytes
     */
    public byte[] mergePdfs(List<MultipartFile> files) throws IOException {
        if (files == null || files.size() < 2) {
            throw new IllegalArgumentException("At least two PDF files are required for merging.");
        }

        PDFMergerUtility merger = new PDFMergerUtility();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        merger.setDestinationStream(out);

        for (MultipartFile file : files) {
            validatePdf(file);
            merger.addSource(new RandomAccessReadBuffer(file.getInputStream()));
        }

        merger.mergeDocuments(null);
        return out.toByteArray();
    }

    private void validatePdf(MultipartFile file) {
        String contentType = file.getContentType();
        String name = file.getOriginalFilename();

        // Accept application/pdf or files ending in .pdf
        boolean isPdf = "application/pdf".equalsIgnoreCase(contentType)
                || (name != null && name.toLowerCase().endsWith(".pdf"));

        if (!isPdf) {
            throw new IllegalArgumentException(
                    "File is not a valid PDF: " + name);
        }
    }
}
