import { mkdir, writeFile } from 'node:fs/promises';
import { resolve, dirname } from 'node:path';
import { pathToFileURL } from 'node:url';

// Imports contract declarations only; never starts the backend or accesses credentials.
const backend = resolve(process.argv[2] ?? '../Learning_Language_Backend');
const { contracts, dataSchemas } = await import(pathToFileURL(resolve(backend, 'src/routes/contracts.js')));
const target = resolve('app/src/test/resources/backend-contracts.json');
const health = [
  { method: 'get', path: '/health', handler: 'live', public: true, data: { type: 'object', properties: { status: { type: 'string' } }, required: ['status'] } },
  { method: 'get', path: '/health/ready', handler: 'ready', public: true, data: { type: 'object', properties: { status: { type: 'string' }, database: { type: 'string' } }, required: ['status', 'database'] } },
];
await mkdir(dirname(target), { recursive: true });
await writeFile(target, JSON.stringify({ contracts: { ...contracts, health }, schemas: dataSchemas }, null, 2) + '\n');
console.log(`Exported ${Object.values(contracts).flat().length + health.length} routes to ${target}`);
