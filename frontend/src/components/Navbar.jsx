import { NavLink } from 'react-router-dom';

const links = [
  { to: '/photo-to-pdf',  label: 'Photo → PDF' },
  { to: '/text-to-pdf',   label: 'Text → PDF' },
  { to: '/merge-pdfs',    label: 'Merge PDFs' },
  { to: '/photo-resizer', label: 'Resize' },
];

export default function Navbar() {
  return (
    <nav className="navbar">
      <div className="navbar-inner">
        <NavLink to="/" className="navbar-brand">
          <span className="brand-icon">◈</span> PDF Maker
        </NavLink>

        <ul className="navbar-links">
          {links.map((l) => (
            <li key={l.to}>
              <NavLink
                to={l.to}
                className={({ isActive }) => (isActive ? 'active' : '')}
              >
                {l.label}
              </NavLink>
            </li>
          ))}
        </ul>
      </div>
    </nav>
  );
}
