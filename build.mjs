// بناء نسختين من نفس الكود: نسخة الأدمن (فيها شاشة الإضافة) ونسخة المستخدمين (من غيرها خالص)
// node build.mjs
import fs from 'node:fs';
import path from 'node:path';

const SRC = 'src', OUT = 'dist';
const skip = new Set(['admin.js', 'admin.css']);

function copyDir(from, to) {
  fs.mkdirSync(to, { recursive: true });
  for (const e of fs.readdirSync(from, { withFileTypes: true })) {
    const a = path.join(from, e.name), b = path.join(to, e.name);
    if (e.isDirectory()) copyDir(a, b);
    else fs.copyFileSync(a, b);
  }
}

function build(kind) {
  const dir = path.join(OUT, kind);
  fs.rmSync(dir, { recursive: true, force: true });
  copyDir(SRC, dir);
  if (kind === 'user') { fs.rmSync(path.join(dir, 'admin.js'), { force: true }); fs.rmSync(path.join(dir, 'admin.css'), { force: true }); }
  const html = fs.readFileSync(path.join(dir, 'index.html'), 'utf8')
    .replace('<!--ADMIN-->', kind === 'admin'
      ? '<link rel="stylesheet" href="admin.css">\n<script src="admin.js"></script>'
      : '');
  fs.writeFileSync(path.join(dir, 'index.html'), html);
  // علامة النسخة داخل الكود نفسه (مش CSS)
  const js = fs.readFileSync(path.join(dir, 'app.js'), 'utf8')
    .replace('__ADMIN__', kind === 'admin' ? 'true' : 'false');
  fs.writeFileSync(path.join(dir, 'app.js'), js);
  // تأكيد إن شاشة الإضافة مش موجودة في نسخة المستخدمين
  if (kind === 'user') {
    const h = fs.readFileSync(path.join(dir, 'index.html'), 'utf8');
    if (h.includes('admin.js') || h.includes('vAdd')) throw new Error('admin leaked into user build');
  }
  console.log(kind, 'built ->', dir);
}

build('admin');
build('user');
