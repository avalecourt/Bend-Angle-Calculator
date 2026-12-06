# Bend Angle Calculator (Mobile PWA — iPhone & Android)

A mobile-first, 100% offline-capable pipeline bend angle & centerline radius calculator with a **true-to-form 1:1 exact-angle engineering drawing engine**.

## Key Features
- **True-to-Form Engineering Drawings**: Auto-generates live on calculation at exact 1:1 isotropic scale and exact calculated deflection angle `Δ` (from `0°` straight pipe through `45°`, `90°`, `135°`, up to `180°` return bends — a 90° bend always looks dead-square 90°), including full **Centerline Radius (`CL R`)** geometric extrapolation in decimal feet by default.
- **Full Field Workflow**: Single elbow (Outside Arc / Inside Arc or 4-arc rolled `12·3·6·9` with clock-face cross-section inset), multi-feature welded bends (planar or true 3-D), proportional straight pipe legs before/after, nominal radius class checks (`1.0D`, `1.5D`, `3D`, `5D`, custom), per-feature records (FID, Measured OD, AWT, MAOP stamp + stamp photos), field camera & library photos.
- **Native Mobile Sharing & Export**: Uses Web Share API on iOS/Android to share the high-res `.jpg` drawing or complete `.zip` bundle (`.txt` summary + `.jpg` drawing + captioned photos) directly to Photos, Messages, Email, Teams, Files, or Drive.
- **Offline & Field Ready**: Auto-saves draft measurements locally, includes a Dark Field / High-Contrast Daylight theme switch, and caches all assets via `sw.js` for zero-signal field use.

## Launching on iPhone & Android

### Recommended: Install as an Offline Home-Screen App (PWA)
Host the `bend-angle-calculator/` folder on any HTTPS static host (for example **GitHub Pages**, **Netlify Drop**, **Cloudflare Pages**, or your company intranet):

- **iPhone / iPad (Safari)**:
  1. Open the hosted URL in **Safari**.
  2. Tap the **Share** button (square with up-arrow).
  3. Tap **Add to Home Screen** → **Add**.
  4. Launch directly from your Home Screen — runs full-screen and 100% offline.

- **Android (Chrome / Edge)**:
  1. Open the hosted URL in **Chrome**.
  2. Tap the **+ App** button in the top bar (or Chrome's **⋮** menu → **Install app** / **Add to Home screen**).
  3. Launch directly from your Home Screen — runs full-screen and 100% offline.

### Standalone Single-File Use
`index.html` has zero external CDN dependencies and also works directly as a single self-contained HTML file (including Southern Dashboard `#project=&dig=&nps=` launch compatibility).
