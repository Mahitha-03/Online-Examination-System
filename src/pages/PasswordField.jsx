import { useState } from "react";

function PasswordField({ id, name, value, onChange, autoComplete }) {
  const [visible, setVisible] = useState(false);

  return (
    <div className="auth-password-field">
      <input
        id={id}
        name={name}
        type={visible ? "text" : "password"}
        placeholder="Password"
        value={value}
        onChange={onChange}
        autoComplete={autoComplete}
        required
      />
      <button
        className="auth-password-toggle"
        type="button"
        aria-label={visible ? "Hide password" : "Show password"}
        aria-pressed={visible}
        onClick={() => setVisible((current) => !current)}
      >
        {visible ? (
          <svg viewBox="0 0 24 24" aria-hidden="true">
            <path d="M3 3l18 18M10.6 10.6a2 2 0 002.8 2.8" />
            <path d="M9.9 5.2A10.8 10.8 0 0112 5c5 0 8.5 4.5 9.5 7-.4 1-1.2 2.1-2.3 3.1M6.2 6.2C4.3 7.4 3 9.2 2.5 12c1 2.5 4.5 7 9.5 7 1 0 2-.2 2.9-.5" />
          </svg>
        ) : (
          <svg viewBox="0 0 24 24" aria-hidden="true">
            <path d="M2.5 12C3.5 9.5 7 5 12 5s8.5 4.5 9.5 7c-1 2.5-4.5 7-9.5 7s-8.5-4.5-9.5-7z" />
            <circle cx="12" cy="12" r="2.5" />
          </svg>
        )}
      </button>
    </div>
  );
}

export default PasswordField;
