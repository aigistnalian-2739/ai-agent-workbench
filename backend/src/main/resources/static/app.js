const API = '/api';

const QUICK_PROMPTS = {
  java: [
    'Migrate OrderService from Spring Boot 2.7 (javax.*) to Spring Boot 3.4 with Java 21 Records',
    'Audit this JPA repository for N+1 queries and missing @Transactional(readOnly = true)',
    'Generate JUnit 5 + Mockito unit tests with AssertJ for PaymentController'
  ],
  python: [
    'Design an async FastAPI endpoint with Pydantic v2 validation and OpenTelemetry hooks',
    'Optimize a Pandas ETL script that uses .iterrows() on a 2GB CSV dataset'
  ],
  'ibm-mainframe': [
    'Map a COBOL copybook with PIC S9(9)V99 COMP-3 fields to Java 21 BigDecimal Records',
    'Analyze CICS DFHCOMMAREA state and SYNCPOINT boundaries for REST API extraction'
  ],
  cloud: [
    'Review this Kubernetes Deployment manifest for non-root security and resource limits',
    'Audit our Terraform IAM module for wildcard permissions and unencrypted volumes'
  ]
};

const state = {
  stacks: [],
  profile: null,
  activeStack: 'java',
  skills: [],
  selectedSkill: null,
  viewMode: 'split',
  messages: [],
  loading: false,
  dirty: false
};

const el = (id) => document.getElementById(id);

function showToast(msg) {
  const t = el('statusToast');
  t.innerHTML = `<span class="w-1.5 h-1.5 rounded-full bg-brand-gold"></span><span>${escapeHtml(msg)}</span>`;
  t.classList.remove('hidden');
  setTimeout(() => t.classList.add('hidden'), 3200);
}

function escapeHtml(str) {
  return String(str ?? '')
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;');
}

function renderMarkdown(text) {
  if (window.marked && typeof window.marked.parse === 'function') {
    return window.marked.parse(text || '');
  }
  return `<div class="whitespace-pre-wrap">${escapeHtml(text)}</div>`;
}

async function init() {
  try {
    const [meta, stacks, profile] = await Promise.all([
      fetch(`${API}/meta`).then(r => r.json()),
      fetch(`${API}/stacks`).then(r => r.json()),
      fetch(`${API}/profile`).then(r => r.json())
    ]);
    el('confidentialityBanner').textContent = meta.confidentialityBanner;
    el('dbProfileBadge').textContent = (meta.activeDbProfile || 'h2').toUpperCase();

    state.stacks = stacks;
    state.profile = profile;
    state.activeStack = profile.defaultStackSlug || 'java';

    renderProfileHeader();
    renderStackTabs();
    await loadSkills(state.activeStack);
  } catch (err) {
    showToast('Failed to load workbench API: ' + err.message);
  }
}

function renderProfileHeader() {
  if (!state.profile) return;
  el('profileAvatar').textContent = (state.profile.displayName || 'A')[0].toUpperCase();
  el('profileName').textContent = state.profile.displayName || 'Principal Architect';
  el('profileSub').textContent = `${state.profile.roleTitle || 'SSO Active'} · ${state.profile.preferredProvider || 'demo'}`;
}

function renderStackTabs() {
  const nav = el('stackTabs');
  nav.innerHTML = '';
  state.stacks.forEach(s => {
    const active = s.slug === state.activeStack;
    const btn = document.createElement('button');
    btn.type = 'button';
    btn.textContent = s.displayName;
    btn.className = active
      ? 'px-3 py-1 rounded-md text-xs font-semibold bg-brand-caramel text-brand-cream shadow-sm transition'
      : 'px-3 py-1 rounded-md text-xs font-medium text-brand-gold-pale/80 hover:text-brand-cream hover:bg-brand-green-bright/50 transition';
    btn.onclick = () => {
      state.activeStack = s.slug;
      renderStackTabs();
      loadSkills(s.slug);
    };
    nav.appendChild(btn);
  });
  el('activeStackBadge').textContent = state.activeStack;
}

async function loadSkills(stackSlug) {
  const userId = state.profile?.id || 'usr-demo-1';
  const data = await fetch(`${API}/skills?stackSlug=${encodeURIComponent(stackSlug)}&userId=${encodeURIComponent(userId)}`).then(r => r.json());
  state.skills = data;
  state.selectedSkill = data[0] || null;
  state.dirty = false;
  renderSkillsList();
  renderEditor();
  renderChat();
}

function renderSkillsList() {
  const list = el('skillsList');
  list.innerHTML = '';
  state.skills.forEach(skill => {
    const active = state.selectedSkill?.slug === skill.slug;
    const subCount = skill.subAgentSlugs ? skill.subAgentSlugs.split(',').filter(Boolean).length : 0;
    const isFork = skill.scope === 'USER';

    const btn = document.createElement('button');
    btn.type = 'button';
    btn.className = `w-full text-left p-2.5 rounded-lg border transition group ${
      active
        ? 'bg-brand-caramel-bg/50 border-brand-gold text-brand-cream shadow-sm'
        : 'bg-brand-brown-medium/60 border-brand-brown-accent/70 text-brand-cream-muted hover:bg-brand-brown-medium hover:border-brand-caramel/60'
    }`;
    btn.innerHTML = `
      <div class="flex items-center justify-between gap-2">
        <span class="text-xs font-medium truncate text-brand-cream">${escapeHtml(skill.name)}</span>
        <span class="text-[10px] font-mono px-1.5 py-0.5 rounded font-semibold shrink-0 ${
          isFork
            ? 'bg-brand-green border border-brand-green-bright text-brand-green-light'
            : 'bg-brand-brown-darkest border border-brand-brown-accent text-brand-gold-pale'
        }">${isFork ? 'FORK v' + skill.version : 'ORG'}</span>
      </div>
      <div class="mt-1.5 flex items-center gap-2 text-[10px] text-brand-cream-muted/70">
        <span class="px-1.5 py-0.5 rounded bg-brand-brown-darkest border border-brand-brown-accent/70 text-brand-cream-muted font-mono">${escapeHtml(skill.agentRole)}</span>
        ${subCount > 0 ? `<span class="text-brand-caramel-light">${subCount} sub-agent${subCount > 1 ? 's' : ''}</span>` : ''}
      </div>
    `;
    btn.onclick = () => {
      state.selectedSkill = skill;
      state.dirty = false;
      renderSkillsList();
      renderEditor();
      renderChat();
    };
    list.appendChild(btn);
  });
}

function renderEditor() {
  const skill = state.selectedSkill;
  el('editorFilename').textContent = skill ? `${skill.slug}.md` : 'Select a skill';
  el('skillEditor').value = skill ? skill.markdownContent : '';
  el('chatInput').placeholder = skill ? `Message ${skill.name}...` : 'Select a skill first...';
  el('unsavedDot').classList.toggle('hidden', !state.dirty);

  if (skill && skill.scope === 'USER') {
    el('resetBaselineBtn').classList.remove('hidden');
  } else {
    el('resetBaselineBtn').classList.add('hidden');
  }

  const metaStrip = el('skillMetaStrip');
  if (!skill) {
    metaStrip.innerHTML = '';
    return;
  }
  const subs = skill.subAgentSlugs ? skill.subAgentSlugs.split(',').filter(Boolean) : [];
  const tools = skill.allowedTools ? skill.allowedTools.split(',').filter(Boolean) : [];
  metaStrip.innerHTML = `
    <span class="font-medium text-brand-cream-muted/70">Role:</span>
    <span class="px-1.5 py-0.5 rounded bg-brand-brown-medium border border-brand-brown-accent text-brand-cream font-mono">${escapeHtml(skill.agentRole)}</span>
    ${subs.length ? `<span class="text-brand-brown-accent">·</span><span class="text-brand-cream-muted/70">Sub-Agents:</span>` + subs.map(s => `<span class="px-1.5 py-0.5 rounded bg-brand-green/60 border border-brand-green-bright text-brand-green-light font-mono">${escapeHtml(s.trim())}</span>`).join('') : ''}
    ${tools.length ? `<span class="text-brand-brown-accent">·</span><span class="text-brand-cream-muted/70">MCP:</span><span class="text-brand-gold-pale font-mono">${tools.length} tool(s)</span>` : ''}
  `;
}

function renderChat() {
  const box = el('chatMessages');
  if (state.messages.length === 0) {
    const prompts = QUICK_PROMPTS[state.activeStack] || QUICK_PROMPTS.java;
    box.innerHTML = `
      <div class="h-full flex flex-col items-center justify-center text-center px-6">
        <div class="w-10 h-10 rounded-xl bg-brand-green/60 border border-brand-gold/40 flex items-center justify-center text-brand-gold mb-3">
          <svg class="w-5 h-5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/>
          </svg>
        </div>
        <p class="text-sm font-semibold text-brand-cream">${escapeHtml(state.selectedSkill?.name || 'AI Agent Workbench')}</p>
        <p class="text-xs text-brand-cream-muted mt-1 max-w-md leading-relaxed">
          Active stack: <strong class="text-brand-gold-pale">${escapeHtml(state.activeStack)}</strong>.
          Customize <code class="font-mono text-brand-caramel-light">skill.md</code> on the left and save your fork to immediately steer this agent.
        </p>
        <div class="mt-5 w-full max-w-md space-y-2 text-left">
          <div class="text-[10px] font-semibold uppercase tracking-wider text-brand-gold/80 px-1">Try a sample prompt</div>
          ${prompts.map(p => `
            <button type="button" class="quick-prompt w-full text-left px-3 py-2 rounded-lg bg-brand-brown-medium/80 hover:bg-brand-brown-medium border border-brand-brown-accent hover:border-brand-caramel text-xs text-brand-cream transition">
              ${escapeHtml(p)}
            </button>
          `).join('')}
        </div>
      </div>
    `;
    box.querySelectorAll('.quick-prompt').forEach(btn => {
      btn.addEventListener('click', () => {
        el('chatInput').value = btn.textContent.trim();
        el('chatForm').requestSubmit();
      });
    });
    return;
  }

  box.innerHTML = '';
  state.messages.forEach(m => {
    const wrap = document.createElement('div');
    wrap.className = `flex flex-col ${m.role === 'user' ? 'items-end' : 'items-start'}`;

    if (m.role === 'user') {
      const bubble = document.createElement('div');
      bubble.className = 'max-w-[85%] rounded-2xl rounded-br-sm px-4 py-2.5 text-xs leading-relaxed bg-brand-green border border-brand-green-bright text-brand-cream shadow-sm';
      bubble.textContent = m.text;
      wrap.appendChild(bubble);
    } else {
      const card = document.createElement('div');
      card.className = 'w-full max-w-[95%] rounded-xl bg-brand-brown-medium border border-brand-brown-accent p-4 text-xs shadow-sm';

      if (m.traces && m.traces.length > 0) {
        const totalMs = m.traces.reduce((acc, t) => acc + (t.latencyMs || 0), 0);
        const details = document.createElement('details');
        details.className = 'mb-3.5 rounded-lg bg-brand-brown-darkest border border-brand-brown-accent text-[11px] overflow-hidden';
        const summary = document.createElement('summary');
        summary.className = 'cursor-pointer px-3 py-2 flex items-center justify-between text-brand-cream hover:bg-brand-brown-dark select-none';
        summary.innerHTML = `
          <span class="flex items-center gap-2 font-medium">
            <span class="w-1.5 h-1.5 rounded-full bg-brand-gold"></span>
            Execution Trace (${m.traces.length} steps)
          </span>
          <span class="font-mono text-[10px] text-brand-cream-muted/75">${escapeHtml(m.scope || 'ORG')} · ${escapeHtml(m.provider || 'demo')} · ${totalMs}ms</span>
        `;
        details.appendChild(summary);

        const list = document.createElement('div');
        list.className = 'px-3 py-2.5 space-y-2 border-t border-brand-brown-accent/80';
        m.traces.forEach(t => {
          const row = document.createElement('div');
          row.className = 'flex items-start justify-between gap-3 text-brand-cream-muted';
          row.innerHTML = `
            <div class="flex items-start gap-2 min-w-0">
              <span class="font-mono text-[9px] px-1.5 py-0.5 rounded bg-brand-brown-dark border border-brand-caramel/40 text-brand-caramel-light shrink-0 mt-0.5">${escapeHtml(t.stepType)}</span>
              <div class="leading-snug"><strong class="text-brand-cream">${escapeHtml(t.agentName)}</strong> <span class="text-brand-cream-muted">${escapeHtml(t.summary)}</span></div>
            </div>
            <span class="font-mono text-[10px] text-brand-gold/80 shrink-0">${t.latencyMs}ms</span>
          `;
          list.appendChild(row);
        });
        details.appendChild(list);
        card.appendChild(details);
      }

      const content = document.createElement('div');
      content.className = 'md-prose';
      content.innerHTML = renderMarkdown(m.text);
      card.appendChild(content);
      wrap.appendChild(card);
    }

    box.appendChild(wrap);
  });

  if (state.loading) {
    const loader = document.createElement('div');
    loader.className = 'flex items-center gap-2 text-xs text-brand-gold px-1';
    loader.innerHTML = '<span class="w-2 h-2 rounded-full bg-brand-gold animate-ping"></span><span>Orchestrating supervisor &amp; sub-agents...</span>';
    box.appendChild(loader);
  }
  box.scrollTop = box.scrollHeight;
}

function setViewMode(mode) {
  state.viewMode = mode;
  document.querySelectorAll('.view-btn').forEach(btn => {
    const active = btn.dataset.mode === mode;
    btn.className = active
      ? 'view-btn px-2.5 py-1 rounded-md text-[11px] font-medium bg-brand-caramel text-brand-cream shadow-sm'
      : 'view-btn px-2.5 py-1 rounded-md text-[11px] font-medium text-brand-cream-muted hover:text-brand-cream';
  });

  const ed = el('editorPane');
  const ch = el('chatPane');
  ed.classList.remove('hidden', 'w-1/2', 'w-full', 'border-r');
  ch.classList.remove('hidden', 'w-1/2', 'w-full');

  if (mode === 'split') {
    ed.classList.add('w-1/2', 'border-r');
    ch.classList.add('w-1/2');
  } else if (mode === 'editor') {
    ed.classList.add('w-full');
    ch.classList.add('hidden');
  } else {
    ed.classList.add('hidden');
    ch.classList.add('w-full');
  }
}

document.querySelectorAll('.view-btn').forEach(btn => {
  btn.addEventListener('click', () => setViewMode(btn.dataset.mode));
});

el('skillEditor').addEventListener('input', () => {
  if (!state.selectedSkill) return;
  state.dirty = el('skillEditor').value !== state.selectedSkill.markdownContent;
  el('unsavedDot').classList.toggle('hidden', !state.dirty);
});

el('clearChatBtn').addEventListener('click', () => {
  state.messages = [];
  renderChat();
});

el('saveForkBtn').addEventListener('click', async () => {
  if (!state.selectedSkill || !state.profile) return;
  const res = await fetch(`${API}/skills/fork`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({
      userId: state.profile.id,
      stackSlug: state.activeStack,
      slug: state.selectedSkill.slug,
      name: state.selectedSkill.name,
      agentRole: state.selectedSkill.agentRole,
      subAgentSlugs: state.selectedSkill.subAgentSlugs,
      allowedTools: state.selectedSkill.allowedTools,
      markdownContent: el('skillEditor').value
    })
  });
  const saved = await res.json();
  state.skills = state.skills.map(s => (s.slug === saved.slug ? saved : s));
  state.selectedSkill = saved;
  state.dirty = false;
  renderSkillsList();
  renderEditor();
  showToast(`Saved personal fork (v${saved.version}) of ${saved.name}`);
});

el('resetBaselineBtn').addEventListener('click', async () => {
  if (!state.selectedSkill || !state.profile) return;
  const url = `${API}/skills/fork?stackSlug=${encodeURIComponent(state.activeStack)}&slug=${encodeURIComponent(state.selectedSkill.slug)}&userId=${encodeURIComponent(state.profile.id)}`;
  const orgSkill = await fetch(url, { method: 'DELETE' }).then(r => r.json());
  state.skills = state.skills.map(s => (s.slug === orgSkill.slug ? orgSkill : s));
  state.selectedSkill = orgSkill;
  state.dirty = false;
  renderSkillsList();
  renderEditor();
  showToast(`Reset ${orgSkill.name} to ORG baseline`);
});

el('chatForm').addEventListener('submit', async (e) => {
  e.preventDefault();
  const prompt = el('chatInput').value.trim();
  if (!prompt || !state.selectedSkill || state.loading) return;

  state.messages.push({ role: 'user', text: prompt });
  el('chatInput').value = '';
  state.loading = true;
  el('sendBtn').disabled = true;
  renderChat();

  try {
    const res = await fetch(`${API}/chat`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        userId: state.profile?.id || 'usr-demo-1',
        stackSlug: state.activeStack,
        skillSlug: state.selectedSkill.slug,
        prompt,
        enableMultiAgent: el('toggleMultiAgent').checked,
        enableRag: el('toggleRag').checked
      })
    });
    const data = await res.json();
    state.messages.push({
      role: 'assistant',
      text: data.answer,
      scope: data.activeSkillScope,
      provider: data.providerUsed,
      traces: data.traces || []
    });
  } catch (err) {
    state.messages.push({ role: 'assistant', text: 'Error contacting backend: ' + err.message, traces: [] });
  } finally {
    state.loading = false;
    el('sendBtn').disabled = false;
    renderChat();
  }
});

el('profileBtn').addEventListener('click', () => {
  if (!state.profile) return;
  el('pfDisplayName').value = state.profile.displayName || '';
  el('pfProvider').value = state.profile.preferredProvider || 'demo';
  el('pfModel').value = state.profile.preferredModel || 'gpt-4o-mini';

  const sel = el('pfDefaultStack');
  sel.innerHTML = '';
  state.stacks.forEach(s => {
    const opt = document.createElement('option');
    opt.value = s.slug;
    opt.textContent = s.displayName;
    if (s.slug === state.profile.defaultStackSlug) opt.selected = true;
    sel.appendChild(opt);
  });
  el('profileModal').classList.remove('hidden');
});

el('cancelProfileBtn').addEventListener('click', () => {
  el('profileModal').classList.add('hidden');
});

el('profileForm').addEventListener('submit', async (e) => {
  e.preventDefault();
  const payload = {
    ...state.profile,
    displayName: el('pfDisplayName').value,
    defaultStackSlug: el('pfDefaultStack').value,
    preferredProvider: el('pfProvider').value,
    preferredModel: el('pfModel').value
  };
  const updated = await fetch(`${API}/profile`, {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload)
  }).then(r => r.json());
  state.profile = updated;
  state.activeStack = updated.defaultStackSlug;
  renderProfileHeader();
  renderStackTabs();
  await loadSkills(state.activeStack);
  el('profileModal').classList.add('hidden');
  showToast('Profile & LLM preferences saved');
});

init();
