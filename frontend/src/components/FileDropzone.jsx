import { useRef, useState, useCallback } from 'react';

/**
 * Reusable drag-and-drop file upload component.
 *
 * Props:
 *   accept    – e.g. "image/*" or ".pdf"
 *   multiple  – allow multi-file select (default true)
 *   files     – controlled file list
 *   onChange  – callback(newFileList)
 *   label     – dropzone headline
 *   subtitle  – dropzone helper text
 *   icon      – emoji/icon to display
 */
export default function FileDropzone({
  accept = '*',
  multiple = true,
  files = [],
  onChange,
  label = 'Drop files here or click to browse',
  subtitle = '',
  icon = '📁',
}) {
  const inputRef = useRef(null);
  const [dragOver, setDragOver] = useState(false);

  const handleFiles = useCallback(
    (incoming) => {
      const list = multiple ? [...files, ...incoming] : [...incoming];
      onChange(list);
    },
    [files, multiple, onChange]
  );

  const onDrop = (e) => {
    e.preventDefault();
    setDragOver(false);
    if (e.dataTransfer.files.length) handleFiles([...e.dataTransfer.files]);
  };

  const onInputChange = (e) => {
    if (e.target.files.length) handleFiles([...e.target.files]);
    e.target.value = ''; // allow re-selecting the same file
  };

  const removeFile = (index) => {
    onChange(files.filter((_, i) => i !== index));
  };

  const formatSize = (bytes) => {
    if (bytes < 1024) return bytes + ' B';
    if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(1) + ' KB';
    return (bytes / (1024 * 1024)).toFixed(1) + ' MB';
  };

  return (
    <div>
      <div
        className={`dropzone ${dragOver ? 'drag-over' : ''}`}
        onClick={() => inputRef.current?.click()}
        onDragOver={(e) => { e.preventDefault(); setDragOver(true); }}
        onDragLeave={() => setDragOver(false)}
        onDrop={onDrop}
      >
        <span className="dropzone-icon">{icon}</span>
        <div className="dropzone-title">{label}</div>
        {subtitle && <div className="dropzone-subtitle">{subtitle}</div>}

        <input
          ref={inputRef}
          type="file"
          accept={accept}
          multiple={multiple}
          style={{ display: 'none' }}
          onChange={onInputChange}
        />
      </div>

      {files.length > 0 && (
        <div className="file-list">
          {files.map((f, i) => (
            <div className="file-item" key={i}>
              <span className="file-item-name">{f.name}</span>
              <span className="file-item-size">{formatSize(f.size)}</span>
              <button
                className="file-item-remove"
                onClick={() => removeFile(i)}
                title="Remove"
              >
                ×
              </button>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
