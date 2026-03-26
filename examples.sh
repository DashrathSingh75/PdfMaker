### Photo to PDF
curl -X POST -F "files=@image1.jpg" -F "files=@image2.png" http://localhost:8080/api/photo-to-pdf --output result.pdf

### Text to PDF
curl -X POST -F "text=Hello World! This is a test PDF." http://localhost:8080/api/text-to-pdf --output doc.pdf

### Merge PDFs
curl -X POST -F "files=@file1.pdf" -F "files=@file2.pdf" http://localhost:8080/api/merge-pdfs --output merged.pdf

### Photo Resizer (By Dimensions)
curl -X POST -F "files=@photo.jpg" "http://localhost:8080/api/resize-images?width=800&height=600&keepAspect=true" --output resized.jpg

### Photo Resizer (By Scale)
curl -X POST -F "files=@photo.jpg" "http://localhost:8080/api/resize-images?mode=scale&scale=0.5" --output half_size.jpg
