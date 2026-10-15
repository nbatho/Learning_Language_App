// Build-time Figma handoff preparation. No Figma API, JSON layout, or remote assets at runtime.
import fs from 'node:fs';
import path from 'node:path';
import { spawnSync } from 'node:child_process';
const root = process.cwd();
const cache = path.join(root, '.figma-v2');
const inv = JSON.parse(fs.readFileSync(path.join(cache, 'inventory.json'), 'utf8'));
const sources = new Map();
const assets = new Map();
for (const [id] of inv.flatMap(g => g.screens)) {
  const file = path.join(cache, `context-${id.replace(':', '-')}.txt`);
  if (!fs.existsSync(file)) continue;
  const source = fs.readFileSync(file, 'utf8');
  if (!source.includes('export default function')) continue;
  const prefix = source.match(/const assetPathPrefix = "([^"]+)"/)?.[1];
  const vars = new Map();
  for (const match of source.matchAll(/const (\w+) = `\$\{assetPathPrefix\}\/([^`]+)`/g)) {
    if (!/^[a-f0-9]+\.(svg|png|jpg)$/.test(match[2])) continue;
    vars.set(match[1], match[2]);
    assets.set(match[2], `${prefix}/${match[2]}`);
  }
  const slots = new Map();
  for (const match of source.matchAll(/<(?:div|span)[^>]*data-node-id="([^"]+)"[^>]*>(?:(?!data-node-id).)*?<img[^>]*src=\{(\w+)\}/gs)) {
    if (vars.has(match[2])) slots.set(match[1], vars.get(match[2]));
  }
  sources.set(id, { slots, source, vars });
}
const target = path.join(root, 'app/src/main/assets/figma_v2');
fs.mkdirSync(target, { recursive: true });
if (process.argv.includes('--download')) {
  let failed = 0;
  for (const [file, url] of assets) {
    const output = path.join(target, file);
    if (fs.existsSync(output) && fs.statSync(output).size > 0) continue;
    const result = spawnSync('curl.exe', ['-L', '--fail', '--silent', '--show-error', '--retry', '2', '-o', output, url], { encoding: 'utf8' });
    if (result.status !== 0) { failed++; process.stderr.write(`${file}: ${result.stderr}\n`); }
  }
  console.log(`Figma assets: ${assets.size}, failed: ${failed}`);
  if (failed) process.exit(1);
}
const trees = inv.flatMap(g => g.screens.map(([id, name]) => {
  const file = path.join(cache, `layout-${id.replace(':', '-')}.json`);
  return fs.existsSync(file) ? { group: g.name, tree: JSON.parse(fs.readFileSync(file, 'utf8')) } : null;
})).filter(Boolean);
const bySuffix = new Map(), byName = new Map();
for (const s of sources.values()) {
  for (const match of s.source.matchAll(/<div[^>]*data-name="([^"]+)"[^>]*>\s*<img[^>]*src=\{(\w+)\}/g)) {
    if (s.vars.has(match[2])) byName.set(match[1], s.vars.get(match[2]));
  }
}
function walk(n, f) { f(n); for (const c of n.c || []) walk(c, f); }
for (const {tree} of trees) {
  const s = sources.get(tree.i);
  walk(tree, n => {
    const file = s?.slots.get(n.i) || s?.slots.get(n.sourceAssetId);
    if (file) {
      n.assetFile = file;
      const suffix = n.i.includes(';') ? n.i.slice(n.i.indexOf(';')) : '';
      if (suffix) bySuffix.set(suffix, file);
      if (!['Icon','Chevron'].includes(n.n)) byName.set(n.n, file);
    }
  });
}
const missing = [];
for (const {tree} of trees) {
  const s = sources.get(tree.i);
  walk(tree, n => {
    if (!n.asset || n.assetFile) return;
    const suffix = n.i.includes(';') ? n.i.slice(n.i.indexOf(';')) : '';
    n.assetFile = bySuffix.get(suffix) || byName.get(n.n);
    if (n.n === 'Google / Official G') n.assetFile = 'b654e.png';
    if (!n.assetFile) missing.push([tree.n.split(' / ')[0], n.i, n.n]);
  });
}
fs.writeFileSync(path.join(cache, 'prepared.json'), JSON.stringify(trees));
fs.writeFileSync(path.join(cache, 'asset-audit.json'), JSON.stringify({count:assets.size, missing}, null, 2));
console.log(`Prepared ${trees.length} native layouts; unresolved asset slots: ${missing.length}`);
