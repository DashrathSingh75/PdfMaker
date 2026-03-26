import { useState } from 'react';
import axios from 'axios';
import FileDropzone from '../components/FileDropzone';

const API = 'http://localhost:8080/api/text-to-pdf';

export default function TextToPdf() {
  const [mode, setMode] = useState('text');  // 'text' or 'file'
  const [text, setText] = useState('');
  const [files, setFiles] = useState([]);
  const [status, setStatus] = useState(null);
  const [loading, setLoading] = useState(false);

  const handleConvert = async () => {
    const formData = new FormData();

    if (mode === 'file') {
      if (files.length === 0) {
        setStatus({ type: 'error', message: 'Please upload a text file.' });
        return;
      }
      formData.append('file', files[0]);
    } else {
      if (!text.trim()) {
        setStatus({ type: 'error', message: 'Please enter some text.' });
        return;
      }
      formData.append('text', text);
    }

    setLoading(true);
    setStatus({ type: 'loading', message: 'Generating PDF…' });

    try {
      const res = await axios.post(API, formData, { responseType: 'blob' });

      const url = window.URL.createObjectURL(new Blob([res.data]));
      const a = document.createElement('a');
      a.href = url;
      a.download = 'document.pdf';
      a.click();
      window.URL.revokeObjectURL(url);

      setStatus({ type: 'success', message: 'PDF downloaded successfully!' });
    } catch (err) {
      const msg = err.response?.data?.message || err.message || 'Conversion failed.';
      setStatus({ type: 'error', message: msg });
    } finally {
      setLoading(false);
    }
  };

  return (
    <main className="page">
      <div className="page-header">
        <h1>Text to PDF</h1>
        <p>Paste text or upload a .txt file to create a formatted PDF document.</p>
      </div>

      <div className="card">
        {/* Mode tabs */}
        <div className="tab-group">
          <button
            className={`tab ${mode === 'text' ? 'active' : ''}`}
            onClick={() => setMode('text')}
          >
            ✏️ Type / Paste Text
          </button>
          <button
            className={`tab ${mode === 'file' ? 'active' : ''}`}
            onClick={() => setMode('file')}
          >
            📄 Upload .txt File
          </button>
        </div>

        {mode === 'text' ? (
          <div className="form-group">
            <label htmlFor="text-input">Your Text</label>
            <textarea
              id="text-input"
              placeholder="Start typing or paste your text here…"
              value={text}
              onChange={(e) => setText(e.target.value)}
            />
          </div>
        ) : (
          <div style={{ marginTop: '1.25rem' }}>
            <FileDropzone
              accept=".txt,text/plain"
              multiple={false}
              files={files}
              onChange={setFiles}
              icon="📄"
              label="Drop a .txt file here"
              subtitle="Plain-text files only"
            />
          </div>
        )}

        <button
          className="btn btn-primary btn-block"
          disabled={loading}
          onClick={handleConvert}
          id="convert-text-btn"
        >
          {loading ? (
            <>
              <span className="spinner" /> Generating…
            </>
          ) : (
            '📄 Generate PDF'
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
