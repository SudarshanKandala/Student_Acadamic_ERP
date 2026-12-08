import { useEffect, useMemo, useRef, useState } from 'react';
import { api } from './services/api.js';

const TOKEN_KEY = 'academic-erp-faculty-token';

function displayMarks(value) {
  if (value === null || value === undefined || value === '') return '';
  return Number(value).toFixed(2);
}

function isValidMark(value) {
  if (typeof value !== 'string' || value.trim() === '') return false;
  if (!/^\d{1,3}(\.\d{1,2})?$/.test(value.trim())) return false;
  const number = Number(value);
  return Number.isFinite(number) && number >= 0 && number <= 100;
}

function initials(name = '') {
  return name.trim().split(/\s+/).slice(0, 2).map((part) => part[0] || '').join('').toUpperCase();
}

function LoginScreen({ onLogin, oauthError, onGoogleLogin }) {
  const [employeeId, setEmployeeId] = useState('FAC1001');
  const [password, setPassword] = useState('Faculty@123');
  const [showPassword, setShowPassword] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');

  async function handleSubmit(event) {
    event.preventDefault();
    setError('');
    if (!employeeId.trim() || !password) {
      setError('Enter both your employee ID and password.');
      return;
    }
    setSubmitting(true);
    try {
      await onLogin(employeeId.trim(), password);
    } catch (err) {
      setError(err.message || 'Unable to sign in.');
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <main className="login-shell">
      <section className="login-panel">
        <div className="login-brand">
          <div className="brand-mark">A</div>
          <div>
            <div className="brand-name">Academic ERP</div>
            <div className="brand-caption">Faculty workspace</div>
          </div>
        </div>

        <div className="login-copy">
          <div className="eyebrow"><span className="eyebrow-dot" /> FACULTY PORTAL</div>
          <h1>Welcome back.</h1>
          <p>Sign in to manage course assessments and student grades.</p>
        </div>

        <button type="button" className="google-login-button" onClick={onGoogleLogin}>
          <span className="google-g-mark" aria-hidden="true">G</span> Continue with Google
        </button>
        <p className="oauth-caption">Google sign-in is role-mapped by the backend email allow-list (Admin / Normal User).</p>
        {oauthError && <div className="inline-error" role="alert">Google sign-in could not be completed: {oauthError.replaceAll('_', ' ')}. Check the OAuth setup and authorized email.</div>}

        <details className="local-login-details">
          <summary>Local demo login (development fallback)</summary>
          <form className="login-form" onSubmit={handleSubmit} noValidate>
          <label htmlFor="employeeId">Employee ID</label>
          <input
            id="employeeId"
            autoComplete="username"
            value={employeeId}
            onChange={(event) => setEmployeeId(event.target.value)}
            placeholder="e.g. FAC1001"
            maxLength={32}
            required
          />

          <label htmlFor="password">Password</label>
          <div className="password-wrap">
            <input
              id="password"
              type={showPassword ? 'text' : 'password'}
              autoComplete="current-password"
              value={password}
              onChange={(event) => setPassword(event.target.value)}
              placeholder="Enter your password"
              maxLength={72}
              required
            />
            <button className="password-toggle" type="button" onClick={() => setShowPassword((value) => !value)}>
              {showPassword ? 'Hide' : 'Show'}
            </button>
          </div>

          {error && <div className="inline-error" role="alert">{error}</div>}
          <button className="primary-button login-button" type="submit" disabled={submitting || !employeeId.trim() || !password}>
            {submitting ? <><span className="button-spinner" /> Signing in...</> : <>Sign in <span aria-hidden="true">→</span></>}
          </button>
          </form>
        </details>

        <div className="demo-accounts">
          <div className="demo-heading">DEMO ACCOUNTS</div>
          <button type="button" className="demo-account" onClick={() => { setEmployeeId('FAC1001'); setPassword('Faculty@123'); }}>
            <span className="demo-avatar">AR</span>
            <span><strong>Dr. Ananya Rao</strong><small>FAC1001 · 3 courses</small></span>
            <span className="demo-use">Use account ↗</span>
          </button>
          <button type="button" className="demo-account" onClick={() => { setEmployeeId('FAC1002'); setPassword('Faculty@123'); }}>
            <span className="demo-avatar demo-avatar-alt">RM</span>
            <span><strong>Prof. Rahul Mehta</strong><small>FAC1002 · 3 courses</small></span>
            <span className="demo-use">Use account ↗</span>
          </button>
          <div className="demo-password">Password for both accounts: <code>Faculty@123</code></div>
        </div>
        <div className="login-footer">Academic ERP · Faculty Grade Students · Use case 3.3</div>
      </section>
      <aside className="login-visual">
        <div className="visual-topline"><span>ACADEMIC MANAGEMENT</span><span>01 / 03</span></div>
        <div className="visual-content">
          <div className="visual-orbit orbit-one" />
          <div className="visual-orbit orbit-two" />
          <div className="visual-card">
            <div className="visual-card-top"><span className="mini-dot" /> GRADEBOOK OVERVIEW <span className="visual-card-menu">•••</span></div>
            <div className="visual-score">88.5<span>/100</span></div>
            <div className="visual-score-label">Average class performance</div>
            <div className="visual-bars">
              {[72, 88, 61, 94, 78, 85, 68].map((height, index) => (
                <div className="visual-bar" key={index} style={{ height: `${height}%` }} />
              ))}
            </div>
            <div className="visual-card-bottom"><span>Students graded</span><strong>24 / 30</strong></div>
          </div>
          <div className="floating-note note-one"><span className="note-icon">✓</span><span><strong>Saved successfully</strong><small>Grade updated just now</small></span></div>
          <div className="floating-note note-two"><span className="note-icon note-icon-purple">↗</span><span><strong>Group grading</strong><small>Update multiple students</small></span></div>
        </div>
        <div className="visual-caption">
          <div className="visual-caption-line" />
          <h2>Make every assessment<br />count.</h2>
          <p>A focused workspace for faculty to review enrolled students, record marks, and keep academic records up to date.</p>
        </div>
        <div className="visual-foot"><span>SECURE FACULTY ACCESS</span><span>ERP / 3.3</span></div>
      </aside>
    </main>
  );
}

function StatCard({ label, value, supporting, icon, tone }) {
  return (
    <div className="stat-card">
      <div className={`stat-icon ${tone}`}>{icon}</div>
      <div className="stat-body">
        <div className="stat-label">{label}</div>
        <div className="stat-value">{value}</div>
        <div className="stat-support">{supporting}</div>
      </div>
    </div>
  );
}

function AdminWorkspace({ account, summary, onLogout }) {
  const metrics = [
    ['Faculty accounts', summary?.facultyCount ?? '—'],
    ['Courses', summary?.courseCount ?? '—'],
    ['Students', summary?.studentCount ?? '—'],
    ['Enrolments', summary?.enrollmentCount ?? '—'],
    ['Grades recorded', summary?.gradedEnrollmentCount ?? '—'],
  ];
  return (
    <main className="admin-workspace">
      <header className="admin-topbar">
        <div className="login-brand"><div className="brand-mark">A</div><div><div className="brand-name">Academic ERP</div><div className="brand-caption">Administrator workspace</div></div></div>
        <div className="admin-account"><span className="admin-role-chip">ADMIN</span><span>{account?.email}</span><button type="button" className="top-signout" onClick={onLogout}>Sign out</button></div>
      </header>
      <section className="admin-content">
        <div className="eyebrow page-eyebrow">ROLE-BASED ACCESS CONTROL / ADMIN</div>
        <h1>Grading module overview<span className="heading-period">.</span></h1>
        <p className="page-subtitle">Signed in as {account?.fullName}. This read-only overview confirms the Admin role. Grade entry is reserved for faculty Normal Users who teach the selected course.</p>
        <div className="admin-metric-grid">
          {metrics.map(([label, value]) => <div className="admin-metric" key={label}><span>{label}</span><strong>{value}</strong></div>)}
        </div>
        <div className="admin-policy-card">
          <strong>RBAC policy for use case 3.3</strong>
          <p><b>Admin</b> can view module-level counts. <b>Normal User (Faculty)</b> can view only assigned courses and enrolled students, and can create or update grades only for those students.</p>
          <p>Trying to call a faculty grading endpoint using an Admin token returns HTTP 403. This separation is intentional and keeps faculty academic actions attributable to the assigned faculty account.</p>
        </div>
      </section>
    </main>
  );
}

function App() {
  const [token, setToken] = useState(() => sessionStorage.getItem(TOKEN_KEY) || '');
  const [faculty, setFaculty] = useState(null);
  const [courses, setCourses] = useState([]);
  const [adminSummary, setAdminSummary] = useState(null);
  const [oauthError, setOauthError] = useState(() => new URLSearchParams(window.location.search).get('oauthError') || '');
  const [selectedCourseId, setSelectedCourseId] = useState('');
  const selectedCourseRef = useRef('');
  selectedCourseRef.current = selectedCourseId;
  const [students, setStudents] = useState([]);
  const [drafts, setDrafts] = useState({});
  const [selectedStudentIds, setSelectedStudentIds] = useState([]);
  const [bulkMarks, setBulkMarks] = useState('');
  const [bulkMode, setBulkMode] = useState('common');
  const [search, setSearch] = useState('');
  const [statusFilter, setStatusFilter] = useState('all');
  const [bootLoading, setBootLoading] = useState(Boolean(token));
  const [studentsLoading, setStudentsLoading] = useState(false);
  const [savingStudentId, setSavingStudentId] = useState(null);
  const [bulkSaving, setBulkSaving] = useState(false);
  const [pageError, setPageError] = useState('');
  const [toast, setToast] = useState(null);

  useEffect(() => {
    const params = new URLSearchParams(window.location.search);
    const code = params.get('code');
    const callbackError = params.get('oauthError');
    if (callbackError) {
      setOauthError(callbackError);
      window.history.replaceState({}, document.title, window.location.pathname);
      return;
    }
    if (!code) return;
    window.history.replaceState({}, document.title, window.location.pathname);
    setBootLoading(true);
    api.exchangeOAuthCode(code)
      .then((response) => {
        sessionStorage.setItem(TOKEN_KEY, response.accessToken);
        setFaculty(response.account);
        setToken(response.accessToken);
        setOauthError('');
      })
      .catch((error) => {
        setOauthError(error.message || 'OAuth code exchange failed');
        setBootLoading(false);
      });
  }, []);

  function notify(message, kind = 'success') {
    setToast({ message, kind });
  }

  function clearSession() {
    sessionStorage.removeItem(TOKEN_KEY);
    setToken('');
    setFaculty(null);
    setCourses([]);
    setAdminSummary(null);
    setSelectedCourseId('');
    setStudents([]);
    setSelectedStudentIds([]);
    setBootLoading(false);
  }

  async function handleLogin(employeeId, password) {
    const response = await api.login(employeeId, password);
    sessionStorage.setItem(TOKEN_KEY, response.accessToken);
    setFaculty(response.account);
    setToken(response.accessToken);
    setBootLoading(true);
  }

  function handleGoogleLogin() {
    window.location.assign('/oauth2/authorization/google');
  }

  async function handleLogout() {
    const currentToken = token;
    clearSession();
    try {
      await api.logout(currentToken);
    } catch {
      // The client session is cleared even when the backend is already unavailable.
    }
  }

  useEffect(() => {
    if (!token) {
      setBootLoading(false);
      return undefined;
    }
    let active = true;
    async function bootstrap() {
      setBootLoading(true);
      setPageError('');
      try {
        const profile = await api.me(token);
        if (!active) return;
        setFaculty(profile);
        if (profile.role === 'ADMIN') {
          const overview = await api.adminSummary(token);
          if (!active) return;
          setAdminSummary(overview);
          setCourses([]);
          setSelectedCourseId('');
          return;
        }
        const facultyCourses = await api.courses(token);
        if (!active) return;
        setAdminSummary(null);
        setCourses(facultyCourses);
        setSelectedCourseId((current) => {
          if (facultyCourses.some((course) => String(course.id) === String(current))) return current;
          return facultyCourses.length ? String(facultyCourses[0].id) : '';
        });
      } catch (error) {
        if (!active) return;
        if (error.status === 401) {
          clearSession();
          return;
        }
        setPageError(error.message);
      } finally {
        if (active) setBootLoading(false);
      }
    }
    bootstrap();
    return () => { active = false; };
  }, [token]);

  useEffect(() => {
    if (!token || !selectedCourseId) {
      setStudents([]);
      return undefined;
    }
    const controller = new AbortController();
    setStudents([]);
    setStudentsLoading(true);
    setPageError('');
    setSelectedStudentIds([]);
    setBulkMarks('');
    setBulkMode('common');
    api.students(token, selectedCourseId, controller.signal)
      .then((data) => setStudents(data))
      .catch((error) => {
        if (error.name === 'AbortError') return;
        if (error.status === 401) clearSession();
        else setPageError(error.message);
      })
      .finally(() => {
        if (!controller.signal.aborted) setStudentsLoading(false);
      });
    return () => controller.abort();
  }, [token, selectedCourseId]);

  useEffect(() => {
    setDrafts(Object.fromEntries(students.map((student) => [student.studentId, displayMarks(student.marks)])));
  }, [students]);

  useEffect(() => {
    if (!toast) return undefined;
    const timeout = window.setTimeout(() => setToast(null), 3200);
    return () => window.clearTimeout(timeout);
  }, [toast]);

  const selectedCourse = courses.find((course) => String(course.id) === String(selectedCourseId));
  const gradedCount = students.filter((student) => student.marks !== null && student.marks !== undefined).length;
  const pendingCount = students.length - gradedCount;
  const averageMarks = gradedCount
    ? (students.reduce((sum, student) => sum + (student.marks === null || student.marks === undefined ? 0 : Number(student.marks)), 0) / gradedCount).toFixed(1)
    : '—';

  const visibleStudents = useMemo(() => {
    const query = search.trim().toLowerCase();
    return students.filter((student) => {
      const matchesSearch = !query || [student.rollNumber, student.fullName, student.email]
        .some((value) => value?.toLowerCase().includes(query));
      const isGraded = student.marks !== null && student.marks !== undefined;
      const matchesStatus = statusFilter === 'all' || (statusFilter === 'graded' ? isGraded : !isGraded);
      return matchesSearch && matchesStatus;
    });
  }, [students, search, statusFilter]);

  const allVisibleSelected = visibleStudents.length > 0 && visibleStudents.every((student) => selectedStudentIds.includes(student.studentId));
  const selectedGroupDraftsValid = selectedStudentIds.length > 0 && selectedStudentIds.every((studentId) => isValidMark(drafts[studentId] ?? ''));

  function toggleStudent(studentId) {
    setSelectedStudentIds((current) => current.includes(studentId)
      ? current.filter((id) => id !== studentId)
      : [...current, studentId]);
  }

  function toggleVisibleStudents() {
    if (allVisibleSelected) {
      const visibleIds = new Set(visibleStudents.map((student) => student.studentId));
      setSelectedStudentIds((current) => current.filter((id) => !visibleIds.has(id)));
    } else {
      setSelectedStudentIds((current) => [...new Set([...current, ...visibleStudents.map((student) => student.studentId)])]);
    }
  }

  async function saveOne(student) {
    const value = drafts[student.studentId] ?? '';
    if (!isValidMark(value)) {
      notify('Enter a mark between 0 and 100, with at most two decimal places.', 'error');
      return;
    }
    setSavingStudentId(student.studentId);
    setPageError('');
    const courseIdAtSubmit = selectedCourseId;
    try {
      await api.gradeStudent(token, courseIdAtSubmit, student.studentId, Number(value));
      if (String(selectedCourseRef.current) === String(courseIdAtSubmit)) {
        const refreshed = await api.students(token, courseIdAtSubmit);
        if (String(selectedCourseRef.current) === String(courseIdAtSubmit)) setStudents(refreshed);
      }
      notify(`Grade saved for ${student.fullName}.`);
    } catch (error) {
      if (error.status === 401) clearSession();
      else notify(error.message, 'error');
    } finally {
      setSavingStudentId(null);
    }
  }

  async function saveGroup() {
    if (selectedStudentIds.length === 0) {
      notify('Select at least one student.', 'error');
      return;
    }
    if (bulkMode === 'common' && !isValidMark(bulkMarks)) {
      notify('Enter a valid common mark between 0 and 100.', 'error');
      return;
    }
    if (bulkMode === 'individual' && !selectedGroupDraftsValid) {
      notify('Enter a valid mark for every selected student in the table before applying the group update.', 'error');
      return;
    }
    const grades = selectedStudentIds.map((studentId) => ({
      studentId,
      marks: Number(bulkMode === 'common' ? bulkMarks : drafts[studentId]),
    }));
    setBulkSaving(true);
    setPageError('');
    const courseIdAtSubmit = selectedCourseId;
    try {
      await api.gradeGroup(token, courseIdAtSubmit, grades);
      if (String(selectedCourseRef.current) === String(courseIdAtSubmit)) {
        const refreshed = await api.students(token, courseIdAtSubmit);
        if (String(selectedCourseRef.current) === String(courseIdAtSubmit)) setStudents(refreshed);
      }
      setSelectedStudentIds([]);
      setBulkMarks('');
      setBulkMode('common');
      notify(`Grades saved for ${grades.length} student${grades.length === 1 ? '' : 's'}.`);
    } catch (error) {
      if (error.status === 401) clearSession();
      else notify(error.message, 'error');
    } finally {
      setBulkSaving(false);
    }
  }

  if (!token) return <LoginScreen onLogin={handleLogin} oauthError={oauthError} onGoogleLogin={handleGoogleLogin} />;
  if (bootLoading) {
    return <div className="loading-screen"><div className="loading-mark">A</div><div className="loading-spinner" /><span>Loading secure workspace...</span></div>;
  }
  if (faculty?.role === 'ADMIN') {
    return <AdminWorkspace account={faculty} summary={adminSummary} onLogout={handleLogout} />;
  }

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="sidebar-brand">
          <div className="brand-mark">A</div>
          <div><strong>Academic ERP</strong><small>FACULTY PORTAL</small></div>
        </div>
        <div className="side-section-label">WORKSPACE</div>
        <div className="side-nav-item active"><span className="nav-icon">▦</span><span>Grade students</span><span className="nav-active-dot" /></div>
        <div className="side-section-label side-section-spaced">ACADEMIC</div>
        <button
          type="button"
          className="side-nav-item muted side-nav-button"
          onClick={() => document.getElementById('assigned-courses')?.scrollIntoView({ behavior: 'smooth', block: 'start' })}
          title="Jump to your assigned courses"
        >
          <span className="nav-icon">▤</span><span>My courses</span><span className="nav-lock">3.3</span>
        </button>
        <div
          className="side-nav-item muted"
          aria-disabled="true"
          title="Faculty timetable is covered by use case 3.4, not this 3.3 implementation"
        >
          <span className="nav-icon">◷</span><span>Timetable</span><span className="nav-lock">3.4</span>
        </div>
        <div className="sidebar-bottom">
          <div className="help-card"><div className="help-symbol">?</div><strong>Need a hand?</strong><p>Use the course selector to open a class gradebook.</p></div>
          <div className="sidebar-user">
            <div className="user-avatar">{initials(faculty?.fullName)}</div>
            <div className="user-info"><strong>{faculty?.fullName || 'Faculty'}</strong><small>{faculty?.employeeId || faculty?.email}</small></div>
            <button type="button" className="logout-icon" onClick={handleLogout} title="Sign out" aria-label="Sign out">↪</button>
          </div>
        </div>
      </aside>

      <main className="main-area">
        <header className="topbar">
          <div className="breadcrumb">Faculty portal <span>/</span> <strong>Grade students</strong></div>
          <div className="topbar-right"><span className="secure-label"><span /> Secure session</span><div className="top-avatar">{initials(faculty?.fullName)}</div><button type="button" className="top-signout" onClick={handleLogout}>Sign out</button></div>
        </header>

        <div className="content-wrap">
          <div className="page-heading-row">
            <div>
              <div className="eyebrow page-eyebrow">FACULTY WORKSPACE <span className="eyebrow-divider">/</span> ASSESSMENTS</div>
              <h1>Grade students<span className="heading-period">.</span></h1>
              <p className="page-subtitle">Review your enrolled students and record their course marks.</p>
            </div>
            <div className="term-pill"><span className="term-dot" /> Academic session <strong>2026–27</strong></div>
          </div>

          {pageError && <div className="error-banner" role="alert"><span>!</span><div><strong>Something needs your attention</strong><p>{pageError}</p></div><button onClick={() => setPageError('')} aria-label="Dismiss error">×</button></div>}

          <section className="course-section" id="assigned-courses">
            <div className="section-heading">
              <div><h2>Your courses</h2><p>Select a course to open its student gradebook.</p></div>
              <span className="course-count">{courses.length} assigned {courses.length === 1 ? 'course' : 'courses'}</span>
            </div>
            {courses.length === 0 ? (
              <div className="empty-state course-empty"><div className="empty-icon">▤</div><strong>No courses assigned</strong><p>Your faculty account currently has no assigned courses. Contact the academic administrator.</p></div>
            ) : (
              <div className="course-grid">
                {courses.map((course, index) => {
                  const active = String(course.id) === String(selectedCourseId);
                  return (
                    <button key={course.id} type="button" className={`course-card ${active ? 'selected' : ''}`} onClick={() => setSelectedCourseId(String(course.id))} aria-pressed={active}>
                      <div className="course-card-top"><span className={`course-code-icon code-tone-${index % 3}`}>{course.courseCode.slice(0, 2)}</span><span className={`selected-check ${active ? 'shown' : ''}`}>✓</span></div>
                      <div className="course-code">{course.courseCode}</div>
                      <div className="course-title">{course.title}</div>
                      <div className="course-card-meta"><span>{course.credits} credits</span><span>·</span><span>{course.specialization || 'General'}</span></div>
                    </button>
                  );
                })}
              </div>
            )}
          </section>

          {selectedCourse && (
            <>
              <section className="stats-grid" aria-label="Course grading summary">
                <StatCard label="Enrolled students" value={studentsLoading ? '—' : students.length} supporting="In this course" icon="♙" tone="blue" />
                <StatCard label="Graded" value={studentsLoading ? '—' : gradedCount} supporting={students.length ? `${Math.round((gradedCount / students.length) * 100)}% of enrolled` : 'No students yet'} icon="✓" tone="green" />
                <StatCard label="Pending grades" value={studentsLoading ? '—' : pendingCount} supporting="Awaiting marks" icon="◷" tone="amber" />
                <StatCard label="Class average" value={studentsLoading ? '—' : averageMarks} supporting={gradedCount ? 'Out of 100 marks' : 'No grades recorded'} icon="↗" tone="purple" />
              </section>

              <section className="gradebook-section">
                <div className="gradebook-heading">
                  <div><div className="section-kicker">COURSE GRADEBOOK</div><h2>{selectedCourse.courseCode} <span>·</span> {selectedCourse.title}</h2><p>{selectedCourse.specialization || 'General'} <span>·</span> {selectedCourse.credits} credits <span>·</span> Room {selectedCourse.roomNumber || '—'}</p></div>
                  <div className="gradebook-status"><span className="status-live-dot" /> Live records</div>
                </div>

                <div className="table-toolbar">
                  <div className="search-wrap"><span className="search-icon">⌕</span><input aria-label="Search students" placeholder="Search by name or roll number..." value={search} onChange={(event) => setSearch(event.target.value)} /></div>
                  <div className="filter-wrap"><label htmlFor="statusFilter">Status</label><select id="statusFilter" value={statusFilter} onChange={(event) => setStatusFilter(event.target.value)}><option value="all">All students</option><option value="pending">Pending</option><option value="graded">Graded</option></select></div>
                  <div className="visible-count">Showing <strong>{visibleStudents.length}</strong> of {students.length}</div>
                </div>

                {selectedStudentIds.length > 0 && (
                  <div className="bulk-toolbar">
                    <div className="bulk-selected"><span className="bulk-check">✓</span><strong>{selectedStudentIds.length} selected</strong><button type="button" onClick={() => setSelectedStudentIds([])}>Clear selection</button></div>
                    <div className="bulk-action"><label htmlFor="bulkMode">Group marks</label><select id="bulkMode" className="bulk-mode-select" value={bulkMode} onChange={(event) => setBulkMode(event.target.value)}><option value="common">One common mark</option><option value="individual">Use marks in rows</option></select>{bulkMode === 'common' ? <div className="bulk-input-wrap"><input id="bulkMarks" aria-label="Common mark for selected students" type="number" min="0" max="100" step="0.01" placeholder="0–100" value={bulkMarks} onChange={(event) => setBulkMarks(event.target.value)} /><span>/ 100</span></div> : <span className="bulk-hint">Using each selected student's row value</span>}<button className="primary-button bulk-save" type="button" disabled={(bulkMode === 'common' ? !isValidMark(bulkMarks) : !selectedGroupDraftsValid) || bulkSaving} onClick={saveGroup}>{bulkSaving ? 'Saving...' : 'Apply to selected'} <span>→</span></button></div>
                  </div>
                )}

                <div className="student-table-wrap">
                  <table className="student-table">
                    <thead><tr><th className="select-col"><input type="checkbox" aria-label="Select all visible students" checked={allVisibleSelected} onChange={toggleVisibleStudents} disabled={visibleStudents.length === 0} /></th><th>STUDENT</th><th>ROLL NUMBER</th><th>EMAIL</th><th>MARKS <span className="marks-subhead">/ 100</span></th><th>STATUS</th><th className="action-col">ACTION</th></tr></thead>
                    <tbody>
                      {studentsLoading ? (
                        <tr><td colSpan="7"><div className="table-loading"><span className="loading-spinner" /> Loading enrolled students...</div></td></tr>
                      ) : visibleStudents.length === 0 ? (
                        <tr><td colSpan="7"><div className="empty-state table-empty"><div className="empty-icon">⌕</div><strong>{students.length ? 'No matching students' : 'No enrolled students'}</strong><p>{students.length ? 'Try changing your search or status filter.' : 'There are no student enrolments for this course yet.'}</p>{students.length > 0 && <button type="button" className="text-button" onClick={() => { setSearch(''); setStatusFilter('all'); }}>Clear filters</button>}</div></td></tr>
                      ) : visibleStudents.map((student) => {
                        const graded = student.marks !== null && student.marks !== undefined;
                        const draft = drafts[student.studentId] ?? '';
                        const changed = draft !== displayMarks(student.marks);
                        const valid = isValidMark(draft);
                        const saving = savingStudentId === student.studentId;
                        return (
                          <tr key={student.studentId} className={selectedStudentIds.includes(student.studentId) ? 'row-selected' : ''}>
                            <td className="select-col"><input type="checkbox" aria-label={`Select ${student.fullName}`} checked={selectedStudentIds.includes(student.studentId)} onChange={() => toggleStudent(student.studentId)} /></td>
                            <td><div className="student-name-cell"><div className="student-avatar">{initials(student.fullName)}</div><div><strong>{student.fullName}</strong><small>Student</small></div></div></td>
                            <td><span className="roll-number">{student.rollNumber}</span></td>
                            <td><span className="student-email">{student.email}</span></td>
                            <td><div className="marks-input-wrap"><input aria-label={`Marks for ${student.fullName}`} type="number" min="0" max="100" step="0.01" placeholder="—" value={draft} onChange={(event) => setDrafts((current) => ({ ...current, [student.studentId]: event.target.value }))} /><span>/100</span></div></td>
                            <td><span className={`grade-status ${graded ? 'graded' : 'pending'}`}><span />{graded ? 'Graded' : 'Pending'}</span></td>
                            <td className="action-col"><button type="button" className={`save-row-button ${changed && valid ? 'can-save' : ''}`} disabled={!changed || !valid || saving} onClick={() => saveOne(student)}>{saving ? 'Saving…' : graded ? 'Update' : 'Save'} <span>↗</span></button></td>
                          </tr>
                        );
                      })}
                    </tbody>
                  </table>
                </div>
                <div className="gradebook-footer"><span>Showing enrolled students only</span><span>Marks range: <strong>0–100</strong> <i>·</i> Up to 2 decimal places</span></div>
              </section>
            </>
          )}

          {!selectedCourse && courses.length > 0 && !pageError && (
            <div className="course-prompt"><div className="prompt-icon">↖</div><strong>Choose a course to get started</strong><p>Select one of your assigned courses above to view its enrolled students and manage marks.</p></div>
          )}

          <footer className="app-footer"><span>© 2026 Academic ERP</span><span>Faculty Grade Students <i>·</i> Use case 3.3</span></footer>
        </div>
      </main>

      {toast && <div className={`toast ${toast.kind}`} role="status"><span>{toast.kind === 'success' ? '✓' : '!'}</span>{toast.message}<button type="button" onClick={() => setToast(null)} aria-label="Dismiss notification">×</button></div>}
    </div>
  );
}

export default App;
