// Runs the rules of widget.js on made-up forecasts and writes what they answer.
// The Kotlin test reads the file and must answer the same.  Usage: node android/tools/make-fixtures.js
const fs = require("fs"), path = require("path");
const root = path.join(__dirname, "..", "..");
const code = fs.readFileSync(path.join(root, "widget.js"), "utf8");

globalThis.Path2D = class { moveTo() {} lineTo() {} bezierCurveTo() {} quadraticCurveTo() {} closePath() {} rect() {} arc() {} };
const { view } = new Function("var widget;\n" + code + "\nreturn { view };")();

let seed = 20270101;
const rnd = () => (seed = (seed * 48271) % 2147483647) / 2147483647;
const pick = list => list[Math.floor(rnd() * list.length)];
const one = v => Math.round(v * 10) / 10;
const HOUR = 3600000, ZONE_OFFSET = 9 * HOUR; // Asia/Seoul
const epochDay = at => Math.floor((at + ZONE_OFFSET) / 86400000);

const out = [];
for (let n = 0; n < 600; n++) {
  const start = Date.UTC(2027, Math.floor(rnd() * 12), 1 + Math.floor(rnd() * 27)) - ZONE_OFFSET; // local midnight
  const now = start + Math.floor(rnd() * 24 * 60) * 60000;
  const base = rnd() * 40 - 10, swing = rnd() * 10;
  const weather = pick([[0, 1, 2, 3], [0, 1], [3, 61, 63], [3, 71, 73, 85], [3, 61, 71, 73], [95, 61, 3], [66, 3, 51], [2, 3, 45]]);
  const windy = rnd() < .2, noChance = rnd() < .1, noGust = rnd() < .1, wetness = rnd();
  const hours = [];
  for (let h = -1; h < 48; h++) {
    const at = start + h * HOUR, temp = one(base + swing * Math.sin((h - 8) / 24 * 2 * Math.PI) + rnd());
    const local = new Date(at + ZONE_OFFSET).getUTCHours();
    hours.push({
      at, day: epochDay(at), hour: local, temp, felt: one(temp - rnd() * 5 + (rnd() < .1 ? 6 : 0)),
      chance: noChance ? null : Math.round(rnd() * rnd() < wetness / 3 ? 40 + rnd() * 60 : rnd() * 30),
      code: pick(weather), wind: one(windy ? 25 + rnd() * 30 : rnd() * 20), gust: noGust ? null : one(windy ? 35 + rnd() * 40 : rnd() * 40),
      uv: local > 8 && local < 17 ? one(rnd() * 9) : 0,
    });
  }
  const dusty = pick([20, 60, 130]);
  const air = hours.map(h => ({ at: h.at, pm10: rnd() < .03 ? null : one(rnd() * dusty * 1.5), pm25: rnd() < .03 ? null : one(rnd() * dusty * .7) }));
  // the same hours that load() keeps
  const today = epochDay(now);
  const kept = hours.filter(r => (r.day >= today || r.at > now - HOUR) && r.day <= today + 1);
  const ctx = {
    now, locale: "en-GB", timeZone: "Asia/Seoul", units: { temperature: rnd() < .15 ? "fahrenheit" : "celsius", hours: 24 },
    state: { sky: { here: "37.57,126.98", zone: "Asia/Seoul", loaded: now, hours: kept, air } },
  };
  const d = view(ctx);
  out.push(["CASE", n, now, today, ctx.units.temperature === "fahrenheit" ? 1 : 0].join("\t"));
  for (const r of kept) out.push(["H", r.at, r.day, r.hour, r.temp, r.felt, r.chance, r.code, r.wind, r.gust, r.uv].join("\t"));
  for (const r of air) if (Math.abs(r.at - now) < 2 * HOUR) out.push(["A", r.at, r.pm10, r.pm25].map(String).join("\t"));
  const clean = s => String(s).replace(/[\u200e\u00a0]/g, c => c === "\u00a0" ? " " : "");
  out.push(["E", d.main || "", clean(d.temp), d.advice, clean(d.note), d.extras.join(","), +!!d.snow, +!!d.rain, +!!d.mask,
    d.warmth.toFixed(6), d.parts.map(p => p.t + " " + clean(p.temp)).join(","), d.dust.map(q => q.t + (q.bad ? "!" : "")).join(",")].join("\t"));
}
const file = path.join(__dirname, "..", "app", "src", "test", "resources", "rules-fixtures.tsv");
fs.writeFileSync(file, out.join("\n") + "\n");
console.log("wrote", file, out.length, "lines");
