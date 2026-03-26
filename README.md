# PDF Maker – Full-Stack Java + React Application

A production-ready application for image-to-PDF conversion, text-to-PDF formatting, file merging, and high-performance image resizing.

## Features
1. **Photo to PDF**: Convert images (JPG, PNG, WEBP, etc.) to a multi-page PDF.
2. **Text to PDF**: Convert raw text or `.txt` files to a formatted document with line-wrapping.
3. **Merge PDFs**: Combine multiple PDF files into one.
4. **Photo Resizer**: Resize images by pixels or percentage with aspect-ratio preservation.

## Project Structure
- `/backend`: Spring Boot 3.2 (Maven)
- `/frontend`: React (Vite + Axios + CSS Glassmorphism)

## Prerequisites
- **Java 17+** (Checked: Java 24 is available on this machine)
- **Node.js & npm** (Checked: Available)
- **Maven** (Recommended) or use the included Maven Wrapper

## Getting Started

### 1. Start the Backend
```bash
cd backend
mvn spring-boot:run
```
*The server will start on `http://localhost:8080`.*

### 2. Start the Frontend
```bash
cd frontend
npm install
npm run dev
```
*The UI will be available at `http://localhost:5173`.*

## Backend API Documentation

### Photo to PDF
`POST /api/photo-to-pdf`
- **Params**: `files` (MultipartFile[])
- **Returns**: `application/pdf`

### Text to PDF
`POST /api/text-to-pdf`
- **Params**: `text` (String) OR `file` (MultipartFile)
- **Returns**: `application/pdf`

### Merge PDFs
`POST /api/merge-pdfs`
- **Params**: `files` (MultipartFile[])
- **Returns**: `application/pdf`

### Photo Resizer
`POST /api/resize-images`
- **Params**: `files`, `mode` ("dimensions"|"scale"), `width`, `height`, `scale`, `keepAspect`, `format`
- **Returns**: `image/*` or `application/zip`
