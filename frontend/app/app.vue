<template>
  <div class="app-shell">
    <header class="topbar">
      <div class="brand">Protocol Adapter <span class="brand-sub">Console</span></div>
      <nav>
        <NuxtLink to="/mapping-rules" active-class="active">Mapping Rules</NuxtLink>
        <NuxtLink to="/ingest" active-class="active">Ingest Test</NuxtLink>
      </nav>
    </header>
    <main class="content">
      <NuxtPage />
    </main>
  </div>
</template>

<style>
:root {
  color-scheme: light dark;
  --bg: #f6f7fb;
  --surface: #ffffff;
  --border: #e2e5ec;
  --text: #1a1d29;
  --text-muted: #6b7280;
  --accent: #4f46e5;
  --accent-contrast: #ffffff;
  --amber-bg: #fef3c7;
  --amber-text: #92400e;
  --green-bg: #d1fae5;
  --green-text: #065f46;
  --red-bg: #fee2e2;
  --red-text: #991b1b;
  --gray-bg: #e5e7eb;
  --gray-text: #374151;
}

@media (prefers-color-scheme: dark) {
  :root {
    --bg: #14161f;
    --surface: #1c1f2b;
    --border: #2b2f3d;
    --text: #e7e8ee;
    --text-muted: #9498a8;
    --accent: #818cf8;
    --accent-contrast: #14161f;
    --amber-bg: #453410;
    --amber-text: #fcd34d;
    --green-bg: #0f3d2c;
    --green-text: #6ee7b7;
    --red-bg: #451a1a;
    --red-text: #fca5a5;
    --gray-bg: #2b2f3d;
    --gray-text: #c3c6d1;
  }
}

* {
  box-sizing: border-box;
}

body {
  margin: 0;
  background: var(--bg);
  color: var(--text);
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Inter, Roboto, sans-serif;
}

.app-shell {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.topbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0.9rem 1.5rem;
  border-bottom: 1px solid var(--border);
  background: var(--surface);
  position: sticky;
  top: 0;
  z-index: 10;
}

.brand {
  font-weight: 700;
  font-size: 1.05rem;
}

.brand-sub {
  font-weight: 400;
  color: var(--text-muted);
  margin-left: 0.35rem;
}

.topbar nav {
  display: flex;
  gap: 0.5rem;
}

.topbar nav a {
  padding: 0.45rem 0.9rem;
  border-radius: 8px;
  color: var(--text-muted);
  text-decoration: none;
  font-size: 0.92rem;
  font-weight: 500;
}

.topbar nav a:hover {
  background: var(--gray-bg);
  color: var(--text);
}

.topbar nav a.active {
  background: var(--accent);
  color: var(--accent-contrast);
}

.content {
  flex: 1;
  width: 100%;
  max-width: 960px;
  margin: 0 auto;
  padding: 1.75rem 1.5rem 3rem;
}

.page-header {
  margin-bottom: 1.25rem;
}

.page-header h1 {
  margin: 0 0 0.25rem;
  font-size: 1.4rem;
}

.page-header p {
  margin: 0;
  color: var(--text-muted);
  font-size: 0.92rem;
}

.card {
  background: var(--surface);
  border: 1px solid var(--border);
  border-radius: 12px;
  padding: 1.1rem 1.25rem;
}

.btn {
  border: 1px solid var(--border);
  background: var(--surface);
  color: var(--text);
  border-radius: 8px;
  padding: 0.5rem 1rem;
  font-size: 0.88rem;
  font-weight: 600;
  cursor: pointer;
  transition: opacity 0.15s ease;
}

.btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.btn:not(:disabled):hover {
  opacity: 0.85;
}

.btn-primary {
  background: var(--accent);
  border-color: var(--accent);
  color: var(--accent-contrast);
}

.btn-approve {
  background: var(--green-bg);
  border-color: var(--green-bg);
  color: var(--green-text);
}

.btn-reject {
  background: var(--red-bg);
  border-color: var(--red-bg);
  color: var(--red-text);
}

.badge {
  display: inline-flex;
  align-items: center;
  padding: 0.15rem 0.6rem;
  border-radius: 999px;
  font-size: 0.75rem;
  font-weight: 700;
  letter-spacing: 0.02em;
  text-transform: uppercase;
}

.badge-proposed { background: var(--amber-bg); color: var(--amber-text); }
.badge-approved { background: var(--green-bg); color: var(--green-text); }
.badge-rejected { background: var(--red-bg); color: var(--red-text); }
.badge-gray { background: var(--gray-bg); color: var(--gray-text); }

pre.json {
  background: var(--gray-bg);
  color: var(--text);
  padding: 0.75rem;
  border-radius: 8px;
  overflow-x: auto;
  font-size: 0.82rem;
  margin: 0;
}

textarea, input, select {
  font-family: inherit;
  font-size: 0.9rem;
  border: 1px solid var(--border);
  border-radius: 8px;
  padding: 0.55rem 0.7rem;
  background: var(--surface);
  color: var(--text);
}

label {
  display: block;
  font-size: 0.85rem;
  font-weight: 600;
  margin-bottom: 0.3rem;
  color: var(--text-muted);
}
</style>
