import { useState } from 'react';
import axios from 'axios';
import FileDropzone from '../components/FileDropzone';

const API = 'http://localhost:8080/api/resize-images';

export default function PhotoResizer() {
  const [files, setFiles] = useState([]);
  const [mode, setMode] = useState('dimensions'); // 'dimensions' | 'scale'
  const [width, setWidth] = useState('800');
  const [height, setHeight] = useState('600');
  const [scale, setScale] = useState('50');
  const [keepAspect, setKeepAspect] = useState(true);
  const [format, setFormat] = useState('');
  const [status, setStatus] = useState(null);
  const [loading, setLoading] = useState(false);

  const handleResize = async () => {
    if (files.length === 0) {
      setStatus({ type: 'error', message: 'Please add at least one image.' });
      return;
    }

    const formData = new FormData();
    files.forEach((f) => formData.append('files', f));

    const params = new URLSearchParams();
    params.set('mode', mode);
    params.set('keepAspect', keepAspect);
    if (format) params.set('format', format);

    if (mode === 'dimensions') {
      const w = parseInt(width, 10);
      const h = parseInt(height, 10);
      if (!w || !h || w <= 0 || h <= 0) {
        setStatus({ type: 'error', message: 'Width and height must be positive numbers.' });
        return;
      }
      params.set('width', w);
      params.set('height', h);
    } else {
      const s = parseFloat(scale);
      if (!s || s <= 0) {
        setStatus({ type: 'error', message: 'Scale must be a positive number.' });
        return;
      }
      // API expects a 0–10 decimal (e.g. 0.50 = 50 %)
      params.set('scale', s / 100);
    }

    setLoading(true);
    setStatus({ type: 'loading', message: 'Resizing images…' });

    try {
      const res = await axios.post(`${API}?${params.toString()}`, formData, {
        responseType: 'blob',
      });

      const isZip = files.length > 1;
      const filename = isZip ? 'resized_images.zip' : `resized_image.${format || 'jpg'}`;

      const url = window.URL.createObjectURL(new Blob([res.data]));
      const a = document.createElement('a');
      a.href = url;
      a.download = filename;
      a.click();
      window.URL.revokeObjectURL(url);

      setStatus({ type: 'success', message: 'Resized image(s) downloaded!' });
    } catch (err) {
      const msg = err.response?.data?.message || err.message || 'Resize failed.';
      setStatus({ type: 'error', message: msg });
    } finally {
      setLoading(false);
    }
  };

  return (
    <main className="page">
      <div className="page-header">
        <h1>Photo Resizer</h1>
        <p>Resize images to exact dimensions or by percentage — with aspect-ratio control.</p>
      </div>

      <div className="card">
        <FileDropzone
          accept="image/*"
          files={files}
          onChange={setFiles}
          icon="📐"
          label="Drop images here or click to browse"
          subtitle="Supports JPG, PNG, WEBP, BMP, GIF"
        />

        {/* Mode tabs */}
        <div className="tab-group">
          <button
            className={`tab ${mode === 'dimensions' ? 'active' : ''}`}
            onClick={() => setMode('dimensions')}
          >
            📏 By Dimensions
          </button>
          <button
            className={`tab ${mode === 'scale' ? 'active' : ''}`}
            onClick={() => setMode('scale')}
          >
            🔢 By Percentage
          </button>
        </div>

        {mode === 'dimensions' ? (
          <div className="form-row">
            <div className="form-group">
              <label htmlFor="resize-width">Width (px)</label>
              <input
                id="resize-width"
                type="number"
                min="1"
                max="10000"
                value={width}
                onChange={(e) => setWidth(e.target.value)}
              />
            </div>
            <div className="form-group">
              <label htmlFor="resize-height">Height (px)</label>
              <input
                id="resize-height"
                type="number"
                min="1"
                max="10000"
                value={height}
                onChange={(e) => setHeight(e.target.value)}
              />
            </div>
          </div>
        ) : (
          <div className="form-group">
            <label htmlFor="resize-scale">Scale (%)</label>
            <input
              id="resize-scale"
              type="number"
              min="1"
              max="1000"
              value={scale}
              onChange={(e) => setScale(e.target.value)}
            />
          </div>
        )}

        <div className="form-row">
          <div className="form-group">
            <label htmlFor="resize-format">Output Format</label>
            <select
              id="resize-format"
              value={format}
              onChange={(e) => setFormat(e.target.value)}
            >
              <option value="">Same as original</option>
              <option value="jpg">JPG</option>
              <option value="png">PNG</option>
              <option value="bmp">BMP</option>
              <option value="gif">GIF</option>
            </select>
          </div>
        </div>

        <div className="toggle-group">
          <button
            className={`toggle ${keepAspect ? 'active' : ''}`}
            onClick={() => setKeepAspect(!keepAspect)}
            type="button"
            aria-label="Toggle aspect ratio"
          />
          <span className="toggle-label">Maintain aspect ratio</span>
        </div>

        <button
          className="btn btn-primary btn-block"
          disabled={loading || files.length === 0}
          onClick={handleResize}
          id="resize-btn"
        >
          {loading ? (
            <>
              <span className="spinner" /> Resizing…
            </>
          ) : (
            '✂️ Resize Images'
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
