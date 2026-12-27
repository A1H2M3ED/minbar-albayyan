// Deterministic frame capture of /downloads/minbar/sample.html via CDP.
// usage: node capture.mjs still <outdir> <t1,t2,...>
//        node capture.mjs frames <outdir> <durationSec> <fps> [startSec]
import { spawn } from "node:child_process";
import fs from "node:fs";
import path from "node:path";

const CHROME = "/usr/bin/google-chrome";
const PORT = 9333;
const URL_PAGE = process.env.PAGE || "file:///downloads/minbar/sample.html?t=0";
const W = +(process.env.W||390), H = +(process.env.H||844), DSF = +(process.env.DSF||2);

const [, , mode, outdir, a3, a4, a5] = process.argv;
fs.mkdirSync(outdir, { recursive: true });

const chrome = spawn(CHROME, [
  "--headless=new", `--remote-debugging-port=${PORT}`,
  "--user-data-dir=/tmp/cdp-profile", "--no-sandbox", "--disable-dev-shm-usage",
  "--hide-scrollbars", "--force-color-profile=srgb", "--font-render-hinting=none",
  "--disable-features=Translate,BackForwardCache",
  `--window-size=${W},${H}`, "about:blank"
], { stdio: ["ignore", "ignore", "pipe"] });
let chromeErr = "";
chrome.stderr.on("data", d => { chromeErr += d.toString(); });

const sleep = ms => new Promise(r => setTimeout(r, ms));

async function version() {
  for (let i = 0; i < 100; i++) {
    try {
      const r = await fetch(`http://127.0.0.1:${PORT}/json/version`);
      if (r.ok) return await r.json();
    } catch {}
    await sleep(100);
  }
  throw new Error("chrome devtools not up: " + chromeErr.slice(-800));
}

const v = await version();
const ws = new WebSocket(v.webSocketDebuggerUrl);
await new Promise((res, rej) => { ws.onopen = res; ws.onerror = e => rej(new Error("ws error")); });

let nextId = 1;
const pending = new Map();
const events = [];
ws.onmessage = ev => {
  const m = JSON.parse(ev.data);
  if (m.id && pending.has(m.id)) {
    const { resolve, reject } = pending.get(m.id);
    pending.delete(m.id);
    m.error ? reject(new Error(JSON.stringify(m.error))) : resolve(m.result);
  } else if (m.method) {
    events.push(m);
  }
};
function send(method, params = {}, sessionId) {
  const id = nextId++;
  const msg = { id, method, params };
  if (sessionId) msg.sessionId = sessionId;
  return new Promise((resolve, reject) => {
    pending.set(id, { resolve, reject });
    ws.send(JSON.stringify(msg));
    setTimeout(() => { if (pending.has(id)) { pending.delete(id); reject(new Error("timeout " + method)); } }, 30000);
  });
}

const { targetId } = await send("Target.createTarget", { url: "about:blank" });
const { sessionId } = await send("Target.attachToTarget", { targetId, flatten: true });
const S = sessionId;

await send("Page.enable", {}, S);
await send("Runtime.enable", {}, S);
await send("Emulation.setDeviceMetricsOverride",
  { width: W, height: H, deviceScaleFactor: DSF, mobile: true, screenWidth: W, screenHeight: H }, S);

await send("Page.navigate", { url: URL_PAGE }, S);
for (let i = 0; i < 200; i++) {
  if (events.some(e => e.method === "Page.loadEventFired")) break;
  await sleep(50);
}
await sleep(600); // fonts

// sanity: viewport size
const m = await send("Runtime.evaluate", {
  expression: "JSON.stringify({w:innerWidth,h:innerHeight,dpr:devicePixelRatio,font:document.fonts.status})",
  returnByValue: true
}, S);
console.log("viewport:", m.result.value);

async function shot(t, file) {
  await send("Runtime.evaluate", { expression: `renderFrame(${t})`, returnByValue: true }, S);
  await send("Runtime.evaluate", { expression: `new Promise(r=>requestAnimationFrame(()=>requestAnimationFrame(()=>r(1))))`, awaitPromise: true, returnByValue: true }, S);
  await sleep(70);
  const r = await send("Page.captureScreenshot",
    { format: "jpeg", quality: 96, fromSurface: true, captureBeyondViewport: false }, S);
  fs.writeFileSync(file, Buffer.from(r.data, "base64"));
  return r.data.length;
}

const t0 = Date.now();
if (mode === "still") {
  const list = a3.split(",").map(Number);
  for (const t of list) {
    const f = path.join(outdir, `t${t.toFixed(2)}.jpg`);
    const n = await shot(t, f);
    console.log("still", t, f, n);
  }
} else if (mode === "fill") {
  const fps = Number(a3);
  for (const idx of a4.split(",").map(Number)) {
    const f = path.join(outdir, `f${String(idx).padStart(5, "0")}.jpg`);
    await shot(idx / fps, f);
  }
  console.log("filled", a4);
} else if (mode === "frames") {
  const dur = Number(a3), fps = Number(a4), start = Number(a5 || 0);
  const total = Math.round((dur - start) * fps);
  for (let i = 0; i < total; i++) {
    const t = start + i / fps;
    const idx = Math.round(start * fps) + i;
    const f = path.join(outdir, `f${String(idx).padStart(5, "0")}.jpg`);
    await shot(t, f);
    if (i % 50 === 0) process.stdout.write(`frame ${i}/${total}\r`);
  }
  console.log(`\nframes done: ${total} in ${((Date.now() - t0) / 1000).toFixed(1)}s`);
}
ws.close();
chrome.kill("SIGKILL");
process.exit(0);
