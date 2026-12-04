#!/usr/bin/env node
/**
 * Genera docs/testing/Matriz_Pruebas_QA.md desde newman json.
 * Uso: node generar-matriz.js <resultados-newman.json> <qa-cases.json> <salida.md>
 */
const fs = require('fs');
const [,, resultsPath, casesPath, outPath] = process.argv;
if (!resultsPath || !casesPath || !outPath) {
  console.error('Uso: node generar-matriz.js <resultados.json> <qa-cases.json> <salida.md>');
  process.exit(1);
}
const results = JSON.parse(fs.readFileSync(resultsPath, 'utf8'));
const cases = JSON.parse(fs.readFileSync(casesPath, 'utf8'));

const execs = results.run.executions || [];
// Map by case id from item name "CP-XX - ..."
const byId = {};
for (const ex of execs) {
  const name = ex.item && ex.item.name ? ex.item.name : '';
  const m = name.match(/^(CP-\d+)/);
  if (m) byId[m[1]] = ex;
}

function esc(s) { return String(s || '').replace(/\|/g, '\\|').replace(/\n/g, ' '); }
function bodyPreview(ex) {
  if (!ex || !ex.response) return '—';
  const body = ex.response.stream ? Buffer.from(ex.response.stream).toString('utf8') : '';
  return body.length > 120 ? body.slice(0, 117) + '...' : body;
}

let md = `# Matriz de Pruebas QA - NordTafl (U4)\n\n`;
md += `**Fecha de ejecución:** ${new Date().toISOString()}\n`;
md += `**Herramienta:** Newman (Postman CLI)\n`;
md += `**Base URL:** ${results.environment?.values?.find(v=>v.key==='baseUrl')?.value || 'http://localhost:8080'}\n\n`;
md += `| ID | Categoría | Caso de prueba | Endpoint | Esperado | Obtenido | Estado | Evidencia |\n`;
md += `|---|---|---|---|---:|---:|:---:|---|\n`;

for (const c of cases) {
  const ex = byId[c.id];
  const status = ex && ex.response ? ex.response.code : 'N/A';
  const assertions = ex && ex.assertions ? ex.assertions : [];
  const failed = assertions.filter(a => a.error);
  const ok = status === c.esperado && failed.length === 0;
  // Special case CP-24 accepts 200 or 204
  const ok24 = c.id === 'CP-24' && (status === 200 || status === 204) && failed.length === 0;
  const pass = ok || ok24;
  const estado = pass ? '✅ PASS' : '❌ FAIL';
  const endpoint = `\`${c.metodo} ${c.ruta}\``;
  md += `| ${c.id} | ${esc(c.categoria)} | ${esc(c.titulo)} | ${endpoint} | ${c.esperado} | ${status} | ${estado} | [PEGAR CAPTURA ${c.id} AQUÍ] |\n`;
}

md += `\n## Resumen\n\n`;
const total = cases.length;
let passed = 0;
for (const c of cases) {
  const ex = byId[c.id];
  const status = ex && ex.response ? ex.response.code : null;
  const assertions = ex && ex.assertions ? ex.assertions : [];
  const failed = assertions.filter(a => a.error);
  const ok = (status === c.esperado || (c.id==='CP-24' && (status===200||status===204))) && failed.length === 0;
  if (ok) passed++;
}
md += `- **Total:** ${total}\n- **PASS:** ${passed}\n- **FAIL:** ${total - passed}\n- **Tasa de éxito:** ${((passed/total)*100).toFixed(1)}%\n\n`;
md += `> Las capturas de pantalla deben insertarse en la columna Evidencia, nombradas \`CP-XX.png\` dentro de \`docs/testing/evidencias/\`.\n`;

fs.writeFileSync(outPath, md, 'utf8');
console.log('Matriz generada:', outPath, '| PASS', passed, '/', total);
