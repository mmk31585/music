# Media Lifecycle Report (Cycle 7)

| Check | HTTP Status | Evidence |
|---|---|---|
| Upload small WAV (`48,044 B`) to S3 server | **200** | Stored in bucket `muse-c7` |
| Upload large WAV (`240,044 B`) to S3 server | **200** | Stored in bucket `muse-c7` |
| Full stream small WAV via Go API | **200** | `bytes: 48044`, `shaMatch: true`, `magic: "RIFF"` |
| Full stream large WAV via Go API | **200** | `bytes: 240044`, `shaMatch: true` |
| Head Range `bytes=0-1023` | **206** | `Content-Range: bytes 0-1023/48044`, `bytes: 1024` |
| Mid-file Range `bytes=8192-16383` | **206** | `bytes: 8192`, `midShaMatch: true` |
| Invalid Range `bytes=999999-1000000` | **416** | Range Not Satisfiable |
| Missing track | **404** | Not Found |
