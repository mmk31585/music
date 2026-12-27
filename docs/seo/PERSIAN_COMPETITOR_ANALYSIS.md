# Persian Music Search Competitor Analysis

> Date: 2026-12-27 | Based on live search observations (no fabricated traffic, backlink, or volume claims).

## Analyzed Competitors

| Platform | URL Pattern | Primary Positioning | Strengths | Gaps / Opportunities for MUSE |
|---|---|---|---|---|
| **Radio Javan** (`radiojavan.com`) | `/mp3s/mp3/{slug}`, `/podcasts/`, `/artists/` | Largest diaspora streaming + premieres | Huge catalog, strong brand authority, mobile apps | Cluttered ads/download-site heritage; weak conversational mood discovery |
| **Navaak** (`navaak.com`) | `/track/{slug}`, `/album/{slug}`, `/artist/{slug}` | Licensed Persian streaming | Clean RTL Persian UX, curated playlists | Less emphasis on AI context-aware mood discovery |
| **BeepTunes** (`beeptunes.com`) | `/track/{id}`, `/album/{id}`, `/artist/{name}` | Legal digital music store | Strong metadata, artist/album hierarchy | Purchase-focused rather than free discovery & social listening |
| **MrTehran** (`mrtehran.app`) | `/song/{slug}`, `/artist/{slug}` | Cross-platform Persian streaming + app | App-first funnel (ASO + web SEO synergy) | Limited Persian editorial & social community discovery |
| **Navahang / Fiveta / FarsiChart** | Download-centric `/download/...` | Download queries (`دانلود آهنگ`) | Ranks for download intent | Heavy ad UX, thin content, weak long-term streaming loyalty |

## Key Technical Lessons Applied to MUSE
1. Declare `<html lang="fa-IR" dir="rtl">` consistently with Persian meta descriptions.
2. Normalize Persian/Arabic characters (`ی`/`ي`, `ک`/`ك`, نیم‌فاصله) in search & metadata.
3. Add `MusicRecording`, `MusicAlbum`, `MusicGroup`, and `BreadcrumbList` JSON-LD matching visible content.
4. Do **not** chase `دانلود آهنگ` download queries where MUSE is a streaming/discovery platform.
