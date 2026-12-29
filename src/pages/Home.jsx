import { Link } from "react-router-dom";

function Home() {
  return (
    <main className="home-page">
      <section className="home-hero">
        <p className="home-eyebrow">ONLINE EXAMINATION SYSTEM</p>
        <h1>Online exams, made simple.</h1>
        <p>
          Take examinations as a student or manage them as an administrator.
          Choose a portal to continue.
        </p>
      </section>

      <section className="home-portals" aria-label="Choose a portal">
        <article className="home-portal-card">
          <div className="home-portal-heading">
            <span className="home-portal-icon" aria-hidden="true">
              <svg viewBox="0 0 24 24">
                <path d="M4 5.5A2.5 2.5 0 016.5 3H20v16H6.5A2.5 2.5 0 014 16.5v-11z" />
                <path d="M4 16.5A2.5 2.5 0 016.5 14H20M8 7h8M8 10h6" />
              </svg>
            </span>
            <span className="home-portal-label">STUDENT PORTAL</span>
          </div>
          <h2>Ready to take an exam?</h2>
          <p>View available exams, submit your answers, and track your results.</p>
          <div className="home-portal-actions">
            <p>
              New student?
              <Link className="home-primary-link" to="/student/register">
                Register
              </Link>
            </p>
            <p>
              Already registered?
              <Link className="home-secondary-link" to="/student/login">
                Login
              </Link>
            </p>
          </div>
        </article>

        <article className="home-portal-card home-admin-card">
          <div className="home-portal-heading">
            <span className="home-portal-icon" aria-hidden="true">
              <svg viewBox="0 0 24 24">
                <path d="M8 4H5v17h14V4h-3M9 3h6v4H9z" />
                <path d="M8 12h8M8 16h8" />
              </svg>
            </span>
            <span className="home-portal-label">ADMIN PORTAL</span>
          </div>
          <h2>Manage examinations</h2>
          <p>Create and manage exams and questions from the admin dashboard.</p>
          <div className="home-portal-actions">
            <p>
              New admin?
              <Link className="home-primary-link" to="/admin/register">
                Register
              </Link>
            </p>
            <p>
              Already registered?
              <Link className="home-secondary-link" to="/admin/login">
                Login
              </Link>
            </p>
          </div>
          <small>Admin registration requires an invite code.</small>
        </article>
      </section>
    </main>
  );
}

export default Home;
