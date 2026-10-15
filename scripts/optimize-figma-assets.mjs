// Lossless cleanup of bundled Figma assets. Paths, colors, sizes and viewBox stay unchanged.
// Dry run: node scripts/optimize-figma-assets.mjs
// Apply:   node scripts/optimize-figma-assets.mjs --apply
import fs from 'node:fs';
import path from 'node:path';
import crypto from 'node:crypto';
import { fileURLToPath } from 'node:url';

const assetDirectory = 'app/src/main/assets/figma_v2';
const reportFile = 'docs/design/v2-asset-optimization.json';
const hash = data => crypto.createHash('sha256').update(data).digest('hex');
const assetPattern = /["']([a-f0-9]+\.(?:svg|png|jpg))["']/g;

function sourceFiles(directory) {
    return fs.readdirSync(directory, { withFileTypes: true }).flatMap(entry => {
        const file = path.join(directory, entry.name);
        if (entry.isSymbolicLink()) throw Error(`Unexpected symbolic link: ${file}`);
        if (entry.isDirectory()) return entry.name === 'assets' ? [] : sourceFiles(file);
        return /\.(?:kt|java|xml|json)$/.test(file) ? [file] : [];
    });
}

export function compactSvg(source) {
    let result = source.replace(/<!--[\s\S]*?-->/g, '');
    // IDs can affect clipping, masks, CSS, animation and accessibility references.
    if (!/url\s*\(|(?:xlink:)?href\s*=|<style\b|<script\b|<animate\b|aria-(?:labelledby|describedby)\s*=/i.test(result)) {
        result = result.replace(/\s+id="[^"]*"/g, '');
    }
    if (!/<(?:text|tspan|textPath)\b/i.test(result)) result = result.replace(/>\s+</g, '><');
    return result.trim();
}

export function planFigmaAssetOptimization() {
    const root = fs.realpathSync(assetDirectory);
    if (root !== path.resolve(assetDirectory) || fs.lstatSync(assetDirectory).isSymbolicLink()) {
        throw Error('Asset directory must resolve inside the current workspace.');
    }
    const files = sourceFiles('app/src');
    const references = new Map();
    const sources = files.map(file => {
        const text = fs.readFileSync(file, 'utf8');
        for (const [, name] of text.matchAll(assetPattern)) references.set(name, (references.get(name) || 0) + 1);
        return { file, text };
    });
    const assets = fs.readdirSync(root).sort().map(name => {
        const file = path.join(root, name);
        if (!/^[a-f0-9]+\.(?:svg|png|jpg)$/.test(name) || !fs.lstatSync(file).isFile() || fs.lstatSync(file).isSymbolicLink()) {
            throw Error(`Unexpected asset entry: ${name}`);
        }
        const original = fs.readFileSync(file);
        const optimized = name.endsWith('.svg') ? Buffer.from(compactSvg(original.toString('utf8'))) : original;
        return { name, file, original, optimized, uses: references.get(name) || 0 };
    });
    const names = new Set(assets.map(asset => asset.name));
    for (const name of references.keys()) if (!names.has(name)) throw Error(`Source references missing asset: ${name}`);
    const groups = new Map();
    for (const asset of assets) {
        const key = `${path.extname(asset.name)}:${hash(asset.optimized)}`;
        groups.set(key, [...(groups.get(key) || []), asset]);
    }
    const aliases = {};
    const keep = new Set();
    for (const group of groups.values()) {
        const ordered = group.toSorted((a, b) => b.uses - a.uses || a.name.localeCompare(b.name));
        if (ordered[0].uses === 0) continue;
        keep.add(ordered[0].name);
        for (const asset of ordered.slice(1)) if (asset.uses > 0) aliases[asset.name] = ordered[0].name;
    }
    const unused = assets.filter(asset => asset.uses === 0).map(asset => asset.name);
    const duplicates = assets.filter(asset => asset.uses > 0 && !keep.has(asset.name)).map(asset => asset.name);
    const kept = assets.filter(asset => keep.has(asset.name));
    const beforeBytes = assets.reduce((sum, asset) => sum + asset.original.length, 0);
    const afterBytes = kept.reduce((sum, asset) => sum + asset.optimized.length, 0);
    return {
        sources, assets, keep, aliases,
        report: {
            method: 'Remove unused assets, share byte-identical normalized SVGs, remove unreferenced IDs/comments and inter-element whitespace. Geometry and render attributes are preserved.',
            beforeFiles: assets.length, afterFiles: kept.length, beforeBytes, afterBytes,
            savedBytes: beforeBytes - afterBytes,
            savedPercent: Number(((beforeBytes - afterBytes) / beforeBytes * 100).toFixed(2)),
            beforeSvgFiles: assets.filter(asset => asset.name.endsWith('.svg')).length,
            afterSvgFiles: kept.filter(asset => asset.name.endsWith('.svg')).length,
            unused, duplicates, aliases,
        },
    };
}

export function applyFigmaAssetOptimization(plan, verification) {
    // Check all inputs before mutating sources or removing individual files.
    for (const asset of plan.assets) {
        if (!fs.readFileSync(asset.file).equals(asset.original)) throw Error(`Asset changed after planning: ${asset.name}`);
        if (path.dirname(asset.file) !== fs.realpathSync(assetDirectory)) throw Error('Removal target escaped the asset directory.');
    }
    for (const source of plan.sources) if (fs.readFileSync(source.file, 'utf8') !== source.text) throw Error(`Source changed after planning: ${source.file}`);
    let changedSources = 0;
    for (const { file, text } of plan.sources) {
        const next = text.replace(assetPattern, (literal, name) => plan.aliases[name] ? literal.replace(name, plan.aliases[name]) : literal);
        if (next !== text) { fs.writeFileSync(file, next); changedSources++; }
    }
    for (const asset of plan.assets) {
        if (!plan.keep.has(asset.name)) fs.unlinkSync(asset.file);
        else if (!asset.original.equals(asset.optimized)) fs.writeFileSync(asset.file, asset.optimized);
    }
    const result = { ...plan.report, changedSources, ...(verification ? { verification } : {}) };
    if (result.savedBytes > 0 || !fs.existsSync(reportFile)) fs.writeFileSync(reportFile, JSON.stringify(result, null, 2) + '\n');
    return result;
}

if (process.argv[1] && path.resolve(process.argv[1]) === fileURLToPath(import.meta.url)) {
    const plan = planFigmaAssetOptimization();
    console.log(JSON.stringify(process.argv.includes('--apply') ? applyFigmaAssetOptimization(plan) : plan.report, null, 2));
}
