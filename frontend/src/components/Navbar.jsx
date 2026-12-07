import { NavLink, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function Navbar() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <header className="navbar">
      <div className="navbar-inner">
        <NavLink to="/" className="brand">
          SkillConnect
        </NavLink>

        <nav className="nav-links">
          <NavLink to="/courses" className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}>
            Courses
          </NavLink>

          {user && (
            <NavLink
              to="/my-enrollments"
              className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}
            >
              My Enrollments
            </NavLink>
          )}

          {user?.role === 'ADMIN' && (
            <NavLink
              to="/admin/courses"
              className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}
            >
              Admin Dashboard
            </NavLink>
          )}

          {user ? (
            <>
              <div className="user-pill">
                <span>{user.name}</span>
                <span className={`role-badge ${user.role === 'ADMIN' ? 'admin' : ''}`}>
                  {user.role}
                </span>
              </div>
              <button type="button" className="btn btn-secondary btn-sm" onClick={handleLogout}>
                Logout
              </button>
            </>
          ) : (
            <>
              <NavLink to="/login" className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}>
                Login
              </NavLink>
              <NavLink to="/register" className="btn btn-primary btn-sm">
                Register
              </NavLink>
            </>
          )}
        </nav>
      </div>
    </header>
  );
}
