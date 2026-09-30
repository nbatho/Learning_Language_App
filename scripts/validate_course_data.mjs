// Validate generated draft data against the actual seven PostgreSQL migrations.
// Run from this repository: node scripts/validate_course_data.mjs
import assert from 'node:assert/strict';
import { createHash } from 'node:crypto';
import { readFile } from 'node:fs/promises';
import { createRequire } from 'node:module';
import { dirname, join, resolve } from 'node:path';
import { fileURLToPath, pathToFileURL } from 'node:url';

const root = resolve(dirname(fileURLToPath(import.meta.url)), '..');
const backend = resolve(root, '..', 'Learning_Language_Backend');
const requireBackend = createRequire(join(backend, 'package.json'));
const { PGlite } = await import(pathToFileURL(requireBackend.resolve('@electric-sql/pglite')).href);
const { applyMigrations, readMigrations } = await import(pathToFileURL(join(backend, 'scripts', 'lib', 'migrations.js')).href);
const files = ['zh-lessons.json', 'en-lessons.json'];
const datasets = await Promise.all(files.map(async name => JSON.parse(await readFile(join(root, 'data', name), 'utf8'))));
const db = new PGlite();

function canonical(value) {
  if (Array.isArray(value)) return `[${value.map(canonical).join(',')}]`;
  if (value !== null && typeof value === 'object') {
    return `{${Object.keys(value).sort().map(key => `${JSON.stringify(key)}:${canonical(value[key])}`).join(',')}}`;
  }
  return JSON.stringify(value);
}

async function insert(table, row) {
  const columns = Object.keys(row);
  const values = Object.values(row).map(value => value !== null && typeof value === 'object' ? JSON.stringify(value) : value);
  await db.query(`INSERT INTO learning.${table} (${columns.join(',')}) VALUES (${columns.map((_, i) => `$${i + 1}`).join(',')})`, values);
}

try {
  await applyMigrations(db, await readMigrations(), sql => db.exec(sql));
  const seed = await readFile(join(backend, 'seeds', '001_reference_data.sql'), 'utf8');
  await db.exec(`BEGIN; ${seed} COMMIT;`);
  const report = await readFile(join(root, 'docs', 'bao-cao-phan-tich-thiet-ke-he-thong.html'));
  const hash = createHash('sha256').update(report).digest('hex');
  for (const data of datasets) {
    assert.equal(data.status, 'draft');
    const expected = createHash('sha256').update(canonical(data.tables)).digest('hex');
    assert.equal(data.contentImport.manifest_hash, expected);
    assert.equal(data.tables.learning_curriculum_versions[0].source_hash, hash);
    const learner = (await db.query('INSERT INTO learning.learning_users(display_name) VALUES ($1) RETURNING id', [`Draft author ${data.languageCode}`])).rows[0];
    await insert('learning_content_imports', {...data.contentImport, authored_by:learner.id});
    for (const table of ['learning_curriculum_versions','learning_courses','learning_units',
        'learning_lessons','learning_lexemes','learning_meanings','learning_lesson_lexemes',
        'learning_exercises','learning_exercise_keys']) {
      for (const row of data.tables[table]) await insert(table, row);
    }
    const { rows:[counts] } = await db.query(`SELECT
      (SELECT count(*)::int FROM learning.learning_lessons WHERE language_code=$1) AS lessons,
      (SELECT count(*)::int FROM learning.learning_exercises WHERE language_code=$1) AS exercises,
      (SELECT count(*)::int FROM learning.learning_lexemes WHERE language_code=$1) AS lexemes`, [data.languageCode]);
    assert.equal(counts.lessons, data.languageCode === 'zh' ? 12 : 10);
    assert.equal(counts.exercises, data.languageCode === 'zh' ? 60 : 50);
    assert.equal(counts.lexemes, data.tables.learning_lexemes.length);
    for (const lesson of data.tables.learning_lessons) {
      const exercises = data.tables.learning_exercises.filter(exercise => exercise.lesson_id === lesson.id);
      assert.equal(exercises.length, 5);
      const stimuli = lesson.content.stimuli ?? [];
      for (const exercise of exercises) {
        if (exercise.stimulus_id) assert.ok(stimuli.some(item => item.id === exercise.stimulus_id));
      }
    }
    for (const exercise of data.tables.learning_exercises) {
      const key = data.tables.learning_exercise_keys.find(item => item.exercise_id === exercise.id);
      if (exercise.type === 'speaking') {
        assert.equal(key, undefined);
      } else {
        assert.ok(key);
        if (exercise.type === 'ordering') {
          const ids = exercise.options.map(option => option.id);
          assert.deepEqual([...key.grading.acceptedSequences[0]].sort(), [...ids].sort());
        } else {
          assert.ok(exercise.options.some(option => option.id === key.grading.answer));
        }
      }
    }
    console.log(`${data.languageCode}: ${counts.lessons} lessons, ${counts.exercises} exercises, ${counts.lexemes} lexemes — PostgreSQL constraints passed`);
  }
} finally {
  await db.close();
}
