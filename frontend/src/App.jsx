import { BrowserRouter, Routes, Route } from 'react-router-dom';
import Navbar from './components/Navbar';
import Home from './pages/Home';
import PhotoToPdf from './pages/PhotoToPdf';
import TextToPdf from './pages/TextToPdf';
import MergePdfs from './pages/MergePdfs';
import PhotoResizer from './pages/PhotoResizer';
import './index.css';

function App() {
  return (
    <BrowserRouter>
      {/* Animated background orbs */}
      <div className="app-bg" />
      <Navbar />
      <Routes>
        <Route path="/" element={<Home />} />
        <Route path="/photo-to-pdf" element={<PhotoToPdf />} />
        <Route path="/text-to-pdf" element={<TextToPdf />} />
        <Route path="/merge-pdfs" element={<MergePdfs />} />
        <Route path="/photo-resizer" element={<PhotoResizer />} />
      </Routes>
    </BrowserRouter>
  );
}

export default App;
