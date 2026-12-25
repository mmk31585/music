# Visual Design Audit

## Measured Tokens (Chromium on Home)

Across all 5 viewports (`360x740`, `390x844`, `768x1024`, `1280x800`, `1440x900`):

- `dir`: `"rtl"`
- `title`: `"خانه — میوز"`
- Computed `--accent`: `"#1db954"`

## Direction A Token Drift

`frontend/DESIGN.md` specifies Direction A ("Tehran After Dark": `#2DD4BF` turquoise + `#F59E0B` warm amber on obsidian surfaces). Runtime inspection on Home showed `--accent` still resolving to `"#1db954"` (legacy green). Logged as **`Q-BUG-002`**.

## Layout Overflow

Zero horizontal overflow detected across all 5 tested viewports (`scrollWidth === clientWidth` in every case).
