import { mkdirSync, rmSync, copyFileSync, cpSync, existsSync } from 'node:fs';
import { dirname, join } from 'node:path';
import { fileURLToPath } from 'node:url';

const root = join(dirname(fileURLToPath(import.meta.url)), '..');
const www = join(root, 'www');
rmSync(www, { recursive: true, force: true });
mkdirSync(join(www, 'icons'), { recursive: true });
for (const f of ['index.html', 'manifest.json', 'sw.js']) {
  const src = join(root, f);
  if (!existsSync(src)) { console.error('Falta ' + f); process.exit(1); }
  copyFileSync(src, join(www, f));
}
cpSync(join(root, 'icons'), join(www, 'icons'), { recursive: true });
console.log('www listo con index.html, manifest.json, sw.js e iconos');
