#!/usr/bin/env node
/**
 * Genera capturas CP-01..CP-24 en docs/testing/evidencias/
 * - Siembra fixtures QA (BD limpia via docker exec psql)
 * - Ejecuta cada caso de qa-cases.json
 * - Renderiza respuesta tipo Postman y toma screenshot con Playwright
 *
 * Uso: node docs/testing/scripts/tomar-capturas.js
 */
const fs = require('fs');
const path = require('path');
const { execSync } = require('child_process');
const { chromium } = require('playwright');

const ROOT = path.resolve(__dirname, '..', '..', '..');
const TESTING = path.join(ROOT, 'docs', 'testing');
const CASES_PATH = path.join(TESTING, 'casos', 'qa-cases.json');
const EVID_DIR = path.join(TESTING, 'evidencias');
const BASE = process.env.BASE_URL || 'http://localhost:8080';

const QA_PASSWORD = 'Password123!';
const BCRYPT_HASH = '$2a$12$218ThVAD0cGT8044SocOGuIUDjcEXHcF0l1P5cCYKEY6XjQTqtJGy';
const OTP_HASH = '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92'; // sha256(123456)

const U1 = '11111111-1111-1111-1111-111111111111';
const U2 = '22222222-2222-2222-2222-222222222222';
const U3 = '33333333-3333-3333-3333-333333333333';
const U4 = '44444444-4444-4444-4444-444444444444';
const U5 = '55555555-5555-5555-5555-555555555551';
const WAITING_GAME = '55555555-5555-5555-5555-555555555555';

function psql(sql) {
  const cmd = `docker exec nordtafl-backend-postgres-1 psql -U postgres -d nordtafl -v ON_ERROR_STOP=1 -c "${sql.replace(/"/g, '\\"').replace(/\n/g, ' ')}"`;
  return execSync(cmd, { cwd: ROOT, stdio: ['ignore', 'pipe', 'pipe'] }).toString();
}

async function api(method, url, { headers = {}, body, rawBody } = {}) {
  const opts = { method, headers: { ...headers } };
  if (rawBody !== undefined) {
    opts.body = rawBody;
  } else if (body !== undefined && body !== null && method !== 'GET' && method !== 'HEAD') {
    opts.headers['Content-Type'] = opts.headers['Content-Type'] || 'application/json';
    opts.body = typeof body === 'string' ? body : JSON.stringify(body);
  }
  const t0 = Date.now();
  const res = await fetch(url, opts);
  const ms = Date.now() - t0;
  const text = await res.text();
  let json = null;
  try { json = JSON.parse(text); } catch {}
  return { status: res.status, statusText: res.statusText, headers: Object.fromEntries(res.headers.entries()), text, json, ms };
}

function substitute(obj, vars) {
  if (obj === null || obj === undefined) return obj;
  if (typeof obj === 'string') return obj.replace(/\{\{(\w+)\}\}/g, (_, k) => (vars[k] !== undefined ? String(vars[k]) : `{{${k}}}`));
  if (Array.isArray(obj)) return obj.map(x => substitute(x, vars));
  if (typeof obj === 'object') { const o = {}; for (const [k,v] of Object.entries(obj)) o[k]=substitute(v,vars); return o; }
  return obj;
}

async function seed(vars) {
  console.log('== Seed DB ==');
  psql(`TRUNCATE TABLE game.moves, game.games, game.matchmaking_queue, game.elo_ratings, profile.preferences, profile.stats, auth.otp_codes, auth.refresh_tokens, auth.password_reset_tokens, auth.webauthn_credentials, auth.users RESTART IDENTITY CASCADE;`);
  psql(`INSERT INTO auth.users (id,nombre,correo,password_hash,rol,estado,email_verificado,acepto_terminos,created_at,updated_at) VALUES
    ('${U1}','QA Uno','qa1@nordtafl.test','${BCRYPT_HASH}','JUGADOR','ACTIVO',true,true,now(),now()),
    ('${U2}','QA Dos','qa2@nordtafl.test','${BCRYPT_HASH}','JUGADOR','ACTIVO',true,true,now(),now()),
    ('${U3}','QA Tres','qa3@nordtafl.test','${BCRYPT_HASH}','JUGADOR','ACTIVO',true,true,now(),now()),
    ('${U4}','QA Cuatro','qa4@nordtafl.test','${BCRYPT_HASH}','JUGADOR','ACTIVO',true,true,now(),now()),
    ('${U5}','QA Dup','qadup.qa@gmail.com','${BCRYPT_HASH}','JUGADOR','ACTIVO',true,true,now(),now());`);
  psql(`INSERT INTO auth.otp_codes (id,user_id,correo,codigo_hash,proposito,intentos,max_intentos,usado,expira_en,created_at)
    VALUES ('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa','${U4}','qa4@nordtafl.test','${OTP_HASH}','eliminar_cuenta',0,5,false,now()+interval '10 minutes',now());`);

  console.log('== Login tokens ==');
  for (const [n, email] of [['1','qa1@nordtafl.test'],['2','qa2@nordtafl.test'],['3','qa3@nordtafl.test'],['4','qa4@nordtafl.test']]) {
    const r = await api('POST', `${BASE}/api/v1/auth/login`, { body: { correo: email, password: QA_PASSWORD } });
    if (r.status !== 200) throw new Error(`Login user${n} falló: ${r.status} ${r.text}`);
    vars[`token_user${n}`] = r.json.data.accessToken;
    if (n === '1') vars.refresh_user1 = r.json.data.refreshToken;
  }

  console.log('== Fixtures ==');
  const g1 = await api('POST', `${BASE}/api/v1/games`, { headers: { Authorization: `Bearer ${vars.token_user1}` }, body: { tableroTamano: 11 } });
  if (g1.status !== 201) throw new Error(`Crear g1 falló: ${g1.status}`);
  vars.game_id = g1.json.data.id;

  psql(`INSERT INTO game.games (id,jugador_defensor,jugador_atacante,estado,tablero_tamano,turno_actual,tablero,movimientos_total,created_at,updated_at)
    VALUES ('${WAITING_GAME}','${U1}',NULL,'ESPERANDO',11,'defensor','[]',0,now(),now()) ON CONFLICT (id) DO NOTHING;`);
  vars.waiting_game_id = WAITING_GAME;

  const g2 = await api('POST', `${BASE}/api/v1/games`, { headers: { Authorization: `Bearer ${vars.token_user1}` }, body: { tableroTamano: 11 } });
  if (g2.status !== 201) throw new Error(`Crear g2 falló: ${g2.status}`);
  vars.game_started_id = g2.json.data.id;

  const otp = await api('POST', `${BASE}/api/v1/auth/otp/verify`, { body: { correo: 'qa4@nordtafl.test', codigo: '123456', proposito: 'ELIMINAR_CUENTA' } });
  if (otp.status !== 200) throw new Error(`OTP verify falló: ${otp.status} ${otp.text}`);
  vars.confirmation_token = otp.json.data.accessToken;
  console.log('Fixtures OK', { game_id: vars.game_id, waiting: vars.waiting_game_id, started: vars.game_started_id });
}

function escapeHtml(s) {
  return String(s).replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;').replace(/"/g,'&quot;');
}
function prettyJson(text) {
  try { return JSON.stringify(JSON.parse(text), null, 2); } catch { return text; }
}
function statusColor(code) {
  if (code >= 200 && code < 300) return '#1a7f37';
  if (code >= 400 && code < 500) return '#b54708';
  if (code >= 500) return '#b42318';
  return '#344054';
}
function renderHtml(c, req, res) {
  const reqHeaders = Object.entries(req.headers || {}).map(([k,v]) => `${k}: ${v}`).join('\n');
  const reqBody = req.rawBody !== undefined ? req.rawBody : (req.body ? JSON.stringify(req.body, null, 2) : '(sin body)');
  const resBody = prettyJson(res.text || '');
  const color = statusColor(res.status);
  return `<!doctype html><html><head><meta charset="utf-8"><style>
  body{font-family:Segoe UI,Arial,sans-serif;background:#f3f4f6;margin:0;padding:24px;color:#111827}
  .card{max-width:1100px;margin:0 auto;background:#fff;border:1px solid #e5e7eb;border-radius:12px;overflow:hidden;box-shadow:0 1px 2px rgba(0,0,0,.04)}
  .top{padding:20px 24px;border-bottom:1px solid #e5e7eb;background:#fbfdff}
  .id{font-size:13px;color:#6b7280;font-weight:700;letter-spacing:.04em}
  h1{margin:6px 0 0;font-size:24px;color:#111827}
  .meta{display:flex;gap:10px;flex-wrap:wrap;margin-top:12px}
  .pill{display:inline-flex;align-items:center;padding:4px 10px;border-radius:999px;font-size:12px;font-weight:700;background:#eef2ff;color:#3730a3}
  .method{background:#dbeafe;color:#1d4ed8}
  .status{background:${color}1a;color:${color}}
  .section{padding:18px 24px;border-bottom:1px solid #e5e7eb}
  .section:last-child{border-bottom:none}
  .label{font-size:12px;font-weight:700;color:#6b7280;text-transform:uppercase;letter-spacing:.05em;margin-bottom:8px}
  .url{font-family:Consolas,monospace;font-size:14px;background:#f9fafb;border:1px solid #e5e7eb;padding:12px;border-radius:8px;word-break:break-all}
  pre{margin:0;font-family:Consolas,monospace;font-size:12.5px;line-height:1.55;background:#0f172a;color:#e5e7eb;padding:14px;border-radius:8px;overflow:auto;white-space:pre-wrap;word-break:break-word}
  pre.light{background:#f9fafb;color:#111827;border:1px solid #e5e7eb}
  .grid{display:grid;grid-template-columns:1fr 1fr;gap:16px}
  @media (max-width:900px){.grid{grid-template-columns:1fr}}
  </style></head><body>
  <div class="card">
    <div class="top">
      <div class="id">${escapeHtml(c.id)} · ${escapeHtml(c.categoria)}</div>
      <h1>${escapeHtml(c.titulo)}</h1>
      <div class="meta">
        <span class="pill method">${escapeHtml(req.method)}</span>
        <span class="pill status">HTTP ${res.status} ${escapeHtml(res.statusText||'')}</span>
        <span class="pill">Tiempo: ${res.ms} ms</span>
        <span class="pill">Esperado: ${escapeHtml(String(c.esperado))}</span>
      </div>
    </div>
    <div class="section"><div class="label">Request URL</div><div class="url">${escapeHtml(req.method)} ${escapeHtml(req.url)}</div></div>
    <div class="section grid">
      <div><div class="label">Request Headers</div><pre class="light">${escapeHtml(reqHeaders || '(sin headers)')}</pre></div>
      <div><div class="label">Request Body</div><pre class="light">${escapeHtml(reqBody)}</pre></div>
    </div>
    <div class="section"><div class="label">Response Body (JSON)</div><pre>${escapeHtml(resBody)}</pre></div>
    <div class="section"><div class="label">Resultado</div><div class="url">Obtenido: <strong style="color:${color}">${res.status}</strong> · Esperado: <strong>${escapeHtml(String(c.esperado))}</strong> · ${res.status==c.esperado || (c.id==='CP-24' && (res.status===200||res.status===204)) ? '<span style="color:#1a7f37;font-weight:700">PASS</span>' : '<span style="color:#b42318;font-weight:700">REVISAR</span>'}</div></div>
  </div></body></html>`;
}

async function main() {
  const cases = JSON.parse(fs.readFileSync(CASES_PATH, 'utf8'));
  fs.mkdirSync(EVID_DIR, { recursive: true });

  const vars = {
    baseUrl: BASE, qa_password: QA_PASSWORD,
    user1_email: 'qa1@nordtafl.test', user2_email: 'qa2@nordtafl.test',
    user3_email: 'qa3@nordtafl.test', user4_email: 'qa4@nordtafl.test'
  };

  await seed(vars);

  const browser = await chromium.launch({ headless: true });
  const context = await browser.newContext({ viewport: { width: 1280, height: 900 }, deviceScaleFactor: 2 });

  const summary = [];
  for (const c of cases) {
    const req = {
      method: c.metodo,
      url: substitute(BASE + c.ruta, vars),
      headers: substitute(c.headers || {}, vars),
      body: c.rawBody !== undefined ? undefined : substitute(c.body, vars),
      rawBody: c.rawBody !== undefined ? substitute(c.rawBody, vars) : undefined
    };

    let res;
    try {
      res = await api(req.method, req.url, req);
    } catch (e) {
      res = { status: 0, statusText: 'ERROR', headers: {}, text: String(e), json: null, ms: 0 };
    }

    // capture dynamic values for chaining if needed
    if (c.id === 'CP-01' && res.json?.data?.id) vars.game_id = res.json.data.id;
    if (c.id === 'CP-02' && res.json?.data?.accessToken) { vars.token_user1 = res.json.data.accessToken; vars.refresh_user1 = res.json.data.refreshToken; }

    const page = await context.newPage();
    await page.setContent(renderHtml(c, req, res), { waitUntil: 'load' });
    // adjust height to content for full capture
    const height = await page.evaluate(() => document.body.scrollHeight);
    await page.setViewportSize({ width: 1280, height: Math.max(900, height + 40) });
    const out = path.join(EVID_DIR, `${c.id}.png`);
    await page.screenshot({ path: out, fullPage: true });
    await page.close();

    const ok = res.status === c.esperado || (c.id === 'CP-24' && (res.status === 200 || res.status === 204));
    summary.push({ id: c.id, esperado: c.esperado, obtenido: res.status, ok, file: out });
    console.log(`${ok ? 'PASS' : 'FAIL'} ${c.id} esperado=${c.esperado} obtenido=${res.status} -> ${path.basename(out)}`);
  }

  await browser.close();
  const pass = summary.filter(s => s.ok).length;
  console.log(`\nTotal: ${pass}/${summary.length} PASS`);
  console.log(`Evidencias en: ${EVID_DIR}`);
  const failed = summary.filter(s => !s.ok);
  if (failed.length) {
    console.log('Fallidos:');
    for (const f of failed) console.log(` - ${f.id}: esperado ${f.esperado}, obtenido ${f.obtenido}`);
    process.exitCode = 1;
  }
}

main().catch(e => { console.error(e); process.exit(1); });
