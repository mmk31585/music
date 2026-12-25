package ir.muse.app.feature.search

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.muse.app.core.datastore.UserPreferencesStore
import ir.muse.app.core.designsystem.BorderDefault
import ir.muse.app.core.designsystem.BorderSubtle
import ir.muse.app.core.designsystem.CanvasObsidian
import ir.muse.app.core.designsystem.MuseArtworkImage
import ir.muse.app.core.designsystem.MuseEmptyState
import ir.muse.app.core.designsystem.MuseErrorState
import ir.muse.app.core.designsystem.MuseSectionHeader
import ir.muse.app.core.designsystem.MuseShimmerBox
import ir.muse.app.core.designsystem.MuseTrackRow
import ir.muse.app.core.designsystem.OnTurquoise
import ir.muse.app.core.designsystem.Surface2
import ir.muse.app.core.designsystem.TextPrimary
import ir.muse.app.core.designsystem.TextSecondary
import ir.muse.app.core.designsystem.TextTertiary
import ir.muse.app.core.designsystem.Turquoise
import ir.muse.app.data.music.MusicRepository
import ir.muse.app.domain.model.SearchResults
import ir.muse.app.domain.model.Track
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val quickGenres = listOf("پاپ", "سنتی", "رپ", "بی‌کلام", "راک", "الکترونیک", "جاز")

private enum class SearchTab(val label: String) {
    ALL("همه"),
    TRACKS("آهنگ‌ها"),
    ARTISTS("هنرمندان"),
    ALBUMS("آلبوم‌ها"),
    PLAYLISTS("پلی‌لیست‌ها"),
}

@Composable
fun SearchScreen(
    musicRepository: MusicRepository,
    currentTrackId: String?,
    onPlayTrack: (Track, List<Track>) -> Unit,
    onOpenArtist: (String) -> Unit = {},
    onOpenAlbum: (String) -> Unit = {},
    onOpenPlaylist: (String) -> Unit = {},
    userPreferences: UserPreferencesStore? = null,
) {
    val scope = rememberCoroutineScope()
    val recentSearches = if (userPreferences != null) {
        userPreferences.recentSearches.collectAsState(initial = emptyList()).value
    } else {
        emptyList()
    }
    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf(SearchResults()) }
    var searching by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var activeTab by remember { mutableStateOf(SearchTab.ALL) }
    var retryKey by remember { mutableIntStateOf(0) }

    LaunchedEffect(query, retryKey) {
        val trimmed = query.trim()
        if (trimmed.length < 2) {
            results = SearchResults()
            error = null
            searching = false
            return@LaunchedEffect
        }
        delay(300L)
        searching = true
        error = null
        musicRepository.search(trimmed)
            .onSuccess {
                results = it
                userPreferences?.addRecentSearch(trimmed)
            }
            .onFailure { error = it.message ?: "خطا در جستجو. لطفاً دوباره تلاش کنید." }
        searching = false
    }

    val totalCount = results.tracks.size + results.artists.size + results.albums.size + results.playlists.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasObsidian)
            .padding(top = 12.dp),
    ) {
        Text(
            text = "جستجو",
            style = MaterialTheme.typography.headlineSmall,
            color = TextPrimary,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
        )
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("آهنگ، هنرمند، آلبوم یا پلی‌لیست...") },
            textStyle = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Content),
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = TextTertiary) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = "" }) {
                        Icon(Icons.Rounded.Close, contentDescription = "پاک کردن", tint = TextTertiary)
                    }
                }
            },
            singleLine = true,
            shape = MaterialTheme.shapes.large,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Turquoise,
                unfocusedBorderColor = BorderDefault,
                focusedContainerColor = Surface2,
                unfocusedContainerColor = Surface2,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
            ),
        )

        if (searching) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(2.5.dp).clip(CircleShape),
                color = Turquoise,
                trackColor = Surface2,
            )
        }

        if (query.trim().length >= 2 && totalCount > 0 && error == null) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(SearchTab.entries) { tab ->
                    val count = when (tab) {
                        SearchTab.ALL -> totalCount
                        SearchTab.TRACKS -> results.tracks.size
                        SearchTab.ARTISTS -> results.artists.size
                        SearchTab.ALBUMS -> results.albums.size
                        SearchTab.PLAYLISTS -> results.playlists.size
                    }
                    val selected = tab == activeTab
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh)
                            .clickable { activeTab = tab }
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (count > 0) {
                            Text(
                                text = count.toString(),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f) else TextTertiary,
                            )
                        }
                    }
                }
            }
        }

        when {
            query.trim().length < 2 -> {
                LazyColumn(
                    contentPadding = PaddingValues(top = 8.dp, bottom = 168.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    if (recentSearches.isNotEmpty()) {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text("جستجوهای اخیر", style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
                                    TextButton(onClick = { scope.launch { userPreferences?.clearRecentSearches() } }) {
                                        Text("پاک کردن", style = MaterialTheme.typography.labelSmall, color = Turquoise)
                                    }
                                }
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    items(recentSearches, key = { "rec_$it" }) { item ->
                                        Text(
                                            text = item,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = TextPrimary,
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(Surface2)
                                                .border(1.dp, BorderSubtle, CircleShape)
                                                .clickable { query = item }
                                                .padding(horizontal = 14.dp, vertical = 8.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            MuseSectionHeader(title = "سبک‌ها و حال‌وهوا")
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                items(quickGenres, key = { "g_$it" }) { genre ->
                                    Text(
                                        text = genre,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary)
                                            .clickable { query = genre }
                                            .padding(horizontal = 18.dp, vertical = 11.dp),
                                    )
                                }
                            }
                        }
                    }

                    item {
                        MuseEmptyState(
                            title = "چه چیزی دوست داری بشنوی؟",
                            subtitle = "نام آهنگ، هنرمند، آلبوم یا پلی‌لیست را جستجو کن",
                        )
                    }
                }
            }

            error != null -> {
                MuseErrorState(message = error!!, onRetry = { retryKey++ })
            }

            searching && totalCount == 0 -> {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    repeat(4) {
                        MuseShimmerBox(Modifier.fillMaxWidth().height(62.dp), MaterialTheme.shapes.large)
                    }
                }
            }

            !searching && totalCount == 0 -> {
                MuseEmptyState(
                    title = "نتیجه‌ای پیدا نشد",
                    subtitle = "عبارت دیگری را امتحان کن",
                )
            }

            else -> {
                val suggestions = remember(results, query) {
                    val q = query.trim()
                    buildList {
                        results.artists.take(3).forEach { add(it.name) }
                        results.albums.take(2).forEach { add(it.title) }
                        results.tracks.take(3).forEach { add(it.title) }
                    }.distinct().filter { it.isNotBlank() && !it.equals(q, ignoreCase = true) }.take(6)
                }
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 168.dp, top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (suggestions.isNotEmpty() && activeTab == SearchTab.ALL) {
                        item {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                items(suggestions, key = { "sug_$it" }) { sug ->
                                    Text(
                                        text = sug,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                            .clickable { query = sug }
                                            .padding(horizontal = 12.dp, vertical = 7.dp),
                                    )
                                }
                            }
                        }
                    }
                    if ((activeTab == SearchTab.ALL || activeTab == SearchTab.TRACKS) && results.tracks.isNotEmpty()) {
                        item { MuseSectionHeader(title = "آهنگ‌ها") }
                        items(results.tracks, key = { "tr_${it.id}" }) { track ->
                            MuseTrackRow(
                                track = track,
                                isActive = track.id == currentTrackId,
                                onClick = { onPlayTrack(track, results.tracks) },
                                modifier = Modifier.padding(horizontal = 10.dp),
                            )
                        }
                    }

                    if ((activeTab == SearchTab.ALL || activeTab == SearchTab.ARTISTS) && results.artists.isNotEmpty()) {
                        item { MuseSectionHeader(title = "هنرمندان") }
                        items(results.artists, key = { "ar_${it.id}" }) { artist ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenArtist(artist.id) }
                                    .padding(horizontal = 16.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                MuseArtworkImage(
                                    url = artist.imageUrl,
                                    contentDescription = artist.name,
                                    modifier = Modifier.size(50.dp),
                                    shape = CircleShape,
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(artist.name, style = MaterialTheme.typography.titleMedium, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("هنرمند", style = MaterialTheme.typography.bodySmall, color = TextTertiary)
                                }
                            }
                        }
                    }

                    if ((activeTab == SearchTab.ALL || activeTab == SearchTab.ALBUMS) && results.albums.isNotEmpty()) {
                        item { MuseSectionHeader(title = "آلبوم‌ها") }
                        items(results.albums, key = { "al_${it.id}" }) { album ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenAlbum(album.id) }
                                    .padding(horizontal = 16.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                MuseArtworkImage(
                                    url = album.coverUrl,
                                    contentDescription = album.title,
                                    modifier = Modifier.size(50.dp),
                                    shape = MaterialTheme.shapes.large,
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(album.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(album.artistName.ifBlank { "آلبوم" }, style = MaterialTheme.typography.bodySmall, color = TextTertiary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }

                    if ((activeTab == SearchTab.ALL || activeTab == SearchTab.PLAYLISTS) && results.playlists.isNotEmpty()) {
                        item { MuseSectionHeader(title = "پلی‌لیست‌ها") }
                        items(results.playlists, key = { "pl_${it.id}" }) { pl ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenPlaylist(pl.id) }
                                    .padding(horizontal = 16.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                MuseArtworkImage(
                                    url = pl.coverUrl,
                                    contentDescription = pl.name,
                                    modifier = Modifier.size(50.dp),
                                    shape = MaterialTheme.shapes.large,
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(pl.name, style = MaterialTheme.typography.titleMedium, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${pl.trackCount} آهنگ", style = MaterialTheme.typography.bodySmall, color = TextTertiary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
