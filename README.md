# PocoRender v1.0.0 — Poco X7 Pro render farm (benchmark + PNG render)

Turns thao's Poco X7 Pro (Dimensity 8400 Ultra, Mali GPU) into a GPU render node
for Blender -> .glb -> three.js Shorts scenes at true 1080x1920.
VM baseline: ~1.3s/frame CPU software render. This app measures the real phone number.

## What v1 does
- WebView WebGL2 + bundled three.js r188 (offline, no CDN), Petra Blender scene.glb embedded
- BENCHMARK 300f: renders 300 frames 1080x1920, shadows 2048, gl.finish() honest timing,
  reports avg/median/p95 ms/frame, GPU renderer string, battery/temp before-after,
  estimated 60s Short render time + speedup vs VM. Saves benchmark_report.json
- RENDER+PNG 300f: same + saves PNG sequence to
  Android/data/com.thao.pocorender/files/frames/frame_0000.png ...
  (PNG sequence v1 — MediaCodec MP4 is v2; PNG encode time is included in ms/frame, honest)
- Foreground service + wake lock while rendering, thermal/battery guard:
  auto-stop at battery >=46C, thermalStatus severe, or <15% not charging

## What v1 does NOT do yet (v2)
- No Tailscale polling / scene download from Muse VM yet — standalone test scene only
- No MP4 encode, no split-frame parallel, no upload back to VM

## Build (GitHub Actions, same pattern as LiveStats)
Muse cannot create repos/workflows/releases. thao steps:
1. Create new GitHub repo e.g. `PocoRender` (kyusaier-source), push this project
   (Subaru can push files once repo exists and is selected in GitHub app access).
2. In repo: Add file -> `.github/workflows/build-apk.yml`, paste contents of
   `build-apk.yml.txt`, commit.
3. Actions tab -> Build PocoRender APK -> Run workflow.
4. Download artifact PocoRender_APK (or Release v1.0.0 APK), install on Poco
   (allow install from browser/files when prompted — sideload).

## Phone setup (HyperOS)
- Settings -> Apps -> PocoRender -> Battery: No restrictions
- Autostart: ON. Notifications: allow.
- Render plugged in + cooler fan attached. Keep app open during v1 test.

## Test
1. Open app, wait "Ready" + GPU name.
2. Tap BENCHMARK 300f. Screenshot result to Subaru.
3. Tap RENDER+PNG 300f, check frames folder + screenshot.
