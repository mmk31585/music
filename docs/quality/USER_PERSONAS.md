# Simulated User Personas (15)

| # | Persona | Segment | Agent Role | Primary Scenario |
|---|---|---|---|---|
| 1 | Sara (New Guest) | First-time visitor | Agent 1 | Lands on Home without auth; expects zero 404 player errors |
| 2 | Ali (Phone OTP User) | Onboarding | Agent 1 | Opens `/auth` and enters phone number |
| 3 | Mina (Returning Listener) | Active user | Agent 1 | Reloads Home with seeded session; expects persistence |
| 4 | Reza (Persian Searcher) | Discovery | Agent 2 | Searches `شجریان`, mixed `شب تهران` |
| 5 | David (English Searcher) | Discovery | Agent 2 | Searches `Valiasr` and empty/garbage query |
| 6 | Neda (Entity Explorer) | Discovery | Agent 2 | Navigates `/track/track-1` -> `/artist/artist-1` -> `/album/album-1` |
| 7 | Kian (Streaming Listener) | Playback | Agent 3 | Requests audio stream with HTTP `Range: bytes=0-1023` |
| 8 | Tara (Navigator Listener) | Playback | Agent 3 | Switches Track -> Search while player controls persist |
| 9 | Amir (Curator) | Library | Agent 4 | Opens Library and Playlist detail page |
| 10 | Hasti (Collaborator A) | Social | Agent 5 | Creates/updates playlist in Context A |
| 11 | Omid (Collaborator B) | Social | Agent 5 | Attempts unauthorized edit (expects `403`) & reads shared state |
| 12 | Farhad (Party Host) | Listening Party | Agent 6 | Creates & controls listening party state |
| 13 | Elham (Party Guest) | Listening Party | Agent 6 | Joins party in separate `BrowserContext` and sees synced state |
| 14 | Mobile Small User | Responsive/A11y | Agents 7–9 | `360x740` & `390x844` RTL viewport checks |
| 15 | Adversarial User | Security/Edge | Agents 10–11 | Invalid route (`404`) & non-admin accessing `/admin/users` |
