package com.pdfmaker.service;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Converts plain text (raw string or .txt upload) into a formatted PDF
 * with proper font rendering, line wrapping, and automatic pagination.
 */
@Service
public class TextToPdfService {

    private static final float FONT_SIZE = 12f;
    private static final float LEADING  = 14.5f; // line height
    private static final float MARGIN   = 50f;

    /**
     * Generate a PDF from a raw text string.
     */
    public byte[] convertTextToPdf(String text) throws IOException {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Text content must not be empty.");
        }
        return renderText(text);
    }

    /**
     * Generate a PDF from an uploaded .txt file.
     */
    public byte[] convertFileToPdf(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("A text file is required.");
        }
        String text = new String(file.getBytes(), StandardCharsets.UTF_8);
        return renderText(text);
    }

    // --------- internal rendering ---------

    private byte[] renderText(String text) throws IOException {
        try (PDDocument doc = new PDDocument();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            PDType1Font font = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
            float pageWidth  = PDRectangle.A4.getWidth();
            float pageHeight = PDRectangle.A4.getHeight();
            float maxLineWidth = pageWidth - 2 * MARGIN;

            // Split the input into hard-break lines, then wrap each one
            String[] rawLines = text.split("\\r?\\n", -1);

            PDPage page = new PDPage(PDRectangle.A4);
            doc.addPage(page);
            PDPageContentStream cs = new PDPageContentStream(doc, page);
            cs.beginText();
            cs.setFont(font, FONT_SIZE);
            cs.setLeading(LEADING);
            float yPosition = pageHeight - MARGIN;
            cs.newLineAtOffset(MARGIN, yPosition);

            for (String rawLine : rawLines) {
                // Wrap the line if its pixel-width exceeds the available space
                String[] wrapped = wrapLine(rawLine, font, FONT_SIZE, maxLineWidth);

                for (String segment : wrapped) {
                    // Filter out characters NOT supported by standard WinAnsiEncoding (Helvetica)
                    // to prevent PDFBox from throwing IllegalArgumentException.
                    String safeSegment = sanitizeForPdf(segment, font);

                    // Need a new page?
                    if (yPosition - LEADING < MARGIN) {
                        cs.endText();
                        cs.close();

                        page = new PDPage(PDRectangle.A4);
                        doc.addPage(page);
                        cs = new PDPageContentStream(doc, page);
                        cs.beginText();
                        cs.setFont(font, FONT_SIZE);
                        cs.setLeading(LEADING);
                        yPosition = pageHeight - MARGIN;
                        cs.newLineAtOffset(MARGIN, yPosition);
                    }

                    cs.showText(safeSegment);
                    cs.newLine();
                    yPosition -= LEADING;
                }
            }

            cs.endText();
            cs.close();
            doc.save(out);
            return out.toByteArray();
        }
    }

    /**
     * Word-wrap a single line so it fits within maxWidth pixels.
     */
    private String[] wrapLine(String line, PDType1Font font,
                              float fontSize, float maxWidth) throws IOException {
        if (line.isEmpty()) return new String[] { "" };

        java.util.List<String> lines = new java.util.ArrayList<>();
        String[] words = line.split("(?<=\\s)"); // keep trailing spaces with the word
        StringBuilder current = new StringBuilder();

        for (String word : words) {
            String candidate = current + word;
            float width = font.getStringWidth(candidate) / 1000 * fontSize;
            if (width > maxWidth && !current.isEmpty()) {
                lines.add(current.toString());
                current = new StringBuilder(word);
            } else {
                current.append(word);
            }
        }
        if (!current.isEmpty()) {
            lines.add(current.toString());
        }
        return lines.toArray(String[]::new);
    }

    /**
     * Sanitizes text by removing/replacing characters that cannot be rendered
     * by the specified PDF font (avoiding IllegalArgumentException).
     */
    private String sanitizeForPdf(String text, PDType1Font font) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            int codePoint = text.codePointAt(i);
            if (Character.isSupplementaryCodePoint(codePoint)) {
                i++; // skip second half of surrogate pair
                sb.append("?"); // Replace emojis/etc with placeholder
            } else {
                try {
                    font.encode(String.valueOf((char) codePoint));
                    sb.append((char) codePoint);
                } catch (Exception e) {
                    sb.append("?"); // Replace unsupported chars with placeholder
                }
            }
        }
        return sb.toString();
    }
}
