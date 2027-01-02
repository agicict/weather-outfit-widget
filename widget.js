const { painted } = (() => {
  const front = null, places = () => [];
  // The art only draws: these names are empty in it.
  const art = (function (fetch, connector, claude, storage, location, app, widget, globalThis, action, openUrl, Painting) { return (() => {
// 1 garment on a hanger, on a rail; words below or beside it
// Light: from the upper left
// Colors: 4 walls from icy to hot, navy ink
// Letters: sans-serif 700, as large as fits; facts at 600
// Data: main is the garment, extras hang by it, warmth mixes the wall
// No data: the bare hanger and the place
const INK = "#1E2B48";
const STOPS = [[203,228,248],[203,240,222],[255,239,188],[255,208,179]];
// The color of the wall, also as "#RRGGBB" for around the art
const wallOf = d => { const t = d.warmth * 3, i = Math.min(2, t | 0); return STOPS[i].map((a, j) => Math.round(a + (STOPS[i + 1][j] - a) * (t - i))); };
const groundOf = d => "#" + wallOf(d).map(v => v.toString(16)).join("");
const LEN = { jacket: 98, sweater: 98, tee: 100, raincoat: 108, coat: 111 };

// Helpers
const P = s => typeof s === "string" ? new Path2D(s) : s;
const lin = (c, x, y, X, Y, ...k) => {
  const g = c.createLinearGradient(x, y, X, Y);
  k.forEach((v, i) => g.addColorStop(i / (k.length - 1), v));
  return g;
};
const fill = (c, p, f) => { c.fillStyle = f; c.fill(P(p)); };
const line = (c, p, col, wd, dash = []) => { c.setLineDash(dash); c.strokeStyle = col; c.lineWidth = wd; c.stroke(P(p)); c.setLineDash([]); };
function sym(a) {
  const p = new Path2D();
  p.moveTo(a[0], a[1]);
  for (let i = 2; i < a.length; i += 6) p.bezierCurveTo(...a.slice(i, i + 6));
  for (let i = a.length - 6; i > 0; i -= 6) p.bezierCurveTo(-a[i + 2], a[i + 3], -a[i], a[i + 1], -a[i - 2], a[i - 1]);
  p.closePath();
  return p;
}
function folds(c, col, list) {
  const p = new Path2D();
  for (const [x, y, X, Y, b, t] of list) {
    p.moveTo(x, y);
    p.quadraticCurveTo((x + X) / 2 + b, (y + Y) / 2, X, Y);
    p.quadraticCurveTo((x + X) / 2 + b + t, (y + Y) / 2 + t / 3, x, y);
  }
  fill(c, p, col);
}
// Cloth: k = [light, base, dark]
function body(c, p, k, dark, light) {
  fill(c, p, lin(c, -34, 20, 36, 90, ...k));
  c.save(); c.clip(p);
  folds(c, k[2] + "66", dark);
  folds(c, k[0] + "99", light);
  c.restore();
}
function sleeves(c, b, p, k, more) {
  both(c, m => {
    c.save(); c.clip(b); c.translate(-2, 2.5); fill(c, p, k[2] + "77"); c.restore();
    fill(c, p, m < 0 ? lin(c, 50, 40, 30, 60, k[0], k[1]) : lin(c, 30, 30, 48, 80, k[1], k[2]));
    c.clip(p); more(m);
  });
}
const ST = [1.3, 1];
const ribs = (c, p, a, b, wd) => { line(c, p, a, wd); line(c, p, b, wd, [.6, 1.3]); };
const dots = (c, l, q, f) => { const p = new Path2D(); for (const [x, y] of l) { p.moveTo(x + q, y); p.arc(x, y, q, 0, 7); } fill(c, p, f); };
const both = (c, f) => { for (const m of [-1, 1]) { c.save(); c.scale(m, 1); f(m); c.restore(); } };

// The wooden hanger and its hook; y = 0 is the rail
const WOOD = sym([0,14,4,14,5,17.5,9,19,18,22,30,25,36,32,37,35,34,36,32,34.5,22,28,10,26,0,25]);
function wood(c) {
  fill(c, WOOD, lin(c, -10, 14, 8, 34, "#F3C488", "#DFA261", "#BC7B3E"));
  line(c, "M-30 31C-18 25 -8 21 0 20.5S20 25 31 32M-20 28C-10 24 8 22 18 27", "#B4763A66", .5);
}
const hook = c => {
  const p = P("M-4.6 1.6C-5.4 -2.6 -2.6 -4.9 .4 -4.8C3.6 -4.7 5.6 -1.8 4.6 1.2C3.6 4.4 0 5.4 0 9V17");
  line(c, p, "#7D8CA6", 1.7);
  line(c, p, "#DCE5F0", .6);
};
// What shows in the neck
function inside(c, p, col, a, b, quilt) {
  fill(c, p, col);
  c.save(); c.clip(p);
  if (quilt) {
    let q = "";
    for (let i = 0; i < 15; i++) q += `M${i * 5 - 55} 10l60 60M${i * 5 - 15} 10l-60 60`;
    line(c, q, quilt, .5);
  }
  c.restore();
  if (a) ribs(c, "M-8.8 17.2Q0 19.4 8.8 17.2", a, b, 4);
  c.save(); p.rect(6, 12, -12, 6); c.clip(p);
  c.save(); c.translate(.6, 1.5); fill(c, WOOD, "#5A2F1255"); c.restore();
  wood(c);
  c.restore();
}

// Sleeves, armhole seam, ribbed hem and cuffs
const LONG = P("M30.5 27.5C38 31 43 42 46 55C48.7 66 51 79 50.5 91C46 93.4 41 93.6 36.8 92.4C36.8 76 33 60 28 49.5C26.5 42 28 34 30.5 27.5Z");
const SEAM = "M30.5 27.5C28 34 26.8 42 28.2 50";
const ARM = P("M30.5 27.5C38 31 43 42 45.5 55C47.5 66 50 77 49 85C45 87.4 40 87.4 36 86C36 74 33 60 28 49.5C26.5 42 28 34 30.5 27.5Z");
const HEM = [0,85,10,85,20,85,29,83.5,28.6,87,28,90,27,92.5,18,94.5,8,94.5,0,94.5];
function knitted(c, k, r) {
  fill(c, sym(HEM), lin(c, -28, 0, 28, 0, ...k));
  line(c, "M-27.5 88.7Q0 92 27.5 88.7", r + "99", 7.6, [.6, 1.3]);
  both(c, m => {
    const p = P("M48.8 84C45 86.5 40 86.5 36.4 85C37 88 37.6 91 38.6 93.4C41 94.8 45 94.4 47.6 93C48.6 90 49 87 48.8 84Z");
    fill(c, p, k[m + 1]);
    c.clip(p); line(c, "M36 89.8Q43 91.4 50 88.4", r + "99", 12, [.6, 1.25]);
  });
}

const GARMENT = {
  // Mustard bomber
  jacket(c) {
    const k = ["#FFCC69", "#F3B23C", "#D48E24"], rib = "#DB9829", r = "#A9660F";
    const b = sym([0,53,3,44,11,34,11.5,19,17,21,25,24,31,28,29,35,27,42,28,50,29,60,32,74,29,85,20,87,10,87,0,87]);
    knitted(c, ["#E9A636", rib, "#C98422"], r);
    body(c, b, k, [[-26,82,-16,64,2,3],[20,84,15,66,3,2.5],[27,52,10,60,0,3],[-12,84,-8,72,-2,2],[28,72,22,84,2,3]],
      [[-25,36,-22,62,-2,3],[-6,60,-9,82,-1,1.6],[8,58,7,78,1,1.3]]);
    sleeves(c, b, ARM, k, m => {
      folds(c, k[2] + "66", [[31,54,43,51,0,3],[34,63,46,65,0,3],[37,83,44,72,2,2.5],[29,46,36,38,1,2]]);
      folds(c, k[0] + "99", [[42,44,46,66,1,2]]);
      line(c, SEAM, r + "AA", .9);
      line(c, "M32.4 28.6C30 35 29 42 30.2 49.5", "#FFE2A0", .5, ST);
    });
    both(c, () => {
      line(c, "M9 39Q19 43.4 28.4 41", r + "AA", .7); line(c, "M8.6 40.4Q19 44.8 28.2 42.4", "#FFE2A0", .45, ST);
      line(c, "M14 63L20.5 76", r, 3.4);
      line(c, "M13.2 63.4L19.7 76.4", "#F3B646", 2.2);
      line(c, "M11.8 62.6L18.6 77.2", "#FFE2A0", .45, ST);
    });
    inside(c, sym([0,53,3,44,11,34,11.5,18,8,16,4,16,0,16]), "#FFF3DC", "#C98422", r, "#DDBE90");
    both(c, m => {
      line(c, "M0 53C3 44 9.4 36 10.4 27", "#8C5410", 2.2);
      line(c, "M0 53C3 44 9.4 36 10.4 27", "#FFF6E2", 1.2, [.7, .7]);
      const q = P("M12.4 17.6C16 26 13 35.5 6.6 43L3 40C7.4 33 8.6 25 7.4 16.4Z");
      fill(c, q, m < 0 ? "#E9A636" : rib);
      c.save(); c.clip(q); line(c, "M10 16C12.4 26 10 34 4 42.5", r + "AA", 7, [.6, 1.2]); c.restore();
    });
    line(c, "M0 52V94", "#8C5410", 3);
    line(c, "M0 53V94", "#FFF6E2", 1.5, [.75, .75]);
    line(c, "M-3.4 55V85M3.4 55V85", "#FFE2A0", .45, ST);
    line(c, "M0 51V58", "#5D6B85", 2.4); line(c, "M0 51.4V57.4", "#E9EFF6", 1.3);
  },
  // Coral sweater
  sweater(c) {
    const k = ["#FF9C8B", "#F4796B", "#CB4A48"], r = "#B83C40";
    const b = sym([0,26,6,26,10,23,11.5,18.5,18,21,25,24,31,28,29,35,28,42,28.5,50,29,62,31,76,29,85,20,87,10,87,0,87]);
    const knit = (x0, x1, y0, y1) => {
      let p = "";
      for (let y = y0; y < y1; y += 3.4) for (let x = x0; x < x1; x += 3.4) p += `M${x - 1.3} ${y - 1.3}l1.3 2l1.3 -2`;
      line(c, p, r + "55", .55);
    };
    const cable = (x, y0, y1) => {
      fill(c, `M${x - 4} ${y0}H${x + 4}V${y1}H${x - 4}Z`, k[1]);
      line(c, `M${x - 4.3} ${y0}V${y1}M${x + 4.3} ${y0}V${y1}`, r + "88", .8);
      let a = "", e = "";
      for (let y = y0; y < y1; y += 8) { a += `M${x - 2.4} ${y}c0 4 4.8 4 4.8 8`; e += `M${x + 2.4} ${y}c0 4 -4.8 4 -4.8 8`; }
      for (const q of [a, e]) { line(c, q, r + "BB", 3.6); line(c, q, "#FF9585", 2.5); }
    };
    knitted(c, ["#F98D7D", "#E96A60", k[2]], r);
    body(c, b, k, [], []);
    c.save(); c.clip(b); c.lineCap = "round";
    knit(-30, 31, 22, 88);
    [-14, 0, 14].forEach(x => cable(x, 20, 88));
    folds(c, k[2] + "55", [[-27,86,-18,62,2,4],[27,52,12,62,0,4],[24,86,17,66,3,3]]);
    c.restore();
    sleeves(c, b, ARM, k, () => {
      c.save(); c.rotate(-.13); c.translate(-7, 3); knit(26, 50, 26, 92); cable(38.5, 24, 92); c.restore();
      folds(c, k[2] + "55", [[31,54,43,51,0,3],[34,64,46,66,0,3]]);
      line(c, SEAM, r + "AA", 1.1);
    });
    inside(c, sym([0,26,6,26,10,23,11.5,18,8,16,4,16,0,16]), "#C24A49", "#D85C55", r);
    ribs(c, "M-8.8 17C-12.4 17 -11.8 20.4 -10.4 23C-8 26.6 -4.6 28 0 28S8 26.6 10.4 23C11.8 20.4 12.4 17 8.8 17", "#F98474", r + "99", 4.6);
  },
  // White tee with blue stripes
  tee(c) {
    const k = ["#FFFFFF", "#FBFAF6", "#BCC8DE"], blue = "#3F7FDB", r = "#2B5FB2";
    const b = sym([0,28,6,28,10.5,24,12,18.5,18,21,25,24,31,28,29,35,28,42,28.5,50,29,66,29,80,30,94,20,96.4,8,96.4,0,96.4]);
    body(c, b, k, [], []);
    c.save(); c.clip(b);
    let s = ""; for (let y = 33; y < 92; y += 7.4) s += `M-32 ${y - 1}Q0 ${y + 2.4} 32 ${y - 1}`;
    line(c, s, blue, 3.3);
    folds(c, "#5A74A84D", [[-27,92,-17,64,3,4],[27,51,8,62,0,4],[22,94,15,68,3,3.5],[-5,94,-8,76,-2,2.5],[-27,51,-14,57,0,2.5]]);
    line(c, "M-30 92.2Q0 95.6 30 92.2M-30 91Q0 94.4 30 91", "#7E93BC", .4, ST);
    c.restore();
    sleeves(c, b, P("M30.5 27.5C40 31 48 42 54 53C50 58 43 61.5 38.5 62C35 57 31 53 28.5 50C27 42 28 34 30.5 27.5Z"), k, m => {
      let q = ""; for (let i = 0; i < 5; i++) q += `M${55 - i * 4.6} ${47.4 - i * 5.8}Q${46 - i * 4.6} ${56 - i * 5.8} ${33 - i * 4.6} ${60 - i * 5.8}`;
      line(c, q, blue, 3.3);
      folds(c, "#5A74A84D", [[29,47,42,46,0,3.5],[36,58,46,50,1,2.5]]);
      line(c, "M52.6 51.4Q46 58 37.4 60", "#7E93BC", .4, ST);
      line(c, SEAM, "#8296BE", m > 0 ? 1 : .7);
    });
    inside(c, sym([0,28,6,28,10.5,24,12,18,8,16,4,16,0,16]), "#DCE4F1", "#3670C8", r);
    ribs(c, "M-8.8 17.8C-12 17.8 -12 21 -10.8 24C-8.6 27.8 -5 29.4 0 29.4S8.6 27.8 10.8 24C12 21 12 17.8 8.8 17.8", blue, r + "88", 3);
  },
  // Yellow raincoat
  raincoat(c) {
    const k = ["#FFE36B", "#FFD234", "#E39A0C"], r = "#C67F06";
    const b = sym([0,26,5,25,10,23,12,19,18,21,25,24,31,28,29,35,27.5,42,28,50,29,68,33,86,35,101,24,104.6,10,104.6,0,104.6]);
    body(c, b, k, [[-30,102,-20,66,2,4],[31,102,22,68,2,4],[26,52,9,60,0,3],[-11,103,-8,82,-2,2.4]],
      [[-24,40,-24,68,-2,4],[10,60,9,98,1,1.8]]);
    line(c, "M-29 43Q0 50 29 43", r, .7); line(c, "M-29 44.4Q0 51.4 29 44.4M-34 98.8Q0 104 34 98.8", "#FFF3B5", .5, ST);
    both(c, m => {
      fill(c, "M11 70.4L26.6 68.6L29 89C23 90.6 17 91 12 91Z", m < 0 ? "#F9C825" : "#EFB41B");
      line(c, "M11 70.4L12 91C17 91 23 90.6 29 89L26.6 68.6", r, .6);
      fill(c, "M10 69.6L27.4 67.6L28.4 75L10.4 77Z", m < 0 ? "#FFDF5E" : "#FFD032");
      line(c, "M10.4 77L28.4 75", r, .9);
      dots(c, [[19.3, 72.6]], 1.3, "#FFF8DC");
    });
    sleeves(c, b, LONG, k, m => {
      folds(c, k[2] + "77", [[31,54,44,51,0,3],[34,64,47,67,0,3],[38,83,46,74,2,2.5]]);
      folds(c, "#FFFFFFB0", m < 0 ? [[40,38,47,62,2,2],[48,68,49,80,.5,1.2]] : [[36,36,42,52,2,1.5]]);
      line(c, SEAM + "M36 85.6Q44 87.4 52 84.4", r, .9);
    });
    fill(c, "M-4.4 40H4.4V104.4H-4.4Z", "#FFDB52"); line(c, "M4.4 44V104.4", r, 1); line(c, "M-3.2 46V104M3.2 46V104", "#FFF3B5", .5, ST);
    const hood = sym([0,8.6,10,8.6,17,15,18.4,25,19,34,10,41,0,46]);
    c.save(); c.translate(1, 2); fill(c, hood, r + "88"); c.restore();
    fill(c, hood, lin(c, -16, 12, 16, 40, ...k));
    folds(c, r + "66", [[17,24,6,41,3,2],[-17,25,-8,40,-3,2]]);
    inside(c, sym([0,12.4,7,12.4,12,17,12.6,24,12,32,5,37,0,39.4]), lin(c, 0, 12, 0, 40, "#B9780C", "#DD9A14"));
    line(c, sym([0,11,8,11,13.4,16,14,24,13,33,6,38,0,41]), "#FFF3B5", .5, ST);
    c.lineCap = "round"; line(c, "M-5 38.4C-8 45 -6 50 -7.4 57M5 38.4C8 45 7 48 8 54", "#FFFDF2", 1.2); line(c, "M-7.4 57V60M8 54V57", INK, 2);
    const snap = [[0,52],[0,65],[0,78],[0,91]], drop = [[-20,54],[-24,61],[15,56],[21,62],[-42,60],[43,47],[16,97],[-18,96],[45,72],[-12,36]];
    dots(c, snap, 1.9, r); dots(c, snap, 1.5, "#FFF8DC");
    dots(c, drop.map(([x, y]) => [x + .4, y + .5]), 1.2, r + "88"); dots(c, drop, 1, "#FFFFFFDD");
  },
  // Navy wool coat
  coat(c) {
    const k = ["#4565A8", "#2D4680", "#182850"], r = "#111D3E", st = "#7F9AD0";
    const b = sym([0,60,4,48,10,36,11.5,18.5,18,21,25,24,31,28,29,35,27.5,42,28,50,28,68,32,88,34,104,24,107.4,10,107.4,0,107.4]);
    body(c, b, k, [[-29,106,-21,70,2,4],[30,106,22,72,2,4],[27,52,12,62,0,3],[3,107,1,90,2,2]],
      [[-25,40,-24,68,-1,3],[-16,70,-18,100,-1,2],[14,60,15,70,1,1.4]]);
    line(c, "M0 60Q-11 64 -11.6 70V107", r, 1); line(c, "M1 62Q-9 65.4 -10 71V106", st, .4, ST);
    both(c, () => {
      fill(c, "M13.6 76.6L28 74.6L29 81.4L14.2 83.4Z", r); fill(c, "M13 75.4L28 73.4L28.8 79.6L13.8 81.8Z", "#38548F");
      line(c, "M14.4 80.7L28 78.7", st, .4, ST);
    });
    sleeves(c, b, LONG, k, m => {
      folds(c, r + "77", [[31,54,43,51,0,3],[34,64,46,67,0,3]]);
      folds(c, k[0] + (m < 0 ? "CC" : "66"), [[41,40,46,66,1,2.4]]);
      line(c, SEAM + "M36 84.6Q44 86.6 51 84", r, 1);
      line(c, "M32 28.4C29.8 35 28.6 42 30 49M36 86Q44 88 51 85.4", st, .4, ST);
      dots(c, [[40.3, 89.4]], 1.3, "#F3D9B4");
    });
    inside(c, sym([0,60,4,48,10,36,11.5,18,8,16,4,16,0,16]), "#CFE0F7", "#21356A", "#182850", "#93B1DC");
    both(c, m => {
      const lapel = P("M9 24L15.4 35L25 33.4C23 46 11 55 0 62C3.6 49 8.6 38 9 24Z"), col = P("M7.6 16C12 16.6 15 19.4 17 23.6L22.6 33L15.4 36.2C11 30 7.8 24 7.6 16Z");
      c.save(); c.translate(.6, 1.8); fill(c, lapel, r + "99"); c.restore();
      fill(c, lapel, m < 0 ? "#4C6DB2" : "#3A5696"); fill(c, col, m < 0 ? "#3C5A9E" : "#2B4480");
      line(c, "M7.6 16C7.8 24 11 30 15.4 36.2", r, .6);
      line(c, "M23.4 34.8C21.4 45 11 53 2.4 58.6M16 24L21 32.6", st, .45, ST);
    });
    for (const y of [68.6, 82, 95.4]) for (const x of [-6.6, 7.6]) {
      dots(c, [[x + .5, y + .9]], 2.5, r);
      dots(c, [[x, y]], 2.4, lin(c, x - 2, y - 2, x + 2, y + 2, "#FFF0D8", "#DDB27E"));
      dots(c, [[x - .7, y - .7], [x + .7, y - .7], [x - .7, y + .7], [x + .7, y + .7]], .35, "#7A5430");
    }
  },
};

// No data: the whole hanger with its bar
const bare = c => { line(c, "M-31 33V42M31 33V42", "#7D8CA6", 1.2); line(c, "M-33 42H33", "#D79C5E", 3.4); line(c, "M-33 41.2H33", "#F6CD98", .9); wood(c); };

const EXTRA = {
  hook,
  // Furled umbrella
  umbrella(c) {
    c.lineCap = "round";
    const s = P("M-8 5V0A4 4 0 0 1 0 0V28");
    line(c, s, "#B4763A", 3.2); line(c, "M-8.5 5V0A4.4 4.4 0 0 1 -3 -4.2M-.5 3V26", "#F2C48C", 1);
    line(c, "M0 86V94", INK, 1.8);
    const p = P("M0 21L-3.6 26.6L-7.2 24.6C-8.6 34 -7 50 -4.8 66C-3.4 76 -2 83 -1.2 89H1.2C2 83 3.4 76 4.8 66C7 50 8.6 34 7.2 24.6L3.6 26.6Z");
    fill(c, p, lin(c, -7, 0, 7, 0, "#FF9A86", "#F26B5C", "#C9433F"));
    c.save(); c.clip(p);
    folds(c, "#B7343899", [[-3.4,27,0,88,1,2],[3.4,27,1,88,-1,2],[6,40,-3,62,1,1.4],[5,56,-2,76,1,1.2]]);
    folds(c, "#FFC4B4AA", [[-5.6,30,-2,78,-1.4,1.2]]);
    line(c, "M-8 44L8 48", "#FFE9DC", 2.2);
    c.restore();
  },
  // Beanie
  beanie(c) {
    line(c, "M0 -2V8", "#7D8CA6", .8);
    const p = P("M-11.4 30C-12 18 -7 12.6 0 12.6S12 18 11.4 30Z");
    fill(c, p, lin(c, -10, 14, 10, 30, "#FFD46A", "#F4B037", "#CF8420"));
    line(c, "M-8 30C-8.6 20 -5 14 -1 13M-4 30C-4.4 20 -2 15 0 13M0 30V13M4 30C4.4 20 2 15 0 13M8 30C8.6 20 5 14 1 13", "#B56E1499", .7);
    const f = P("M-12.6 27.6Q0 30.4 12.6 27.6V34.6Q0 37.6 -12.6 34.6Z");
    fill(c, f, lin(c, -12, 0, 12, 0, "#FFFDF4", "#F3E6CE")); line(c, "M-12.6 31.2Q0 34 12.6 31.2", "#D3B98E", 6.4, [.6, 1.5]);
    let t = ""; for (let i = 0; i < 30; i++) t += `M0 8.6L${Math.cos(i * .21) * (5 + i % 3 / 2)} ${8.6 + Math.sin(i * .21) * (5 + i % 3 / 2)}`;
    line(c, t, "#FFF8EA", 1.5); line(c, "M-2 10l-1 2M1 9l2 2M2 6l2 -1M-1 6l-1 -2M0 11v2", "#D9C19A", .6);
  },
  // Scarf, 2 ends in front
  scarf(c, main) {
    const k = /^(coat|sweater)$/.test(main) ? ["#FFD46A", "#F4B037", "#C67B1A"] : ["#7FC4EE", "#4796D6", "#2A66A6"];
    fill(c, "M-14 19C-9 12.6 9 12.6 14 19C9 26 -9 26 -14 19Z", k[2]);
    const tail = (x, y, n, a) => {
      c.save(); c.translate(x, y); c.rotate(a);
      fill(c, `M-4 2H8V${n}H-4Z`, "#0F1A3855");
      const p = P(`M-4.6 0H4.6L5.4 ${n}H-5.4Z`);
      let s = "", g = ""; for (const o of [5, 9, 18]) s += `M-6 ${n - o}H6`; for (let i = -5; i < 6; i += 1.25) g += `M${i} ${n}l${i % 2 * .3} 4`;
      line(c, g, k[1], .8); fill(c, p, lin(c, -5, 0, 5, 0, ...k)); line(c, s, "#FFFBEF", 2);
      folds(c, k[2] + "99", [[1.6, 0, 1, n, .6, 1.4], [-2, 2, -2.6, n * .7, 0, .8]]);
      c.restore();
    };
    tail(6, 28, 30, -.1); tail(-4, 28, 42, .12);
    const p = P("M-14.4 17C-9 25.6 9 25.6 14.4 17C18.4 20 18.6 26 15 29.4C7 36.6 -7 36.6 -15 29.4C-18.6 26 -18.4 20 -14.4 17Z");
    fill(c, p, lin(c, -14, 18, 12, 36, ...k));
    c.save(); c.clip(p);
    folds(c, k[2] + "99", [[-16,22,14,25,0,9],[-13,29,8,33,0,3]]); line(c, "M-12 14L-17 32M-8.4 16L-12 36M12 14L17 32", "#FFFBEF", 2);
    c.restore();
  },
  // Gas mask, strapped over the hanger: fine dust is bad
  gasmask(c) {
    c.lineCap = "round";
    line(c, "M-26 29L-19 46M26 29L19 46M0 13V36", "#2A3142", 3.2);
    line(c, "M-26 29L-19 46M26 29L19 46M0 13V36", "#8C96AC", .6, [1.4, 2]);
    const face = P("M0 32C16 32 27 40 27 52C27 63 20 66 16 73C12 81 7 85 0 85S-12 81 -16 73C-20 66 -27 63 -27 52C-27 40 -16 32 0 32Z");
    c.save(); c.translate(1.6, 2.6); fill(c, face, "#0F1A3866"); c.restore();
    fill(c, face, lin(c, -22, 34, 22, 82, "#8E9C7C", "#5A6850", "#333D2F"));
    line(c, face, "#F6F2E2", 1.6);
    folds(c, "#FFFFFF55", [[-19,40,-22,60,-3,2.4]]);
    both(c, () => {
      dots(c, [[11.5, 49]], 10, "#1E2B48"); dots(c, [[11.5, 49]], 8.4, "#B9C4D6");
      dots(c, [[11.5, 49]], 7, lin(c, 6, 42, 17, 56, "#E3F6FF", "#86B7D6", "#3D6488"));
    });
    line(c, "M-16 47Q-14.5 44 -11 43.6M7 47Q8.5 44 12 43.6", "#FFFFFF", 1.8);
    dots(c, [[0, 71]], 12.4, "#1E2B48"); dots(c, [[0, 71]], 11, lin(c, -10, 60, 10, 82, "#E4E9F1", "#97A4BA", "#5A6782"));
    dots(c, [[0, 71]], 8, "#2A3142");
    line(c, "M-5.6 66.4H5.6M-7.2 70H7.2M-7 73.6H7M-4.6 77H4.6", "#A9B4C8", 1.3);
  },
  // Sunglasses
  sunglasses(c) {
    c.save(); c.translate(.5, 36.5); c.rotate(-.1); c.lineCap = "round";
    line(c, "M-14.6 -3C-13 -8 -9 -11.4 -5 -11", INK, 1.5);
    c.save(); c.translate(1.6, 2.6); fill(c, "M-16 -5H16V3Q8 12 1 0H-1Q-8 12 -16 3Z", "#22407A44"); c.restore();
    const l = P("M-14.6 -4.6H-3.4C-1.4 -4.6 -1.6 -1 -2.6 1.6C-4 5.4 -6.4 6.6 -9 6.6C-12.6 6.6 -14.6 4 -15.2 .6C-15.6 -2 -16.4 -4.6 -14.6 -4.6Z");
    both(c, m => { c.save(); fill(c, l, lin(c, 0, -5, 0, 7, "#39508A", "#F58B6E")); c.clip(l); folds(c, "#FFFFFF99", [m < 0 ? [-6, -5, -12, 6, -1, 2.4] : [-12, -5, -8, 7, 1, 2.4]]); c.restore(); line(c, l, INK, 1.9); });
    line(c, "M-2.4 -2.6Q0 -4.4 2.4 -2.6", INK, 1.9);
    c.restore();
  },
};

// Rain and snow stay off the words. keep: boxes of words, in the units of the shapes. A shape on one moves up or aside,
// whichever is shortest, and stays on the card (lo to hi). l, t, r, b: how far it reaches from fx, fy
function clear(keep, lo, hi, fx, fy, l, t, r, b) {
  for (const [x0, y0, x1, y1] of keep) {
    if (fx + r <= x0 || fx - l >= x1 || fy + b <= y0 || fy - t >= y1) continue;
    const up = fy + b - y0, left = fx + r - x0, right = x1 - (fx - l);
    const west = fx - left - l * .7 >= lo ? left : Infinity, east = fx + right + r * .7 <= hi ? right : Infinity, least = Math.min(up, west, east);
    if (least === up) fy -= up; else fx += least === west ? -left : right;
  }
  return [fx, fy];
}

// Falling snow, behind the clothes: x from the hanger, y below the rail, radius
const FLAKES = [[-58,63,11],[-63,101,12],[63,54,12],[62,101,10],
  [-49,84,4],[-46,109,4],[33,11,3],[63,28,4],[60,79,4.5],[41,114,3]];
function snowfall(c, x, y, s, w, mix, keep) {
  c.save(); c.translate(x, y); c.scale(s, s); c.lineCap = "round";
  for (const [at0, fy, r] of FLAKES.filter((_, i) => !mix || (i < 4 ? i === 0 || i === 3 : i % 2 === 0))) {
    // kept on the card: at most 30% of the radius past an edge
    const held = Math.min(Math.max(at0, r * .7 - x / s), (w - x) / s - r * .7);
    const [fx, y0] = clear(keep, -x / s, (w - x) / s, held, fy, r, r, r, r);
    let q = "";
    for (let i = 0; i < 6; i++) {
      const a = i * Math.PI / 3, at = (d, t, b = a) => `${fx + Math.cos(a) * d + Math.cos(b) * t} ${y0 + Math.sin(a) * d + Math.sin(b) * t}`;
      q += `M${fx} ${y0}L${at(r, 0)}M${at(r * .55, r * .35, a + .8)}L${at(r * .55, 0)}L${at(r * .55, r * .35, a - .8)}`;
    }
    line(c, q, "#5E8CC7", r * .36); line(c, q, "#FFFFFF", r * .17);
  }
  c.restore();
}

// Falling rain, behind the clothes: x from the hanger, y below the rail, size
const DROPS = [[-61,57,7],[-66,99,7.5],[71,47,7],[70,94,7.5]];
const STREAKS = [[-45,24,11],[-53,75,13],[-69,70,12],[-46,95,11],[40,14,10],[72,16,12],[70,66,13],[47,111,11],[61,117,9]];
const SLANT = .22;
function rainfall(c, x, y, s, w, mix, keep) {
  const held = (at, r) => Math.min(Math.max(at, r * .7 - x / s), (w - x) / s - r * .7);
  c.save(); c.translate(x, y); c.scale(s, s); c.lineCap = "round";
  for (const [at, fy, n] of STREAKS.filter((_, i) => !mix || i % 2 === 1)) {
    const [fx, y0] = clear(keep, -x / s, (w - x) / s, held(at, n * SLANT), fy, n * SLANT, 0, 0, n);
    line(c, `M${fx} ${y0}l${-n * SLANT} ${n}`, "#4E86C4", 2.2);
  }
  for (const [at, fy, r] of DROPS.filter((_, i) => !mix || i === 1 || i === 2)) {
    c.save(); c.translate(...clear(keep, -x / s, (w - x) / s, held(at, r), fy, r, 2.2 * r, r, r)); c.rotate(SLANT);
    const q = new Path2D();
    q.moveTo(0, -2.2 * r);
    q.bezierCurveTo(.25 * r, -1.5 * r, r, -.75 * r, r, 0);
    q.arc(0, 0, r, 0, Math.PI);
    q.bezierCurveTo(-r, -.75 * r, -.25 * r, -1.5 * r, 0, -2.2 * r);
    fill(c, q, lin(c, -r, -r, r, r, "#BFE0FA", "#5C9BD8"));
    line(c, q, "#3F74B5", r * .2);
    line(c, `M${-r * .55} ${-r * .1}Q${-r * .5} ${r * .45} ${-r * .05} ${r * .6}`, "#FFFFFF", r * .22);
    c.restore();
  }
  c.restore();
}

// The scene: ground, rail, garment and extras in 1 shadow
function scene(c, w, h, d, o, x, y, s, words = []) {
  const cx = o.X(x), mix = wallOf(d);
  const g = c.createRadialGradient(w * .2, 0, 0, w * .2, 0, Math.hypot(w, h) * .8);
  g.addColorStop(0, `rgb(${mix.map(a => Math.round(a * .45 + 140))})`); g.addColorStop(1, `rgb(${mix})`);
  c.fillStyle = g;
  for (let i = 40; i >= 0; i -= 4) { c.globalAlpha = i ? .24 : 1; c.fillRect(-i, -i, w + 2 * i, h + 2 * i); }
  const dk = a => `rgba(${mix.map(q => Math.round(q * .5))},${a})`, bar = (q, n, ...k) => { c.fillStyle = lin(c, 0, q, 0, q + n, ...k); c.fillRect(-40, q, w + 80, n); };
  bar(y + s, 12 * s, dk(.05), dk(.26), dk(.08), dk(0)); bar(y - 1.8 * s, 3.6 * s, "#8296BA", "#3A4E76", "#1F2D4C");
  const keep = words.map(([x0, y0, x1, y1]) => [(o.X(o.v > 0 ? x0 : x1) - 5 - cx) / s, (y0 - 3 - y) / s, (o.X(o.v > 0 ? x1 : x0) + 5 - cx) / s, (y1 - y) / s]);
  d.snow && snowfall(c, cx, y, s, w, d.rain, keep);
  d.rain && rainfall(c, cx, y, s, w, d.snow, keep);
  c.layer({ shadowColor: dk(.42), shadowBlur: 7 * s, shadowOffsetX: 4.5 * s, shadowOffsetY: 6 * s }, () => {
    const has = n => d.extras.includes(n), put = (n, q, u = 0) => { c.save(); c.translate(cx + q * o.v * s, y + u * s); c.scale(s, s); (EXTRA[n] || GARMENT[n] || bare)(c, d.main); c.restore(); };
    has("umbrella") && put("umbrella", 55);
    put(d.main, 0, 4);
    has("scarf") && put("scarf", 0, 4);
    put("hook", 0, 2);
    has("sunglasses") && put("sunglasses", 0, 4);
    d.mask && put("gasmask", 0, 4);
    has("beanie") && put("beanie", 36);
  });
}

// Words: fit(text, width, largest, least, least for 1 line, weight, largest for 2 lines) gives size and lines, say() sets them
const font = (c, s, b, t) => { c.font = `${b} ${s}px sans-serif`; c.letterSpacing = s > 20 && !/[\u0590-\u1cff]/.test(t) ? `${-s * .022}px` : "0px"; };
const DEEP = /[\u0600-\u1cff]/; // tall scripts
// The width of a text of size z: measureText gives ° too much, Indian scripts too little (a virama takes none)
const span = (c, q, z, b, t = q, em = 0) => {
  font(c, z, b, t);
  q = q.replace(/[°\u0b80-\u0bff\u0d00-\u0d7f]/g, k => (em += k === "°" ? .38 : /[\u0bcd\u0d4d]/.test(k) ? 0 : k < "\u0c00" ? .85 : .8, ""));
  return c.measureText(q).width * (/[\u0980-\u0dff]/.test(q) ? 1.5 : /[\u0900-\u097f]/.test(q) ? 1.3 : 1) + em * z;
};
function fit(c, t, w, max, min, one = min, b = 700, two = max) {
  const deep = DEEP.test(t), wide = (q, z) => span(c, q.trimEnd(), z, b, t);
  // h: from line to line, low: more room below
  const end = (s, L, h = s * (deep ? 1.25 : 1.04)) => ({ s, L: L.map(q => q.trim()), b, h, up: (L.length - 1) * h, cap: s * (deep ? 1 : .74), low: deep ? s * .15 : 0 });
  // Japanese and Chinese break after a colon, a space or の, else by letter
  const ways = /[\u3040-\u9fff]/.test(t) ? [t.split(/(?<=[ ：の]|:(?!\d))/),
    t.match(/([A-Za-zÀ-ɏ\p{N}:.\u00a0]+|.)[ぁぃぅぇぉっゃゅょゎァィゥェォッャュョヮヵヶー々\p{Po}\p{Pe}\p{Pf}]*/gu)] : [t.split(/(?<= )/)];
  let L = [t];
  for (let s = max; s >= one; s--) if (wide(t, s) <= w) return end(s, L);
  for (const bits of ways) for (let s = Math.min(max, two | 0); s >= min; s--) {
    L = [""];
    for (const q of bits) { const n = L.length - 1; if (!L[n] || wide(L[n] + q, s) <= w) L[n] += q; else L.push(q); }
    if (L.length < 3 && L.every(q => wide(q, s) <= w)) return end(s, L);
  }
  // up to 1.2 w: say() presses it
  L = (one > min ? [L[0], L.slice(1).join("")] : [t]).filter(Boolean).map(q => { if (wide(q, min) <= w * 1.2 || /°/.test(q)) return q; while (q && wide(q + "…", min) > w) q = q.slice(0, -1); return q.trim() + "…"; });
  return end(min, L);
}
function say(c, o, f, x, y, mw, col = INK, al = o.al) {
  font(c, f.s, f.b, f.L[0]); c.textAlign = al; c.fillStyle = col;
  f.L.forEach((q, i) => q && c.fillText(o.v < 0 ? q + "\u200f" : q, o.X(x), y + i * f.h, mw));
}
// The names or numbers of the parts in 1 size: the longest's
const even = (c, d, k, max, b, w, s = Math.min(max, ...d.parts.map((p, i) => fit(c, p[k], w(i), max, 12, 12, b, 0).s))) =>
  d.parts.map(p => ({ s, b, h: 0, L: [p[k]], w: span(c, p[k], s, b) }));
const SOFT = "#3B4966";
// The temperature, in 1 text with its unit
const heat = (c, o, w, max, min, x, y) => say(c, o, fit(c, o.temp, w, max, min), x, y, w * 1.1);
// The place. Only the name is cut, never the age
function town(c, o, d, s, x, y, w) {
  if (!d.advice) return;
  const age = d.age && " · \u2068" + d.age + "\u2069", f = fit(c, d.place, w - span(c, age, s, 600), s, 13, 13, 600, 0);
  f.L[0] += age;
  say(c, o, f, x, y, w, SOFT);
}
// The box of some texts: from x, between y0 and y1, as wide as the widest of them
const box = (c, x, y0, y1, ...fits) => [x, y0, x + Math.max(0, ...fits.flatMap(f => f.L.map(q => span(c, q, f.s, f.b)))), y1];
const dusted = d => ({ s: 13, b: 700, L: (d.dust || []).map(q => q.t) });

// What all frames share: side of the words, large words, reach of the art
function side(w, d) {
  const r = d.rtl, on = GARMENT[d.main], ext = d.extras.includes("umbrella") ? 63 : on ? 54 : 37;
  return { v: r ? -1 : 1, al: r ? "right" : "left", X: x => r ? w - x : x, big: d.advice || d.place, temp: d.temp + d.unit, len: LEN[d.main] || 50, ext, k: on ? 1 : 1.45 };
}

// Fine dust, 1 line each; a bad grade in dark red
const BAD = "#8F1028";
const dust = (c, o, d, x, y, w, gap, max = 13) => (d.dust || []).forEach((q, i) =>
  say(c, o, fit(c, q.t, w, max, 12, 12, q.bad ? 700 : 600, 0), x, y + i * gap, w, q.bad ? BAD : INK));
const line1 = (c, t, w, max) => fit(c, t, w, max, 12, 12, 600, 0);

function small(c, w, h, d) {
  const o = side(w, d), cw = w - 32, a = fit(c, o.big, cw, 22, 13, 13), n = line1(c, d.note, cw, 13);
  const s = Math.min((h - 88 - a.cap) / o.len, w / 138 * o.k);
  scene(c, w, h, d, o, Math.min(w * .6, w - 9 - o.ext * s), 10, s, [box(c, 16, h - 64 - a.up - a.s * .85, h, a, n, dusted(d))]);
  heat(c, o, 50, 21, 16, 16, 35);
  say(c, o, a, 16, h - 64 - a.up, cw);
  say(c, o, n, 16, h - 48, cw, SOFT);
  dust(c, o, d, 16, h - 32, cw, 15);
}

function wide(c, w, h, d) {
  const o = side(w, d), cw = 133, s = Math.min((h - 30) / o.len, 1.5 * o.k), n = line1(c, d.note, cw, 14);
  const t = Math.min(24, h * .14), top = 12 + t, a = fit(c, o.big, cw, 24, 13, 13);
  scene(c, w, h, d, o, w - 16 - o.ext * s, 15, s, [box(c, 18, h - 70 - a.up - a.low - a.s * .85, h, a, n, dusted(d)), box(c, 18, top + 7, top + 24, { s: 13, b: 600, L: [d.place + (d.age && " · " + d.age)] })]);
  heat(c, o, 90, t | 0, 18, 18, top + 3);
  town(c, o, d, 13, 18, top + 20, cw);
  say(c, o, a, 18, h - 70 - a.up - a.low, cw);
  say(c, o, n, 18, h - 51, cw, SOFT);
  dust(c, o, d, 18, h - 33, cw, 16);
}

function large(c, w, h, d) {
  const o = side(w, d), hi = h > 350, cw = d.parts.length ? 198 : w - 40, a = fit(c, o.big, cw, hi ? 46 : 36, 13, 18), n = line1(c, d.note, cw, 16);
  const y = h * .06, top = h - 86 - a.up - a.low, s = Math.min((top - y - a.cap - 28) / o.len, 2.2 * o.k);
  scene(c, w, h, d, o, Math.min(w * .6, w - 14 - o.ext * s), y, s, [box(c, 20, top - a.s * .85, h, a, n, dusted(d)),
    box(c, 20, top - a.cap - 23, top - a.cap - 6, { s: 15, b: 600, L: [d.place + (d.age && " · " + d.age)] }),
    ...d.parts.length ? [[w - 110, h - 36 - (d.parts.length - 1) * 24, w - 20, h]] : []]);
  heat(c, o, 96, 40, 24, 20, y + 45);
  town(c, o, d, 15, 20, top - a.cap - 10, cw);
  say(c, o, a, 20, top, cw);
  say(c, o, n, 20, h - 62, cw, SOFT);
  dust(c, o, d, 20, h - 41, cw, 20, 16);
  // the day in 3 rows, names m wide
  const f = even(c, d, "temp", 16, 700, () => 38), m = 80 - Math.max(...f.map(q => q.w)), g = even(c, d, "t", 14, 500, () => m);
  f.forEach((t, i) => {
    const q = h - 22 - (f.length - 1 - i) * 24;
    say(c, o, g[i], w - 110, q, m, SOFT);
    say(c, o, t, w - 20, q, 38, INK, o.v > 0 ? "right" : "left");
  });
}

function tall(c, w, h, d) {
  const o = side(w, d), cw = w - 32, a = fit(c, o.big, cw, h > 350 ? 40 : 30, 13, 13), n = d.parts.length ? 44 : 0, f2 = line1(c, d.note, cw, 15);
  const y = h * .055, top = h - n - 72 - a.up - a.low, s = Math.min((top - y - a.cap - 28) / o.len, w / 134 * o.k);
  scene(c, w, h, d, o, Math.min(w * .6, w - 9 - o.ext * s), y, s, [box(c, 16, top - a.s * .85, h, a, f2, dusted(d)), box(c, 16, top - a.cap - 22, top - a.cap - 5, { s: 14, b: 600, L: [d.place + (d.age && " · " + d.age)] })]);
  heat(c, o, 50, 21, 16, 16, y + 26);
  town(c, o, d, 14, 16, top - a.cap - 9, cw);
  say(c, o, a, 16, top, cw);
  say(c, o, f2, 16, h - n - 50, cw, SOFT);
  dust(c, o, d, 16, h - n - 32, cw, 16);
  // the day in 3 columns, the names whole
  const N = even(c, d, "t", 12, 500, () => cw), W = N.map(q => Math.max(30, q.w + 1)), sum = W.reduce((q, x) => q + x, 0), f = Math.min(1, (cw - 12) / sum), g = even(c, d, "temp", 16, 700, i => W[i] * f);
  let x = 16;
  W.forEach((q, i) => {
    q *= f;
    say(c, o, N[i], x, h - 35, q, SOFT);
    say(c, o, g[i], x, h - 17, q);
    x += q + (cw - sum * f) / (W.length - 1);
  });
}

function flat(c, w, h, d) {
  const o = side(w, d), s = Math.min((h - 14) / o.len, 1.3), a = fit(c, o.big, 126, 16, 12, 12);
  scene(c, w, h, d, o, w - 16 - o.ext * s, 8, s);
  heat(c, o, 80, 18, 16, 16, 27);
  say(c, o, a, 16, h - 49 - a.up, 126);
  say(c, o, line1(c, d.note, 126, 12), 16, h - 31, 126, SOFT);
  const q = d.dust || [];
  if (q.length) say(c, o, line1(c, q.map(x => x.s).join(" · "), 126, 13), 16, h - 13, 126, q.some(x => x.bad) ? BAD : INK);
}

;return { groundOf, small, wide, tall, large, flat, front, places };
  })(); })();
  // The frame that suits the cell: its width, its least and its most height. What is left of the cell shows the ground around it, which fades into the color of groundOf(d).
  const FRAMES = { small: [170, 160, 200], wide: [340, 160, 200], tall: [170, 300, 400], large: [340, 300, 400], flat: [260, 96, 96] };
  return {
    painted(ctx, d, says, nodeFor = () => null) {
      const { width: W, height: H } = ctx, name = H < 135 && W > 1.6 * H ? 'flat' : W < (W > 1.6 * H ? 285 : 300) ? (H > 1.5 * W ? 'tall' : 'small') : H > 0.72 * W ? 'large' : 'wide';
      const [w, least, most] = FRAMES[name], k = Math.min(W / w, H / least), h = Math.round(Math.min(H / k, most)), left = (W / k - w) / 2, top = (H / k - h) / 2;
      const ground = art.groundOf(d), key = JSON.stringify({ ...d, now: undefined }), told = (place, node) => (globalThis.__place?.(place, !!node), node);
      const all = art.places(name, w, h, d), shown = Math.max(0, ...all.map(one => new Set(all.flatMap(other => (other.name === one.name ? other.index ?? [] : []))).size));
      // All sizes share state.from. Try item 0 first: a size that holds the whole list has no place to page, and shows it from there.
      if (ctx.atFirst && !(ctx.atFirst.fits = shown >= d.total && !all.some(one => /^more$/.test(one.name)))) return null;
      if (!ctx.atFirst && ctx.state?.from > 0 && widget.actions?.more) { const atFirst = {}, whole = widget.render({ ...ctx, atFirst, state: { ...ctx.state, from: 0 } }); if (atFirst.fits) return whole; }
      if (typeof says === 'function') says = says(shown);
      const sheet = (props, draw) => Painting(Modifier.size(W, H), { viewport: [W / k, H / k], ...props }, c => { c.translate(left, top); draw(c); });
      const fade = c => {
        for (let i = 0; i < 64; i++) c.restore();
        for (const [x, y, u, v, ...box] of left > 30 ? [[-8, 0, -38, 0, -left, 0, left, h], [w + 8, 0, w + 38, 0, w, 0, left, h]] : top > 30 ? [[0, -8, 0, -38, 0, -top, w, top], [0, h + 8, 0, h + 38, 0, h, w, top + 1]] : []) {
          c.fillStyle = c.createLinearGradient(x, y, u, v); c.fillStyle.addColorStop(0, 'transparent'); c.fillStyle.addColorStop(1, ground); c.fillRect(...box);
        }
      };
      return CompositionLocalProvider(LocalLayoutDirection.provides(LayoutDirection.Ltr), Box(Modifier.fillMaxSize().background(ground),
        sheet({ key, contentDescription: says }, c => { c.fillStyle = ground; c.fillRect(-left, -top, W / k, H / k); c.save(); c.fillStyle = '#000'; art[name](c, w, h, Object.defineProperty({ ...d }, 'now', { enumerable: false, get() { throw new Error('only front() reads d.now'); } })); fade(c); }),
        art.front && sheet({}, c => art.front(c, name, w, h, d)),
        all.map(({ x, y, w, h, size, ...place }) => told(place.name, nodeFor({ ...place, shown, size: size && size * k, m: Modifier.absoluteOffset((left + x) * k, (top + y) * k).size(w * k, h * k) })))));
    },
  };
})();
// LIVE PART: all below
const DAY = 86400000;
const dayAt = (year, month, day) => Date.UTC(year, month - 1, day) / DAY;
const FORMATS = new Map(), formatOf = (locale, options) => { const key = locale + JSON.stringify(options); if (!FORMATS.has(key)) FORMATS.set(key, new Intl.DateTimeFormat(locale, options)); return FORMATS.get(key); };
const dayOf = (when, zone) => {  
  if (typeof when === "string" && /^\d{4}-\d{2}-\d{2}([T ][\d:.]+)?$/.test(when)) return dayAt(+when.slice(0, 4), +when.slice(5, 7), +when.slice(8, 10));
  if (typeof when === "number" && Math.abs(when) < 1e7) return when;  
  const date = new Date(typeof when === "number" && when >= 1e9 && when < 4e9 ? when * 1000 : when ?? NaN), p = {};  
  if (isNaN(date)) return NaN;
  for (const { type, value } of formatOf("en-US", { timeZone: zone, year: "numeric", month: "numeric", day: "numeric" }).formatToParts(date)) p[type] = +value;
  return dayAt(p.year, p.month, p.day);
};
// YOUR FACTS. The place: its name (18 letters at most), its latitude and longitude (south and west are below 0)
const PLACE = { name: "서울", lat: 37.57, lon: 126.98 };
// The limits in Celsius and km/h. The first 6: worn if the 3 coldest hours feel colder than this on average (windyScarf: in strong wind)
const LIMITS = {
  coat: 6, jacket: 13, sweater: 19, scarf: 4, windyScarf: 10, beanie: 1,
  warm: 24, // if the warmest hour feels like this or more: 1 garment lighter
  likely: 50, maybe: 25, // chance in %: wet from "likely" on, from "maybe" on if rain or snow is forecast, else "mostly dry"
  rainHours: 3, // so many hours of rain ask for a raincoat, if it is colder than "sweater"
  gusts: 55, wind: 40, // strong wind: its gusts, or its speed if they are missing
  uv: 5, // the UV index for sunglasses
  // fine dust in µg/m³, Korean grades: from here on 보통, 나쁨, 매우나쁨. The gas mask is worn from 나쁨
  pm10: [31, 81, 151],
  pm25: [16, 36, 76],
};
// Hours of the place: the advice covers from..to, and from "tomorrow" on (or "to", if earlier) it is for the next day
const TIMES = { from: 7, to: 21, tomorrow: 20 };
// Every word that is shown or read aloud. Keep each {…}, where your language wants it.
// The language and form of times and numbers follow the phone, the clock is the place's.
// Room in letters: a garment 16 (no word over 14), your word for tomorrow 10, a note 24 with its time, the 3 parts 19 together
const WORDS = {
  coat: "따뜻한 코트", jacket: "가벼운 재킷", sweater: "스웨터", tee: "반팔 티셔츠", raincoat: "레인코트",
  tomorrow: "내일: {advice}",
  // the notes
  rain: { from: "{time}부터 비", until: "{time}까지 비", around: "{time}쯤 비", day: "하루 종일 비", evening: "저녁 내내 비", again: "비가 오락가락" },
  snow: { from: "{time}부터 눈", until: "{time}까지 눈", around: "{time}쯤 눈", day: "하루 종일 눈", evening: "저녁 내내 눈", again: "눈이 오락가락" },
  storm: "천둥번개", ice: "어는 비", windy: "눈비 없음 · 강풍", windyMaybe: "강풍 · 눈비 가능성", sunny: "맑음 · 눈비 없음", mostlyDry: "대체로 눈비 없음", dryDay: "종일 눈비 없음", dryRest: "눈비 소식 없음",
  pm10: "미세", pm25: "초미세", grades: ["좋음", "보통", "나쁨", "매우나쁨"], gasmask: "방독면 마스크",
  parts: { 8: "아침", 13: "낮", 19: "저녁" }, // the temperature at these 3 hours
  celsius: "C", fahrenheit: "F", // 1 letter
  // only read aloud
  about: "{place} 오늘의 옷차림", waiting: "예보를 기다리는 중", extras: "챙길 것: {list}", now: "현재 {temp}",
  umbrella: "우산", scarf: "목도리", beanie: "비니", sunglasses: "선글라스",
};
// END OF WHAT A CHAT CHANGES

const HERE = PLACE.lat + "," + PLACE.lon, HOUR = 3.6e6;
// From the right only if WORDS has Hebrew or Arabic letters
const HEB = /(?=\p{L})[\u0590-\u08ff]/u, RTL = HEB.test(JSON.stringify(WORDS));
const put = (text, values) => text.replace(/\{(\w+)\}/g, (all, key) => values[key] ?? all);

// The zone, or its offset if the phone does not know it
function zoneOf(reply) {
  try { formatOf("en", { timeZone: reply.timezone }); return reply.timezone; } catch {
    const h = Math.round(reply.utc_offset_seconds / 3600);
    return "Etc/GMT" + (h > 0 ? "-" : "+") + Math.abs(h);
  }
}

// "4 PM", "4:30 PM" or "16:00" in the place's zone, never broken, also if RTL
function sayHour(ctx, at) {
  const say = (locale, options) => formatOf(locale, { timeZone: ctx.state.sky.zone, ...options }).format(at), minute = "2-digit";
  const t = say(ctx.locale, ctx.units.hours === 24 ? { hour: "2-digit", minute, hourCycle: "h23" }
    : { hour: "numeric", hour12: true, ...(say("en", { minute: "numeric" }) > 0 && { minute }) }).replace(/\s/g, "\u00a0");
  return RTL && !HEB.test(t) ? t.replace(/^\u200f?/, "\u200e") : t;
}

// Celsius as the phone wants it, kept from left to right. "+ 0" turns -0 into 0
const degrees = (ctx, c) => "\u200e" + new Intl.NumberFormat(ctx.locale, { maximumFractionDigits: 0 })
  .format(Math.round(ctx.units.temperature === "fahrenheit" ? c * 1.8 + 32 : c) + 0).replace(/[\u061c\u200e]/g, "").replace("-", "−") + "°";

// With no chance, the weather code decides
const isWet = r => r.chance == null ? r.code >= 51 : r.chance >= LIMITS.likely || (r.code >= 61 && r.chance >= LIMITS.maybe);
// What falls by the code, "" if it is dry
const kindOf = ({ code }) => code >= 95 ? "storm" : /^[56][67]$/.test(code) ? "ice" : /^(7[1-7]|8[56])$/.test(code) ? "snow" : code >= 51 ? "rain" : "";
// What falls in most wet hours. Storm and ice win over rain
function mainKind(wet) {
  const kinds = wet.map(kindOf).filter(Boolean);
  if (!kinds.length) return wet[0]?.temp <= 0 ? "snow" : "rain";
  return kinds.filter(k => k === "snow").length * 2 > kinds.length ? "snow" : ["storm", "ice"].find(k => kinds.includes(k)) ?? "rain";
}

// The line below the advice
function noteOf(ctx, hours, kind, windy) {
  const wet = hours.map(isWet), first = wet.indexOf(true), start = hours[0].hour;
  if (first >= 0) {
    const words = WORDS[kind], at = i => ({ time: sayHour(ctx, hours[i].at) });
    if (typeof words === "string") return words;
    if (first > 0) return put(wet.filter(Boolean).length > 2 ? words.from : words.around, at(first));
    // a single dry hour between 2 wet ones is no end
    const end = wet.findIndex((w, i) => !w && !wet[i + 1]);
    if (end < 0) return start >= 17 ? words.evening : words.day;
    return wet.slice(end).includes(true) ? words.again : put(words.until, at(end));
  }
  if (windy) return hours.some(r => r.chance >= LIMITS.maybe) ? WORDS.windyMaybe : WORDS.windy;
  if (hours.some(r => r.chance >= LIMITS.maybe)) return WORDS.mostlyDry;
  // the UV index is above 0 only by daylight
  const light = hours.filter(r => r.uv > 0), clear = light.filter(r => r.code <= 1);
  if (light.length > 1 && clear.length * 2 >= light.length) return WORDS.sunny;
  return start <= 9 ? WORDS.dryDay : WORDS.dryRest;
}

// "3 hr. ago" once the forecast is an hour old, else ""
const ageOf = (ctx, style) => {
  const hours = Math.floor((ctx.now - ctx.state.sky.loaded) / HOUR);
  return hours < 1 ? "" : new Intl.RelativeTimeFormat(ctx.locale, { style }).format(-hours, "hour");
};

// Fine dust of the hour under way: PM10, then PM2.5
function dustOf(ctx) {
  const r = ctx.state.sky?.air?.find(a => a.at <= ctx.now && ctx.now < a.at + HOUR);
  return ["pm10", "pm25"].map(k => {
    const n = r?.[k] == null ? null : Math.round(r[k]), grade = n == null ? -1 : LIMITS[k].filter(from => n >= from).length;
    const s = WORDS[k] + " " + (n ?? "–");
    return { s, t: grade < 0 ? s : s + " " + WORDS.grades[grade], bad: grade >= 2 };
  });
}

// What the picture shows at ctx.now
function view(ctx) {
  const none = { place: PLACE.name, rtl: RTL, temp: "–", unit: "", advice: "", note: "", extras: [], warmth: .45, parts: [], dust: [], mask: false };
  const sky = ctx.state.sky, all = sky?.here === HERE ? sky.hours : [];
  const i = all.findLastIndex(r => r.at <= ctx.now), now = all[i], next = all[i + 1] ?? now;
  if (!now || ctx.now >= now.at + HOUR) return none;
  // the day of the advice and its hours still to come. -1: the hour began yesterday
  const L = LIMITS, today = dayOf(ctx.now, sky.zone), hour = now.day < today ? -1 : now.hour;
  const late = hour >= Math.min(TIMES.tomorrow, TIMES.to), soon = !late && hour >= TIMES.from - 2, ofDay = all.filter(r => r.day === today + (late ? 1 : 0));
  const hours = ofDay.filter(r => r.at >= now.at && r.hour < TIMES.to && (soon || r.hour >= TIMES.from));
  if (!hours.length) return none;

  const felt = hours.map(r => r.felt).sort((a, b) => a - b), high = felt.at(-1), cold = felt.slice(0, 3);
  const low = cold.reduce((a, b) => a + b) / cold.length;
  const wet = hours.filter(isWet), kind = mainKind(wet), rainy = wet.filter(r => (kindOf(r) || kind) !== "snow").length;
  const windy = hours.some(r => r.gust == null ? r.wind >= L.wind : r.gust >= L.gusts);
  let step = low < L.coat ? 0 : low < L.jacket ? 1 : low < L.sweater ? 2 : 3;
  // a warm day: 1 lighter, but no T-shirt if an hour is cold
  if (high >= L.warm && step < (felt[0] < L.jacket ? 2 : 3)) step++;
  const main = rainy >= (windy ? 1 : Math.min(L.rainHours, hours.length)) && low >= L.coat && low < L.sweater ? "raincoat" : ["coat", "jacket", "sweater", "tee"][step];
  const dustNow = dustOf(ctx), mask = dustNow.some(q => q.bad);
  const extras = [
    rainy > 0 && !(windy && main === "raincoat") && "umbrella",
    (low < L.scarf || (windy && low < L.windyScarf)) && "scarf",
    low < L.beanie && "beanie",
    // the gas mask covers the eyes
    !mask && !wet.length && hours.some(r => r.uv >= L.uv) && "sunglasses",
  ].filter(Boolean);

  return {
    place: PLACE.name, age: ageOf(ctx, "short"), rtl: RTL,
    temp: degrees(ctx, now.temp + (next.temp - now.temp) * (ctx.now - now.at) / HOUR),
    unit: WORDS[ctx.units.temperature === "fahrenheit" ? "fahrenheit" : "celsius"],
    advice: late ? put(WORDS.tomorrow, { advice: WORDS[main] }) : WORDS[main],
    note: noteOf(ctx, hours, kind, windy), snow: wet.some(r => (kindOf(r) || kind) === "snow"), main, rain: rainy > 0, extras, dust: dustNow, mask,
    // 0 is icy, 1 is hot
    warmth: Math.min(1, Math.max(0, .1 + (felt[0] + high) / 2 * .029)),
    parts: ofDay.filter(r => WORDS.parts[r.hour]).map(r => ({ t: WORDS.parts[r.hour], temp: degrees(ctx, r.temp) })),
  };
}

// What TalkBack reads, by the frame that painted() picks
function spoken(ctx, d) {
  const { width: W, height: H } = ctx, about = put(WORDS.about, { place: PLACE.name }), list = d.extras.map(x => WORDS[x]).join(", ");
  if (!d.advice) return about + ". " + WORDS.waiting;
  const isLow = W > 1.6 * H, isSlim = W < (isLow ? 285 : 300), isTall = isSlim && H > 1.5 * W, isLarge = !isSlim && H > 0.72 * W;
  return [
    about, ageOf(ctx, "long"), d.advice, d.mask && WORDS.gasmask, d.dust.map(q => q.t).join(", "),
    put(WORDS.now, { temp: d.temp + d.unit }), d.note, list && put(WORDS.extras, { list }),
    (isTall || isLarge) && d.parts.map(p => p.t + " " + p.temp).join(", "),
  ].filter(Boolean).join(". ");
}

widget = {
  initialState: { sky: null },
  refreshMinutes: 30,
  async load(ctx) {
    const r = await fetch(`https://api.open-meteo.com/v1/forecast?latitude=${PLACE.lat}&longitude=${PLACE.lon}`
      + "&hourly=apparent_temperature,temperature_2m,precipitation_probability,weather_code,wind_speed_10m,wind_gusts_10m,uv_index"
      + "&timezone=auto&timeformat=unixtime&past_days=1&forecast_days=2");
    if (!r.ok) throw new Error("The forecast answered " + r.status);
    const reply = await r.json(), h = reply.hourly, p = h.precipitation_probability, zone = zoneOf(reply);
    const clock = formatOf("en-US", { timeZone: zone, hour: "numeric", hourCycle: "h23" }), today = dayOf(ctx.now, zone);
    // the hour under way, today and tomorrow. A chance is for the hour before its time
    const hours = h.time.map((t, i) => ({
      at: t * 1000, day: dayOf(t, zone), hour: +clock.format(t * 1000), temp: h.temperature_2m[i], felt: h.apparent_temperature[i],
      chance: p[i + 1] ?? p[i], code: h.weather_code[i], wind: h.wind_speed_10m[i], gust: h.wind_gusts_10m?.[i], uv: h.uv_index[i],
    })).filter(r => (r.day >= today || r.at > ctx.now - HOUR) && r.day <= today + 1 && r.temp != null && r.felt != null);
    if (!hours.length) throw new Error("The forecast has no hours");
    // Fine dust comes from a 2nd service. If it fails, the last values stay and the forecast still shows
    let air = ctx.state.sky?.here === HERE ? ctx.state.sky.air ?? [] : [];
    try {
      const q = await fetch(`https://air-quality-api.open-meteo.com/v1/air-quality?latitude=${PLACE.lat}&longitude=${PLACE.lon}`
        + "&hourly=pm10,pm2_5&timezone=auto&timeformat=unixtime&forecast_days=2");
      if (!q.ok) throw new Error("status " + q.status);
      const a = (await q.json()).hourly;
      air = a.time.map((t, i) => ({ at: t * 1000, pm10: a.pm10[i], pm25: a.pm2_5[i] })).filter(r => r.at > ctx.now - HOUR);
    } catch (e) { console.log("air quality: " + e.message); }
    ctx.state.sky = { here: HERE, zone, loaded: ctx.now, hours, air };
  },
  // A picture ahead for each of the next hours
  timeline(ctx) {
    return (ctx.state.sky?.hours ?? []).filter(r => r.at > ctx.now).slice(0, 6).map(r => ({ at: r.at, state: {} }));
  },
  render(ctx) {
    const d = view(ctx);
    return painted(ctx, d, spoken(ctx, d));
  },
};
