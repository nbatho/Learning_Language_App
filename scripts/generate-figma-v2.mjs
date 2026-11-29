// Convert audited Figma measurements to compiled Kotlin Compose layouts and Android strings.
// Run after prepare-figma-v2.mjs. Layout JSON is a build-time handoff only.
import fs from 'node:fs';
import path from 'node:path';
import { planFigmaAssetOptimization, applyFigmaAssetOptimization } from './optimize-figma-assets.mjs';
const cache = '.figma-v2';
const source = JSON.parse(fs.readFileSync(`${cache}/prepared.json`, 'utf8'));
const inventory = JSON.parse(fs.readFileSync(`${cache}/inventory.json`, 'utf8'));
const corners = fs.existsSync(`${cache}/mixed-radii.json`) ? new Map(JSON.parse(fs.readFileSync(`${cache}/mixed-radii.json`, 'utf8')).map(([id,...r])=>[id,r])) : new Map();
const runtimeRoutes = new Set(JSON.parse(fs.readFileSync('docs/architecture/feature-routes.json', 'utf8')).map(({route}) => route));
const routeForId = new Map(inventory.flatMap(g => g.screens.map(([id, name]) => [id, name.split(' / ')[0]])));
const colors = {
  '#ffffffff':'Surface', '#ffd7ffb8':'Highlight', '#ff042c60':'Heading', '#ff4b4b4b':'Muted',
  '#ffd8dce0':'Border', '#ff3c3c3c':'Text', '#ffe4f6fe':'BlueTint', '#ff58cc02':'Primary',
  '#ff4cae02':'PrimaryEdge', '#ff000437':'OnPrimary', '#ffa5ed6e':'Outline', '#ff1cb0f6':'Blue',
  '#ffedf1e9':'Track', '#fffbedec':'DangerTint', '#ffb3261e':'Error', '#fffff3d6':'WarningTint',
  '#ff8a5700':'Warning', '#ffeaf2ef':'Track', '#ff52675f':'Muted', '#ff147d64':'SuccessInk',
};
const mainDir = 'app/src/main/java/com/example/languagelearning/core/ui/v2/generated';
// Frames rendered by V2Screen or V2Part in the app.
const appLayouts = new Set(`
  AUTH-01 AUTH-03 AUTH-04 AUTH-05 AUTH-06 AUTH-07 AUTH-08
  CHAT-01 CHAT-02 CHAT-03
  COURSE-01 COURSE-04 COURSE-05 COURSE-06
  HANZI-01 HANZI-02 HANZI-04 HANZI-06 HANZI-08 HANZI-10 HANZI-11 HANZI-12
  LESSON-02 LESSON-07
  PROFILE-02 PROFILE-04 PROFILE-06 PROFILE-07
  TEST-01 TEST-02 TEST-03 TEST-04 TEST-05 TEST-06 TEST-08 TEST-09 TEST-13 TEST-14 TEST-15
`.trim().split(/\s+/));
fs.mkdirSync(mainDir, { recursive:true });
const strings = [];
const q = s => JSON.stringify(s).replaceAll('$', '\\$');
const num = n => `${Number(Number(n || 0).toFixed(2))}f`;
const arr = values => `listOf(${values.map(num).join(', ')})`;
const manifest = [];
const excluded = new Set(['PROFILE-01']); // PROFILE-01 has a native implementation.
const generated = [];
// One Kotlin file per feature group (AUTH-01 -> AuthLayouts.kt) keeps the source set small.
const groups = new Map();
const header = imports => `package com.example.languagelearning.core.ui.v2.generated\n\n${imports.map(i => `import ${i}\n`).join('')}`;
const fileForRoute = route => { const g = route.split('-')[0].toLowerCase(); return `${g[0].toUpperCase()}${g.slice(1)}Layouts.kt`; };
for (const {tree} of source) {
  const route = routeForId.get(tree.i);
  if (excluded.has(route)) continue;
  const emitLayout = appLayouts.has(route);
  let index = 0, assetCount = 0;
  function node(n, depth = 0, omitted = false) {
    const sampleChat = (route === 'CHAT-02' || route === 'CHAT-03')
      && (n.n.startsWith('Message / ') || n.n === 'Suggestions');
    const skip = omitted || sampleChat;
    // Keep the named slot for live overrides without generating prototype content or navigation.
    if (n.n === 'Demo link') return `V2Layout(id = ${q(n.i)}, name = "Demo link")`;
    const args = [`id = ${q(n.i)}`];
    if (n.n) args.push(`name = ${q(n.n)}`);
    let kind = n.t === 'TEXT' ? 'text' : n.asset ? 'asset' : n.l === 'HORIZONTAL' ? 'row' : n.l === 'VERTICAL' ? 'column' : 'box';
    if (kind !== 'column') args.push(`kind = ${q(kind)}`);
    if (n.w) args.push(`width = ${num(n.w)}`);
    if (n.h) args.push(`height = ${num(n.h)}`);
    if (n.z?.[0] && n.z[0] !== 'HUG') args.push(`horizontal = ${q(n.z[0])}`);
    if (n.z?.[1] && n.z[1] !== 'HUG') args.push(`vertical = ${q(n.z[1])}`);
    if (n.g) args.push(`gap = ${num(n.g)}`);
    if (n.p?.some(Boolean)) args.push(`padding = ${arr(n.p)}`);
    if (n.a?.[0] !== 'MIN' && n.a?.[0]) args.push(`main = ${q(n.a[0])}`);
    if (n.a?.[1] !== 'MIN' && n.a?.[1]) args.push(`cross = ${q(n.a[1])}`);
    if (n.f) { if (!colors[n.f]) throw Error(`Unmapped color ${n.f}`); args.push(`fill = StudyColor.${colors[n.f]}`); }
    if (n.s) { args.push(`stroke = StudyColor.${colors[n.s]}`); args.push(`border = ${arr(n.b || [n.sw,n.sw,n.sw,n.sw])}`); }
    if (n.r || n.t === 'ELLIPSE') args.push(`radius = ${num(n.r || 999)}`);
    if (corners.has(n.i)) args.push(`corners = ${arr(corners.get(n.i))}`);
    if (n.opacity !== undefined) args.push(`opacity = ${num(n.opacity)}`);
    if (n.wrap === 'WRAP') args.push('wrap = true');
    if (n.v !== undefined) {
      const key = `v2_${route.toLowerCase().replaceAll('-', '_')}_${String(++index).padStart(3,'0')}`;
      strings.push([key, n.v]); args.push(`text = R.string.${key}`);
      if (n.size !== 16) args.push(`size = ${num(n.size)}`);
      const line = n.line?.unit === 'PIXELS' ? n.line.value : Math.round(n.size * 1.4);
      if (line !== 24) args.push(`line = ${num(line)}`);
      const weight = n.font?.variationSettings?.wght || ({Regular:400,Medium:500,SemiBold:600,Bold:700,ExtraBold:800}[n.font?.style] || 500);
      if (weight !== 500) args.push(`weight = ${weight}`);
      if (n.font?.family?.includes('Noto')) args.push('hanzi = true');
      if (n.align && n.align !== 'LEFT') args.push(`align = ${q(n.align)}`);
    }
    if (n.asset && emitLayout && !skip) {
      if (!n.assetFile) throw Error(`Missing asset ${route}: ${n.i}`);
      if (!fs.existsSync(`app/src/main/assets/figma_v2/${n.assetFile}`)) throw Error(`Asset file absent ${n.assetFile}`);
      args.push(`asset = ${q(n.assetFile)}`); assetCount++;
    }
    const link = n.links?.find(a => a[0] === 'BACK' || a[1]);
    let action = link?.[0] === 'BACK' ? 'back' : routeForId.get(link?.[1]);
    if (n.n === 'V2/GoogleButton') action = `operation:${route}:Google`;
    if (!action && n.n.startsWith('link:')) action = n.n.slice(5).split(' ')[0];
    if (!action && n.n === 'Course switch') action = 'COURSE-05';
    if (!action && (n.n === 'Audio' || n.n === 'Voice' || n.n.includes('AudioPlayer'))) action = `operation:${route}:play_audio`;
    if (action && (runtimeRoutes.has(action) || action === "back" || action.startsWith("operation:"))) args.push(`action = ${q(action)}`);
    if (n.x) args.push(`x = ${num(n.x)}`);
    if (n.y) args.push(`y = ${num(n.y)}`);
    const children = (n.c || []).map(child => node(child, depth + 1, skip)).filter(Boolean);
    if (skip) return null;
    if (!children.length) return `V2Layout(${args.join(', ')})`;
    const indent = '    '.repeat(depth);
    return `V2Layout(${args.join(', ')}, children = listOf(\n${children.map(child => indent + '    ' + child).join(',\n')}\n${indent}))`;
  }
  const funName = route.toLowerCase().replaceAll('-', '_');
  const description = (tree.n.split(" / ")[1] || tree.n).replaceAll("*/", "* /");
  const code = `/** ${description} */\ninternal fun ${funName}(): V2Layout =\n${node(tree)}\n`;
  // Native screens may still reference labels from a frame they no longer render.
  if (!emitLayout) continue;
  const file = path.posix.join(mainDir, fileForRoute(route));
  if (!groups.has(file)) groups.set(file, []);
  groups.get(file).push(code);
  generated.push([route, funName]);
  manifest.push({route, nodeId:tree.i, file, function:funName, assetSlots:assetCount});
}
// Clear stale layouts before writing the grouped files.
for (const file of fs.readdirSync(mainDir)) if (file.endsWith('.kt')) fs.rmSync(path.join(mainDir, file));
const layoutImports = ['com.example.languagelearning.R', 'com.example.languagelearning.core.ui.theme.StudyColor', 'com.example.languagelearning.core.ui.v2.V2Layout'];
for (const [file, codes] of groups) fs.writeFileSync(file, `${header(layoutImports)}\n${codes.join('\n')}`);
fs.writeFileSync(path.join(mainDir, 'V2Registry.kt'), `${header(['com.example.languagelearning.core.ui.v2.V2Layout'])}\ninternal val v2Layouts: Map<String, () -> V2Layout> = mapOf(\n${generated.map(([route, fn]) => `    ${q(route)} to ::${fn}`).join(',\n')}\n)\n`);
const usedStrings = new Set();
for (const file of fs.readdirSync('app/src/main/java', {recursive: true}).filter(file => file.endsWith('.kt'))) {
  for (const [, name] of fs.readFileSync(path.join('app/src/main/java', file), 'utf8').matchAll(/R\.string\.(v2_\w+)/g)) usedStrings.add(name);
}
const xml = s => s.replaceAll('&','&amp;').replaceAll('<','&lt;').replaceAll('>','&gt;').replaceAll("'","\\'").replaceAll('"','\\"').replaceAll('\n','\\n');
fs.writeFileSync('app/src/main/res/values/strings_v2.xml', `<?xml version="1.0" encoding="utf-8"?>\n<resources>\n${strings.filter(([name]) => usedStrings.has(name)).map(([k,v])=>`    <string name="${k}" formatted="false">${xml(v)}</string>`).join('\n')}\n</resources>\n`);
const imported = new Set(manifest.map(x=>x.route));
const manual = [{route:'PROFILE-01',nodeId:'267:3253',file:'app/src/main/java/com/example/languagelearning/feature/profile/screens/ProfileHomeScreen.kt',reference:'High-fidelity design context and screenshot; existing account state preserved.'}];
const done = new Set([...imported,...manual.map(x=>x.route)]);
fs.writeFileSync('docs/design/v2-manifest.json', JSON.stringify({source:'CoOS7KoauC0FwK2zPpzHxr',date:'2026-10-15',imported:manifest,manual,pending:inventory.flatMap(g=>g.screens.filter(([id,n])=>appLayouts.has(n.split(' / ')[0]) && !done.has(n.split(' / ')[0])).map(([id,n])=>({nodeId:id,name:n})))},null,2));
console.log(`Generated ${generated.length} native screens; ${strings.length} localized strings.`);
const assetCleanup = applyFigmaAssetOptimization(planFigmaAssetOptimization());
console.log(`Bundled assets: ${assetCleanup.afterFiles}; SVG paths and colors preserved.`);
