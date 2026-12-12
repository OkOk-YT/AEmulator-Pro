// Rasterize the upstream Galaxy skin SVGs in tools/galaxy-skins-src/ into the
// PNG frames bundled with the app (see that folder's README for provenance).
// Requires sharp, e.g.:
//   npm install sharp --no-save --prefix %TEMP%\skin-raster
//   node tools/rasterize_galaxy_skins.js
const fs = require('fs');
const path = require('path');

let sharp;
try {
  sharp = require('sharp');
} catch {
  sharp = require(process.env.SHARP_PATH ||
    'C:/Users/omg/AppData/Local/Temp/opencode/skin-raster/node_modules/sharp');
}

const root = path.resolve(__dirname, '..');
const src = path.join(root, 'tools', 'galaxy-skins-src');
const dst = path.join(root, 'app', 'src', 'main', 'skinAssets', 'skins');

const WIDTHS = {
  'galaxy-s20.svg': 720,
  'galaxy-s23.svg': 720,
  'galaxy-s24.svg': 800,
  'galaxy-s25.svg': 720,
  'galaxy-s26.svg': 720,
};

(async () => {
  for (const [file, width] of Object.entries(WIDTHS)) {
    const out = path.join(dst, file.replace(/\.svg$/i, '.png'));
    await sharp(path.join(src, file)).resize({ width }).png({ compressionLevel: 9 }).toFile(out);
    console.log(path.basename(out));
  }
})().catch((error) => {
  console.error(error);
  process.exit(1);
});
