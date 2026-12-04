#!/usr/bin/env node
/**
 * Genera docs/testing/NordTafl_QA_Collection.json desde casos/qa-cases.json
 * Uso: node docs/testing/scripts/build-collection.js
 */
const fs = require('fs');
const path = require('path');

const root = path.resolve(__dirname, '..');
const casesPath = path.join(root, 'casos', 'qa-cases.json');
const outPath = path.join(root, 'NordTafl_QA_Collection.json');
const cases = JSON.parse(fs.readFileSync(casesPath, 'utf8'));

const groups = {};
for (const c of cases) {
  (groups[c.categoria] = groups[c.categoria] || []).push(c);
}

function makeUrl(ruta) {
  const raw = '{{baseUrl}}' + ruta;
  // simple split: path segments without leading slash
  const clean = ruta.replace(/^\//, '');
  const [pathPart, queryPart] = clean.split('?');
  const segments = pathPart.split('/').filter(Boolean);
  const url = { raw, host: ['{{baseUrl}}'], path: segments };
  if (queryPart) {
    url.query = queryPart.split('&').map(kv => {
      const [key, value] = kv.split('=');
      return { key, value: value || '' };
    });
  }
  return url;
}

function makeBody(c) {
  if (c.rawBody !== undefined) {
    return { mode: 'raw', raw: c.rawBody, options: { raw: { language: 'json' } } };
  }
  if (c.body === null || c.body === undefined) return undefined;
  return { mode: 'raw', raw: JSON.stringify(c.body, null, 2), options: { raw: { language: 'json' } } };
}

function testScript(c) {
  const lines = [];
  lines.push(`pm.test("CP-${c.id.replace('CP-','')}: status ${c.esperado}", function () {`);
  if (c.id === 'CP-24') {
    lines.push(`  pm.expect([200,204]).to.include(pm.response.code);`);
  } else {
    lines.push(`  pm.response.to.have.status(${c.esperado});`);
  }
  lines.push(`});`);
  lines.push(`pm.test("CP-${c.id.replace('CP-','')}: tiempo < 1500ms", function () {`);
  lines.push(`  pm.expect(pm.response.responseTime).to.be.below(1500);`);
  lines.push(`});`);
  if (c.contrato) {
    const fields = c.contrato.split(',').map(s => s.trim()).filter(Boolean);
    lines.push(`pm.test("CP-${c.id.replace('CP-','')}: contrato de respuesta", function () {`);
    lines.push(`  let json; try { json = pm.response.json(); } catch(e) { json = null; }`);
    lines.push(`  pm.expect(json).to.be.an('object');`);
    for (const f of fields) {
      const parts = f.split('.');
      let expr = 'json';
      for (const p of parts) expr += `['${p}']`;
      lines.push(`  pm.expect(${expr}, '${f}').to.not.be.undefined;`);
    }
    lines.push(`});`);
  }
  if (c.id === 'CP-22' || c.id === 'CP-21') {
    lines.push(`pm.test("CP-${c.id.replace('CP-','')}: sin exposición de información sensible", function () {`);
    lines.push(`  const body = pm.response.text().toLowerCase();`);
    lines.push(`  ['exception','stacktrace','at com.nordtafl','jdbc:','password','secret','sqlstate','org.postgresql'].forEach(k => {`);
    lines.push(`    pm.expect(body, 'no debe contener '+k).to.not.include(k);`);
    lines.push(`  });`);
    lines.push(`});`);
  }
  if (c.id === 'CP-24') {
    lines.push(`pm.test("CP-24: CORS header presente", function () {`);
    lines.push(`  const h = pm.response.headers.get('Access-Control-Allow-Origin');`);
    lines.push(`  pm.expect(h, 'Access-Control-Allow-Origin').to.not.be.null;`);
    lines.push(`});`);
  }
  // capture variables for chaining
  if (c.id === 'CP-01') {
    lines.push(`try { const j=pm.response.json(); if(j.data && j.data.id) pm.environment.set('game_id', j.data.id); } catch(e){}`);
  }
  if (c.id === 'CP-02') {
    lines.push(`try { const j=pm.response.json(); if(j.data){ pm.environment.set('token_user1', j.data.accessToken); pm.environment.set('refresh_user1', j.data.refreshToken); } } catch(e){}`);
  }
  return lines.join('\n');
}

const items = Object.entries(groups).map(([cat, arr]) => ({
  name: cat,
  item: arr.map(c => {
    const headers = Object.entries(c.headers || {}).map(([k,v]) => ({ key: k, value: v, type: 'text' }));
    const req = {
      method: c.metodo,
      header: headers,
      url: makeUrl(c.ruta),
      description: `${c.titulo}\n\nPrecondiciones: ${c.precondiciones || 'N/A'}\nEsperado: ${c.esperado}${c.nota ? '\nNota: '+c.nota : ''}`
    };
    const body = makeBody(c);
    if (body) req.body = body;
    return {
      name: `${c.id} - ${c.titulo}`,
      event: [{ listen: 'test', script: { type: 'text/javascript', exec: testScript(c).split('\n') } }],
      request: req,
      response: []
    };
  })
}));

const collection = {
  info: {
    name: 'NordTafl QA - U4 Pruebas de Servicios Web',
    schema: 'https://schema.getpostman.com/json/collection/v2.1.0/collection.json',
    description: 'Colección generada desde docs/testing/casos/qa-cases.json. 24 casos QA (CP-01..CP-24).'
  },
  variable: [
    { key: 'baseUrl', value: 'http://localhost:8080' },
    { key: 'qa_password', value: 'Password123!' },
    { key: 'user1_email', value: 'qa1@nordtafl.test' },
    { key: 'user2_email', value: 'qa2@nordtafl.test' },
    { key: 'user3_email', value: 'qa3@nordtafl.test' },
    { key: 'user4_email', value: 'qa4@nordtafl.test' },
    { key: 'token_user1', value: '' },
    { key: 'token_user2', value: '' },
    { key: 'token_user3', value: '' },
    { key: 'token_user4', value: '' },
    { key: 'refresh_user1', value: '' },
    { key: 'confirmation_token', value: '' },
    { key: 'game_id', value: '' },
    { key: 'game_started_id', value: '' }
  ],
  item: items
};

fs.writeFileSync(outPath, JSON.stringify(collection, null, 2));
console.log('Generado:', outPath, '| casos:', cases.length);
