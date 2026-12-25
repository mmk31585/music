# MUSE Native Android — Media3 Playback Architecture

- **Service:** `MusePlaybackService` extends `androidx.media3.session.MediaSessionService` with `android:foregroundServiceType="mediaPlayback"`.
- **Single Engine:** One `ExoPlayer` instance owned by `MusePlaybackService` with `AudioAttributes(USAGE_MEDIA, CONTENT_TYPE_MUSIC)`, automatic audio focus handling, `setHandleAudioBecomingNoisy(true)`, and `C.WAKE_MODE_NETWORK`.
- **Authenticated Streaming:** Uses `OkHttpDataSource.Factory(streamingOkHttpClient)` so `Authorization: Bearer <token>` and `X-Device-ID` are attached, 302 redirects to presigned S3 URLs are followed, and HTTP Range seeking works natively without loading full files into memory.
- **System Controls:** `MediaSession` enables standard Android MediaStyle notifications, Lock Screen controls, Bluetooth/headset media buttons, and the system Media Output switcher.
- **UI Bridge:** `PlaybackController` connects via `MediaController.Builder`, exposes immutable `StateFlow<PlaybackState>`, and polls position every 300ms strictly while `isPlaying == true`.
