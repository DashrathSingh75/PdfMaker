import { Link } from 'react-router-dom';

const features = [
  {
    to: '/photo-to-pdf',
    icon: '🖼️',
    title: 'Photo to PDF',
    desc: 'Convert JPG, PNG, WEBP, and other images into a polished PDF — one image per page, auto-scaled.',
    cta: 'Convert images',
  },
  {
    to: '/text-to-pdf',
    icon: '📝',
    title: 'Text to PDF',
    desc: 'Turn raw text or .txt files into a cleanly formatted PDF with word-wrap and pagination.',
    cta: 'Create PDF',
  },
  {
    to: '/merge-pdfs',
    icon: '📑',
    title: 'Merge PDFs',
    desc: 'Combine multiple PDF documents into a single file while preserving page order and layout.',
    cta: 'Merge files',
  },
  {
    to: '/photo-resizer',
    icon: '📐',
    title: 'Photo Resizer',
    desc: 'Resize images to exact dimensions or a percentage scale — with aspect-ratio control.',
    cta: 'Resize images',
  },
];

export default function Home() {
  return (
    <main className="page">
      <div className="page-header">
        <h1>All-in-one PDF & Image Toolkit</h1>
        <p>
          Fast, private, browser-based tools for converting, merging, and
          resizing — powered by a Spring Boot engine.
        </p>
      </div>

      <div className="features-grid">
        {features.map((f) => (
          <Link to={f.to} className="feature-card" key={f.to}>
            <span className="feature-card-icon">{f.icon}</span>
            <span className="feature-card-title">{f.title}</span>
            <span className="feature-card-desc">{f.desc}</span>
            <span className="feature-card-arrow">{f.cta} →</span>
          </Link>
        ))}
      </div>
    </main>
  );
}
