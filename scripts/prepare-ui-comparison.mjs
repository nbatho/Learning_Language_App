// Build a read-only comparison manifest from compiled Kotlin layouts and Android strings.
import fs from 'node:fs';
const directory = 'app/src/main/java/com/example/languagelearning/core/ui/v2/generated';
const strings = new Map();
const decode = value => value.replace(/&lt;/g, '<').replace(/&gt;/g, '>').replace(/&quot;/g, '"').replace(/&apos;/g, "'").replace(/&amp;/g, '&').replace(/\\n/g, '\n').replace(/\\(["'])/g, '$1');
for (const file of fs.readdirSync('app/src/main/res/values').filter(file => file.endsWith('.xml'))) {
  for (const match of fs.readFileSync(`app/src/main/res/values/${file}`, 'utf8').matchAll(/<string name="([^"]+)"[^>]*>([\s\S]*?)<\/string>/g)) strings.set(match[1], decode(match[2]));
}
function hash(value) {
  const text = JSON.stringify(value);
  let result = 2166136261;
  for (let i = 0; i < text.length; i++) result = Math.imul(result ^ text.charCodeAt(i), 16777619) >>> 0;
  return result.toString(16);
}
const groups = {};
for (const file of fs.readdirSync(directory).filter(file => file.endsWith('Layouts.kt'))) {
  for (const body of fs.readFileSync(`${directory}/${file}`, 'utf8').split(/(?=internal fun )/).slice(1)) {
    const route = body.match(/name = "([^"/]+) \//)?.[1];
    if (!route) continue;
    const nodes = {};
    for (const line of body.split('\n').filter(line => line.includes('V2Layout(id = '))) {
      const id = line.match(/id = "([^"]+)"/)[1];
      const number = (key, fallback = 0) => Number(line.match(new RegExp(`\\b${key} = (-?[\\d.]+)f`))?.[1] ?? fallback);
      const string = (key, fallback) => line.match(new RegExp(`\\b${key} = "([^"]+)"`))?.[1] ?? fallback;
      const key = line.match(/text = R.string.(\w+)/)?.[1];
      const geometry = [number('width'), number('height'), number('x'), number('y')];
      const text = key ? [strings.get(key), number('size', 16), number('line', 24), Number(line.match(/weight = (\d+)/)?.[1] ?? 500), line.includes('hanzi = true'), string('align', 'LEFT')] : null;
      nodes[id] = { geometry: hash(geometry), text: text ? hash(text) : null };
    }
    const group = route.split('-')[0];
    (groups[group] ??= []).push({ route, nodeId: body.match(/V2Layout\(id = "([^"]+)"/)[1], nodes });
  }
}
fs.mkdirSync('app/build/reports/ui-audit', { recursive: true });
fs.writeFileSync('app/build/reports/ui-audit/expected-layouts.json', JSON.stringify(groups));
const signatures = Object.fromEntries(Object.entries(groups).map(([group, frames]) => [group, frames.map(frame => {
  const nodes = Object.entries(frame.nodes).sort(([a], [b]) => a.localeCompare(b));
  return {
    route: frame.route, nodeId: frame.nodeId, nodeIds: nodes.map(([id]) => id),
    geometrySig: hash(nodes.map(([id, node]) => [id, node.geometry])),
    textSig: hash(nodes.map(([id, node]) => [id, node.text])),
  };
})]));
fs.writeFileSync('app/build/reports/ui-audit/expected-signatures.json', JSON.stringify(signatures));
console.log(`Prepared ${Object.values(groups).flat().length} layouts in ${Object.keys(groups).length} groups.`);
