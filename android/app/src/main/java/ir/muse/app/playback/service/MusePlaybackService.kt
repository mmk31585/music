package ir.muse.app.playback.service

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.okhttp.OkHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.session.CommandButton
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionResult
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import ir.muse.app.MainActivity
import ir.muse.app.MuseApplication
import ir.muse.app.domain.model.Track
import ir.muse.app.feature.player.LockScreenPlayerActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Dedicated MediaSessionService owning the single ExoPlayer instance.
 * Provides background playback, system MediaStyle notification, lock screen controls
 * with custom Shuffle / Repeat / Like buttons, headset/Bluetooth controls,
 * audio focus, and HTTP Range streaming via OkHttp.
 */
class MusePlaybackService : MediaSessionService() {

    private var mediaSession: MediaSession? = null
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val likedStates = mutableMapOf<String, Boolean>()

    // Automatically bring up Samsung Music-style LockScreenPlayerActivity when phone locks while playing
    private val screenOffReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == Intent.ACTION_SCREEN_OFF) {
                val player = mediaSession?.player
                if (player != null && player.isPlaying) {
                    runCatching {
                        startActivity(
                            Intent(context, LockScreenPlayerActivity::class.java).apply {
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
                            },
                        )
                    }
                }
            }
        }
    }

    companion object {
        const val EXTRA_OPEN_PLAYER = "ir.muse.app.extra.OPEN_PLAYER"
        private const val ACTION_TOGGLE_SHUFFLE = "ir.muse.app.action.TOGGLE_SHUFFLE"
        private const val ACTION_CYCLE_REPEAT = "ir.muse.app.action.CYCLE_REPEAT"
        private const val ACTION_TOGGLE_LIKE = "ir.muse.app.action.TOGGLE_LIKE"
    }

    @OptIn(UnstableApi::class)
    override fun onCreate() {
        super.onCreate()
        val app = application as MuseApplication
        val upstreamFactory = OkHttpDataSource.Factory(app.container.streamingOkHttpClient)
        val cachedDataSourceFactory = CacheDataSource.Factory()
            .setCache(app.container.audioCache)
            .setUpstreamDataSourceFactory(upstreamFactory)
            .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)

        val audioAttributes = AudioAttributes.Builder()
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .setUsage(C.USAGE_MEDIA)
            .build()

        val player = ExoPlayer.Builder(this)
            .setMediaSourceFactory(DefaultMediaSourceFactory(cachedDataSourceFactory))
            .setAudioAttributes(audioAttributes, true)
            .setHandleAudioBecomingNoisy(true)
            .setWakeMode(C.WAKE_MODE_NETWORK)
            .build()

        val sessionActivityIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, LockScreenPlayerActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

        val callback = object : MediaSession.Callback {
            override fun onConnect(
                session: MediaSession,
                controller: MediaSession.ControllerInfo,
            ): MediaSession.ConnectionResult {
                val sessionCommands = MediaSession.ConnectionResult.DEFAULT_SESSION_COMMANDS
                    .buildUpon()
                    .add(SessionCommand(ACTION_TOGGLE_SHUFFLE, Bundle.EMPTY))
                    .add(SessionCommand(ACTION_CYCLE_REPEAT, Bundle.EMPTY))
                    .add(SessionCommand(ACTION_TOGGLE_LIKE, Bundle.EMPTY))
                    .build()
                return MediaSession.ConnectionResult.AcceptedResultBuilder(session)
                    .setAvailableSessionCommands(sessionCommands)
                    .setMediaButtonPreferences(buildCustomButtons(session.player))
                    .build()
            }

            override fun onCustomCommand(
                session: MediaSession,
                controller: MediaSession.ControllerInfo,
                customCommand: SessionCommand,
                args: Bundle,
            ): ListenableFuture<SessionResult> {
                val p = session.player
                when (customCommand.customAction) {
                    ACTION_TOGGLE_SHUFFLE -> {
                        p.shuffleModeEnabled = !p.shuffleModeEnabled
                        updateCustomButtons(session)
                    }
                    ACTION_CYCLE_REPEAT -> {
                        p.repeatMode = when (p.repeatMode) {
                            Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
                            Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
                            else -> Player.REPEAT_MODE_OFF
                        }
                        updateCustomButtons(session)
                    }
                    ACTION_TOGGLE_LIKE -> {
                        val item = p.currentMediaItem
                        val mediaId = item?.mediaId
                        if (!mediaId.isNullOrBlank()) {
                            val prev = likedStates[mediaId] ?: false
                            val next = !prev
                            likedStates[mediaId] = next
                            updateCustomButtons(session)
                            serviceScope.launch {
                                val track = Track(
                                    id = mediaId,
                                    title = item.mediaMetadata.title?.toString().orEmpty(),
                                    artistName = item.mediaMetadata.artist?.toString().orEmpty(),
                                    isLiked = prev,
                                )
                                app.container.musicRepository.toggleLikeTrack(track)
                                    .onFailure {
                                        likedStates[mediaId] = prev
                                        updateCustomButtons(session)
                                    }
                            }
                        }
                    }
                }
                return Futures.immediateFuture(SessionResult(SessionResult.RESULT_SUCCESS))
            }
        }

        val session = MediaSession.Builder(this, player)
            .setSessionActivity(sessionActivityIntent)
            .setCallback(callback)
            .build()
        mediaSession = session

        player.addListener(object : Player.Listener {
            override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
                updateCustomButtons(session)
            }

            override fun onRepeatModeChanged(repeatMode: Int) {
                updateCustomButtons(session)
            }

            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                updateCustomButtons(session)
            }
        })

        updateCustomButtons(session)
        runCatching {
            registerReceiver(screenOffReceiver, IntentFilter(Intent.ACTION_SCREEN_OFF))
        }
    }

    @OptIn(UnstableApi::class)
    private fun buildCustomButtons(player: Player): List<CommandButton> {
        val currentId = player.currentMediaItem?.mediaId
        val isLiked = currentId != null && likedStates[currentId] == true

        val likeButton = CommandButton.Builder(
            if (isLiked) CommandButton.ICON_HEART_FILLED else CommandButton.ICON_HEART_UNFILLED,
        )
            .setDisplayName(if (isLiked) "حذف لایک" else "لایک")
            .setSessionCommand(SessionCommand(ACTION_TOGGLE_LIKE, Bundle.EMPTY))
            .build()

        val shuffleButton = CommandButton.Builder(
            if (player.shuffleModeEnabled) CommandButton.ICON_SHUFFLE_ON else CommandButton.ICON_SHUFFLE_OFF,
        )
            .setDisplayName(if (player.shuffleModeEnabled) "پخش تصادفی روشن" else "پخش تصادفی خاموش")
            .setSessionCommand(SessionCommand(ACTION_TOGGLE_SHUFFLE, Bundle.EMPTY))
            .build()

        val repeatIcon = when (player.repeatMode) {
            Player.REPEAT_MODE_ALL -> CommandButton.ICON_REPEAT_ALL
            Player.REPEAT_MODE_ONE -> CommandButton.ICON_REPEAT_ONE
            else -> CommandButton.ICON_REPEAT_OFF
        }
        val repeatButton = CommandButton.Builder(repeatIcon)
            .setDisplayName("تکرار")
            .setSessionCommand(SessionCommand(ACTION_CYCLE_REPEAT, Bundle.EMPTY))
            .build()

        return listOf(likeButton, shuffleButton, repeatButton)
    }

    @OptIn(UnstableApi::class)
    private fun updateCustomButtons(session: MediaSession) {
        session.setMediaButtonPreferences(buildCustomButtons(session.player))
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? {
        return mediaSession
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        val player = mediaSession?.player
        if (player == null || !player.playWhenReady || player.mediaItemCount == 0) {
            stopSelf()
        }
    }

    override fun onDestroy() {
        runCatching { unregisterReceiver(screenOffReceiver) }
        serviceScope.cancel()
        mediaSession?.run {
            player.release()
            release()
            mediaSession = null
        }
        super.onDestroy()
    }
}
