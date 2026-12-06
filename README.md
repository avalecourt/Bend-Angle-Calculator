# Bend Angle Calculator (iPhone & Android)

A mobile-first, 100% offline-capable pipeline bend angle & centerline radius calculator with a **true-to-form 1:1 exact-angle CAD engineering drawing engine**.

## Live App (iPhone & Android)
**https://avalecourt.github.io/Bend-Angle-Calculator/**

## Install on Your Phone

### Samsung Galaxy / Android — Option A: Install as Home-Screen App (Recommended)
1. Open **https://avalecourt.github.io/Bend-Angle-Calculator/** in **Chrome** (or **Samsung Internet**).
2. **Chrome**: tap **⋮** → **Add to home screen** → **Install**.
   **Samsung Internet**: tap the install icon in the address bar (or **☰ → Add page to → Home screen**).
3. Launch **Bend Calc** from your Home Screen or App Drawer — runs full-screen, adapts seamlessly to fold/unfold displays (Galaxy Z Fold), works 100% offline, and auto-updates automatically.

### Samsung Galaxy / Android — Option B: Download Standalone `.apk`
1. Download **`Bend-Angle-Calculator.apk`** from the [Latest GitHub Release](https://github.com/avalecourt/Bend-Angle-Calculator/releases/latest).
2. Open the downloaded `.apk` in **My Files** on your Android device.
3. If prompted, allow **Install unknown apps** for My Files / Chrome, then tap **Install**.
4. To rebuild the APK locally from source (requires Android SDK 35 + Java 11+):
   ```bash
   bash android/build-apk.sh
   ```

### iPhone / iPad — Option A: 1-Tap Profile Installer (`.mobileconfig`)
1. Open **[Bend-Angle-Calculator.mobileconfig](https://avalecourt.github.io/Bend-Angle-Calculator/releases/Bend-Angle-Calculator.mobileconfig)** in **Safari** on your iPhone.
2. Tap **Allow** when Safari asks to download the configuration profile, then tap **Close**.
3. Open iPhone **Settings** → tap **Profile Downloaded** (near the top) → **Install** → enter passcode → **Install**.
4. **Bend Calc** appears immediately on your Home Screen as a full-screen standalone app (works offline after first open).

### iPhone / iPad — Option B: Safari "Add to Home Screen"
1. Open **https://avalecourt.github.io/Bend-Angle-Calculator/** in **Safari**.
2. Tap the **Share** button (square with up-arrow).
3. Tap **Add to Home Screen** → **Add**.
4. Launch **Bend Calc** directly from your Home Screen — runs full-screen and 100% offline.

## Key Features
- **True-to-Form CAD Drawings (`Angle Shown to Scale`)**: Generates live 1:1 isotropic drawings at the exact calculated deflection angle `Δ` (`0°` straight pipe through `45°`, `90°`, `135°`, up to `180°` return bends), with **Centerline Radius (`CL R`)** radial extrapolation (decimal feet by default), 3-point metallic pipe shading, subtle 3D CAD surface contours, thin-wall beveled cut ends, and 3D raised metallic girth welds.
- **Verified Field Calculation**: Single Elbow bend measured via **Outside Arc** and **Inside Arc** (GW to GW), with optional proportional straight pipe legs, nominal radius class checks (`1.0D`, `1.5D`, `3D`, `5D`, custom), AWT-proportional cut-end wall rendering, and field photo capture.
- **Native Mobile Sharing & Export**: Share or save high-res `.jpg` drawings and `.zip` export packages (`.txt` summary + `.jpg` drawing + captioned photos) via the native Android Share Sheet / Downloads folder or iOS Share Sheet.
