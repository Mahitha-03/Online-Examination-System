
import { useState } from "react";
import { useNavigate } from "react-router-dom";
import "./Auth.css";

function Login({ onLogin }) {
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
        "http://localhost:5555/api/users/login",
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

      // Save logged-in user's details
      localStorage.setItem("loggedInUser", JSON.stringify(data));

      // Update navigation in App.jsx
      onLogin(data);

      navigate("/exams");
    } catch (error) {
      setMessage(error.message || "Unable to connect to server");
    }
  };

  return (
    <div className="auth-container">
      <form className="auth-card" onSubmit={handleSubmit}>
        <h2>Welcome Back</h2>
        <p>Login to your Online Examination System</p>

        <input
          name="email"
          type="email"
          placeholder="Email Address"
          value={form.email}
          onChange={handleChange}
          required
        />

        <input
          name="password"
          type="password"
          placeholder="Password"
          value={form.password}
          onChange={handleChange}
          required
        />

        <button type="submit">Login</button>

        {message && <p role="status">{message}</p>}
      </form>
    </div>
  );
}

export default Login;
