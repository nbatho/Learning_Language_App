// Read-only verification of the feature-owned navigation registrations and migration map.
import fs from 'node:fs';
import path from 'node:path';

const root = 'app/src/main/java/com/example/languagelearning';
const inventory = JSON.parse(fs.readFileSync('docs/architecture/feature-routes.json', 'utf8'));
const moves = JSON.parse(fs.readFileSync('docs/architecture/feature-file-moves.json', 'utf8'));
const errors = [];
const seen = new Set();
for (const entry of inventory) {
  if (seen.has(entry.route)) errors.push(`Duplicate route: ${entry.route}`);
  seen.add(entry.route);
  const code = fs.readFileSync(entry.source, 'utf8');
  const name = entry.constant.split('.').at(-1);
  if (!code.includes(`const val ${name} = "${entry.route}"`)) errors.push(`Missing route constant: ${entry.constant}`);
  if (!code.includes(`route = ${entry.constant}`)) errors.push(`Missing registration: ${entry.route}`);
}
for (const [before, after] of Object.entries(moves)) {
  if (!fs.existsSync(after)) errors.push(`Missing migration target: ${before} → ${after}`);
}
function visit(directory) {
  for (const item of fs.readdirSync(directory, { withFileTypes: true })) {
    const file = path.join(directory, item.name);
    if (item.isDirectory()) visit(file);
    else if (file.endsWith('.kt')) {
      const code = fs.readFileSync(file, 'utf8');
      if (/^import com\.example\.languagelearning\.(?:app\.|data\.|core\.network\.)/m.test(code)) {
        errors.push(`Feature depends on app/data/network: ${file}`);
      }
    }
  }
}
visit(`${root}/feature`);
if (errors.length) throw new Error(errors.join('\n'));
console.log(`Feature audit passed: ${seen.size} stable routes; ${Object.keys(moves).length} file mappings; dependency boundaries intact.`);
