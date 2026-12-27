import * as esbuild from 'esbuild';
import { cpSync, existsSync, mkdirSync, writeFileSync } from 'node:fs';
import { deflateSync } from 'node:zlib';

mkdirSync('dist/icons', { recursive: true });
mkdirSync('dist/fonts', { recursive: true });
cpSync('public', 'dist', { recursive: true });
cpSync('src/styles', 'dist/styles', { recursive: true });

const googleSansFlexSrc = '../androidApp/src/main/res/font/google_sans_flex.ttf';
if (existsSync(googleSansFlexSrc)) {
  cpSync(googleSansFlexSrc, 'dist/fonts/google_sans_flex.ttf');
}

await esbuild.build({
  entryPoints: ['src/popup.ts', 'src/options.ts'],
  bundle: true,
  format: 'esm',
  target: 'es2022',
  outdir: 'dist',
  minify: true,
  sourcemap: false,
});

// Generate crisp Iron Key mark PNG icons at 16x16, 32x32, 48x48, 128x128 using pure Node zlib
function createPng(size) {
  const width = size;
  const height = size;
  const raw = Buffer.alloc((width * 4 + 1) * height);
  const cx = width / 2;
  const pad = width * 0.0625;
  const corner = width * 0.22;

  for (let y = 0; y < height; y++) {
    const rowStart = y * (width * 4 + 1);
    raw[rowStart] = 0;
    for (let x = 0; x < width; x++) {
      const px = rowStart + 1 + x * 4;
      const nx = x + 0.5;
      const ny = y + 0.5;
      // Rounded square bounds
      const dx = Math.max(pad + corner - nx, nx - (width - pad - corner), 0);
      const dy = Math.max(pad + corner - ny, ny - (height - pad - corner), 0);
      const inSquare = Math.hypot(dx, dy) <= corner;
      if (!inSquare) {
        raw[px + 3] = 0x00;
        continue;
      }

      // Obsidian #0F172A background
      raw[px] = 0x0f;
      raw[px + 1] = 0x17;
      raw[px + 2] = 0x2a;
      raw[px + 3] = 0xff;

      // Shield silhouette inside (#1A56DB)
      const sx = Math.abs(nx - cx) / width;
      const sy = ny / height;
      const inShield =
        sy >= 0.2 &&
        sy <= 0.8 &&
        sx <= (sy < 0.48 ? 0.21 : 0.21 * (1 - (sy - 0.48) / 0.34));
      if (inShield) {
        raw[px] = 0x1a;
        raw[px + 1] = 0x56;
        raw[px + 2] = 0xdb;
      }

      // Keyhole cutout (#FFFFFF)
      const inCircle = Math.hypot(nx - cx, ny - height * 0.42) <= width * 0.075;
      const inSlot = sy >= 0.47 && sy <= 0.64 && sx <= 0.042;
      if (inCircle || inSlot) {
        raw[px] = 0xff;
        raw[px + 1] = 0xff;
        raw[px + 2] = 0xff;
      }
    }
  }

  function crc32(buf) {
    let c = 0xffffffff;
    for (let i = 0; i < buf.length; i++) {
      c ^= buf[i];
      for (let k = 0; k < 8; k++) {
        c = (c >>> 1) ^ (c & 1 ? 0xedb88320 : 0);
      }
    }
    return (c ^ 0xffffffff) >>> 0;
  }

  function chunk(type, data) {
    const len = Buffer.alloc(4);
    len.writeUInt32BE(data.length, 0);
    const typeBuf = Buffer.from(type, 'ascii');
    const crcBuf = Buffer.alloc(4);
    crcBuf.writeUInt32BE(crc32(Buffer.concat([typeBuf, data])), 0);
    return Buffer.concat([len, typeBuf, data, crcBuf]);
  }

  const ihdr = Buffer.alloc(13);
  ihdr.writeUInt32BE(width, 0);
  ihdr.writeUInt32BE(height, 4);
  ihdr[8] = 8; // bit depth
  ihdr[9] = 6; // RGBA
  ihdr[10] = 0;
  ihdr[11] = 0;
  ihdr[12] = 0;

  const idat = deflateSync(raw);
  return Buffer.concat([
    Buffer.from([137, 80, 78, 71, 13, 10, 26, 10]),
    chunk('IHDR', ihdr),
    chunk('IDAT', idat),
    chunk('IEND', Buffer.alloc(0)),
  ]);
}

for (const size of [16, 32, 48, 128]) {
  writeFileSync(`dist/icons/icon-${size}.png`, createPng(size));
}
