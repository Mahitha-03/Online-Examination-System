
import { useState } from "react";
import { Link } from "react-router-dom";
import PasswordField from "./PasswordField";
import "./Auth.css";

function Register({ role = "STUDENT" }) {
  const isAdmin = role === "ADMIN";
  const roleLabel = isAdmin ? "Admin" : "Student";
  const [form, setForm] = useState({
    name: "",
    email: "",
    password: "",
    inviteCode: ""
  });

  const [message, setMessage] = useState("");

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
        isAdmin ? "/api/users/register/admin" : "/api/users/register",
        {
          method: "POST",
          headers: {
            "Content-Type": "application/json"
          },
          body: JSON.stringify(
            isAdmin
              ? form
              : {
                  name: form.name,
                  email: form.email,
                  password: form.password
                }
          )
        }
      );

      const responseText = await response.text();
      let data = responseText;
      try {
        data = JSON.parse(responseText);
      } catch {
        // Successful responses are plain text; keep them as-is.
      }

      if (!response.ok) {
        const errorMessage =
          typeof data === "string" ? data : data.message || "Registration failed";
        throw new Error(errorMessage);
      }

      setMessage(
        typeof data === "string"
          ? data
          : `${roleLabel} registration successful. You can now log in.`
      );
      setForm({ name: "", email: "", password: "", inviteCode: "" });
    } catch (error) {
      setMessage(error.message || "Unable to connect to server");
    }
  };

  return (
    <div className="auth-container">
      <form className="auth-card" onSubmit={handleSubmit}>
      <h2>{roleLabel} Registration</h2>
      <p>Create a {roleLabel.toLowerCase()} account for the Online Examination System</p>

        <input
          name="name"
          placeholder="Full Name"
          value={form.name}
          onChange={handleChange}
          required
        />

        <input
          name="email"
          type="email"
          placeholder="Email Address"
          value={form.email}
          onChange={handleChange}
          required
        />

        <PasswordField
          id="register-password"
          name="password"
          value={form.password}
          onChange={handleChange}
          autoComplete="new-password"
        />

        {isAdmin && (
          <input
            name="inviteCode"
            type="password"
            placeholder="Admin invite code"
            value={form.inviteCode}
            onChange={handleChange}
            autoComplete="off"
            required
          />
        )}

        <button type="submit">Register</button>

        {message && <p role="status">{message}</p>}
        <p className="auth-switch-link">
          Already registered?{" "}
          <Link to={isAdmin ? "/admin/login" : "/student/login"}>
            {roleLabel} login
          </Link>
        </p>
      </form>
    </div>
  );
}

export default Register;
