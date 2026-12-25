package ir.muse.app.feature.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.muse.app.core.datastore.UserPreferencesStore
import ir.muse.app.core.designsystem.BorderSubtle
import ir.muse.app.core.designsystem.CanvasObsidian
import ir.muse.app.core.designsystem.DangerCoral
import ir.muse.app.core.designsystem.OnTurquoise
import ir.muse.app.core.designsystem.Surface1
import ir.muse.app.core.designsystem.Surface2
import ir.muse.app.core.designsystem.TextPrimary
import ir.muse.app.core.designsystem.TextSecondary
import ir.muse.app.core.designsystem.TextTertiary
import ir.muse.app.core.designsystem.Turquoise
import ir.muse.app.core.designsystem.accentColorForName
import ir.muse.app.data.auth.AuthRepository
import ir.muse.app.domain.model.User
import ir.muse.app.feature.auth.NamedAvatarPicker
import kotlinx.coroutines.launch
import java.io.File

private fun dirSizeMb(dir: File): Double {
    if (!dir.exists()) return 0.0
    val bytes = dir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
    return bytes / (1024.0 * 1024.0)
}

@Composable
fun ProfileScreen(
    user: User,
    authRepository: AuthRepository,
    onBack: () -> Unit,
    onLoggedOut: () -> Unit,
    userPreferences: UserPreferencesStore? = null,
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var displayName by remember(user.displayName) { mutableStateOf(user.displayName) }
    var selectedAvatar by remember(user.avatarUrl) { mutableStateOf(user.avatarUrl) }
    var saving by remember { mutableStateOf(false) }

    val isRtl = userPreferences?.isRtl?.collectAsState(initial = true)?.value ?: true
    val audioQuality = userPreferences?.audioQuality?.collectAsState(initial = "auto")?.value ?: "auto"
    val accentName = userPreferences?.accentColor?.collectAsState(initial = "turquoise")?.value ?: "turquoise"
    var cacheMb by remember {
        mutableStateOf(
            dirSizeMb(File(context.cacheDir, "muse_audio_cache")) +
                dirSizeMb(File(context.cacheDir, "muse_http_cache")) +
                dirSizeMb(File(context.cacheDir, "muse_image_cache")),
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasObsidian)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "بازگشت", tint = TextPrimary)
        }
        Text(user.displayName.ifBlank { user.username }, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
        Text("@${user.username}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)

        Spacer(Modifier.height(4.dp))
        OutlinedTextField(
            value = displayName,
            onValueChange = { displayName = it },
            label = { Text("نام نمایشی") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth(),
        )
        NamedAvatarPicker(
            selectedUrl = selectedAvatar,
            onSelect = { selectedAvatar = it },
        )

        Button(
            onClick = {
                saving = true
                scope.launch {
                    authRepository.updateProfile(
                        displayName = displayName.trim().takeIf { it.isNotEmpty() },
                        avatarUrl = selectedAvatar,
                    )
                    saving = false
                }
            },
            enabled = !saving,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Turquoise, contentColor = OnTurquoise),
        ) {
            Text(if (saving) "در حال ذخیره..." else "ذخیره تغییرات")
        }

        // Settings card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Surface1)
                .border(1.dp, BorderSubtle, RoundedCornerShape(18.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text("تنظیمات", style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.Bold)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text("چیدمان راست‌به‌چپ (فارسی)", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                    Text(if (isRtl) "فعال (RTL)" else "غیرفعال (LTR)", style = MaterialTheme.typography.labelSmall, color = TextTertiary)
                }
                Switch(
                    checked = isRtl,
                    onCheckedChange = { checked -> scope.launch { userPreferences?.setRtl(checked) } },
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("رنگ اصلی برنامه", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    listOf("turquoise", "amber", "violet", "coral").forEach { name ->
                        val swatchColor = accentColorForName(name)
                        val selected = accentName == name
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(swatchColor)
                                .border(
                                    width = if (selected) 3.dp else 1.dp,
                                    color = if (selected) TextPrimary else BorderSubtle,
                                    shape = CircleShape,
                                )
                                .clickable { scope.launch { userPreferences?.setAccentColor(name) } },
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("کیفیت پخش صدا", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("auto" to "خودکار", "high" to "عالی", "normal" to "معمولی").forEach { (key, label) ->
                        val selected = audioQuality == key
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) OnTurquoise else TextSecondary,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (selected) Turquoise else Surface2)
                                .border(1.dp, if (selected) Turquoise else BorderSubtle, CircleShape)
                                .clickable { scope.launch { userPreferences?.setAudioQuality(key) } }
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text("حافظه موقت (کش)", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                    Text(String.format("%.1f مگابایت", cacheMb), style = MaterialTheme.typography.labelSmall, color = TextTertiary)
                }
                OutlinedButton(
                    onClick = {
                        runCatching {
                            File(context.cacheDir, "muse_http_cache").deleteRecursively()
                            File(context.cacheDir, "muse_image_cache").deleteRecursively()
                        }
                        cacheMb = dirSizeMb(File(context.cacheDir, "muse_audio_cache")) +
                            dirSizeMb(File(context.cacheDir, "muse_http_cache")) +
                            dirSizeMb(File(context.cacheDir, "muse_image_cache"))
                    },
                    shape = CircleShape,
                ) {
                    Text("پاکسازی", style = MaterialTheme.typography.labelLarge, color = Turquoise)
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        OutlinedButton(
            onClick = {
                scope.launch {
                    authRepository.logout()
                    onLoggedOut()
                }
            },
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(14.dp),
        ) {
            Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = DangerCoral)
            Text(" خروج از حساب", color = DangerCoral)
        }
    }
}
