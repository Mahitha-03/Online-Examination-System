
import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import PasswordField from "./PasswordField";
import "./Auth.css";

function Login({ onLogin, role = "STUDENT" }) {
  const isAdmin = role === "ADMIN";
  const roleLabel = isAdmin ? "Admin" : "Student";
  const [form, setForm] = useState({
    email: "",
    password: ""
  });

  const [message, setMessage] = useState("");
  const navigate = useNavigate();

  const handleChange = (e) => {
    setForm({
      ...form,
      [e.target.name]: e.target.value
    });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setMessage("");

    try {
    const response = await fetch(
        "/api/users/login",
        {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(form)
        }
    );

      const responseText = await response.text();
      let data = responseText;
      try {
        data = JSON.parse(responseText);
      } catch {
        // Non-JSON responses remain available as plain text errors.
      }

      if (!response.ok) {
        const errorMessage =
          typeof data === "string" ? data : data.message || "Login failed";
        throw new Error(errorMessage);
      }

      if (typeof data !== "object" || data === null) {
        throw new Error("Invalid login response");
      }

      if (data.role?.trim().toUpperCase() !== role) {
        throw new Error(
          `This account is not registered for ${roleLabel.toLowerCase()} login.`
        );
      }

      // Save logged-in user's details
      localStorage.setItem("loggedInUser", JSON.stringify(data));

      // Update navigation in App.jsx
      onLogin(data);

      navigate(isAdmin ? "/admin" : "/exams");
    } catch (error) {
      setMessage(error.message || "Unable to connect to server");
    }
  };

  return (
    <div className="auth-container">
      <form className="auth-card" onSubmit={handleSubmit}>
        <h2>{roleLabel} Login</h2>
        <p>Sign in to the {roleLabel.toLowerCase()} account</p>

        <input
          name="email"
          type="email"
          placeholder="Email Address"
          value={form.email}
          onChange={handleChange}
          required
        />

        <PasswordField
          id="login-password"
          name="password"
          value={form.password}
          onChange={handleChange}
          autoComplete="current-password"
        />

        <button type="submit">Login</button>

        {message && <p role="status">{message}</p>}
        <p className="auth-switch-link">
          No {roleLabel.toLowerCase()} account?{" "}
          <Link to={isAdmin ? "/admin/register" : "/student/register"}>
            Register here
          </Link>
        </p>
      </form>
    </div>
  );
}

export default Login;
