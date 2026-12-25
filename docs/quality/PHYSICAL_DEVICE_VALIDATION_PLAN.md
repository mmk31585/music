# Physical Device Validation Plan (Cycle 4)

## Environment Status

- `adb`: **not installed**
- `ios-deploy`: **not installed**
- **No physical Android or iOS devices were attached or tested.** Browser viewport emulation is NOT physical-device validation.

## Android Validation Procedure (Requires Physical Device, Android 12+)
1. Install PWA / Capacitor build pointing to staging API (`https://...`).
2. Test background audio playback with screen locked for >= 5 minutes.
3. Verify notification media controls (Play/Pause/Next/Prev/Seek) and lock-screen artwork.
4. Test incoming phone call interruption, Bluetooth connect/disconnect, and headphone removal pause.
5. Toggle Wi-Fi -> Mobile Data -> Airplane Mode -> Wi-Fi and verify stream recovery.

## iOS Validation Procedure (Requires Physical iPhone, iOS 16+)
1. Open Safari -> Add to Home Screen (PWA) or install TestFlight build.
2. Verify background playback, Control Center / Dynamic Island controls, and lock-screen scrubbing.
3. Test Siri/call audio interruption, AirPods removal pause, and app suspension/resume.
4. Verify network handoff recovery and RTL Persian rendering on small screens.
