// src/App.jsx
import React from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
import Login from './components/Login';
import Register from './components/Register';
import Home from './components/Home';
import FranchiseDetail from './components/FranchiseDetail';
import Profile from './components/Profile';
import UserDashboard from './components/UserDashboard';
import VendorDashboard from './components/VendorDashboard';
import MyFavorites from './components/MyFavorites';
import NotificationBell from './components/NotificationBell';
import './App.css';

const ProtectedRoute = ({ children, allowedRoles }) => {
  const { isAuthenticated, user } = useAuth();

  if (!isAuthenticated) {
    return <Navigate to="/login" />;
  }

  if (allowedRoles && user && !allowedRoles.includes(user.role)) {
    return <Navigate to="/" />;
  }

  return children;
};

const AppContent = () => {
  const { isAuthenticated, user, logout } = useAuth();

  return (
    <div className="app">
      <nav className="navbar">
        <div className="navbar-container">
          <a href="/" className="navbar-logo">
            Franchise Marketplace
          </a>
          <ul className="nav-menu">
            <li>
              <a href="/" className="nav-link">
                Home
              </a>
            </li>
            {isAuthenticated ? (
              <>
                {user?.role === 'ROLE_VENDOR' ? (
                  <>
                    <li>
                      <a href="/franchise/new" className="nav-link">
                        Add Franchise
                      </a>
                    </li>
                    <li>
                      <a href="/dashboard/vendor" className="nav-link">
                        Dashboard
                      </a>
                    </li>
                  </>
                ) : (
                  <>
                    <li>
                      <a href="/favorites" className="nav-link">
                        My Favorites
                      </a>
                    </li>
                    <li>
                      <a href="/dashboard/applications" className="nav-link">
                        My Applications
                      </a>
                    </li>
                  </>
                )}
                <li>
                  <NotificationBell />
                </li>
                <li>
                  <a href="/profile" className="nav-link">
                    {user?.name}
                  </a>
                </li>
                <li>
                  <button onClick={logout} className="nav-link logout-btn">
                    Logout
                  </button>
                </li>
              </>
            ) : (
              <>
                <li>
                  <a href="/login" className="nav-link">
                    Login
                  </a>
                </li>
                <li>
                  <a href="/register" className="nav-link btn-register">
                    Register
                  </a>
                </li>
              </>
            )}
          </ul>
        </div>
      </nav>

      <main>
        <Routes>
          <Route path="/" element={<Home />} />
          <Route path="/login" element={<Login />} />
          <Route path="/register" element={<Register />} />
          <Route path="/franchise/:id" element={<FranchiseDetail />} />
          <Route
            path="/profile"
            element={
              <ProtectedRoute>
                <Profile />
              </ProtectedRoute>
            }
          />
          <Route
            path="/dashboard/applications"
            element={
              <ProtectedRoute allowedRoles={['ROLE_USER']}>
                <UserDashboard />
              </ProtectedRoute>
            }
          />
          <Route
            path="/dashboard/vendor"
            element={
              <ProtectedRoute allowedRoles={['ROLE_VENDOR']}>
                <VendorDashboard />
              </ProtectedRoute>
            }
          />
          <Route
            path="/favorites"
            element={
              <ProtectedRoute allowedRoles={['ROLE_USER']}>
                <MyFavorites />
              </ProtectedRoute>
            }
          />
          <Route
            path="/franchise/new"
            element={
              <ProtectedRoute allowedRoles={['ROLE_VENDOR']}>
                <VendorDashboard initialShowCreateForm />
              </ProtectedRoute>
            }
          />
        </Routes>
      </main>

      <footer className="footer">
        <p>&copy; 2026 Franchise Marketplace Platform. All rights reserved.</p>
      </footer>
    </div>
  );
};

function App() {
  return (
    <Router>
      <AuthProvider>
        <AppContent />
      </AuthProvider>
    </Router>
  );
}

export default App;
