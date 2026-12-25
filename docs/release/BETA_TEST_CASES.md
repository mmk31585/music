# MUSE — Beta Test Cases (Staging Manual / E2E Script)

| ID | Journey | Steps | Expected Result | Status |
|---|---|---|---|---|
| **TC-01** | New user OTP signup | `/auth` → valid `+98` → OTP → username (+ invite if set) | Authenticated session; redirected to `/onboarding` or `/` | Pending Staging |
| **TC-02** | Invalid/expired OTP | Submit wrong code ×5 / expired code | Clear localized error; resend countdown ticks every 1s | Unit-verified; live pending |
| **TC-03** | Standard `403` | Authenticated non-admin hits `/admin/*` | Shows access-denied toast; **user stays logged in** | ✅ Unit-verified (`request-factory.test.ts`) |
| **TC-04** | Home discovery | Load `/` as guest & authenticated | Playable tracks appear; empty sections collapse; 0 console errors | Unit-verified; live pending |
| **TC-05** | Persian search | Search Arabic/Persian letter & ZWNJ variants (`ی/ي`, `ک/ك`) | Returns matching tracks/artists/albums; zero-result shows CTA | Backend unit-verified; live pending |
| **TC-06** | Playback controls | Play → Pause → Resume → Seek → Next → Prev at `0:00` | Resume keeps timestamp; Prev at `0:00` plays previous track | ✅ Unit-verified (`player.test.ts`) |
| **TC-07** | Queue & reload | Add/reorder/remove tracks in Queue → reload page | Current track uninterrupted; queue restores paused | Pending Staging |
| **TC-08** | Library & Playlist | Like/unlike; create/rename/delete playlist | Idempotent likes; delete asks confirmation; persists across reload | Pending Staging |
| **TC-09** | Concurrent upload | 2 parallel draft creates for same user | Unique `draft_<uuid>` IDs; atomic `MaxSlots` enforced (`429`) | ✅ Unit-verified (`upload`) |
| **TC-10** | PWA install & SW | Install PWA on mobile Chrome; reload offline | App shell loads; private APIs & audio streams NOT cached | Config-verified; device pending |
