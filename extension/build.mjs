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

      // Obsidian #0B0C10 background matching Android IronKey mark surface
      raw[px] = 0x0b;
      raw[px + 1] = 0x0c;
      raw[px + 2] = 0x10;
      raw[px + 3] = 0xff;

      // Exact Android shield silhouette ratio (crisp white)
      const sx = Math.abs(nx - cx) / width;
      const sy = ny / height;
      const inShield =
        sy >= 0.16 &&
        sy <= 0.84 &&
        sx <= (sy < 0.49 ? 0.25 : 0.25 * Math.sqrt(Math.max(0, 1 - Math.pow((sy - 0.49) / 0.35, 2))));
      if (inShield) {
        raw[px] = 0xff;
        raw[px + 1] = 0xff;
        raw[px + 2] = 0xff;
      }

      // Keyhole cutout (#0B0C10) matching ic_ironkey_mark.xml
      const inCircle = Math.hypot(nx - cx, ny - height * 0.415) <= width * 0.088;
      const inSlot = sy >= 0.46 && sy <= 0.665 && sx <= 0.048;
      if (inCircle || inSlot) {
        raw[px] = 0x0b;
        raw[px + 1] = 0x0c;
        raw[px + 2] = 0x10;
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
