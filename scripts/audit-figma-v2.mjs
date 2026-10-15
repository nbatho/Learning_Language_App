import fs from 'node:fs';
const manifest = JSON.parse(fs.readFileSync('docs/design/v2-manifest.json', 'utf8'));
const slots = [];
for (const screen of [...manifest.imported, ...manifest.manual,
    {file:'app/src/main/java/com/example/languagelearning/core/ui/v2/V2Components.kt'}]) {
  const code = fs.readFileSync(screen.file, 'utf8');
  for (const match of code.matchAll(/"([a-f0-9]+\.(?:svg|png))"/g)) {
    const file = `app/src/main/assets/figma_v2/${match[1]}`;
    if (!fs.existsSync(file) || fs.statSync(file).size === 0) throw Error(`Missing original Figma asset: ${file}`);
    slots.push(match[1]);
  }
  if (/https:\/\/www\.figma\.com\/api\/mcp\/asset/.test(code)) throw Error(`Temporary asset URL in ${screen.file}`);
}
const roots = [];
for (const file of new Set(slots)) {
  if (!file.endsWith('.svg')) continue;
  // Inspect root dimensions only. SVG paths remain intact and are rendered by AndroidSVG.
  const root = fs.readFileSync(`app/src/main/assets/figma_v2/${file}`, 'utf8').match(/<svg[^>]*>/)?.[0] || '';
  const width = root.match(/width="([^"]+)/)?.[1], height = root.match(/height="([^"]+)/)?.[1];
  if (!width || !height) throw Error(`SVG root dimensions missing: ${file}`);
  roots.push({file, width, height});
}
const result = {screens:manifest.imported.length+manifest.manual.length, assetSlots:slots.length, uniqueAssets:new Set(slots).size, emptyFiles:0, rootDimensionsVerified:roots.length};
fs.writeFileSync('docs/design/v2-asset-audit.json', JSON.stringify(result, null, 2) + '\n');
console.log(result);
