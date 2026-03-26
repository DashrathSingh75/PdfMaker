import { useState } from 'react';
import axios from 'axios';
import FileDropzone from '../components/FileDropzone';

const API = 'http://localhost:8080/api/photo-to-pdf';

export default function PhotoToPdf() {
  const [files, setFiles] = useState([]);
  const [status, setStatus] = useState(null); // { type, message }
  const [loading, setLoading] = useState(false);

  const handleConvert = async () => {
    if (files.length === 0) {
      setStatus({ type: 'error', message: 'Please add at least one image.' });
      return;
    }

    const formData = new FormData();
    files.forEach((f) => formData.append('files', f));

    setLoading(true);
    setStatus({ type: 'loading', message: 'Converting images to PDF…' });

    try {
      const res = await axios.post(API, formData, {
        responseType: 'blob',
      });

      // Trigger browser download
      const url = window.URL.createObjectURL(new Blob([res.data]));
      const a = document.createElement('a');
      a.href = url;
      a.download = 'images.pdf';
      a.click();
      window.URL.revokeObjectURL(url);

      setStatus({ type: 'success', message: 'PDF downloaded successfully!' });
    } catch (err) {
      const msg =
        err.response?.data?.message ||
        err.message ||
        'Conversion failed.';
      setStatus({ type: 'error', message: msg });
    } finally {
      setLoading(false);
    }
  };

  return (
    <main className="page">
      <div className="page-header">
        <h1>Photo to PDF</h1>
        <p>Upload images and get a perfectly formatted PDF — one image per page.</p>
      </div>

      <div className="card">
        <FileDropzone
          accept="image/*"
          files={files}
          onChange={setFiles}
          icon="🖼️"
          label="Drop images here or click to browse"
          subtitle="Supports JPG, PNG, WEBP, BMP, GIF, TIFF"
        />

        <button
          className="btn btn-primary btn-block"
          disabled={loading || files.length === 0}
          onClick={handleConvert}
          id="convert-photo-btn"
        >
          {loading ? (
            <>
              <span className="spinner" /> Converting…
            </>
          ) : (
            '🔄 Convert to PDF'
          )}
        </button>

        {status && (
          <div className={`status-bar ${status.type}`}>
            {status.type === 'loading' && <span className="spinner" />}
            {status.type === 'success' && '✓'}
            {status.type === 'error' && '✕'}
            {status.message}
          </div>
        )}
      </div>
    </main>
  );
}
