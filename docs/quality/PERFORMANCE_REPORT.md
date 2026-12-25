# Performance Report

## Production Build (`npm run build-only`)

Built cleanly in `21.83s` (`vite` + `PWA v1.3.0`):

| Asset | Raw Size | Gzip Size |
|---|---|---|
| `dist/assets/index-BJ-xoQn9.js` | `926.34 kB` | `283.54 kB` |
| `dist/assets/vendor-primevue-bMcx7wML.js` | `962.56 kB` | `221.13 kB` |
| `dist/assets/vendor-audio-meta-o3dZhljm.js` | `338.32 kB` | `95.25 kB` |
| `dist/assets/vendor-zod-D8-15Ubm.js` | `275.14 kB` | `62.62 kB` |
| `dist/assets/vendor-crypto-C1MKkVrI.js` | `69.76 kB` | `26.16 kB` |
| `dist/assets/vendor-icons-CVSlVCJS.js` | `39.38 kB` | `12.32 kB` |
| `dist/assets/PageSearch-DGQl6UcZ.js` | `44.59 kB` | `13.11 kB` |
| `dist/assets/PageHome-Bfc4BzFT.js` | `25.94 kB` | `7.30 kB` |

- **PWA Precache:** `164 entries (5348.21 KiB)` -> `dist/sw.js`, `dist/workbox-ddc7a047.js`.

## Dev-Mode Navigation Timing (Playwright)

- Guest Home landing (Vite unbundled dev server): `elapsed=5469ms`, `consoleErrors=0`, `failedApi=0`.
- HTTP `206` Range audio chunk (`bytes=0-1023`): `206 Partial Content`, `contentRange=bytes 0-1023/48044`.
