import React from 'react';
import { Routes, Route, Navigate, Link } from 'react-router-dom';
import { useSelector, useDispatch } from 'react-redux';
import { logout } from './store/slices/authSlice';
import AuthPage from './pages/AuthPage';
import StudentDashboard from './pages/StudentDashboard';
import TestRunnerPage from './pages/TestRunnerPage';
import AdminDashboard from './pages/AdminDashboard';
import TestEditorPage from './pages/TestEditorPage';

export default function App() {
  const { user, token } = useSelector((state) => state.auth);
  const dispatch = useDispatch();
  const isAdmin = user?.role === 'ROLE_ADMIN';

  return (
    <>
      <nav className="navbar">
        <Link to="/">Платформа тестирования</Link>
        {token && (
          <div className="nav-right">
            <span>{user?.username} ({isAdmin ? 'Администратор' : 'Студент'})</span>
            <button className="btn btn-secondary btn-sm" onClick={() => dispatch(logout())}>Выйти</button>
          </div>
        )}
      </nav>
      <div className="container">
        <Routes>
          <Route path="/auth" element={!token ? <AuthPage /> : <Navigate to="/" />} />
          <Route path="/" element={!token ? <Navigate to="/auth" /> : isAdmin ? <AdminDashboard /> : <StudentDashboard />} />
          <Route path="/test/run" element={token ? <TestRunnerPage /> : <Navigate to="/auth" />} />
          <Route path="/admin/tests/:testId" element={token && isAdmin ? <TestEditorPage /> : <Navigate to="/" />} />
          <Route path="*" element={<Navigate to="/" />} />
        </Routes>
      </div>
    </>
  );
}
