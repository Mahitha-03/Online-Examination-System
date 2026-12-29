
import {
  BrowserRouter,
  Routes,
  Route,
  Link,
  Navigate,
  useNavigate
} from "react-router-dom";

import { useState } from "react";

import Register from "./pages/Register";
import Login from "./pages/Login";
import Exams from "./pages/Exam";
import Questions from "./pages/Questions";
import MyResults from "./pages/MyResults";
import AdminDashboard from "./pages/AdminDashboard";
import Home from "./pages/Home";

import "./App.css";

function AppContent() {
  const [loggedInUser, setLoggedInUser] = useState(() => {
    try {
      const savedUser = localStorage.getItem("loggedInUser");
      return savedUser ? JSON.parse(savedUser) : null;
    } catch {
      return null;
    }
  });

  const navigate = useNavigate();

  const handleLogin = (userData) => {
    setLoggedInUser(userData);
  };

  const handleLogout = () => {
    localStorage.removeItem("loggedInUser");
    setLoggedInUser(null);
    navigate("/login");
  };

  const isAdmin =
    loggedInUser?.role?.trim().toUpperCase() === "ADMIN";
  const dashboardPath = isAdmin ? "/admin" : "/exams";

  return (
    <div className="app">
      <nav className="navbar">
        <h2>Online Examination System</h2>

        <div className="nav-links">
          {!loggedInUser ? (
            <Link to="/">Home</Link>
          ) : (
            <>
              <span>
                Welcome, {loggedInUser.name}
              </span>

              <Link to="/exams">Exams</Link>

              {isAdmin ? (
                <Link to="/admin">Admin Dashboard</Link>
              ) : (
                <Link to="/my-results">My Results</Link>
              )}

              <button
                type="button"
                onClick={handleLogout}
              >
                Logout
              </button>
            </>
          )}
        </div>
      </nav>

      <Routes>
        <Route
          path="/"
          element={
            loggedInUser ? <Navigate to={dashboardPath} replace /> : <Home />
          }
        />

        <Route
          path="/register"
          element={<Navigate to="/student/register" replace />}
        />

        <Route
          path="/login"
          element={<Navigate to="/student/login" replace />}
        />

        <Route
          path="/student/register"
          element={
            loggedInUser ? (
              <Navigate to={dashboardPath} replace />
            ) : (
              <Register role="STUDENT" />
            )
          }
        />

        <Route
          path="/student/login"
          element={
            loggedInUser ? (
              <Navigate to={dashboardPath} replace />
            ) : (
              <Login onLogin={handleLogin} role="STUDENT" />
            )
          }
        />

        <Route
          path="/admin/register"
          element={
            loggedInUser ? (
              <Navigate to={dashboardPath} replace />
            ) : (
              <Register role="ADMIN" />
            )
          }
        />

        <Route
          path="/admin/login"
          element={
            loggedInUser ? (
              <Navigate to={dashboardPath} replace />
            ) : (
              <Login onLogin={handleLogin} role="ADMIN" />
            )
          }
        />

        <Route
          path="/exams"
          element={
            loggedInUser ? (
              <Exams />
            ) : (
              <Navigate to="/login" replace />
            )
          }
        />

        <Route
          path="/my-results"
          element={
            loggedInUser && !isAdmin ? (
              <MyResults />
            ) : (
              <Navigate to="/exams" replace />
            )
          }
        />

        <Route
          path="/exam"
          element={
            loggedInUser && !isAdmin ? (
              <Questions />
            ) : (
              <Navigate to="/exams" replace />
            )
          }
        />

        <Route
          path="/admin"
          element={
            isAdmin ? (
              <AdminDashboard />
            ) : (
              <Navigate to="/exams" replace />
            )
          }
        />

        <Route
          path="*"
          element={
            <div>
              <h2>404 - Page Not Found</h2>
              <Link to="/">Go to Home</Link>
            </div>
          }
        />
      </Routes>
    </div>
  );
}

function App() {
  return (
    <BrowserRouter>
      <AppContent />
    </BrowserRouter>
  );
}

export default App;
