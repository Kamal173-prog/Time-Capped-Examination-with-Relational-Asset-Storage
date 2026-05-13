package com.quizsystem.web;

public final class Frontend {
    private Frontend() {
    }

    public static String page() {
        return """
                <!doctype html>
                <html lang="en">
                <head>
                  <meta charset="utf-8">
                  <meta name="viewport" content="width=device-width, initial-scale=1">
                  <title>QuizSecure</title>
                  <style>
                    :root {
                      color-scheme: light;
                      --ink: #17212b;
                      --muted: #64748b;
                      --line: #d9e2ec;
                      --bg: #f6f8fb;
                      --panel: #ffffff;
                      --teal: #0f766e;
                      --teal-soft: #e6fffb;
                      --coral: #c2410c;
                      --amber: #b45309;
                      --red: #b91c1c;
                      --blue: #1d4ed8;
                    }
                    * { box-sizing: border-box; }
                    body {
                      margin: 0;
                      font-family: Arial, Helvetica, sans-serif;
                      background: var(--bg);
                      color: var(--ink);
                    }
                    header {
                      min-height: 68px;
                      display: flex;
                      align-items: center;
                      justify-content: space-between;
                      gap: 18px;
                      padding: 16px clamp(18px, 4vw, 46px);
                      background: var(--panel);
                      border-bottom: 1px solid var(--line);
                      position: sticky;
                      top: 0;
                      z-index: 10;
                    }
                    .brand {
                      display: flex;
                      align-items: center;
                      gap: 12px;
                      font-weight: 800;
                      font-size: 1.1rem;
                    }
                    .mark {
                      width: 36px;
                      height: 36px;
                      border-radius: 8px;
                      display: grid;
                      place-items: center;
                      background: var(--teal);
                      color: white;
                      font-weight: 900;
                    }
                    main {
                      width: min(1120px, calc(100% - 32px));
                      margin: 28px auto 52px;
                    }
                    .gateway {
                      display: grid;
                      grid-template-columns: minmax(280px, 430px) minmax(280px, 1fr);
                      gap: 28px;
                      align-items: start;
                    }
                    .panel, .card {
                      background: var(--panel);
                      border: 1px solid var(--line);
                      border-radius: 8px;
                      box-shadow: 0 10px 22px rgba(23, 33, 43, .05);
                    }
                    .panel { padding: 24px; }
                    .hero-copy {
                      padding: 8px 0;
                    }
                    h1, h2, h3 { margin: 0; letter-spacing: 0; }
                    h1 {
                      font-size: clamp(2rem, 5vw, 4.4rem);
                      line-height: 1.02;
                      max-width: 760px;
                    }
                    h2 {
                      font-size: 1.25rem;
                      margin-bottom: 16px;
                    }
                    h3 { font-size: 1rem; }
                    p { color: var(--muted); line-height: 1.55; }
                    label {
                      display: block;
                      font-weight: 700;
                      font-size: .9rem;
                      margin: 14px 0 7px;
                    }
                    input, select, textarea {
                      width: 100%;
                      border: 1px solid var(--line);
                      border-radius: 7px;
                      padding: 12px;
                      font: inherit;
                      color: var(--ink);
                      background: #fff;
                    }
                    textarea { min-height: 84px; resize: vertical; }
                    input:focus, select:focus, textarea:focus {
                      outline: 3px solid #bbf7d0;
                      border-color: var(--teal);
                    }
                    .row {
                      display: flex;
                      align-items: center;
                      justify-content: space-between;
                      gap: 12px;
                    }
                    .inline {
                      display: flex;
                      align-items: center;
                      gap: 8px;
                      color: var(--muted);
                      font-weight: 600;
                      margin-top: 12px;
                    }
                    .inline input { width: auto; }
                    button {
                      border: 0;
                      border-radius: 7px;
                      padding: 11px 14px;
                      font: inherit;
                      font-weight: 800;
                      cursor: pointer;
                      min-height: 44px;
                    }
                    button.primary { background: var(--teal); color: #fff; width: 100%; margin-top: 18px; }
                    button.secondary { background: var(--teal-soft); color: var(--teal); border: 1px solid #99f6e4; }
                    button.ghost { background: #fff; color: var(--ink); border: 1px solid var(--line); }
                    button.danger { background: #fee2e2; color: var(--red); border: 1px solid #fecaca; }
                    button:disabled { opacity: .55; cursor: not-allowed; }
                    .socials {
                      display: grid;
                      grid-template-columns: 1fr 1fr;
                      gap: 10px;
                      margin-top: 14px;
                    }
                    .links {
                      display: flex;
                      flex-wrap: wrap;
                      gap: 14px;
                      margin-top: 14px;
                      font-size: .92rem;
                    }
                    a { color: var(--blue); cursor: pointer; }
                    .error { color: var(--red); min-height: 22px; font-weight: 700; margin-top: 12px; }
                    .hint { color: var(--muted); font-size: .88rem; margin-top: 6px; }
                    .hidden { display: none !important; }
                    .spinner {
                      width: 16px;
                      height: 16px;
                      display: inline-block;
                      border: 2px solid rgba(255,255,255,.5);
                      border-top-color: #fff;
                      border-radius: 50%;
                      animation: spin .8s linear infinite;
                      vertical-align: middle;
                      margin-right: 8px;
                    }
                    @keyframes spin { to { transform: rotate(360deg); } }
                    .app-grid {
                      display: grid;
                      grid-template-columns: 260px 1fr;
                      gap: 22px;
                    }
                    nav.panel { padding: 14px; }
                    .tab {
                      width: 100%;
                      text-align: left;
                      background: transparent;
                      color: var(--ink);
                      border-radius: 7px;
                    }
                    .tab.active { background: var(--teal-soft); color: var(--teal); }
                    .content {
                      display: grid;
                      gap: 18px;
                    }
                    .metric-grid, .quiz-grid {
                      display: grid;
                      grid-template-columns: repeat(auto-fit, minmax(210px, 1fr));
                      gap: 14px;
                    }
                    .card { padding: 18px; }
                    .metric {
                      font-size: 2rem;
                      font-weight: 900;
                      color: var(--teal);
                      margin-top: 8px;
                    }
                    .pill {
                      display: inline-flex;
                      align-items: center;
                      border-radius: 999px;
                      padding: 5px 10px;
                      background: #eef2ff;
                      color: #3730a3;
                      font-weight: 800;
                      font-size: .78rem;
                      margin: 8px 0;
                    }
                    table {
                      width: 100%;
                      border-collapse: collapse;
                      background: var(--panel);
                      border: 1px solid var(--line);
                      border-radius: 8px;
                      overflow: hidden;
                    }
                    th, td {
                      text-align: left;
                      border-bottom: 1px solid var(--line);
                      padding: 10px;
                      font-size: .92rem;
                    }
                    th { background: #f1f5f9; }
                    .quiz-shell {
                      background: var(--panel);
                      border: 1px solid var(--line);
                      border-radius: 8px;
                      min-height: 520px;
                    }
                    .quiz-shell.secure-quiz {
                      user-select: none;
                      -webkit-user-select: none;
                      position: relative;
                    }
                    .quiz-shell.secure-quiz::after {
                      content: attr(data-watermark);
                      position: fixed;
                      inset: auto 22px 18px auto;
                      color: rgba(15, 118, 110, .22);
                      font-weight: 900;
                      pointer-events: none;
                      z-index: 20;
                    }
                    .security-banner {
                      padding: 10px 18px;
                      background: #fff7ed;
                      color: var(--coral);
                      border-bottom: 1px solid #fed7aa;
                      font-weight: 800;
                    }
                    .timer {
                      position: sticky;
                      top: 69px;
                      z-index: 5;
                      display: flex;
                      justify-content: space-between;
                      gap: 12px;
                      padding: 14px 18px;
                      border-bottom: 1px solid var(--line);
                      background: #ecfeff;
                      color: var(--teal);
                      font-weight: 900;
                    }
                    .timer.amber { background: #fffbeb; color: var(--amber); }
                    .timer.red {
                      background: #fee2e2;
                      color: var(--red);
                      animation: pulse 1s step-end infinite;
                    }
                    @keyframes pulse { 50% { opacity: .62; } }
                    .question {
                      padding: 20px;
                      border-bottom: 1px solid var(--line);
                    }
                    .answers {
                      display: grid;
                      gap: 10px;
                      margin-top: 14px;
                    }
                    .answer {
                      display: flex;
                      align-items: center;
                      gap: 10px;
                      border: 1px solid var(--line);
                      border-radius: 7px;
                      padding: 10px;
                    }
                    .answer input { width: auto; }
                    .split {
                      display: grid;
                      grid-template-columns: repeat(auto-fit, minmax(190px, 1fr));
                      gap: 12px;
                    }
                    .manual-question {
                      border: 1px solid var(--line);
                      border-radius: 8px;
                      padding: 16px;
                      margin-top: 14px;
                      background: #fbfdff;
                    }
                    .review-item {
                      border: 1px solid var(--line);
                      border-radius: 8px;
                      padding: 16px;
                      background: #fff;
                    }
                    .review-item.correct { border-color: #86efac; background: #f0fdf4; }
                    .review-item.incorrect { border-color: #fecaca; background: #fef2f2; }
                    .learning-grid {
                      display: grid;
                      grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
                      gap: 14px;
                    }
                    .learning-card {
                      border: 1px solid var(--line);
                      border-radius: 8px;
                      padding: 16px;
                      background: #fff;
                    }
                    .learning-card.strong { border-color: #86efac; background: #f0fdf4; }
                    .learning-card.weak { border-color: #fecaca; background: #fef2f2; }
                    .progress {
                      height: 10px;
                      background: #e2e8f0;
                      border-radius: 999px;
                      overflow: hidden;
                      margin: 10px 0;
                    }
                    .progress span {
                      display: block;
                      height: 100%;
                      background: var(--teal);
                    }
                    @media print {
                      body * { visibility: hidden !important; }
                      body::before {
                        content: "Printing active quiz content is blocked.";
                        visibility: visible !important;
                        display: block;
                        padding: 32px;
                        font: 700 20px Arial, Helvetica, sans-serif;
                      }
                    }
                    @media (max-width: 820px) {
                      .gateway, .app-grid { grid-template-columns: 1fr; }
                      header { align-items: flex-start; flex-direction: column; }
                      .socials { grid-template-columns: 1fr; }
                      main { width: min(100% - 22px, 1120px); }
                    }
                  </style>
                </head>
                <body>
                  <header>
                    <div class="brand"><div class="mark">QS</div><span>QuizSecure</span></div>
                    <div id="sessionSummary" class="hint">Secure quiz gateway</div>
                  </header>
                  <main>
                    <section id="gateway" class="gateway">
                      <form id="loginForm" class="panel">
                        <h2>Login</h2>
                        <label for="role">Role</label>
                        <select id="role" autocomplete="off">
                          <option value="">Infer from account</option>
                          <option>ADMIN</option>
                          <option>TEACHER</option>
                          <option>STUDENT</option>
                        </select>
                        <label for="email">Email</label>
                        <input id="email" type="email" autocomplete="username" value="student@example.com" required>
                        <div id="emailHint" class="hint">Use admin@example.com, teacher@example.com, or student@example.com.</div>
                        <label for="password">Password</label>
                        <input id="password" type="password" autocomplete="current-password" value="Student123!" required>
                        <label class="inline"><input id="showPassword" type="checkbox"> Show password</label>
                        <button id="loginButton" class="primary" type="submit">Login</button>
                        <div class="socials">
                          <button id="googleLoginButton" class="ghost" type="button">Google</button>
                          <button class="ghost" type="button" disabled>GitHub</button>
                        </div>
                        <div class="links">
                          <a id="forgotLink">Forgot Password</a>
                          <a id="createStudentLink">Create Student Account</a>
                        </div>
                        <div id="loginError" class="error"></div>
                      </form>
                      <div class="hero-copy">
                        <h1>Role-aware quizzes with a server-enforced clock.</h1>
                        <p>This build routes Admin, Teacher, and Student users into isolated dashboards, keeps tokens out of plain cookies, requires CSRF tokens on writes, and records the quiz start time on the Java server.</p>
                        <div class="metric-grid">
                          <div class="card"><h3>Admin</h3><p>Users, analytics, audit logs, categories, data controls.</p></div>
                          <div class="card"><h3>Teacher</h3><p>Quiz creation, scheduling, question banks, grading reports.</p></div>
                          <div class="card"><h3>Student</h3><p>To-do quizzes, focused attempt UI, marked answers, results.</p></div>
                        </div>
                      </div>
                    </section>

                    <section id="app" class="app-grid hidden">
                      <nav class="panel">
                        <button class="tab active" data-view="dashboard" type="button">Dashboard</button>
                        <button class="tab" data-view="quizzes" type="button">Quizzes</button>
                        <button class="tab" data-view="reports" type="button">Reports</button>
                        <button class="tab" data-view="profile" type="button">Profile</button>
                        <button class="tab" data-view="admin" type="button">Admin</button>
                        <button id="logoutButton" class="danger" type="button">Logout</button>
                      </nav>
                      <div id="content" class="content"></div>
                    </section>
                  </main>
                  <script>
                    const state = { token: '', csrfToken: '', role: '', dashboard: null, activeAttempt: null, timer: null, proctoringHandlers: [], proctoringEventsSent: new Set() };
                    const $ = (id) => document.getElementById(id);
                    const api = async (path, options = {}) => {
                      const headers = { 'Content-Type': 'application/json', ...(options.headers || {}) };
                      if (state.token) headers.Authorization = `Bearer ${state.token}`;
                      if (state.csrfToken && options.method && options.method !== 'GET') headers['X-CSRF-Token'] = state.csrfToken;
                      const response = await fetch(path, { ...options, headers });
                      const data = await response.json().catch(() => ({}));
                      if (!response.ok) throw new Error(data.error || 'Request failed');
                      return data;
                    };
                    $('showPassword').addEventListener('change', (event) => {
                      $('password').type = event.target.checked ? 'text' : 'password';
                    });
                    $('email').addEventListener('input', () => {
                      const ok = /^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$/.test($('email').value);
                      $('emailHint').textContent = ok ? 'Email format looks valid.' : 'Enter a valid email address.';
                      $('emailHint').style.color = ok ? 'var(--teal)' : 'var(--red)';
                    });
                    $('loginForm').addEventListener('submit', async (event) => {
                      event.preventDefault();
                      $('loginError').textContent = '';
                      $('loginButton').disabled = true;
                      $('loginButton').innerHTML = '<span class="spinner"></span>Authenticating';
                      try {
                        const result = await api('/api/login', {
                          method: 'POST',
                          body: JSON.stringify({ email: $('email').value, password: $('password').value, role: $('role').value })
                        });
                        state.token = result.token;
                        state.csrfToken = result.csrfToken;
                        state.role = result.role;
                        history.replaceState(null, '', result.route);
                        $('gateway').classList.add('hidden');
                        $('app').classList.remove('hidden');
                        $('sessionSummary').textContent = `${result.displayName} | ${result.role}`;
                        await loadDashboard('profile');
                      } catch (error) {
                        $('loginError').textContent = 'Invalid Credentials';
                      } finally {
                        $('loginButton').disabled = false;
                        $('loginButton').textContent = 'Login';
                      }
                    });
                    $('googleLoginButton').addEventListener('click', async () => {
                      $('loginError').textContent = '';
                      const email = prompt('Google email address');
                      if (!email) return;
                      const displayName = prompt('Your full name');
                      if (!displayName) {
                        $('loginError').textContent = 'Name is required for Google account access.';
                        return;
                      }
                      const password = prompt('Password');
                      if (!password) {
                        $('loginError').textContent = 'Password is required for Google account access.';
                        return;
                      }
                      try {
                        const result = await api('/api/login/google', {
                          method: 'POST',
                          body: JSON.stringify({ email, displayName, password, role: $('role').value })
                        });
                        state.token = result.token;
                        state.csrfToken = result.csrfToken;
                        state.role = result.role;
                        history.replaceState(null, '', result.route);
                        $('gateway').classList.add('hidden');
                        $('app').classList.remove('hidden');
                        $('sessionSummary').textContent = `${result.displayName} | ${result.role} | Google`;
                        await loadDashboard('profile');
                      } catch (error) {
                        $('loginError').textContent = error.message || 'Invalid Credentials';
                      }
                    });
                    $('createStudentLink').addEventListener('click', async () => {
                      const stamp = Date.now().toString().slice(-5);
                      try {
                        const displayName = prompt('Student full name');
                        if (!displayName) {
                          $('loginError').textContent = 'Student name is required.';
                          return;
                        }
                        const email = `student${stamp}@example.com`;
                        await api('/api/students', { method: 'POST', body: JSON.stringify({ email, displayName, password: 'Student123!' }) });
                        $('email').value = email;
                        $('password').value = 'Student123!';
                        $('role').value = 'STUDENT';
                        $('loginError').textContent = 'Student account created. Login with Student123!';
                        $('loginError').style.color = 'var(--teal)';
                      } catch (error) {
                        $('loginError').textContent = error.message;
                        $('loginError').style.color = 'var(--red)';
                      }
                    });
                    $('forgotLink').addEventListener('click', () => {
                      $('loginError').textContent = 'Password recovery hook is ready for email service integration.';
                      $('loginError').style.color = 'var(--teal)';
                    });
                    $('logoutButton').addEventListener('click', async () => {
                      await api('/api/logout', { method: 'POST', body: '{}' }).catch(() => {});
                      Object.assign(state, { token: '', csrfToken: '', role: '', dashboard: null, activeAttempt: null });
                      clearInterval(state.timer);
                      uninstallProctoring();
                      history.replaceState(null, '', '/');
                      $('app').classList.add('hidden');
                      $('gateway').classList.remove('hidden');
                      $('sessionSummary').textContent = 'Secure quiz gateway';
                    });
                    document.querySelectorAll('.tab').forEach(tab => tab.addEventListener('click', () => {
                      setActiveTab(tab.dataset.view);
                      render(tab.dataset.view);
                    }));
                    function setActiveTab(view) {
                      document.querySelectorAll('.tab').forEach(item => item.classList.remove('active'));
                      const next = document.querySelector(`.tab[data-view="${view}"]`);
                      if (next) next.classList.add('active');
                    }
                    async function loadDashboard(initialView = 'dashboard') {
                      state.dashboard = await api('/api/dashboard');
                      setActiveTab(initialView);
                      render(initialView);
                    }
                    function render(view) {
                      if (view === 'dashboard') renderDashboard();
                      if (view === 'quizzes') renderQuizzes();
                      if (view === 'reports') renderReports();
                      if (view === 'profile') renderProfile();
                      if (view === 'admin') renderAdmin();
                    }
                    function renderDashboard() {
                      const user = state.dashboard.user;
                      const attempts = state.dashboard.attempts || [];
                      $('content').innerHTML = `
                        <section class="panel">
                          <h2>${user.role} Dashboard</h2>
                          <p>${user.displayName} is signed in as ${user.email}.</p>
                          <div class="metric-grid">
                            <div class="card"><h3>Available quizzes</h3><div class="metric">${state.dashboard.quizzes.length}</div></div>
                            <div class="card"><h3>Attempts</h3><div class="metric">${attempts.length}</div></div>
                            <div class="card"><h3>Route</h3><div class="metric">${state.dashboard.route}</div></div>
                          </div>
                        </section>
                        ${state.role === 'STUDENT' ? performancePanel() : ''}`;
                    }
                    function renderQuizzes() {
                      const canCreate = state.role === 'TEACHER' || state.role === 'ADMIN';
                      const createForm = canCreate ? `
                        <section class="panel">
                          <h2>Create Quiz</h2>
                          <form id="quizForm">
                            <label>Title</label><input id="quizTitle" value="Operating Systems Checkpoint">
                            <label>Description</label><textarea id="quizDescription">Scheduling, memory, and process basics.</textarea>
                            <div class="split">
                              <div><label>Category</label><input id="quizCategory" value="Operating Systems"></div>
                              <div><label>Duration minutes</label><input id="quizDuration" type="number" min="1" max="240" value="30"></div>
                              <div><label>Number of questions</label><input id="quizQuestionCount" type="number" min="1" max="50" value="5"></div>
                              <div><label>Question creation</label><select id="quizCreationMode"><option value="autogenerate">Autogenerate quiz</option><option value="manual">Manually insert questions and options</option></select></div>
                              <div id="quizLevelWrap"><label>Quiz level</label><select id="quizLevel"><option value="easy">Easy</option><option value="medium" selected>Medium</option><option value="hard">Hard</option><option value="extreme">Extreme</option></select></div>
                            </div>
                            <div id="manualQuestionArea" class="hidden"></div>
                            <button class="primary" type="submit">Create Quiz</button>
                          </form>
                        </section>` : '';
                      $('content').innerHTML = `${createForm}<section class="quiz-grid">${state.dashboard.quizzes.map(quizCard).join('')}</section>`;
                      const form = $('quizForm');
                      if (form) {
                        form.addEventListener('submit', createQuiz);
                        setupQuizBuilder();
                      }
                    }
                    function quizCard(quiz) {
                      const studentAction = state.role === 'STUDENT' ? `<button class="secondary" type="button" onclick="startQuiz('${quiz.id}')">Start</button>` : '';
                      return `<article class="card">
                        <span class="pill">${quiz.category}</span>
                        <h3>${quiz.title}</h3>
                        <p>${quiz.description}</p>
                        <p>${Math.round(quiz.durationSeconds / 60)} min | ${quiz.questionCount} questions | ${quiz.timeUpRule}</p>
                        ${studentAction}
                      </article>`;
                    }
                    async function createQuiz(event) {
                      event.preventDefault();
                      const creationMode = $('quizCreationMode').value;
                      const body = {
                        title: $('quizTitle').value,
                        description: $('quizDescription').value,
                        category: $('quizCategory').value,
                        durationMinutes: Number($('quizDuration').value),
                        questionCount: Number($('quizQuestionCount').value),
                        creationMode,
                        quizLevel: $('quizLevel').value
                      };
                      if (creationMode === 'manual') {
                        body.questions = collectManualQuestions();
                      }
                      await api('/api/quizzes', { method: 'POST', body: JSON.stringify(body)});
                      await loadDashboard();
                      renderQuizzes();
                    }
                    function setupQuizBuilder() {
                      const mode = $('quizCreationMode');
                      const count = $('quizQuestionCount');
                      const renderManual = () => {
                        const area = $('manualQuestionArea');
                        const total = Math.max(1, Math.min(Number(count.value) || 1, 50));
                        area.classList.toggle('hidden', mode.value !== 'manual');
                        $('quizLevelWrap').classList.toggle('hidden', mode.value === 'manual');
                        if (mode.value !== 'manual') {
                          area.innerHTML = '';
                          return;
                        }
                        area.innerHTML = Array.from({ length: total }, (_, index) => manualQuestionHtml(index)).join('');
                      };
                      mode.addEventListener('change', renderManual);
                      count.addEventListener('input', renderManual);
                      renderManual();
                    }
                    function manualQuestionHtml(index) {
                      return `<div class="manual-question">
                        <h3>Question ${index + 1}</h3>
                        <div class="split">
                          <div><label>Type</label><select class="manualType"><option>MCQ</option><option>TRUE_FALSE</option><option>SUBJECTIVE</option></select></div>
                          <div><label>Correct answer</label><input class="manualCorrect" placeholder="Exact option text"></div>
                        </div>
                        <label>Question prompt</label><textarea class="manualPrompt" placeholder="Write the question"></textarea>
                        <div class="split">
                          <div><label>Option A</label><input class="manualOption" placeholder="Option A"></div>
                          <div><label>Option B</label><input class="manualOption" placeholder="Option B"></div>
                          <div><label>Option C</label><input class="manualOption" placeholder="Option C"></div>
                          <div><label>Option D</label><input class="manualOption" placeholder="Option D"></div>
                        </div>
                        <label>Correct answer explanation</label><textarea class="manualExplanation" placeholder="Explain why the correct answer is right"></textarea>
                      </div>`;
                    }
                    function collectManualQuestions() {
                      return Array.from(document.querySelectorAll('.manual-question')).map(block => {
                        const type = block.querySelector('.manualType').value;
                        const prompt = block.querySelector('.manualPrompt').value;
                        let options = Array.from(block.querySelectorAll('.manualOption')).map(input => input.value).filter(Boolean);
                        let correctAnswer = block.querySelector('.manualCorrect').value;
                        let explanation = block.querySelector('.manualExplanation').value;
                        if (type === 'TRUE_FALSE') {
                          options = ['True', 'False'];
                          correctAnswer = correctAnswer || 'True';
                        }
                        if (type === 'SUBJECTIVE') {
                          options = [];
                          correctAnswer = '';
                          explanation = explanation || 'This answer needs teacher review because it is subjective.';
                        }
                        return { type, prompt, options, correctAnswer, explanation };
                      });
                    }
                    window.startQuiz = async (quizId) => {
                      const data = await api(`/api/quizzes/${quizId}/start`, { method: 'POST', body: '{}' });
                      state.activeAttempt = data;
                      renderAttempt(data);
                    };
                    function renderAttempt(data) {
                      clearInterval(state.timer);
                      const quiz = data.quiz;
                      const startedAt = new Date(data.attempt.startedAt).getTime();
                      const durationMs = data.attempt.durationSeconds * 1000;
                      const watermark = `${state.dashboard.user.displayName} | ${state.dashboard.user.email} | ${data.attempt.id.slice(0, 8)}`;
                      $('content').innerHTML = `<section class="quiz-shell secure-quiz" data-watermark="${watermark}">
                        <div id="timer" class="timer"><span>${quiz.title}</span><span id="clock"></span></div>
                        <div id="securityBanner" class="security-banner">Secure quiz mode: copy, paste, right-click, print, tab switching, and screenshot-key attempts are logged.</div>
                        <form id="attemptForm">
                          ${quiz.questions.map((question, index) => questionHtml(question, index)).join('')}
                          <div class="question row">
                            <button class="ghost" type="button" onclick="markReview()">Mark for Review</button>
                            <button class="primary" style="width:auto" type="submit">Submit Quiz</button>
                          </div>
                        </form>
                      </section>`;
                      const tick = () => {
                        const remaining = Math.max(0, Math.floor((startedAt + durationMs - Date.now()) / 1000));
                        const minutes = String(Math.floor(remaining / 60)).padStart(2, '0');
                        const seconds = String(remaining % 60).padStart(2, '0');
                        $('clock').textContent = `${minutes}:${seconds}`;
                        $('timer').classList.toggle('amber', remaining <= 300 && remaining > 60);
                        $('timer').classList.toggle('red', remaining <= 60);
                        if (remaining === 0) submitAttempt();
                      };
                      tick();
                      state.timer = setInterval(tick, 1000);
                      $('attemptForm').addEventListener('submit', (event) => {
                        event.preventDefault();
                        submitAttempt();
                      });
                      installProctoring(data.attempt.id);
                    }
                    function questionHtml(question, index) {
                      if (question.type === 'SUBJECTIVE') {
                        return `<section class="question"><h3>Question ${index + 1}</h3><p>${question.prompt}</p><textarea name="${question.id}" placeholder="Type your answer"></textarea></section>`;
                      }
                      return `<section class="question"><h3>Question ${index + 1}</h3><p>${question.prompt}</p><div class="answers">
                        ${question.options.map(option => `<label class="answer"><input type="radio" name="${question.id}" value="${option}">${option}</label>`).join('')}
                      </div></section>`;
                    }
                    window.markReview = () => {
                      const timer = $('timer');
                      timer.insertAdjacentHTML('beforeend', '<span class="pill">Marked for review</span>');
                    };
                    async function submitAttempt() {
                      if (!state.activeAttempt) return;
                      clearInterval(state.timer);
                      uninstallProctoring();
                      const form = $('attemptForm');
                      const answers = {};
                      new FormData(form).forEach((value, key) => answers[key] = value);
                      const result = await api(`/api/attempts/${state.activeAttempt.attempt.id}/submit`, {
                        method: 'POST',
                        body: JSON.stringify({ answers })
                      });
                      state.activeAttempt = null;
                      state.dashboard = await api('/api/dashboard');
                      renderReview(result.review, result.message);
                    }
                    function installProctoring(attemptId) {
                      uninstallProctoring();
                      state.proctoringEventsSent = new Set();
                      document.documentElement.requestFullscreen?.().catch(() => reportSecurityEvent('FULLSCREEN_DENIED', 'Browser did not enter fullscreen mode.'));
                      const block = (type, details) => (event) => {
                        if (!state.activeAttempt) return;
                        event.preventDefault();
                        event.stopPropagation();
                        reportSecurityEvent(type, details);
                      };
                      const onKeyDown = (event) => {
                        if (!state.activeAttempt) return;
                        const key = event.key || '';
                        const printScreen = key === 'PrintScreen';
                        const print = (event.ctrlKey || event.metaKey) && key.toLowerCase() === 'p';
                        const save = (event.ctrlKey || event.metaKey) && key.toLowerCase() === 's';
                        const snip = event.shiftKey && (event.metaKey || event.ctrlKey) && key.toLowerCase() === 's';
                        if (printScreen || print || save || snip) {
                          event.preventDefault();
                          navigator.clipboard?.writeText('').catch(() => {});
                          reportSecurityEvent(printScreen || snip ? 'SCREENSHOT_ATTEMPT' : 'EXPORT_ATTEMPT', `Blocked key combination: ${key}`);
                        }
                      };
                      const onVisibility = () => {
                        if (document.hidden && state.activeAttempt) {
                          reportSecurityEvent('TAB_SWITCH', 'Student left the quiz tab or minimized the browser.');
                        }
                      };
                      const onBlur = () => {
                        if (state.activeAttempt) {
                          reportSecurityEvent('WINDOW_BLUR', 'Quiz window lost focus.');
                        }
                      };
                      const onFullscreen = () => {
                        if (state.activeAttempt && !document.fullscreenElement) {
                          reportSecurityEvent('FULLSCREEN_EXIT', 'Student exited fullscreen mode.');
                        }
                      };
                      const onBeforePrint = block('PRINT_BLOCKED', 'Printing quiz content is blocked.');
                      const handlers = [
                        ['copy', block('COPY_BLOCKED', 'Copying quiz content is blocked.')],
                        ['cut', block('CUT_BLOCKED', 'Cutting quiz content is blocked.')],
                        ['paste', block('PASTE_BLOCKED', 'Pasting into the quiz is blocked.')],
                        ['contextmenu', block('RIGHT_CLICK_BLOCKED', 'Right-click menu is blocked during quiz.')],
                        ['selectstart', block('SELECT_BLOCKED', 'Selecting quiz text is blocked.')],
                        ['dragstart', block('DRAG_BLOCKED', 'Dragging quiz content is blocked.')],
                        ['keydown', onKeyDown],
                        ['visibilitychange', onVisibility],
                        ['fullscreenchange', onFullscreen]
                      ];
                      handlers.forEach(([name, handler]) => document.addEventListener(name, handler, true));
                      window.addEventListener('blur', onBlur, true);
                      window.addEventListener('beforeprint', onBeforePrint, true);
                      state.proctoringHandlers = [...handlers.map(([name, handler]) => ({ target: document, name, handler })), { target: window, name: 'blur', handler: onBlur }, { target: window, name: 'beforeprint', handler: onBeforePrint }];
                    }
                    function uninstallProctoring() {
                      state.proctoringHandlers.forEach(({ target, name, handler }) => target.removeEventListener(name, handler, true));
                      state.proctoringHandlers = [];
                      if (document.fullscreenElement) {
                        document.exitFullscreen?.().catch(() => {});
                      }
                    }
                    async function reportSecurityEvent(type, details) {
                      if (!state.activeAttempt) return;
                      const signature = `${type}:${details}`;
                      if (state.proctoringEventsSent.has(signature)) return;
                      state.proctoringEventsSent.add(signature);
                      const banner = $('securityBanner');
                      if (banner) banner.textContent = `Security event logged: ${type}. Your attempt may be reviewed.`;
                      await api(`/api/attempts/${state.activeAttempt.attempt.id}/security-event`, {
                        method: 'POST',
                        body: JSON.stringify({ type, details })
                      }).catch(() => {});
                    }
                    function renderReports() {
                      const attempts = state.dashboard.attempts || [];
                      $('content').innerHTML = `<section class="panel"><h2>Reports</h2>
                        <table><thead><tr><th>Student</th><th>Quiz</th><th>Status</th><th>Flags</th><th>Score</th><th>Percent</th><th>Started</th><th>Review</th></tr></thead>
                        <tbody>${attempts.map(a => `<tr><td>${a.studentName || '-'}</td><td>${a.quizTitle || a.quizId.slice(0, 8)}</td><td>${a.status}</td><td>${a.proctoringEventCount || 0}</td><td>${a.score}</td><td>${a.percentage}%</td><td>${new Date(a.startedAt).toLocaleString()}</td><td>${a.status === 'IN_PROGRESS' ? '' : `<button class="secondary" type="button" onclick="reviewAttempt('${a.id}')">Review</button>`}</td></tr>`).join('')}</tbody></table>
                      </section>`;
                    }
                    window.reviewAttempt = async (attemptId) => {
                      const data = await api(`/api/attempts/${attemptId}/review`);
                      renderReview(data.review);
                    };
                    function renderReview(review, message = 'Review ready') {
                      const attempt = review.attempt;
                      $('content').innerHTML = `<section class="panel">
                        <h2>Quiz Review</h2>
                        <p>${review.student.displayName} | ${review.quiz.title}</p>
                        <div class="metric-grid">
                          <div class="card"><h3>Score</h3><div class="metric">${attempt.score}</div></div>
                          <div class="card"><h3>Percentage</h3><div class="metric">${attempt.percentage}%</div></div>
                          <div class="card"><h3>Status</h3><div class="metric">${attempt.status}</div></div>
                        </div>
                        <p>${message}</p>
                        <p>Security flags: ${attempt.proctoringEventCount || 0}</p>
                        ${(attempt.proctoringEvents || []).length ? `<table><thead><tr><th>Event</th><th>Details</th><th>When</th></tr></thead><tbody>${attempt.proctoringEvents.map(event => `<tr><td>${event.type}</td><td>${event.details}</td><td>${new Date(event.happenedAt).toLocaleString()}</td></tr>`).join('')}</tbody></table>` : ''}
                      </section>
                      <section class="content">
                        ${review.questions.map((question, index) => reviewQuestionHtml(question, index)).join('')}
                      </section>`;
                    }
                    function reviewQuestionHtml(question, index) {
                      const stateClass = question.autoGradable ? (question.correct ? 'correct' : 'incorrect') : '';
                      const verdict = question.autoGradable ? (question.correct ? 'Correct' : 'Incorrect') : 'Manual review';
                      return `<article class="review-item ${stateClass}">
                        <h3>Question ${index + 1} | ${verdict}</h3>
                        <p>${question.prompt}</p>
                        <p><strong>Your answer:</strong> ${question.studentAnswer || '-'}</p>
                        <p><strong>Correct answer:</strong> ${question.correctAnswer}</p>
                        <p><strong>Explanation:</strong> ${question.explanation || '-'}</p>
                      </article>`;
                    }
                    function performancePanel() {
                      const performance = state.dashboard.performance || {};
                      const strengths = performance.strengths || [];
                      const weaknesses = performance.weaknesses || [];
                      const areas = performance.areas || [];
                      return `<section class="panel">
                        <h2>Strengths and Weak Areas</h2>
                        <p>${performance.insight || 'Complete a quiz to unlock learning analytics.'}</p>
                        <div class="metric-grid">
                          <div class="card"><h3>Completed</h3><div class="metric">${performance.completed || 0}</div></div>
                          <div class="card"><h3>Average</h3><div class="metric">${performance.averageScore || 0}%</div></div>
                          <div class="card"><h3>Strong Areas</h3><div class="metric">${strengths.length}</div></div>
                          <div class="card"><h3>Weak Areas</h3><div class="metric">${weaknesses.length}</div></div>
                        </div>
                        <div class="learning-grid">
                          <div class="learning-card strong">
                            <h3>Strong</h3>
                            ${areaList(strengths, 'No strong area yet. Keep practicing; this will appear once an area reaches 75%.')}
                          </div>
                          <div class="learning-card weak">
                            <h3>Weak</h3>
                            ${areaList(weaknesses, 'No weak area detected. Nice, but keep taking quizzes for a clearer signal.')}
                          </div>
                        </div>
                        ${areas.length ? `<table><thead><tr><th>Area</th><th>Group</th><th>Score</th><th>Recommendation</th></tr></thead><tbody>${areas.map(area => `<tr><td>${area.label}</td><td>${area.group}</td><td>${area.percentage}% (${area.correct}/${area.total})</td><td>${area.recommendation}</td></tr>`).join('')}</tbody></table>` : ''}
                      </section>`;
                    }
                    function areaList(areas, emptyText) {
                      if (!areas.length) return `<p>${emptyText}</p>`;
                      return areas.map(area => `<div>
                        <div class="row"><strong>${area.label}</strong><span>${area.percentage}%</span></div>
                        <div class="progress"><span style="width:${area.percentage}%"></span></div>
                        <p>${area.recommendation}</p>
                      </div>`).join('');
                    }
                    function renderProfile() {
                      const user = state.dashboard.user;
                      $('content').innerHTML = `<section class="panel">
                        <h2>Profile</h2>
                        <form id="profileForm">
                          <label>Full name</label><input id="profileDisplayName" value="${user.displayName}" required>
                          <div class="split">
                            <div><label>Email</label><input value="${user.email}" disabled></div>
                            <div><label>Role</label><input value="${user.role}" disabled></div>
                          </div>
                          <button class="primary" type="submit">Save Profile</button>
                        </form>
                      </section>
                      <section class="panel">
                        <h2>Account Access</h2>
                        <p>Google account access is available from the login screen. Existing users keep their role; new Google sign-ins create named student profiles.</p>
                      </section>
                      ${state.role === 'STUDENT' ? performancePanel() : ''}`;
                      $('profileForm').addEventListener('submit', saveProfile);
                    }
                    async function saveProfile(event) {
                      event.preventDefault();
                      const result = await api('/api/profile', {
                        method: 'POST',
                        body: JSON.stringify({ displayName: $('profileDisplayName').value })
                      });
                      state.dashboard.user = result.user;
                      $('sessionSummary').textContent = `${result.user.displayName} | ${result.user.role}`;
                      renderProfile();
                    }
                    function renderAdmin() {
                      if (state.role !== 'ADMIN') {
                        $('content').innerHTML = '<section class="panel"><h2>Admin</h2><p>This area is restricted to admins.</p></section>';
                        return;
                      }
                      const a = state.dashboard.analytics;
                      $('content').innerHTML = `<section class="panel"><h2>System Analytics</h2>
                        <div class="metric-grid">
                          <div class="card"><h3>Active users</h3><div class="metric">${a.activeUsers}</div></div>
                          <div class="card"><h3>Live quizzes</h3><div class="metric">${a.liveQuizzes}</div></div>
                          <div class="card"><h3>Attempts</h3><div class="metric">${a.attempts}</div></div>
                          <div class="card"><h3>Uptime seconds</h3><div class="metric">${a.uptimeSeconds}</div></div>
                        </div></section>
                        <section class="panel"><h2>Audit Logs</h2>
                          <table><thead><tr><th>When</th><th>Action</th><th>Details</th></tr></thead>
                          <tbody>${state.dashboard.auditLogs.map(log => `<tr><td>${new Date(log.happenedAt).toLocaleString()}</td><td>${log.action}</td><td>${log.details}</td></tr>`).join('')}</tbody></table>
                        </section>`;
                    }
                  </script>
                </body>
                </html>
                """;
    }
}
