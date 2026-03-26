import { useState } from 'react';
import axios from 'axios';
import FileDropzone from '../components/FileDropzone';

const API = 'http://localhost:8080/api/merge-pdfs';

export default function MergePdfs() {
  const [files, setFiles] = useState([]);
  const [status, setStatus] = useState(null);
  const [loading, setLoading] = useState(false);

  const handleMerge = async () => {
    if (files.length < 2) {
      setStatus({ type: 'error', message: 'At least two PDF files are needed.' });
      return;
    }

    const formData = new FormData();
    files.forEach((f) => formData.append('files', f));

    setLoading(true);
    setStatus({ type: 'loading', message: 'Merging PDFs…' });

    try {
      const res = await axios.post(API, formData, { responseType: 'blob' });

      const url = window.URL.createObjectURL(new Blob([res.data]));
      const a = document.createElement('a');
      a.href = url;
      a.download = 'merged.pdf';
      a.click();
      window.URL.revokeObjectURL(url);

      setStatus({ type: 'success', message: 'Merged PDF downloaded!' });
    } catch (err) {
      const msg = err.response?.data?.message || err.message || 'Merge failed.';
      setStatus({ type: 'error', message: msg });
    } finally {
      setLoading(false);
    }
  };

  return (
    <main className="page">
      <div className="page-header">
        <h1>Merge PDFs</h1>
        <p>Combine multiple PDF files into one document, in the order you choose.</p>
      </div>

      <div className="card">
        <FileDropzone
          accept=".pdf,application/pdf"
          files={files}
          onChange={setFiles}
          icon="📑"
          label="Drop PDF files here or click to browse"
          subtitle="Add at least 2 PDFs — they will be merged in listed order"
        />

        <button
          className="btn btn-primary btn-block"
          disabled={loading || files.length < 2}
          onClick={handleMerge}
          id="merge-btn"
        >
          {loading ? (
            <>
              <span className="spinner" /> Merging…
            </>
          ) : (
            '📎 Merge PDFs'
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
