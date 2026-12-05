package com.negativestudios.negativemusic

import android.Manifest
import android.app.Activity
import android.content.ComponentName
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.os.Bundle
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import coil.compose.AsyncImage
import coil.compose.AsyncImagePainter
import coil.compose.rememberAsyncImagePainter
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.LinearEasing
import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.unit.IntOffset
import kotlin.math.abs
import kotlin.math.roundToInt
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.foundation.Canvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale
import java.io.File
import java.util.UUID
import android.webkit.MimeTypeMap
import java.util.concurrent.ExecutionException

private val AccentPurple = LunoraColors.accentPrimary
private val AccentLavender = LunoraColors.accentLavender
private val AccentSky = LunoraColors.accentSky
private val AccentPink = LunoraColors.accentPink
private val QuicksandFamily = FontFamily(Font(R.font.quicksand_regular))
private val ZenMaruGothicFamily = FontFamily(Font(R.font.zen_maru_gothic_regular))
private fun typographyWithFontFamily(fontFamily: FontFamily): Typography {
    val base = Typography()
    return Typography(
        displayLarge = base.displayLarge.copy(fontFamily = fontFamily),
        displayMedium = base.displayMedium.copy(fontFamily = fontFamily),
        displaySmall = base.displaySmall.copy(fontFamily = fontFamily),
        headlineLarge = base.headlineLarge.copy(fontFamily = fontFamily),
        headlineMedium = base.headlineMedium.copy(fontFamily = fontFamily),
        headlineSmall = base.headlineSmall.copy(fontFamily = fontFamily),
        titleLarge = base.titleLarge.copy(fontFamily = fontFamily),
        titleMedium = base.titleMedium.copy(fontFamily = fontFamily),
        titleSmall = base.titleSmall.copy(fontFamily = fontFamily),
        bodyLarge = base.bodyLarge.copy(fontFamily = fontFamily),
        bodyMedium = base.bodyMedium.copy(fontFamily = fontFamily),
        bodySmall = base.bodySmall.copy(fontFamily = fontFamily),
        labelLarge = base.labelLarge.copy(fontFamily = fontFamily),
        labelMedium = base.labelMedium.copy(fontFamily = fontFamily),
        labelSmall = base.labelSmall.copy(fontFamily = fontFamily)
    )
}
private val QuicksandTypography = typographyWithFontFamily(QuicksandFamily)
private val ZenMaruGothicTypography = typographyWithFontFamily(ZenMaruGothicFamily)

@Composable
private fun VerticalEqualizerSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = -15f..15f
) {
    Box(
        modifier = modifier
            .pointerInput(onValueChange, valueRange) {
                detectTapGestures { offset ->
                    val inset = 10.dp.toPx()
                    val usableHeight = (size.height - inset * 2).coerceAtLeast(1f)
                    val fraction = (1f - ((offset.y - inset) / usableHeight)).coerceIn(0f, 1f)
                    onValueChange(valueRange.start + fraction * (valueRange.endInclusive - valueRange.start))
                }
            }
            .pointerInput(onValueChange, valueRange) {
                detectVerticalDragGestures(
                    onVerticalDrag = { change, _ ->
                        change.consume()
                        val inset = 10.dp.toPx()
                        val usableHeight = (size.height - inset * 2).coerceAtLeast(1f)
                        val fraction = (1f - ((change.position.y - inset) / usableHeight)).coerceIn(0f, 1f)
                        onValueChange(valueRange.start + fraction * (valueRange.endInclusive - valueRange.start))
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val centerX = size.width / 2f
            val inset = 10.dp.toPx()
            val top = inset
            val bottom = (size.height - inset).coerceAtLeast(top + 1f)
            val rangeSize = (valueRange.endInclusive - valueRange.start).coerceAtLeast(0.0001f)
            val fraction = ((value - valueRange.start) / rangeSize).coerceIn(0f, 1f)
            val zeroFraction = ((0f - valueRange.start) / rangeSize).coerceIn(0f, 1f)
            val thumbY = bottom - fraction * (bottom - top)
            val zeroY = bottom - zeroFraction * (bottom - top)
            drawLine(
                color = AccentLavender.copy(alpha = 0.22f),
                start = Offset(centerX, top),
                end = Offset(centerX, bottom),
                strokeWidth = 5.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = AccentPurple,
                start = Offset(centerX, zeroY),
                end = Offset(centerX, thumbY),
                strokeWidth = 5.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = AccentLavender.copy(alpha = 0.65f),
                start = Offset(centerX - 8.dp.toPx(), zeroY),
                end = Offset(centerX + 8.dp.toPx(), zeroY),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawCircle(
                color = AccentPurple,
                radius = 9.dp.toPx(),
                center = Offset(centerX, thumbY)
            )
        }
    }
}
private val Dark = LunoraColors.backgroundDark
private val Panel = LunoraColors.surfaceDark
private val Gray = LunoraColors.textSecondaryDark

data class Song(val uri: String, val title: String, val artist: String, val album: String, val duration: Long, val size: Long, val albumId: Long, val path: String = "")
data class Playlist(val id: String, val name: String, val description: String = "", val cover: String = "", val songs: List<String> = emptyList())

private fun Context.findActivity(): Activity? {
    var current: Context = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        val next = current.baseContext
        if (next === current) break
        current = next
    }
    return current as? Activity
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { NegativeMusicApp() }
    }
}

private fun audioPermission() = if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_AUDIO else Manifest.permission.READ_EXTERNAL_STORAGE

private fun scanMusic(context: Context): List<Song> {
    val base = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
    val cols = arrayOf(MediaStore.Audio.Media._ID, MediaStore.Audio.Media.TITLE, MediaStore.Audio.Media.ARTIST, MediaStore.Audio.Media.ALBUM, MediaStore.Audio.Media.DURATION, MediaStore.Audio.Media.SIZE, MediaStore.Audio.Media.ALBUM_ID, MediaStore.Audio.Media.DATA)
    val out = mutableListOf<Song>()
    context.contentResolver.query(base, cols, "${MediaStore.Audio.Media.IS_MUSIC} != 0", null, "${MediaStore.Audio.Media.TITLE} COLLATE NOCASE ASC")?.use { c ->
        val id = c.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
        val title = c.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
        val artist = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
        val album = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
        val dur = c.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
        val size = c.getColumnIndexOrThrow(MediaStore.Audio.Media.SIZE)
        val albumId = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
        val path = c.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA)
        while (c.moveToNext()) {
            val key = c.getLong(id)
            out += Song(Uri.withAppendedPath(base, key.toString()).toString(), c.getString(title) ?: "Canción desconocida", c.getString(artist)?.takeUnless { it == "<unknown>" } ?: "Artista desconocido", c.getString(album)?.takeUnless { it == "<unknown>" } ?: "Álbum desconocido", c.getLong(dur), c.getLong(size), c.getLong(albumId), c.getString(path) ?: "")
        }
    }
    return out
}
private fun time(ms: Long) = String.format(Locale.getDefault(), "%d:%02d", ms.coerceAtLeast(0) / 60000, (ms.coerceAtLeast(0) / 1000) % 60)
private fun bytes(n: Long): String = when { n < 1024 -> "$n B"; n < 1024L*1024 -> String.format(Locale.getDefault(), "%.1f KB", n/1024.0); n < 1024L*1024*1024 -> String.format(Locale.getDefault(), "%.1f MB", n/(1024.0*1024)); else -> String.format(Locale.getDefault(), "%.2f GB", n/(1024.0*1024*1024)) }

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class, androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun NegativeMusicApp() {
    val ctx = LocalContext.current
    val prefs = remember { ctx.getSharedPreferences("negative_music", Context.MODE_PRIVATE) }
    val scope = rememberCoroutineScope()
    var songs by remember { mutableStateOf(emptyList<Song>()) }
    var loading by remember { mutableStateOf(true) }
    var page by remember { mutableStateOf("Inicio") }
    var playlistOrigin by remember { mutableStateOf("Inicio") }
    var lyricsExpanded by remember { mutableStateOf(false) }
    var lyricsText by remember { mutableStateOf("") }
    var manualQueueUris by remember { mutableStateOf<Set<String>>(emptySet()) }
    var libraryTab by remember { mutableStateOf("Playlists") }
    var playlistView by remember { mutableStateOf(prefs.getString("playlist_view", "list") ?: "list") }
    var settingsSection by remember { mutableStateOf<String?>(null) }
    var search by remember { mutableStateOf("") }
    var theme by remember { mutableStateOf(prefs.getString("theme", "dark") ?: "dark") }
    var playlists by remember { mutableStateOf(readPlaylists(prefs)) }
    var favorites by remember { mutableStateOf(prefs.getStringSet("favorites", emptySet())?.toSet() ?: emptySet()) }
    var controller by remember { mutableStateOf<MediaController?>(null) }
    var now by remember { mutableStateOf<Song?>(null) }
    var playing by remember { mutableStateOf(false) }
    var position by remember { mutableLongStateOf(0L) }
    var duration by remember { mutableLongStateOf(0L) }
    var individualShuffleMode by remember { mutableIntStateOf(0) } // 0 apagado, 1 normal, 2 mágico
    var globalShuffleMode by remember { mutableIntStateOf(0) }
    var queueIsGlobal by remember { mutableStateOf(false) }
    var queueSourceUris by remember { mutableStateOf(emptyList<String>()) }
    var queueScopeUris by remember { mutableStateOf(emptySet<String>()) }
    var magicShuffleAnalysisBusy by remember { mutableStateOf(false) }
    var repeat by remember { mutableIntStateOf(Player.REPEAT_MODE_OFF) }
    var toast by remember { mutableStateOf("") }
    var createDialog by remember { mutableStateOf(false) }
    var showAddSongsDialog by remember { mutableStateOf(false) }
    var selectedSongUris by remember { mutableStateOf<Set<String>>(emptySet()) }
    var addSongsSearch by remember { mutableStateOf("") }
    var addSongsSource by remember { mutableStateOf("Selecciona") }
    var editTarget by remember { mutableStateOf<Playlist?>(null) }
    var menuSong by remember { mutableStateOf<Song?>(null) }
    var metadataSong by remember { mutableStateOf<Song?>(null) }
    var metadataTitle by remember { mutableStateOf("") }
    var metadataArtist by remember { mutableStateOf("") }
    var metadataCover by remember { mutableStateOf("") }
    var metadataCoverLoading by remember { mutableStateOf(false) }
    var addSong by remember { mutableStateOf<Song?>(null) }
    var playlistPickerSong by remember { mutableStateOf<Song?>(null) }
    var playlistDeleteTarget by remember { mutableStateOf<Playlist?>(null) }
    var showQueue by remember { mutableStateOf(false) }
    var queueRevision by remember { mutableIntStateOf(0) }
    var showPlayer by remember { mutableStateOf(false) }
    var showTimer by remember { mutableStateOf(false) }
    var seekFeedback by remember { mutableIntStateOf(0) }
    var seekFeedbackSide by remember { mutableIntStateOf(0) }
    var seekRippleKey by remember { mutableIntStateOf(0) }
    var playerDrag by remember { mutableFloatStateOf(0f) }
    var playerDismissing by remember { mutableStateOf(false) }
    var playlistMenuOpen by remember { mutableStateOf(false) }
    var lyricsEditing by remember { mutableStateOf(false) }
    val toastOffset = remember { Animatable(0f) }
    var toastDragging by remember { mutableStateOf(false) }
    var timerMins by remember { mutableIntStateOf(30) }
    var deadline by remember { mutableLongStateOf(0L) }
    var crossfade by remember { mutableFloatStateOf(prefs.getInt("crossfade", 0).toFloat()) }
    var mono by remember { mutableStateOf(prefs.getBoolean("mono", false)) }
    var normalize by remember { mutableStateOf(prefs.getBoolean("normalize", false)) }
    var volume by remember { mutableStateOf(prefs.getString("volume", "Normal") ?: "Normal") }
    var eqOn by remember { mutableStateOf(prefs.getBoolean("eq", false)) }
    var eqBands by remember { mutableStateOf((0..4).map { prefs.getInt("eqBand$it", 0).toFloat() }) }
    var clearDataDialog by remember { mutableStateOf(false) }
    var clearingData by remember { mutableStateOf(false) }
    var outputDialog by remember { mutableStateOf(false) }
    var outputNames by remember { mutableStateOf(emptyList<String>()) }
    var appBytes by remember { mutableLongStateOf(0L) }
    var cacheBytes by remember { mutableLongStateOf(0L) }
    var storageRefreshKey by remember { mutableIntStateOf(0) }
    val dark = when (theme) { "light" -> false; "system" -> isSystemInDarkTheme(); else -> true }
    val bg = if (dark) Dark else LunoraColors.backgroundLight
    val fg = if (dark) Color.White else LunoraColors.textPrimaryLight
    val surface = if (dark) Panel else Color.White
    val secondary = if (dark) Gray else LunoraColors.textSecondaryLight
    val activity = remember(ctx) { ctx.findActivity() }

    SideEffect {
        activity?.window?.let { window ->
            window.navigationBarColor = surface.toArgb()
            WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightNavigationBars = !dark
            if (Build.VERSION.SDK_INT >= 29) {
                window.isNavigationBarContrastEnforced = false
            }
        }
    }

    fun configuredOutputVolume(): Float = when (volume) { "Bajo" -> 0.55f; "Alto" -> 1f; else -> 0.8f }

    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        scope.launch { if (ok) songs = withContext(Dispatchers.IO) { scanMusic(ctx) }; loading = false }
    }
    DisposableEffect(ctx) {
        val future: ListenableFuture<MediaController> = MediaController.Builder(ctx, SessionToken(ctx, ComponentName(ctx, MusicPlaybackService::class.java))).buildAsync()
        future.addListener({ try { val connected = future.get(); connected.volume = configuredOutputVolume(); playing = connected.isPlaying; repeat = connected.repeatMode; controller = connected } catch (_: ExecutionException) { toast = "No se pudo iniciar el reproductor." } catch (_: Exception) { toast = "Error al conectar el reproductor." } }, ContextCompat.getMainExecutor(ctx))
        onDispose { MediaController.releaseFuture(future); controller = null }
    }
    LaunchedEffect(page, settingsSection, storageRefreshKey) {
        if (page == "Ajustes" && settingsSection == "Almacenamiento") {
            val sizes = withContext(Dispatchers.IO) {
                fun sizeOf(root: File): Long = root.walkTopDown().filter { it.isFile }.sumOf { it.length() }
                sizeOf(ctx.filesDir) to sizeOf(ctx.cacheDir)
            }
            appBytes = sizes.first
            cacheBytes = sizes.second
        }
    }
    LaunchedEffect(Unit) {
        if (ContextCompat.checkSelfPermission(ctx, audioPermission()) == PackageManager.PERMISSION_GRANTED) {
            songs = withContext(Dispatchers.IO) { scanMusic(ctx) }; loading = false
        } else permission.launch(audioPermission())
    }
    DisposableEffect(controller, songs) {
        val p = controller ?: return@DisposableEffect onDispose {}
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) { playing = isPlaying }
            override fun onTimelineChanged(timeline: androidx.media3.common.Timeline, reason: Int) {
                queueRevision++
            }
            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                now = songs.firstOrNull { it.uri == mediaItem?.localConfiguration?.uri?.toString() }
                position = 0L; duration = p.duration.coerceAtLeast(0)
            }
            override fun onRepeatModeChanged(repeatModeValue: Int) { repeat = repeatModeValue }
        }
        p.addListener(listener)
        playing = p.isPlaying
        repeat = p.repeatMode
        now = songs.firstOrNull { it.uri == p.currentMediaItem?.localConfiguration?.uri?.toString() }
        onDispose { p.removeListener(listener) }
    }
    LaunchedEffect(controller) {
        while (true) {
            controller?.let { p ->
                position = p.currentPosition.coerceAtLeast(0); duration = p.duration.coerceAtLeast(0)
                now = songs.firstOrNull { it.uri == p.currentMediaItem?.localConfiguration?.uri?.toString() } ?: now
            }
            if (deadline > 0L && System.currentTimeMillis() >= deadline && playing) { controller?.pause(); deadline = 0L; toast = "Temporizador: reproducción detenida." }
            delay(500)
        }
    }
    fun saveLists(value: List<Playlist>) {
        playlists = value
        prefs.edit().putString("playlists", JSONArray().apply { value.forEach { p -> put(JSONObject().put("id",p.id).put("name",p.name).put("description",p.description).put("cover",p.cover).put("songs",JSONArray(p.songs))) } }.toString()).apply()
    }
    fun saveFavorites(value: Set<String>) { favorites = value; prefs.edit().putStringSet("favorites", value).apply() }
    fun songTitle(s: Song) = prefs.getString("song_title_${s.uri}", null) ?: s.title
    fun songArtist(s: Song) = prefs.getString("song_artist_${s.uri}", null) ?: s.artist
    fun songCover(s: Song) = prefs.getString("song_cover_${s.uri}", null) ?: ""
    fun displaySong(s: Song) = s.copy(title = songTitle(s), artist = songArtist(s))
    fun item(s: Song): MediaItem {
        val title = songTitle(s).ifBlank { s.title }.ifBlank { "Canción desconocida" }
        val artist = songArtist(s).ifBlank { s.artist }.ifBlank { "Artista desconocido" }
        val artwork = songCover(s).takeIf { it.isNotBlank() }?.let { cover ->
            when {
                cover.startsWith("content://") || cover.startsWith("file://") ||
                    cover.startsWith("http://") || cover.startsWith("https://") -> Uri.parse(cover)
                cover.startsWith("/") -> Uri.fromFile(File(cover))
                else -> null
            }
        }
        val metadata = MediaMetadata.Builder()
            .setTitle(title)
            .setDisplayTitle(title)
            .setArtist(artist)
            .setAlbumTitle(s.album)
            .setDurationMs(s.duration.takeIf { it > 0L })
            .setMediaType(MediaMetadata.MEDIA_TYPE_MUSIC)
            .apply { artwork?.let(::setArtworkUri) }
            .build()

        return MediaItem.Builder()
            .setMediaId(s.uri)
            .setUri(Uri.parse(s.uri))
            .setMediaMetadata(metadata)
            .build()
    }

    LaunchedEffect(playlists) {
        val snapshot = playlists
        val migrated = withContext(Dispatchers.IO) {
            snapshot.map { playlist ->
                if (playlist.cover.startsWith("content://")) {
                    val localCover = copyPlaylistCover(ctx, Uri.parse(playlist.cover))
                    if (localCover != null) playlist.copy(cover = localCover) else playlist
                } else playlist
            }
        }
        if (migrated != snapshot) saveLists(migrated)
    }
    fun play(list: List<Song>, start: Song? = null, global: Boolean = false) {
        val p = controller
        val uniqueSongs = list.distinctBy { it.uri }
        if (uniqueSongs.isEmpty()) { toast = "No hay canciones para reproducir."; return }
        if (p == null) { toast = "El reproductor se está iniciando."; return }

        if (global) individualShuffleMode = 0 else globalShuffleMode = 0
        queueIsGlobal = global
        val allowedUris = uniqueSongs.map { it.uri }.toSet()
        val chosen = start?.takeIf { it.uri in allowedUris } ?: uniqueSongs.first()
        val chosenIndex = uniqueSongs.indexOfFirst { it.uri == chosen.uri }.coerceAtLeast(0)
        val mode = if (global) globalShuffleMode else individualShuffleMode
        val manuallyQueued = (0 until p.mediaItemCount)
            .map { p.getMediaItemAt(it).mediaId }
            .filter { it in manualQueueUris && it != chosen.uri && it in allowedUris }
            .distinct()
            .mapNotNull { uri -> uniqueSongs.firstOrNull { it.uri == uri } }
        val queuedUris = manuallyQueued.map { it.uri }.toSet()
        val candidates = if (mode > 0) {
            uniqueSongs.filter { it.uri != chosen.uri && it.uri !in queuedUris }
        } else {
            uniqueSongs.drop(chosenIndex + 1).filter { it.uri != chosen.uri && it.uri !in queuedUris }
        }
        val rest = (manuallyQueued + candidates).distinctBy { it.uri }
        val orderedRest = if (mode > 0) (manuallyQueued + candidates.shuffled()).distinctBy { it.uri } else rest
        queueSourceUris = (listOf(chosen) + rest).map { it.uri }
        queueScopeUris = queueSourceUris.toSet()
        val ordered = listOf(chosen) + orderedRest
        p.setMediaItems(ordered.map(::item), 0, 0L)
        p.shuffleModeEnabled = false
        manualQueueUris = queuedUris
        p.repeatMode = repeat
        p.prepare()
        p.play()
        now = chosen
    }
    fun favorite(s: Song) = saveFavorites(if (s.uri in favorites) favorites - s.uri else favorites + s.uri)
    fun queue(s: Song) {
        val p = controller
        val activeMode = if (queueIsGlobal) globalShuffleMode else individualShuffleMode
        if (p == null) {
            toast = "El reproductor se está iniciando."
        } else if (p.mediaItemCount == 0) {
            play(listOf(s))
        } else if (activeMode > 0 && s.uri !in queueScopeUris) {
            toast = "El aleatorio activo solo admite canciones de la lista seleccionada."
        } else {
            var insertAt = (p.currentMediaItemIndex + 1).coerceIn(0, p.mediaItemCount)
            while (insertAt < p.mediaItemCount && p.getMediaItemAt(insertAt).mediaId in manualQueueUris) insertAt++
            p.addMediaItem(insertAt, item(s))
            manualQueueUris = manualQueueUris + s.uri
            toast = "Añadida a la fila."
        }
    }
    val selectedPlaylist = playlists.firstOrNull { page == "playlist:" + it.id }
    LaunchedEffect(now?.uri) { lyricsText = now?.uri?.let { prefs.getString("lyrics_$it", "") } ?: ""; lyricsExpanded=false; lyricsEditing=false }
    LaunchedEffect(toast) { if (toast.isNotBlank()) { toastOffset.snapTo(0f); delay(5000); if (toast.isNotBlank()) toast = "" } }
    val visibleSongs = when {
        page == "Favoritos" -> songs.filter { it.uri in favorites }
        page == "Mi música" -> songs
        page.startsWith("playlist:") -> (selectedPlaylist?.songs ?: emptyList()).mapNotNull { uri -> songs.firstOrNull { it.uri == uri } }
        page == "Buscar" -> songs.filter { song -> val title = songTitle(song); val artist = songArtist(song); title.contains(search, true) || artist.contains(search, true) || song.album.contains(search, true) }
        else -> songs
    }.map(::displaySong)

    fun applyShuffleModeToScope(scopeSongs: List<Song>, mode: Int, global: Boolean) {
        val p = controller
        val uniqueSongs = scopeSongs.distinctBy { it.uri }
        if (uniqueSongs.isEmpty()) { toast = "No hay canciones para mezclar."; return }
        if (p == null) { toast = "El reproductor se está iniciando."; return }

        if (global) {
            globalShuffleMode = mode
            individualShuffleMode = 0
        } else {
            individualShuffleMode = mode
            globalShuffleMode = 0
        }
        queueIsGlobal = global

        val currentId = p.currentMediaItem?.mediaId
        val chosen = uniqueSongs.firstOrNull { it.uri == currentId }
            ?: now?.let { current -> uniqueSongs.firstOrNull { it.uri == current.uri } }
            ?: if (mode > 0) uniqueSongs.random() else uniqueSongs.first()
        val chosenIndex = uniqueSongs.indexOfFirst { it.uri == chosen.uri }.coerceAtLeast(0)
        val positionMs = if (currentId == chosen.uri) p.currentPosition else 0L
        val sourceRest = if (mode > 0) {
            uniqueSongs.filter { it.uri != chosen.uri }
        } else {
            uniqueSongs.drop(chosenIndex + 1).filter { it.uri != chosen.uri }
        }
        val queueRest = if (mode > 0) sourceRest.shuffled() else sourceRest
        queueSourceUris = (listOf(chosen) + sourceRest).map { it.uri }
        queueScopeUris = queueSourceUris.toSet()
        manualQueueUris = emptySet()
        p.setMediaItems((listOf(chosen) + queueRest).map(::item), 0, positionMs)
        p.shuffleModeEnabled = false
        p.repeatMode = repeat
        p.prepare()
        p.play()
        now = chosen
        toast = when {
            global && mode == 1 -> "Aleatorio global activado."
            global && mode == 2 -> "Aleatorio global mágico activado."
            !global && mode == 1 -> "Aleatorio activado para esta lista."
            !global && mode == 2 -> "Aleatorio mágico activado para esta lista."
            else -> "Aleatorio desactivado."
        }
    }

    fun toggleIndividualShuffle(scopeSongs: List<Song>) {
        val next = (individualShuffleMode + 1) % 3
        applyShuffleModeToScope(scopeSongs, next, global = false)
    }

    fun toggleGlobalShuffle() {
        if (songs.isEmpty()) { toast = "No hay canciones en la biblioteca."; return }
        val next = (globalShuffleMode + 1) % 3
        applyShuffleModeToScope(songs, next, global = true)
    }

    suspend fun reorderMagicQueue() {
        val p = controller ?: return
        val mode = if (queueIsGlobal) globalShuffleMode else individualShuffleMode
        if (mode != 2) return
        val current = p.currentMediaItem ?: return
        val currentIndex = p.currentMediaItemIndex
        if (currentIndex < 0 || current.mediaId !in queueScopeUris) return
        val currentSong = songs.firstOrNull { it.uri == current.mediaId } ?: return
        var nextIndex = currentIndex + 1
        while (nextIndex < p.mediaItemCount && p.getMediaItemAt(nextIndex).mediaId in manualQueueUris) nextIndex++
        val candidateIndices = (nextIndex until minOf(p.mediaItemCount, nextIndex + 8))
            .filter { p.getMediaItemAt(it).mediaId in queueScopeUris && p.getMediaItemAt(it).mediaId !in manualQueueUris }
        if (candidateIndices.isEmpty()) return

        magicShuffleAnalysisBusy = true
        try {
            val reference = SmartShuffle.signatureFor(ctx, prefs, currentSong) ?: return
            var bestIndex = -1
            var bestCost = Double.POSITIVE_INFINITY
            for (index in candidateIndices) {
                val mediaId = p.getMediaItemAt(index).mediaId
                val candidate = songs.firstOrNull { it.uri == mediaId } ?: continue
                val signature = SmartShuffle.signatureFor(ctx, prefs, candidate) ?: continue
                val cost = SmartShuffle.compatibilityCost(reference, signature)
                if (cost.isFinite() && cost < bestCost) {
                    bestCost = cost
                    bestIndex = index
                }
            }
            val activeMode = if (queueIsGlobal) globalShuffleMode else individualShuffleMode
            if (bestIndex > nextIndex &&
                p.currentMediaItem?.mediaId == current.mediaId &&
                activeMode == 2 &&
                current.mediaId in queueScopeUris
            ) {
                p.moveMediaItem(bestIndex, nextIndex)
            }
        } finally {
            magicShuffleAnalysisBusy = false
        }
    }

    LaunchedEffect(now?.uri, queueIsGlobal, globalShuffleMode, individualShuffleMode) {
        val activeMode = if (queueIsGlobal) globalShuffleMode else individualShuffleMode
        if (activeMode == 2) {
            delay(100)
            reorderMagicQueue()
        }
    }

    BackHandler {
        when {
            clearDataDialog -> { if (!clearingData) clearDataDialog = false }
            outputDialog -> outputDialog = false
            playlistDeleteTarget != null -> playlistDeleteTarget = null
            playlistPickerSong != null -> playlistPickerSong = null
            metadataSong != null -> { if (!metadataCoverLoading) metadataSong = null }
            menuSong != null -> menuSong = null
            showQueue -> showQueue = false
            showAddSongsDialog -> showAddSongsDialog = false
            createDialog -> { createDialog = false; addSong = null }
            editTarget != null -> editTarget = null
            showTimer -> showTimer = false
            showPlayer -> { showPlayer = false; playerDrag = 0f; playerDismissing = false }
            settingsSection != null -> settingsSection = null
            page.startsWith("playlist:") -> page = playlistOrigin
            page == "Mi música" || page == "Favoritos" -> page = "Biblioteca"
            page == "Buscar" || page == "Biblioteca" || page == "Ajustes" -> { page = "Inicio"; settingsSection = null }
            else -> { page = "Inicio"; search = "" }
        }
    }
    MaterialTheme(colorScheme = if (dark) darkColorScheme(primary=AccentPurple, secondary=AccentSky, background=bg, surface=surface) else lightColorScheme(primary=AccentPurple, onPrimary=Color.White, secondary=AccentSky, onSecondary=Color(0xFF173344), secondaryContainer=LunoraColors.secondaryContainerLight, onSecondaryContainer=LunoraColors.onSecondaryContainerLight, background=bg, onBackground=LunoraColors.textPrimaryLight, surface=surface, onSurface=LunoraColors.textPrimaryLight, surfaceVariant=LunoraColors.surfaceVariantLight, onSurfaceVariant=LunoraColors.textSecondaryLight, outline=LunoraColors.outlineLight, outlineVariant=LunoraColors.outlineVariantLight), typography = if (Locale.getDefault().language == "ja") ZenMaruGothicTypography else QuicksandTypography) {
        Column(Modifier.fillMaxSize().background(bg).statusBarsPadding()) {
            if (!page.startsWith("playlist:")) Row(Modifier.fillMaxWidth().padding(horizontal=18.dp, vertical=12.dp), verticalAlignment=Alignment.CenterVertically) {
                Image(
                    painter = painterResource(R.drawable.lunora_menu_title),
                    contentDescription = "Lunora",
                    modifier = Modifier.height(43.dp).widthIn(max = 250.dp),
                    contentScale = androidx.compose.ui.layout.ContentScale.Fit
                )
            }
            Box(Modifier.weight(1f).fillMaxWidth()) {
            when {
                page == "Ajustes" -> SettingsPage(theme, settingsSection, { settingsSection = it }, { theme=it; prefs.edit().putString("theme",it).apply() }, crossfade, { crossfade=it; prefs.edit().putInt("crossfade",it.toInt()).apply() }, mono, { mono=it; prefs.edit().putBoolean("mono",it).apply(); PlaybackAudioEffects.setMonoEnabled(it) }, normalize, { normalize=it; prefs.edit().putBoolean("normalize",it).apply(); PlaybackAudioEffects.setNormalizationEnabled(it); controller?.volume=configuredOutputVolume() }, volume, { volume=it; prefs.edit().putString("volume",it).apply(); controller?.volume=configuredOutputVolume() }, eqOn, { eqOn=it; prefs.edit().putBoolean("eq",it).apply(); PlaybackAudioEffects.setEnabled(it) }, eqBands, { index,value -> val snapped=value.roundToInt().toFloat(); val updated=eqBands.toMutableList(); updated[index]=snapped; eqBands=updated; prefs.edit().putInt("eqBand$index",snapped.toInt()).apply(); PlaybackAudioEffects.applyBands(updated.map{it.toInt()}) }, songs.size, songs.sumOf{it.size}, appBytes, cacheBytes, storageRefreshKey, { scope.launch { withContext(Dispatchers.IO) { ctx.cacheDir.deleteRecursively(); ctx.cacheDir.mkdirs() }; storageRefreshKey++; toast="Caché limpiada." } }, { clearDataDialog=true })
                page == "Buscar" -> Column(Modifier.fillMaxSize()) {
                    Column(Modifier.fillMaxWidth().padding(horizontal=20.dp, vertical=12.dp), verticalArrangement=Arrangement.spacedBy(5.dp)) {
                        Text("Buscar música", color=fg, fontSize=28.sp, fontWeight=FontWeight.ExtraBold)
                        Text("Encuentra algo para escuchar", color=secondary, fontSize=13.sp)
                    }
                    OutlinedTextField(
                        value=search,
                        onValueChange={search=it},
                        modifier=Modifier.fillMaxWidth().padding(horizontal=16.dp, vertical=8.dp),
                        placeholder={Text("Canción, artista o álbum")},
                        leadingIcon={Icon(Icons.Default.Search,null,tint=AccentPurple)},
                        trailingIcon={if(search.isNotBlank()) IconButton(onClick={search=""}){Icon(Icons.Default.Close,"Limpiar búsqueda")} else null},
                        singleLine=true,
                        shape=RoundedCornerShape(18.dp),
                        colors=OutlinedTextFieldDefaults.colors(
                            focusedTextColor=fg, unfocusedTextColor=fg,
                            focusedContainerColor=(if (dark) LunoraColors.surfaceAccentDark else LunoraColors.surfaceAccentLight),
                            unfocusedContainerColor=(if (dark) LunoraColors.surfaceAccentDark else LunoraColors.surfaceAccentLight),
                            focusedBorderColor=AccentPurple, unfocusedBorderColor=Color.Transparent,
                            cursorColor=AccentPurple
                        )
                    )
                    Row(Modifier.fillMaxWidth().padding(horizontal=20.dp, vertical=7.dp),verticalAlignment=Alignment.CenterVertically) {
                        Text(if(search.isBlank()) "Tu colección" else "Resultados",color=fg,fontWeight=FontWeight.Bold,fontSize=15.sp)
                        Spacer(Modifier.weight(1f))
                        Text("${visibleSongs.size} canciones",color=secondary,fontSize=12.sp)
                    }
                    SongRows(visibleSongs,favorites,fg,secondary,now?.uri,dark,{songCover(it)},{play(visibleSongs,it);showPlayer=true},{menuSong=it},{favorite(it)},{queue(it)}, Modifier.weight(1f))
                }
                page == "Biblioteca" -> Column(Modifier.fillMaxSize()) {
                    Row(Modifier.fillMaxWidth().padding(horizontal=20.dp,vertical=14.dp),verticalAlignment=Alignment.CenterVertically) {
                        Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(4.dp)){
                            Text("Tu biblioteca",color=fg,fontSize=28.sp,fontWeight=FontWeight.ExtraBold)
                            Text("${playlists.size} playlists · ${favorites.size} favoritas",color=secondary,fontSize=13.sp)
                        }
                        IconButton(onClick={val next=if(playlistView=="list") "gallery" else "list";playlistView=next;prefs.edit().putString("playlist_view",next).apply()},modifier=Modifier.size(44.dp).clip(CircleShape).background((if (dark) LunoraColors.surfaceAccentDark else LunoraColors.surfaceAccentLight))) {
                            Icon(if(playlistView=="list") Icons.Default.GridView else Icons.Default.ViewList, if(playlistView=="list") "Ver en galería" else "Ver en lista", tint=AccentPurple)
                        }
                        Spacer(Modifier.width(8.dp))
                        IconButton(onClick={playlistOrigin=page;createDialog=true},modifier=Modifier.size(44.dp).clip(CircleShape).background((if (dark) LunoraColors.surfaceAccentDark else LunoraColors.surfaceAccentLight))) {
                            Icon(Icons.Default.Add,"Crear playlist",tint=AccentPurple)
                        }
                    }
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal=14.dp,vertical=4.dp),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                        listOf("Playlists","Favoritos").forEach { tab -> FilterChip(selected=libraryTab==tab,onClick={libraryTab=tab},label={Text(tab)},colors=FilterChipDefaults.filterChipColors(selectedContainerColor=AccentPurple.copy(alpha=.2f),selectedLabelColor=if(dark) Color.White else AccentPurple)) }
                    }
                    LazyColumn(Modifier.weight(1f).fillMaxWidth(),contentPadding=PaddingValues(bottom=16.dp)) {
                        if(libraryTab=="Playlists") {
                            item { HomeRow("Mi música","${songs.size} canciones detectadas",Icons.Default.LibraryMusic,fg,secondary,dark=dark){page="Mi música"} }
                            if(playlists.isEmpty()) {
                                item { Text("Tus playlists aparecerán aquí cuando crees una.",Modifier.padding(22.dp),color=secondary) }
                            } else if(playlistView=="list") {
                                items(playlists,key={it.id}) { p -> HomeRow(p.name,"${p.songs.size} canciones",Icons.Default.QueueMusic,fg,secondary,p.cover,dark){playlistOrigin=page;page="playlist:"+p.id} }
                            } else {
                                items(playlists.chunked(2)) { rowPlaylists ->
                                    Row(Modifier.fillMaxWidth().padding(horizontal=14.dp,vertical=8.dp),horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                                        rowPlaylists.forEach { p ->
                                            PlaylistGalleryCard(p,Modifier.weight(1f),fg,secondary,dark) { playlistOrigin=page;page="playlist:"+p.id }
                                        }
                                        if(rowPlaylists.size==1) Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        } else {
                            item { Text("Tus canciones favoritas",Modifier.padding(start=20.dp,top=12.dp,bottom=6.dp),color=secondary,fontSize=13.sp) }
                            items(songs.filter{it.uri in favorites}.map(::displaySong),key={it.uri}) { song -> Row(Modifier.fillMaxWidth().clickable{play(songs.filter{it.uri in favorites},song);showPlayer=true}.padding(horizontal=18.dp,vertical=8.dp),verticalAlignment=Alignment.CenterVertically){if(songCover(song).isNotBlank()) PlaylistCoverImage(songCover(song),Modifier.size(46.dp).clip(RoundedCornerShape(8.dp)),"Carátula de ${song.title}",(if (dark) LunoraColors.surfaceAccentDark else LunoraColors.surfaceAccentLight),24.dp) else Box(Modifier.size(46.dp).clip(RoundedCornerShape(8.dp)).background((if (dark) LunoraColors.surfaceAccentDark else LunoraColors.surfaceAccentLight)),contentAlignment=Alignment.Center){Icon(Icons.Default.MusicNote,null,tint=AccentPurple)};Spacer(Modifier.width(12.dp));Column(Modifier.weight(1f)){Text(song.title,color=fg,maxLines=1);Text(song.artist,color=secondary,fontSize=12.sp,maxLines=1)};IconButton(onClick={menuSong=song}){Icon(Icons.Default.MoreVert,null,tint=secondary)}} }
                        }
                    }
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal=12.dp, vertical=4.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { toggleGlobalShuffle() }
                            .padding(horizontal=8.dp, vertical=7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ShuffleModeGlyph(globalShuffleMode, if (globalShuffleMode > 0) AccentPurple else secondary, 30.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                if (globalShuffleMode == 2) "Aleatorio global mágico" else "Aleatorio global",
                                color = fg, fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                when (globalShuffleMode) {
                                    1 -> "Toda tu biblioteca en orden aleatorio"
                                    2 -> "Prioriza BPM y tonalidad de toda la biblioteca"
                                    else -> "Reproduce cualquier canción de tu biblioteca"
                                },
                                color = secondary, fontSize = 12.sp
                            )
                        }
                    }
                }
                page == "Mi música" -> Column(Modifier.fillMaxSize()) {
                    Row(Modifier.fillMaxWidth().padding(horizontal=18.dp,vertical=12.dp),verticalAlignment=Alignment.CenterVertically) {
                        IconButton(onClick={page="Biblioteca"},modifier=Modifier.size(42.dp).clip(CircleShape).background((if (dark) LunoraColors.surfaceAccentDark else LunoraColors.surfaceAccentLight))){Icon(Icons.Default.ArrowBack,"Volver",tint=fg)}
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(3.dp)){
                            Text("Mi música",color=fg,fontSize=27.sp,fontWeight=FontWeight.ExtraBold)
                            Text("${songs.size} canciones detectadas en este dispositivo",color=secondary,fontSize=12.sp)
                        }
                        IconButton(onClick={scope.launch { loading=true; songs=withContext(Dispatchers.IO){scanMusic(ctx)}; loading=false }},modifier=Modifier.size(42.dp).clip(CircleShape).background((if (dark) LunoraColors.surfaceAccentDark else LunoraColors.surfaceAccentLight))){Icon(Icons.Default.Refresh,"Actualizar biblioteca",tint=AccentPurple)}
                    }
                    SongRows(songs.map(::displaySong),favorites,fg,secondary,now?.uri,dark,{songCover(it)},{play(songs,it);showPlayer=true},{menuSong=it},{favorite(it)},{queue(it)},Modifier.weight(1f))
                }
                page.startsWith("playlist:") -> LazyColumn(Modifier.fillMaxSize(),contentPadding=PaddingValues(bottom=14.dp)) {
                    item {
                      Column(Modifier.fillMaxWidth()) {
                        Row(Modifier.fillMaxWidth().padding(start=14.dp,end=14.dp,top=8.dp),verticalAlignment=Alignment.CenterVertically){
                            IconButton(onClick={page=playlistOrigin}){Icon(Icons.Default.ArrowBack,"Volver",tint=fg)}
                            Spacer(Modifier.weight(1f))
                        }
                        Column {
                            Box(Modifier.fillMaxWidth().padding(horizontal=22.dp,vertical=5.dp),contentAlignment=Alignment.Center){
                                if(selectedPlaylist?.cover?.isNotBlank()==true) PlaylistCoverImage(selectedPlaylist!!.cover,Modifier.fillMaxWidth(.68f).aspectRatio(1f).clip(RoundedCornerShape(18.dp)),"Portada de playlist",LunoraColors.artworkPlaceholderDark,70.dp)
                                else Box(Modifier.fillMaxWidth(.68f).aspectRatio(1f).clip(RoundedCornerShape(18.dp)).background(Brush.linearGradient(listOf(LunoraColors.artworkGradientStart,LunoraColors.artworkGradientEnd))),contentAlignment=Alignment.Center){Icon(Icons.Default.QueueMusic,null,tint=AccentLavender,modifier=Modifier.size(70.dp))}
                            }
                            Text(selectedPlaylist?.name ?: "Playlist",Modifier.padding(start=22.dp,end=20.dp,top=6.dp,bottom=4.dp),color=fg,fontSize=27.sp,fontWeight=FontWeight.ExtraBold)
                            Text(selectedPlaylist?.description.orEmpty(),Modifier.padding(horizontal=22.dp),color=secondary,maxLines=2,overflow=TextOverflow.Ellipsis)
                            val playlistDuration = visibleSongs.sumOf { it.duration }
                            Text("${visibleSongs.size} canciones · ${time(playlistDuration)}",Modifier.padding(start=22.dp,end=22.dp,top=4.dp),color=secondary,fontSize=12.sp)
                             Row(Modifier.fillMaxWidth().padding(horizontal=14.dp,vertical=10.dp),horizontalArrangement=Arrangement.spacedBy(8.dp),verticalAlignment=Alignment.CenterVertically){
                                 Box {
                                     ThemedIconButton(dark,Icons.Default.MoreVert,"Opciones de playlist",if(playlistMenuOpen) AccentPurple else if(dark)AccentPurple else fg){playlistMenuOpen=true}
                                     DropdownMenu(expanded=playlistMenuOpen,onDismissRequest={playlistMenuOpen=false}){
                                         DropdownMenuItem(text={Text("Editar playlist")},leadingIcon={Icon(Icons.Default.Edit,null,tint=AccentPurple)},onClick={playlistMenuOpen=false;editTarget=selectedPlaylist})
                                         DropdownMenuItem(text={Text("Eliminar playlist")},leadingIcon={Icon(Icons.Default.Delete,null,tint=AccentPurple)},onClick={playlistMenuOpen=false;playlistDeleteTarget=selectedPlaylist})
                                     }
                                 }
                                 IconButton(onClick={toggleIndividualShuffle(visibleSongs)}) { ShuffleModeGlyph(individualShuffleMode,if(individualShuffleMode>0 && !queueIsGlobal)AccentPurple else secondary,27.dp) }
                                 ThemedIconButton(dark,Icons.Default.Add,"Añadir canción",if(dark)AccentPurple else fg){selectedSongUris=emptySet();addSongsSearch="";addSongsSource="";showAddSongsDialog=true}
                                 Spacer(Modifier.weight(1f))
                                 FilledIconButton(onClick={if(visibleSongs.isNotEmpty()){play(visibleSongs);showPlayer=true}else toast="Esta playlist aún no tiene canciones."},modifier=Modifier.size(46.dp),colors=IconButtonDefaults.filledIconButtonColors(containerColor=AccentPurple,contentColor=Color.White)){Icon(Icons.Default.PlayArrow,"Reproducir")}
                             }
                            }
                        }
                      }
                    if(visibleSongs.isEmpty()) item { Box(Modifier.fillMaxWidth().padding(28.dp),contentAlignment=Alignment.Center){Text("Todavía no hay canciones aquí.",color=secondary)} }
                     items(visibleSongs,key={it.uri}) { s ->
                         SwipeQueueContainer(s,{queue(s)}) {
                             Row(
                                 Modifier
                                         .fillMaxWidth()
                                     .combinedClickable(
                                         onClick = { play(visibleSongs,s); showPlayer=true },
                                         onLongClick = { menuSong=s }
                                     )
                                     .padding(horizontal=16.dp,vertical=7.dp),
                                 verticalAlignment=Alignment.CenterVertically
                             ){
                                 Box(
                                     Modifier.size(36.dp).pointerInput(s.uri, selectedPlaylist?.id) {
                                         var accumulated = 0f
                                         detectVerticalDragGestures(
                                             onVerticalDrag = { change, amount ->
                                                 change.consume()
                                                 accumulated += amount
                                                 val threshold = 56.dp.toPx()
                                                 if (kotlin.math.abs(accumulated) >= threshold) {
                                                     val direction = if (accumulated > 0f) 1 else -1
                                                     val pl = playlists.firstOrNull { it.id == selectedPlaylist?.id }
                                                     val oldIndex = pl?.songs?.indexOf(s.uri) ?: -1
                                                     val newIndex = oldIndex + direction
                                                     if (pl != null && oldIndex >= 0 && newIndex in pl.songs.indices) {
                                                         val moved = pl.songs.toMutableList()
                                                         val uri = moved.removeAt(oldIndex)
                                                         moved.add(newIndex, uri)
                                                         saveLists(playlists.map { if (it.id == pl.id) it.copy(songs = moved) else it })
                                                         accumulated -= direction * threshold
                                                     } else {
                                                         accumulated = 0f
                                                     }
                                                 }
                                             },
                                             onDragEnd = { accumulated = 0f },
                                             onDragCancel = { accumulated = 0f }
                                         )
                                     },
                                     contentAlignment = Alignment.Center
                                 ) {
                                     Icon(Icons.Default.DragHandle,"Arrastrar para cambiar de posición",tint=secondary,modifier=Modifier.size(25.dp))
                                 }
                                 Box(Modifier.size(50.dp).clip(RoundedCornerShape(8.dp)).background((if (dark) LunoraColors.surfaceAccentDark else LunoraColors.surfaceAccentLight)),contentAlignment=Alignment.Center){Icon(Icons.Default.Album,null,tint=AccentPurple,modifier=Modifier.size(28.dp))}
                                 Spacer(Modifier.width(11.dp));Column(Modifier.weight(1f)){Text(s.title,color=if(s.uri==now?.uri)AccentPurple else fg,fontWeight=FontWeight.SemiBold,maxLines=1,overflow=TextOverflow.Ellipsis);Text("${s.artist} · ${time(s.duration)}",color=secondary,fontSize=12.sp,maxLines=1,overflow=TextOverflow.Ellipsis)}
                                 if(s.uri in favorites)Icon(Icons.Default.Favorite,null,tint=AccentPurple,modifier=Modifier.size(16.dp))
                                 IconButton(onClick={menuSong=s}){Icon(Icons.Default.MoreVert,"Más opciones",tint=secondary)}
                             }
                         }
                     }
                     }
                 page == "Favoritos" -> Column(Modifier.fillMaxSize()) {
                    Column(Modifier.fillMaxWidth().padding(horizontal=20.dp,vertical=14.dp),verticalArrangement=Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(9.dp)) {
                            Icon(Icons.Default.Favorite,null,tint=AccentPink,modifier=Modifier.size(25.dp))
                            Text("Tus favoritos",color=fg,fontSize=27.sp,fontWeight=FontWeight.ExtraBold)
                        }
                        Text("${favorites.size} canciones que guardaste",color=secondary,fontSize=13.sp)
                    }
                    SongRows(visibleSongs,favorites,fg,secondary,now?.uri,dark,{songCover(it)},{play(songs.filter{it.uri in favorites},it);showPlayer=true},{menuSong=it},{favorite(it)},{queue(it)}, Modifier.weight(1f))
                 }
                else -> LazyColumn(Modifier.fillMaxSize(),contentPadding=PaddingValues(bottom=16.dp)) {
                    item {
                        Column(Modifier.fillMaxWidth().padding(horizontal=20.dp, vertical=14.dp),verticalArrangement=Arrangement.spacedBy(5.dp)) {
                            Text("Bienvenid@",color=fg,fontSize=29.sp,fontWeight=FontWeight.ExtraBold)
                            Text(if(loading) "Buscando música…" else "${songs.size} canciones disponibles en este dispositivo",color=secondary,fontSize=13.sp)
                        }
                    }
                    item {
                        Row(Modifier.fillMaxWidth().padding(horizontal=16.dp, vertical=6.dp),horizontalArrangement=Arrangement.spacedBy(9.dp)) {
                            HomeTile("Reproducir todo","Escucha tu colección",Icons.Default.PlayArrow,Modifier.weight(1f),AccentSky,dark,fg,secondary){play(songs)}
                            HomeTile(when(individualShuffleMode){1->"Aleatorio activo";2->"Aleatorio mágico";else->"Modo aleatorio"},"Descubre qué sigue",Icons.Default.Shuffle,Modifier.weight(1f),AccentPink,dark,fg,secondary){toggleIndividualShuffle(songs)}
                        }
                    }
                    item { SectionHeading("Tus playlists","${playlists.size} colecciones",fg,secondary) }
                    item { HomeRow("Crear playlist","Reúne canciones a tu manera",Icons.Default.Add,fg,secondary,dark=dark){playlistOrigin=page;createDialog=true} }
                    if(playlists.isEmpty()) {
                        item { EmptyCollectionHint("Tus playlists aparecerán aquí","Crea una playlist para organizar tus canciones",Icons.Default.QueueMusic,secondary) }
                    } else {
                        items(playlists,key={it.id}) { p -> HomeRow(p.name,"${p.songs.size} canciones",Icons.Default.QueueMusic,fg,secondary,p.cover,dark){playlistOrigin=page;page="playlist:"+p.id} }
                    }
                    item { SectionHeading("Tu biblioteca","Todo lo que necesitas para escuchar",fg,secondary) }
                    item { HomeRow("Buscar canciones","${songs.size} canciones en el dispositivo",Icons.Default.LibraryMusic,fg,secondary,dark=dark){page="Buscar"} }
                    item { HomeRow("Canciones favoritas","${favorites.size} canciones guardadas",Icons.Default.Favorite,fg,secondary,dark=dark){page="Favoritos"} }
                }
            }
            }
    if (toast.isNotBlank()) {
        Box(Modifier.fillMaxWidth().padding(horizontal=12.dp,vertical=4.dp).offset{IntOffset(toastOffset.value.roundToInt(),0)}.clip(RoundedCornerShape(14.dp)).background(Color.Transparent).pointerInput(toast){
            detectHorizontalDragGestures(
                onHorizontalDrag={change,amount->change.consume();toastDragging=true;scope.launch{toastOffset.snapTo(toastOffset.value+amount)}},
                onDragEnd={toastDragging=false;if(abs(toastOffset.value)>90f){val target=if(toastOffset.value>0f)900f else -900f;scope.launch{toastOffset.animateTo(target,tween(220));toast=""}}else scope.launch{toastOffset.animateTo(0f,tween(180))}},
                onDragCancel={toastDragging=false;scope.launch{toastOffset.animateTo(0f,tween(180))}}
            )
        }.padding(horizontal=16.dp,vertical=10.dp)
        ){Text(toast,color=if(dark)Color.White else LunoraColors.textPrimaryLight,fontSize=13.sp,maxLines=2,overflow=TextOverflow.Ellipsis)}
    }
            if (now != null) {
                Row(Modifier.fillMaxWidth().padding(horizontal=8.dp,vertical=5.dp).clip(RoundedCornerShape(16.dp)).background(if (dark) LunoraColors.surfaceAccentDark else LunoraColors.surfaceAccentLight).padding(horizontal=10.dp,vertical=8.dp),verticalAlignment=Alignment.CenterVertically) {
                    Row(Modifier.weight(1f).clip(RoundedCornerShape(8.dp)).clickable { showPlayer = true },verticalAlignment=Alignment.CenterVertically) {
                        if (songCover(now!!).isNotBlank()) PlaylistCoverImage(songCover(now!!),Modifier.size(38.dp).clip(RoundedCornerShape(8.dp)),"Carátula de ${songTitle(now!!)}",(if (dark) LunoraColors.surfaceAccentDark else LunoraColors.surfaceAccentLight),24.dp) else Icon(Icons.Default.Album,null,tint=AccentPurple,modifier=Modifier.size(38.dp))
                        Spacer(Modifier.width(9.dp))
                        Box(Modifier.weight(1f).clip(RoundedCornerShape(4.dp))){
                            Column(Modifier.fillMaxWidth()){
                            Text(
                                songTitle(now!!),
                                modifier = Modifier.fillMaxWidth().basicMarquee(iterations = Int.MAX_VALUE),
                                color = fg,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                softWrap = false
                            )
                            Text(songArtist(now!!),color=secondary,fontSize=11.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
                            }
                        }
                    }
                    IconButton(onClick={if(controller?.isPlaying==true)controller?.pause() else controller?.play()}){Icon(if(playing)Icons.Default.Pause else Icons.Default.PlayArrow,null,tint=AccentPurple)}
                    IconButton(onClick={outputNames=try { val am=ctx.getSystemService(Context.AUDIO_SERVICE) as android.media.AudioManager; am.getDevices(android.media.AudioManager.GET_DEVICES_OUTPUTS).map{it.productName.toString().trim()}.filter{it.isNotBlank()}.distinctBy{it.lowercase(Locale.ROOT)} } catch (_:Exception){emptyList()};outputDialog=true}){Icon(Icons.Default.Speaker,null,tint=AccentPurple)}
                }
                Slider(value=if(duration>0)(position.toFloat()/duration).coerceIn(0f,1f) else 0f,onValueChange={controller?.seekTo((it*duration).toLong())},modifier=Modifier.fillMaxWidth().height(14.dp),thumb={Box(Modifier.width(4.dp).height(16.dp).background(AccentPurple,RoundedCornerShape(2.dp)))},colors=SliderDefaults.colors(thumbColor=AccentPurple,activeTrackColor=AccentPurple))
                Row(Modifier.fillMaxWidth().padding(horizontal=16.dp),horizontalArrangement=Arrangement.SpaceBetween) { Text(time(position),color=secondary,fontSize=10.sp); Text(time(duration),color=secondary,fontSize=10.sp) }
            }
            NavigationBar(containerColor=surface,contentColor=fg) {
                listOf(Triple("Inicio",Icons.Default.Home,"Inicio"),Triple("Buscar",Icons.Default.Search,"Buscar"),Triple("Biblioteca",Icons.Default.LibraryMusic,"Biblioteca"),Triple("Ajustes",Icons.Default.Settings,"Ajustes")).forEach { (label,icon,target) ->
                    NavigationBarItem(selected=page==target || (target=="Biblioteca"&&(page=="Mi música"||page=="Favoritos"||page.startsWith("playlist:"))),onClick={page=target;search="";if(target=="Ajustes")settingsSection=null},icon={Icon(icon,null)},label={Text(label,fontSize=10.sp)},colors=NavigationBarItemDefaults.colors(selectedIconColor=AccentPurple,indicatorColor=AccentPurple.copy(alpha=.14f),selectedTextColor=AccentPurple,unselectedTextColor=secondary))
                }
            }
    }
    if (playlistDeleteTarget != null) { val target=playlistDeleteTarget!!
        androidx.compose.ui.window.Dialog(onDismissRequest={playlistDeleteTarget=null}) {
            Surface(Modifier.fillMaxWidth(.9f),shape=RoundedCornerShape(24.dp),color=surface,tonalElevation=10.dp) {
                Column(Modifier.padding(22.dp),horizontalAlignment=Alignment.CenterHorizontally) {
                    Box(Modifier.size(58.dp).clip(CircleShape).background(AccentPurple.copy(alpha=.14f)),contentAlignment=Alignment.Center){Icon(Icons.Default.DeleteForever,null,tint=AccentPurple,modifier=Modifier.size(30.dp))}
                    Spacer(Modifier.height(12.dp));Text("Borrar playlist",color=fg,fontSize=22.sp,fontWeight=FontWeight.ExtraBold)
                    Spacer(Modifier.height(6.dp));Text(target.name,color=AccentPurple,fontWeight=FontWeight.Bold,maxLines=1,overflow=TextOverflow.Ellipsis)
                    Spacer(Modifier.height(10.dp));Text("Se eliminará esta playlist y su lista de canciones. Las canciones originales no se borrarán.",color=secondary,fontSize=13.sp,textAlign=androidx.compose.ui.text.style.TextAlign.Center)
                    Spacer(Modifier.height(20.dp))
                    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(10.dp)){
                        OutlinedButton(onClick={playlistDeleteTarget=null},modifier=Modifier.weight(1f),shape=RoundedCornerShape(14.dp)){Text("Cancelar")}
                        Button(onClick={saveLists(playlists.filterNot{it.id==target.id});if(page=="playlist:"+target.id)page=playlistOrigin;playlistDeleteTarget=null;toast="Playlist eliminada."},modifier=Modifier.weight(1f),shape=RoundedCornerShape(14.dp),colors=ButtonDefaults.buttonColors(containerColor=AccentPurple,contentColor=Color.White)){Icon(Icons.Default.Delete,null);Spacer(Modifier.width(6.dp));Text("Borrar")}
                    }
                }
            }
        }
    }
    if (createDialog) PlaylistDialog("Crear playlist","","","",{createDialog=false}) { n,d,c -> val p=Playlist(System.currentTimeMillis().toString(),n,d,c,addSong?.let{listOf(it.uri)}?: emptyList());saveLists(playlists+p);addSong=null;createDialog=false;page="playlist:"+p.id }
    if (showAddSongsDialog) {
        val currentPlaylist = playlists.firstOrNull { page == "playlist:" + it.id }
        val sourceUris = when {
            addSongsSource == "Mi música" -> songs.map { it.uri }.toSet()
            addSongsSource.startsWith("Playlist:") -> playlists.firstOrNull { it.id == addSongsSource.removePrefix("Playlist:") }?.songs?.toSet() ?: emptySet()
            else -> emptySet()
        }
        val candidates = songs.filter { it.uri in sourceUris }.filter { it.title.contains(addSongsSearch, true) || it.artist.contains(addSongsSearch, true) || it.album.contains(addSongsSearch, true) }
        androidx.compose.ui.window.Dialog(onDismissRequest = { showAddSongsDialog = false }, properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)) {
            Surface(modifier = Modifier.fillMaxWidth(0.94f).heightIn(max = 680.dp), shape = RoundedCornerShape(26.dp), color = Panel, tonalElevation = 8.dp) {
                Column(Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(AccentPurple.copy(alpha=.18f)), contentAlignment = Alignment.Center) { Icon(Icons.Default.PlaylistAdd, null, tint=AccentLavender) }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) { Text("Añadir canciones", color=Color.White, fontSize=21.sp, fontWeight=FontWeight.Bold); Text(currentPlaylist?.name ?: "Playlist", color=Gray, fontSize=12.sp) }
                        IconButton(onClick={showAddSongsDialog=false}) { Icon(Icons.Default.Close, null, tint=Gray) }
                    }
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(value=addSongsSearch,onValueChange={addSongsSearch=it},modifier=Modifier.fillMaxWidth(),singleLine=true,placeholder={Text("Buscar en tu música")},leadingIcon={Icon(Icons.Default.Search,null)},shape=RoundedCornerShape(14.dp))
                    Spacer(Modifier.height(8.dp))
                    if (addSongsSource.isBlank()) {
                        Text("Selecciona dónde quieres buscar",color=Gray,fontSize=12.sp)
                        Spacer(Modifier.height(8.dp))
                        LazyColumn(Modifier.weight(1f).fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(6.dp)) {
                            item {
                                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Color.White.copy(alpha=.04f)).clickable{addSongsSource="Mi música"}.padding(12.dp),verticalAlignment=Alignment.CenterVertically){
                                    Box(Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(if(dark)AccentPurple.copy(alpha=.15f) else Color.Transparent),contentAlignment=Alignment.Center){Icon(Icons.Default.LibraryMusic,null,tint=AccentPurple)}
                                    Spacer(Modifier.width(12.dp));Column(Modifier.weight(1f)){Text("Mi música",color=Color.White,fontWeight=FontWeight.SemiBold);Text("${songs.size} canciones",color=Gray,fontSize=12.sp)};Icon(Icons.Default.ChevronRight,null,tint=Gray)
                                }
                            }
                            items(playlists,key={it.id}) { pl ->
                                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Color.White.copy(alpha=.04f)).clickable{addSongsSource="Playlist:"+pl.id}.padding(12.dp),verticalAlignment=Alignment.CenterVertically){
                                    Box(Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(if(dark)AccentPurple.copy(alpha=.15f) else Color.Transparent),contentAlignment=Alignment.Center){Icon(Icons.Default.QueueMusic,null,tint=AccentPurple)}
                                    Spacer(Modifier.width(12.dp));Column(Modifier.weight(1f)){Text(pl.name,color=Color.White,fontWeight=FontWeight.SemiBold,maxLines=1,overflow=TextOverflow.Ellipsis);Text("${pl.songs.size} canciones",color=Gray,fontSize=12.sp)};Icon(Icons.Default.ChevronRight,null,tint=Gray)
                                }
                            }
                        }
                    } else {
                        Row(verticalAlignment=Alignment.CenterVertically) {
                            IconButton(onClick={addSongsSource=""}){Icon(Icons.Default.ArrowBack,null,tint=AccentPurple)}
                            Text(if(addSongsSource=="Mi música") "Mi música" else playlists.firstOrNull{it.id==addSongsSource.removePrefix("Playlist:")}?.name ?: "Playlist",color=Color.White,fontWeight=FontWeight.SemiBold,modifier=Modifier.weight(1f))
                            Text("${selectedSongUris.size} seleccionadas",color=Gray,fontSize=11.sp)
                        }
                        if (candidates.isEmpty()) {
                            Box(Modifier.weight(1f).fillMaxWidth(),contentAlignment=Alignment.Center){Text(if(songs.isEmpty()) "Primero actualiza la biblioteca para detectar música." else "No se encontraron canciones.",color=Gray)}
                        } else {
                            LazyColumn(Modifier.weight(1f).fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(3.dp)) {
                                items(candidates,key={it.uri}) { song ->
                                    val alreadyAdded=currentPlaylist?.songs?.contains(song.uri)==true
                                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable(enabled=!alreadyAdded){selectedSongUris=if(song.uri in selectedSongUris)selectedSongUris-song.uri else selectedSongUris+song.uri}.padding(horizontal=7.dp,vertical=8.dp),verticalAlignment=Alignment.CenterVertically){
                                        Box(Modifier.size(42.dp).clip(RoundedCornerShape(10.dp)).background(if(dark)LunoraColors.infoSurfaceDark else LunoraColors.surfaceVariantLight),contentAlignment=Alignment.Center){Icon(Icons.Default.MusicNote,null,tint=AccentPurple)}
                                        Spacer(Modifier.width(10.dp));Column(Modifier.weight(1f)){Text(song.title,color=if(alreadyAdded)Gray else Color.White,fontWeight=FontWeight.SemiBold,maxLines=1,overflow=TextOverflow.Ellipsis);Text(song.artist,color=Gray,fontSize=12.sp,maxLines=1,overflow=TextOverflow.Ellipsis)}
                                        if(alreadyAdded)Icon(Icons.Default.CheckCircle,"Ya añadida",tint=AccentLavender,modifier=Modifier.size(22.dp)) else Checkbox(checked=song.uri in selectedSongUris,onCheckedChange={checked->selectedSongUris=if(checked)selectedSongUris+song.uri else selectedSongUris-song.uri},colors=CheckboxDefaults.colors(checkedColor=AccentPurple))
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick={showAddSongsDialog=false},modifier=Modifier.weight(1f)) { Text("Cancelar") }
                        Button(onClick={
                            if(currentPlaylist!=null) {
                                val merged=(currentPlaylist.songs+selectedSongUris).distinct()
                                saveLists(playlists.map{if(it.id==currentPlaylist.id)it.copy(songs=merged)else it})
                                toast=""
                            }
                            showAddSongsDialog=false
                        },enabled=selectedSongUris.isNotEmpty(),modifier=Modifier.weight(1f),colors=ButtonDefaults.buttonColors(containerColor=AccentPurple,contentColor=Color.White)) { Text("Añadir (${selectedSongUris.size})") }
                    }
                }
            }
        }
    }
    playlistPickerSong?.let { s ->
        androidx.compose.material3.ModalBottomSheet(onDismissRequest={playlistPickerSong=null},containerColor=surface,contentColor=fg) {
            Text("Añadir a una Playlist",Modifier.padding(horizontal=22.dp,vertical=14.dp),fontSize=21.sp,fontWeight=FontWeight.ExtraBold,color=fg)
            if(playlists.isEmpty()) Text("No tienes playlists creadas todavía.",Modifier.padding(22.dp),color=secondary)
            playlists.forEach { p ->
                BottomAction(p.name,Icons.Default.QueueMusic,fg){
                    if(s.uri !in p.songs) saveLists(playlists.map{if(it.id==p.id)it.copy(songs=it.songs+s.uri)else it})
                    toast="Añadida a "+p.name
                    playlistPickerSong=null
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
    editTarget?.let { p -> PlaylistDialog("Editar playlist",p.name,p.description,p.cover,{editTarget=null}) { n,d,c -> saveLists(playlists.map{if(it.id==p.id)it.copy(name=n,description=d,cover=c)else it});editTarget=null } }
    menuSong?.let { s -> androidx.compose.material3.ModalBottomSheet(onDismissRequest={menuSong=null},containerColor=surface,contentColor=fg) {
        Row(Modifier.fillMaxWidth().padding(horizontal=20.dp,vertical=8.dp),verticalAlignment=Alignment.CenterVertically) {
            Box(Modifier.size(44.dp).clip(RoundedCornerShape(9.dp)).background(LunoraColors.infoSurfaceDark),contentAlignment=Alignment.Center){Icon(Icons.Default.Album,null,tint=AccentPurple)}
            Spacer(Modifier.width(12.dp));Column(Modifier.weight(1f)){Text(s.title,color=fg,fontSize=13.sp,fontWeight=FontWeight.SemiBold,maxLines=1,overflow=TextOverflow.Ellipsis);Text(s.artist,color=secondary,fontSize=11.sp,maxLines=1,overflow=TextOverflow.Ellipsis)}
        }
        HorizontalDivider(color=AccentLavender.copy(alpha=.18f))
        BottomAction("Editar datos",Icons.Default.Edit,fg){metadataSong=s;metadataTitle=songTitle(s);metadataArtist=songArtist(s);metadataCover=songCover(s);metadataCoverLoading=false;menuSong=null}
        YouTubeSearchAction("Buscar canción en YouTube",fg) {
            val title = songTitle(s).ifBlank { File(s.path).nameWithoutExtension }
            val searchUrl = "https://www.youtube.com/results?search_query=" + Uri.encode(title)
            runCatching {
                ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(searchUrl)))
            }.onFailure {
                toast = "No se pudo abrir YouTube."
            }
            menuSong = null
        }
        BottomAction("Añadir a la fila",Icons.Default.PlaylistAdd,fg){queue(s);menuSong=null}
        if(page.startsWith("playlist:")) BottomAction("Eliminar de esta playlist",Icons.Default.Delete,fg){val pl=playlists.firstOrNull{page=="playlist:"+it.id};if(pl!=null)saveLists(playlists.map{if(it.id==pl.id)it.copy(songs=it.songs.filterNot{s.uri==it})else it});menuSong=null}
        BottomAction(if(s.uri in favorites)"Quitar de favoritos" else "Añadir a favoritos",Icons.Default.Favorite,fg){favorite(s);menuSong=null}
        BottomAction("Crear playlist con esta canción",Icons.Default.Add,fg){addSong=s;createDialog=true;menuSong=null}
        BottomAction("Añadir a una Playlist",Icons.Default.QueueMusic,fg){playlistPickerSong=s;menuSong=null}
        BottomAction("Ir a la fila de reproducción",Icons.Default.QueueMusic,fg){showQueue=true;menuSong=null}
        BottomAction("Apagado automático",Icons.Default.Timer,fg){showTimer=true;menuSong=null}
        Spacer(Modifier.height(20.dp))
    } }

    metadataSong?.let { s ->
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { if (!metadataCoverLoading) metadataSong = null },
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(Modifier.fillMaxWidth(.92f).heightIn(max=620.dp),shape=RoundedCornerShape(24.dp),color=surface,tonalElevation=10.dp) {
                Column(Modifier.padding(22.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment=Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Editar datos de la canción",color=fg,fontSize=21.sp,fontWeight=FontWeight.ExtraBold)
                            Text("Los cambios se guardarán solo en Lunora y no modificarán el archivo original.",color=secondary,fontSize=12.sp)
                        }
                        IconButton(onClick={metadataSong=null}){Icon(Icons.Default.Close,"Cerrar",tint=secondary)}
                    }
                    OutlinedTextField(value=metadataTitle,onValueChange={metadataTitle=it},modifier=Modifier.fillMaxWidth(),singleLine=true,label={Text("Título")},colors=OutlinedTextFieldDefaults.colors(focusedTextColor=Color.White,unfocusedTextColor=Color.White,cursorColor=AccentPurple,focusedLabelColor=AccentPurple,unfocusedLabelColor=Gray))
                    OutlinedTextField(value=metadataArtist,onValueChange={metadataArtist=it},modifier=Modifier.fillMaxWidth(),singleLine=true,label={Text("Artista")},colors=OutlinedTextFieldDefaults.colors(focusedTextColor=Color.White,unfocusedTextColor=Color.White,cursorColor=AccentPurple,focusedLabelColor=AccentPurple,unfocusedLabelColor=Gray))
                    val coverPicker=rememberLauncherForActivityResult(ActivityResultContracts.GetContent()){uri->if(uri!=null){metadataCoverLoading=true;scope.launch{val saved=withContext(Dispatchers.IO){copyPlaylistCover(ctx,uri)};if(saved!=null)metadataCover=saved else toast="No se pudo guardar la imagen seleccionada.";metadataCoverLoading=false}}}
                    if(metadataCover.isNotBlank()) {
                        PlaylistCoverImage(metadataCover,Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(14.dp)),"Portada seleccionada",LunoraColors.artworkPlaceholderDark,36.dp)
                    }
                    OutlinedButton(onClick={coverPicker.launch("image/*")},enabled=!metadataCoverLoading,modifier=Modifier.fillMaxWidth()){
                        Icon(Icons.Default.Image,null);Spacer(Modifier.width(8.dp));Text(when { metadataCoverLoading -> "Guardando portada…"; metadataCover.isBlank() -> "Elegir portada"; else -> "Cambiar portada" })
                    }
                    Row(horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick={metadataSong=null},enabled=!metadataCoverLoading,modifier=Modifier.weight(1f)){Text("Cancelar")}
                        Button(
                            onClick={
                                val uri = s.uri
                                prefs.edit()
                                    .putString("song_title_${uri}", metadataTitle.trim().ifBlank{s.title})
                                    .putString("song_artist_${uri}", metadataArtist.trim().ifBlank{s.artist})
                                    .putString("song_cover_${uri}", metadataCover)
                                    .apply()
                                metadataSong = null
                                toast = "Datos guardados solo en Lunora."
                            },
                            enabled=metadataTitle.isNotBlank() && metadataArtist.isNotBlank() && !metadataCoverLoading,
                            modifier=Modifier.weight(1f),
                            colors=ButtonDefaults.buttonColors(containerColor=AccentPurple,contentColor=Color.White)
                        ){Icon(Icons.Default.Save,null);Spacer(Modifier.width(6.dp));Text("Guardar")}
                    }
                }
            }
        }
    }

    if (showPlayer && now != null) {
        val playerScroll = rememberScrollState()
                LaunchedEffect(seekFeedback) { if(seekFeedback!=0){ delay(900); seekFeedback=0 } }
        fun seekBy(delta: Long, side: Int) {
            val p=controller ?: return
            p.seekTo((p.currentPosition+delta*1000L).coerceIn(0L,p.duration.coerceAtLeast(0L)))
            val sameSide=seekFeedbackSide==side
            seekFeedbackSide=side
            seekFeedback=if(sameSide)(seekFeedback+delta.toInt()).coerceIn(-120,120) else delta.toInt().coerceIn(-120,120)
            seekRippleKey++
        }
        val playerNestedConnection=remember(playerScroll){
            object: NestedScrollConnection {
                override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                    if(available.y>0f && playerScroll.value==0 && !playerDismissing){ playerDrag=(playerDrag+available.y).coerceAtLeast(0f); if(playerDrag>0f) playerDismissing=false; return Offset(0f,available.y) }
                    if(available.y<0f && playerDrag>0f){val consumed=minOf(playerDrag,-available.y);playerDrag=(playerDrag-consumed).coerceAtLeast(0f);return Offset(0f,-consumed)}
                    return Offset.Zero
                }
                override suspend fun onPreFling(available: Velocity): Velocity {
                    if(playerDrag>120f && playerScroll.value==0){ showPlayer=false; playerDrag=0f } else if(playerDrag>0f) playerDrag=0f
                    return Velocity.Zero
                }
            }
        }
        androidx.compose.ui.window.Dialog(onDismissRequest={showPlayer=false;playerDrag=0f},properties=androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth=false)) {
             AnimatedVisibility(visible=true,enter=slideInVertically(initialOffsetY={it},animationSpec=tween(320))+fadeIn(animationSpec=tween(260))) {
             Surface(Modifier.fillMaxSize().nestedScroll(playerNestedConnection).graphicsLayer { translationY = playerDrag },color=bg) {
                 Column(Modifier.fillMaxSize().verticalScroll(playerScroll).padding(horizontal=24.dp,vertical=18.dp),horizontalAlignment=Alignment.CenterHorizontally) {
                    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
                        IconButton(onClick={showPlayer=false;playerDrag=0f;playerDismissing=false}){Icon(Icons.Default.KeyboardArrowDown,"Minimizar",tint=fg,modifier=Modifier.size(30.dp))}
                        Spacer(Modifier.weight(1f));Text("REPRODUCIENDO",color=secondary,fontSize=10.sp,letterSpacing=2.sp,fontWeight=FontWeight.Bold);Spacer(Modifier.weight(1f))
                        IconButton(onClick={menuSong=now}){Icon(Icons.Default.MoreVert,"Opciones de la canción",tint=fg)}
                    }
                    Spacer(Modifier.height(12.dp))
                    Box(Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(22.dp)).background(Brush.linearGradient(listOf(LunoraColors.playerGradientStart,LunoraColors.playerGradientEnd)))) {
                        if (songCover(now!!).isNotBlank()) PlaylistCoverImage(songCover(now!!),Modifier.fillMaxSize(),"Carátula de ${songTitle(now!!)}",LunoraColors.playerGradientEnd,100.dp) else Icon(Icons.Default.Album,null,tint=AccentLavender,modifier=Modifier.size(100.dp).align(Alignment.Center))
                        Row(Modifier.fillMaxSize()){
                            Box(Modifier.weight(1f).fillMaxHeight().pointerInput(Unit){detectTapGestures(onDoubleTap={seekBy(-5,-1)})})
                            Box(Modifier.weight(1f).fillMaxHeight().pointerInput(Unit){detectTapGestures(onDoubleTap={seekBy(5,1)})})
                        }
                        if(seekFeedback!=0) { val ripple=remember(seekRippleKey){Animatable(0f)}; LaunchedEffect(seekRippleKey){ripple.snapTo(0f);ripple.animateTo(1f,tween(520))}; val sideModifier=if(seekFeedbackSide<0)Modifier.align(Alignment.CenterStart)else Modifier.align(Alignment.CenterEnd); Box(sideModifier.padding(horizontal=42.dp).size(82.dp),contentAlignment=Alignment.Center){ Box(Modifier.matchParentSize().graphicsLayer{scaleX=1f+ripple.value*.8f;scaleY=1f+ripple.value*.8f;alpha=1f-ripple.value}.border(2.dp,AccentLavender.copy(alpha=.45f),CircleShape)); Box(Modifier.size(42.dp).graphicsLayer{scaleX=1f+ripple.value*.25f;scaleY=1f+ripple.value*.25f;alpha=1f-ripple.value*.55f}.background(AccentPurple.copy(alpha=.2f),CircleShape)); Text(if(seekFeedback>0)"+$seekFeedback" else "$seekFeedback",color=Color.White,fontSize=27.sp,fontWeight=FontWeight.ExtraBold) } }
                    }
                    Spacer(Modifier.height(18.dp))
                    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
                        Column(Modifier.weight(1f)){
                            Text(
                                songTitle(now!!),
                                modifier=Modifier.fillMaxWidth().basicMarquee(iterations=Int.MAX_VALUE),
                                color=fg,
                                fontSize=23.sp,
                                fontWeight=FontWeight.ExtraBold,
                                maxLines=1,
                                softWrap=false
                            )
                            Text(songArtist(now!!),color=secondary,fontSize=15.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
                        }
                        IconButton(onClick={favorite(now!!)} ){Icon(Icons.Default.Favorite,null,tint=if(now!!.uri in favorites)AccentPink else secondary)}
                    }
                    Spacer(Modifier.height(18.dp))
                    Slider(value=if(duration>0)(position.toFloat()/duration).coerceIn(0f,1f) else 0f,onValueChange={controller?.seekTo((it*duration).toLong())},modifier=Modifier.height(14.dp),thumb={Box(Modifier.width(4.dp).height(18.dp).background(AccentPurple,RoundedCornerShape(2.dp)))},colors=SliderDefaults.colors(thumbColor=AccentPurple,activeTrackColor=AccentPurple))
                    Row(Modifier.fillMaxWidth().padding(top=3.dp),horizontalArrangement=Arrangement.SpaceBetween){Text(time(position),color=secondary,fontSize=11.sp);Text(time(duration),color=secondary,fontSize=11.sp)}
                    Spacer(Modifier.height(12.dp))
                    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceEvenly,verticalAlignment=Alignment.CenterVertically){
                        IconButton(onClick={toggleIndividualShuffle(visibleSongs)}) { ShuffleModeGlyph(individualShuffleMode,if(individualShuffleMode>0 && !queueIsGlobal)AccentPurple else secondary,27.dp) }
                        IconButton(onClick={controller?.let{p->if(p.currentPosition>2000L)p.seekTo(0L)else p.seekToPreviousMediaItem()}}){Icon(Icons.Default.SkipPrevious,null,tint=AccentPurple,modifier=Modifier.size(34.dp))}
                        FilledIconButton(onClick={if(playing)controller?.pause()else controller?.play()},modifier=Modifier.size(70.dp),colors=IconButtonDefaults.filledIconButtonColors(containerColor=AccentPurple,contentColor=Color.White)){Icon(if(playing)Icons.Default.Pause else Icons.Default.PlayArrow,null,modifier=Modifier.size(36.dp))}
                        IconButton(onClick={controller?.seekToNextMediaItem()}){Icon(Icons.Default.SkipNext,null,tint=AccentPurple,modifier=Modifier.size(34.dp))}
                        IconButton(onClick={controller?.let{p->p.repeatMode=when(repeat){Player.REPEAT_MODE_OFF->Player.REPEAT_MODE_ALL;Player.REPEAT_MODE_ALL->Player.REPEAT_MODE_ONE;else->Player.REPEAT_MODE_OFF}}}){Box(contentAlignment=Alignment.Center){Icon(Icons.Default.Repeat,null,tint=if(repeat==Player.REPEAT_MODE_OFF)secondary else AccentPurple,modifier=Modifier.size(27.dp));if(repeat==Player.REPEAT_MODE_ONE)Text("1",color=AccentPurple,fontSize=9.sp,fontWeight=FontWeight.Bold,modifier=Modifier.align(Alignment.Center))}}
                    }
                    Spacer(Modifier.height(4.dp))
                    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceEvenly,verticalAlignment=Alignment.CenterVertically){
                        Box(Modifier.weight(1f),contentAlignment=Alignment.Center){IconButton(onClick={showQueue=true}){Icon(Icons.Default.QueueMusic,null,tint=if(showQueue)AccentPurple else secondary,modifier=Modifier.size(25.dp))}}
                        Spacer(Modifier.weight(1f)); Spacer(Modifier.weight(1f)); Spacer(Modifier.weight(1f))
                        Box(Modifier.weight(1f),contentAlignment=Alignment.Center){IconButton(onClick={outputNames=try{val am=ctx.getSystemService(Context.AUDIO_SERVICE) as android.media.AudioManager;am.getDevices(android.media.AudioManager.GET_DEVICES_OUTPUTS).map{it.productName.toString()}.filter{it.isNotBlank()}.distinct()}catch(_:Exception){emptyList()};outputDialog=true}){Icon(Icons.Default.Speaker,null,tint=if(outputDialog)AccentPurple else secondary,modifier=Modifier.size(25.dp))}}
                    }
                    Spacer(Modifier.height(20.dp))
                    Text("Letra",color=fg,fontSize=22.sp,fontWeight=FontWeight.Bold,modifier=Modifier.fillMaxWidth())
                    val lyricsFocusRequester = remember { FocusRequester() }
                    Row(Modifier.fillMaxWidth().padding(top=3.dp,bottom=8.dp),verticalAlignment=Alignment.CenterVertically){ Text(if(lyricsEditing) "Editando letra" else "Letra bloqueada",color=secondary,fontSize=12.sp,modifier=Modifier.weight(1f)); TextButton(onClick={ if(lyricsEditing){lyricsEditing=false} else {lyricsEditing=true;scope.launch{delay(100);lyricsFocusRequester.requestFocus()} } }){Text(if(lyricsEditing) "Listo" else "Editar",color=AccentPurple)} }
                    Box(Modifier.fillMaxWidth().padding(vertical=2.dp)){ OutlinedTextField(value=lyricsText,onValueChange={if(lyricsEditing){lyricsText=it;prefs.edit().putString("lyrics_${now!!.uri}",it).apply()}},readOnly=!lyricsEditing,modifier=Modifier.fillMaxWidth().focusRequester(lyricsFocusRequester).heightIn(min=240.dp),placeholder={Text("Escribe o pega aquí la letra de esta canción")},minLines=10,maxLines=18,colors=OutlinedTextFieldDefaults.colors(focusedTextColor=fg,unfocusedTextColor=fg,disabledTextColor=fg,focusedContainerColor=bg,unfocusedContainerColor=bg,focusedBorderColor=AccentPurple,unfocusedBorderColor=secondary,cursorColor=AccentPurple)) }
                    Spacer(Modifier.height(32.dp))
                }
            }
             }
            if(showQueue) androidx.compose.material3.ModalBottomSheet(onDismissRequest={showQueue=false},containerColor=surface,contentColor=fg) {
                Row(Modifier.fillMaxWidth().padding(horizontal=20.dp,vertical=10.dp),verticalAlignment=Alignment.CenterVertically){
                    Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(2.dp)){
                        Text("A continuación",fontSize=23.sp,fontWeight=FontWeight.ExtraBold,color=fg)
                        Text("${controller?.mediaItemCount ?: 0} canciones en la fila",fontSize=12.sp,color=secondary)
                    }
                    TextButton(onClick={controller?.clearMediaItems();showQueue=false}){Text("Vaciar fila",color=AccentPurple)}
                }
                val qp=controller
                if(qp==null||qp.mediaItemCount==0) EmptyCollectionHint("La fila está vacía","Añade canciones para decidir qué escuchar después",Icons.Default.QueueMusic,secondary)
                else {
                    val queueDensity = LocalDensity.current
                    val queueRowHeightPx = with(queueDensity) { 72.dp.toPx() }
                    LazyColumn(Modifier.fillMaxWidth().heightIn(max=520.dp).padding(bottom=20.dp),contentPadding=PaddingValues(horizontal=12.dp,vertical=6.dp),verticalArrangement=Arrangement.spacedBy(3.dp)){
                        items((0 until qp.mediaItemCount).toList(),key={index -> "${qp.getMediaItemAt(index).mediaId}#${index}"}){
                            i ->
                            val mi=qp.getMediaItemAt(i)
                            val song=songs.firstOrNull{it.uri==mi.localConfiguration?.uri?.toString()}
                            var dragOffset by remember(queueRevision,i) { mutableFloatStateOf(0f) }
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .graphicsLayer { translationY = dragOffset }
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if(i==qp.currentMediaItemIndex)AccentPurple.copy(alpha=.12f) else Color.Transparent)
                                    .clickable{qp.seekTo(i,0);qp.play();showQueue=false}
                                    .padding(horizontal=10.dp,vertical=8.dp),
                                verticalAlignment=Alignment.CenterVertically
                            ){
                                Box(
                                    Modifier
                                        .size(38.dp)
                                        .pointerInput(qp,i,queueRevision) {
                                            var totalDrag = 0f
                                            detectVerticalDragGestures(
                                                onVerticalDrag = { change, amount ->
                                                    change.consume()
                                                    totalDrag += amount
                                                    val minOffset = -queueRowHeightPx * i
                                                    val maxOffset = queueRowHeightPx * (qp.mediaItemCount - 1 - i)
                                                    dragOffset = totalDrag.coerceIn(minOffset,maxOffset)
                                                },
                                                onDragEnd = {
                                                    val moveBy = (totalDrag / queueRowHeightPx).roundToInt()
                                                    val target = (i + moveBy).coerceIn(0,qp.mediaItemCount - 1)
                                                    dragOffset = 0f
                                                    if (target != i && qp.mediaItemCount > 1) {
                                                        val movedMediaId = qp.getMediaItemAt(i).mediaId
                                                        qp.moveMediaItem(i,target)
                                                        manualQueueUris = manualQueueUris + movedMediaId
                                                        queueRevision++
                                                    }
                                                },
                                                onDragCancel = { dragOffset = 0f }
                                            )
                                        },
                                    contentAlignment=Alignment.Center
                                ) {
                                    Icon(Icons.Default.DragHandle,"Mantén pulsado y arrastra para reordenar",tint=AccentPurple,modifier=Modifier.size(25.dp))
                                }
                                Box(Modifier.size(46.dp).clip(RoundedCornerShape(11.dp)).background((if (dark) LunoraColors.surfaceAccentDark else LunoraColors.surfaceAccentLight)),contentAlignment=Alignment.Center){Icon(if(i==qp.currentMediaItemIndex)Icons.Default.VolumeUp else Icons.Default.Album,null,tint=if(i==qp.currentMediaItemIndex)AccentPurple else secondary)}
                                Spacer(Modifier.width(11.dp))
                                Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(2.dp)){
                                    Text(song?.title?:mi.mediaMetadata.title?.toString().orEmpty(),color=if(i==qp.currentMediaItemIndex)AccentPurple else fg,fontWeight=FontWeight.SemiBold,maxLines=1,overflow=TextOverflow.Ellipsis)
                                    Text(song?.artist?:mi.mediaMetadata.artist?.toString().orEmpty(),color=secondary,fontSize=12.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
                                }
                                IconButton(onClick={qp.removeMediaItem(i);queueRevision++}){Icon(Icons.Default.Close,"Quitar de la fila",tint=secondary)}
                            }
                        }
                    }
                }
            }
        }
    }
    if (showTimer) AlertDialog(onDismissRequest={showTimer=false},title={Text("Apagado automático")},text={Column{Text("Detener después de $timerMins minutos");Slider(value=timerMins.toFloat(),onValueChange={timerMins=it.toInt()},valueRange=5f..180f,steps=34)}},confirmButton={TextButton(onClick={deadline=System.currentTimeMillis()+timerMins*60000L;showTimer=false;toast="Temporizador activado."}){Text("Activar")}},dismissButton={TextButton(onClick={deadline=0;showTimer=false}){Text("Cancelar")}})
    if (outputDialog) androidx.compose.material3.ModalBottomSheet(onDismissRequest={outputDialog=false},containerColor=surface,contentColor=fg) {
        Column(Modifier.fillMaxWidth().padding(horizontal=20.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment=Alignment.CenterVertically) {
                Box(Modifier.size(46.dp).clip(RoundedCornerShape(15.dp)).background(AccentPurple.copy(alpha=.14f)),contentAlignment=Alignment.Center) {
                    Icon(Icons.Default.Speaker,contentDescription=null,tint=AccentPurple,modifier=Modifier.size(25.dp))
                }
                Spacer(Modifier.width(13.dp))
                Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(2.dp)) {
                    Text("Dispositivos de audio",fontSize=21.sp,fontWeight=FontWeight.ExtraBold,color=fg)
                    Text("${outputNames.size} salidas detectadas",fontSize=12.sp,color=secondary)
                }
            }
            Text("Salidas disponibles en el dispositivo",fontSize=13.sp,fontWeight=FontWeight.SemiBold,color=secondary)
            if(outputNames.isEmpty()) {
                Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(if(dark)LunoraColors.surfaceAccentDark else LunoraColors.surfaceAccentLight).padding(20.dp),contentAlignment=Alignment.Center) {
                    Column(horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.HeadsetOff,null,tint=secondary,modifier=Modifier.size(30.dp))
                        Text("No se detectaron salidas disponibles",color=fg,fontWeight=FontWeight.SemiBold)
                        Text("Conecta unos auriculares o un dispositivo de audio y vuelve a abrir esta sección.",color=secondary,fontSize=12.sp,textAlign=TextAlign.Center)
                    }
                }
            } else {
                outputNames.forEach { device ->
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(if(dark)LunoraColors.surfaceAccentDark else LunoraColors.surfaceAccentLight).padding(horizontal=15.dp,vertical=13.dp),verticalAlignment=Alignment.CenterVertically) {
                        Box(Modifier.size(42.dp).clip(RoundedCornerShape(13.dp)).background(AccentPurple.copy(alpha=.13f)),contentAlignment=Alignment.Center) {
                            Icon(imageVector=if(device.contains("bluetooth",true)||device.contains("buds",true)||device.contains("headset",true)) Icons.Default.Headphones else Icons.Default.Speaker,contentDescription=null,tint=AccentPurple,modifier=Modifier.size(22.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(2.dp)) {
                            Text(device,color=fg,fontWeight=FontWeight.SemiBold,maxLines=2,overflow=TextOverflow.Ellipsis)
                            Text("Salida detectada por Android",color=secondary,fontSize=11.sp)
                        }
                        Icon(Icons.Default.CheckCircleOutline,null,tint=secondary,modifier=Modifier.size(20.dp))
                    }
                }
            }
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(AccentPurple.copy(alpha=.09f)).padding(13.dp),verticalAlignment=Alignment.Top) {
                Icon(Icons.Default.Info,null,tint=AccentPurple,modifier=Modifier.size(18.dp))
                Spacer(Modifier.width(9.dp))
                Text("Para cambiar la salida activa, usa el selector de audio de Android. Android administra la conexión y permite una salida activa a la vez desde este tipo de reproductor.",color=secondary,fontSize=12.sp,lineHeight=17.sp)
            }
            Spacer(Modifier.height(12.dp))
        }
    }
    if (clearDataDialog) AlertDialog(
        onDismissRequest = { if (!clearingData) clearDataDialog = false },
        title = { Text("Limpiar almacenamiento") },
        text = { Text(if (clearingData) "Eliminando datos locales…" else "Se borrarán playlists, favoritos y preferencias. Las canciones originales del teléfono no se eliminarán.") },
        confirmButton = {
            TextButton(
                enabled = !clearingData,
                onClick = {
                    if (!clearingData) {
                        clearingData = true
                        scope.launch {
                            withContext(Dispatchers.IO) {
                                File(ctx.filesDir, "playlist_covers").deleteRecursively()
                            }
                            prefs.edit().clear().apply()
                            saveLists(emptyList())
                            saveFavorites(emptySet())
                            theme = "dark"
                            crossfade = 0f
                            mono = false
                            normalize = false
                            volume = "Normal"
                            eqOn = false
                            (0..4).forEach { prefs.edit().putInt("eqBand$it", 0).apply() }
                            eqBands = listOf(0f, 0f, 0f, 0f, 0f)
                            PlaybackAudioEffects.applyBands(listOf(0, 0, 0, 0, 0))
                            PlaybackAudioEffects.setEnabled(false)
                            PlaybackAudioEffects.setMonoEnabled(false)
                            controller?.volume = configuredOutputVolume()
                            repeat = Player.REPEAT_MODE_OFF
                            controller?.repeatMode = repeat
                            deadline = 0L
                            individualShuffleMode = 0
                            globalShuffleMode = 0
                            queueIsGlobal = false
                            queueSourceUris = emptyList()
                            queueScopeUris = emptySet()
                            manualQueueUris = emptySet()
                            storageRefreshKey++
                            clearingData = false
                            clearDataDialog = false
                            toast = "Datos de la app limpiados."
                        }
                    }
                }
            ) { Text(if (clearingData) "Limpiando…" else "Limpiar datos") }
        },
        dismissButton = {
            TextButton(enabled = !clearingData, onClick = { clearDataDialog = false }) { Text("Cancelar") }
        }
    )
}}


@Composable private fun ThemedIconButton(dark:Boolean,icon:androidx.compose.ui.graphics.vector.ImageVector,description:String,tint:Color,onClick:()->Unit){
    IconButton(onClick=onClick,modifier=Modifier.size(44.dp)){
        Box(Modifier.size(42.dp).clip(RoundedCornerShape(13.dp)).background(tint.copy(alpha=.14f)),contentAlignment=Alignment.Center){
            Icon(icon,description,tint=tint,modifier=Modifier.size(23.dp))
        }
    }
}

private fun copyPlaylistCover(context: Context, uri: Uri): String? {
    if (uri.scheme == "file") {
        return uri.path?.let(::File)?.takeIf { it.isFile }?.absolutePath
    }
    if (uri.scheme != "content") return null

    val resolver = context.contentResolver
    val folder = File(context.filesDir, "playlist_covers")
    if (!folder.exists() && !folder.mkdirs()) {
        Log.e("LunoraCover", "No se pudo crear el directorio de portadas: ${folder.absolutePath}")
        return null
    }

    val mimeType = runCatching { resolver.getType(uri) }.getOrNull()
    val displayName = runCatching {
        resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) cursor.getString(0) else null
        }
    }.getOrNull()
    val nameExtension = displayName
        ?.substringAfterLast('.', "")
        ?.lowercase(Locale.ROOT)
        ?.takeIf { it in setOf("jpg", "jpeg", "png", "webp", "gif", "bmp", "heic", "heif", "avif") }
    val extension = MimeTypeMap.getSingleton().getExtensionFromMimeType(mimeType)
        ?.takeIf { it in setOf("jpg", "jpeg", "png", "webp", "gif", "bmp", "heic", "heif", "avif") }
        ?: nameExtension
        ?: "jpg"
    val destination = File(folder, "cover_${UUID.randomUUID()}.$extension")

    return try {
        val input = runCatching { resolver.openInputStream(uri) }.getOrNull()
        if (input != null) {
            input.use { source ->
                destination.outputStream().use { output -> source.copyTo(output) }
            }
        } else {
            val descriptor = resolver.openFileDescriptor(uri, "r")
                ?: throw IllegalStateException("El proveedor no entregó un flujo ni un descriptor de lectura")
            descriptor.use { pfd ->
                java.io.FileInputStream(pfd.fileDescriptor).use { source ->
                    destination.outputStream().use { output -> source.copyTo(output) }
                }
            }
        }

        if (!destination.isFile || destination.length() <= 0L) {
            throw IllegalStateException("La imagen seleccionada llegó vacía")
        }

        destination.absolutePath
    } catch (error: Exception) {
        Log.e("LunoraCover", "No se pudo copiar la portada seleccionada ($uri)", error)
        runCatching { destination.delete() }
        null
    }
}

@Composable private fun PlaylistCoverImage(
    cover: String,
    modifier: Modifier,
    contentDescription: String,
    fallbackColor: Color,
    fallbackIconSize: androidx.compose.ui.unit.Dp
) {
    val imageModel: Any = remember(cover) {
        when {
            cover.startsWith("file://") -> Uri.parse(cover).path?.let(::File) ?: cover
            cover.startsWith("/") -> File(cover)
            else -> cover
        }
    }
    val painter = rememberAsyncImagePainter(model = imageModel)
    Box(modifier.background(fallbackColor), contentAlignment = Alignment.Center) {
        if (painter.state is AsyncImagePainter.State.Success) {
            Image(
                painter = painter,
                contentDescription = contentDescription,
                modifier = Modifier.fillMaxSize(),
                contentScale = androidx.compose.ui.layout.ContentScale.Crop
            )
        } else {
            Icon(
                Icons.Default.QueueMusic,
                contentDescription = null,
                tint = AccentPurple,
                modifier = Modifier.size(fallbackIconSize)
            )
        }
    }
}

@Composable private fun ShuffleModeGlyph(mode: Int, tint: Color, size: androidx.compose.ui.unit.Dp) {
    Box(Modifier.size(size)) {
        Icon(Icons.Default.Shuffle, contentDescription = if (mode == 2) "Aleatorio mágico" else "Aleatorio", tint = tint, modifier = Modifier.fillMaxSize())
        if (mode == 2) {
            Icon(
                Icons.Default.AutoAwesome,
                contentDescription = "Compatibilidad de BPM y tonalidad",
                tint = AccentSky,
                modifier = Modifier.size(size * 0.52f).align(Alignment.TopEnd).offset(x = 2.dp, y = (-2).dp)
            )
        }
    }
}

@Composable private fun BottomAction(label:String,icon:androidx.compose.ui.graphics.vector.ImageVector,fg:Color,onClick:()->Unit){Row(Modifier.fillMaxWidth().clickable(onClick=onClick).padding(horizontal=22.dp,vertical=13.dp),verticalAlignment=Alignment.CenterVertically){Icon(icon,null,tint=if(fg==Color.White) AccentPurple else fg);Spacer(Modifier.width(18.dp));Text(label,color=fg,fontSize=15.sp)}}

@Composable private fun YouTubeSearchAction(label: String, fg: Color, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 22.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(R.drawable.youtube_logo),
            contentDescription = "Buscar en YouTube",
            modifier = Modifier.size(width = 24.dp, height = 18.dp),
            colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(AccentPurple)
        )
        Spacer(Modifier.width(18.dp))
        Text(label, color = fg, fontSize = 15.sp)
    }
}

private fun readPlaylists(prefs: android.content.SharedPreferences): List<Playlist> = try {
    val a=JSONArray(prefs.getString("playlists","[]")?: "[]")
    (0 until a.length()).map { i -> val o=a.getJSONObject(i);val ss=o.optJSONArray("songs")?:JSONArray();Playlist(o.optString("id"),o.optString("name"),o.optString("description"),o.optString("cover"),(0 until ss.length()).map{ss.getString(it)}) }
} catch (_:Exception){emptyList()}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun SwipeQueueContainer(song: Song, onQueue: () -> Unit, content: @Composable () -> Unit) {
    val offset = remember(song.uri) { Animatable(0f) }
    val swipeScope = rememberCoroutineScope()
    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))) {
        Box(Modifier.matchParentSize().background(AccentPurple.copy(alpha=(offset.value/110f).coerceIn(0f,.22f))),contentAlignment=Alignment.CenterStart) {
            Icon(Icons.Default.QueueMusic,null,tint=if(MaterialTheme.colorScheme.background==Dark) AccentPurple.copy(alpha=(offset.value/80f).coerceIn(0f,1f)) else MaterialTheme.colorScheme.onSurface.copy(alpha=(offset.value/80f).coerceIn(0f,1f)),modifier=Modifier.padding(start=18.dp).size(24.dp))
        }
        Box(Modifier.fillMaxWidth().offset { IntOffset(offset.value.roundToInt(),0) }.pointerInput(song.uri) {
            detectHorizontalDragGestures(
                onHorizontalDrag={change,amount->change.consume();swipeScope.launch{offset.snapTo((offset.value+amount).coerceIn(0f,130f))}},
                onDragEnd={swipeScope.launch{if(offset.value>=72f){onQueue();offset.animateTo(0f,tween(220))}else offset.animateTo(0f,tween(180))}},
                onDragCancel={swipeScope.launch{offset.animateTo(0f,tween(180))}}
            )
        }){ content() }
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable private fun SongRows(songs:List<Song>,favorites:Set<String>,fg:Color,secondary:Color,current:String?,dark:Boolean,cover:(Song)->String,play:(Song)->Unit,menu:(Song)->Unit,favorite:(Song)->Unit,enqueue:(Song)->Unit,modifier: Modifier = Modifier.fillMaxWidth()) {
    if(songs.isEmpty()) {
        Box(Modifier.fillMaxWidth().padding(horizontal=28.dp,vertical=52.dp),contentAlignment=Alignment.Center) {
            EmptyCollectionHint("No hay canciones para mostrar","Cuando haya música disponible, aparecerá aquí",Icons.Default.MusicOff,secondary)
        }
    } else LazyColumn(modifier,contentPadding=PaddingValues(horizontal=10.dp,vertical=6.dp),verticalArrangement=Arrangement.spacedBy(3.dp)){
        items(songs,key={it.uri}){song->
            val isCurrent = song.uri == current
            SwipeQueueContainer(song,{enqueue(song)}) {
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp))
                        .background(if(isCurrent) AccentPurple.copy(alpha=if(dark).15f else .09f) else Color.Transparent)
                        .combinedClickable(onClick={play(song)},onLongClick={menu(song)})
                        .padding(horizontal=10.dp,vertical=7.dp),
                    verticalAlignment=Alignment.CenterVertically
                ){
                    Box {
                        if (cover(song).isNotBlank()) PlaylistCoverImage(cover(song),Modifier.size(50.dp).clip(RoundedCornerShape(12.dp)),"Carátula de ${song.title}",(if (dark) LunoraColors.surfaceAccentDark else LunoraColors.surfaceAccentLight),28.dp)
                        else Box(Modifier.size(50.dp).clip(RoundedCornerShape(12.dp)).background((if (dark) LunoraColors.surfaceAccentDark else LunoraColors.surfaceAccentLight)),contentAlignment=Alignment.Center){Icon(Icons.Default.Album,null,tint=AccentPurple,modifier=Modifier.size(28.dp))}
                        if(isCurrent) Box(Modifier.align(Alignment.BottomEnd).padding(3.dp).size(18.dp).clip(CircleShape).background(AccentPurple),contentAlignment=Alignment.Center){Icon(Icons.Default.VolumeUp,null,tint=Color.White,modifier=Modifier.size(12.dp))}
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)){
                        Text(song.title,color=if(isCurrent)AccentPurple else fg,fontWeight=FontWeight.Bold,maxLines=1,overflow=TextOverflow.Ellipsis)
                        Text("${song.artist} · ${time(song.duration)}",color=secondary,fontSize=12.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
                    }
                    if(song.uri in favorites) Icon(Icons.Default.Favorite,null,tint=AccentPink,modifier=Modifier.size(16.dp))
                    IconButton(onClick={menu(song)}){Icon(Icons.Default.MoreVert,"Más opciones",tint=secondary)}
                }
            }
        }
    }
}

@Composable private fun SectionHeading(title:String,subtitle:String,fg:Color,secondary:Color) {
    Row(Modifier.fillMaxWidth().padding(start=20.dp,end=20.dp,top=22.dp,bottom=8.dp),verticalAlignment=Alignment.Bottom) {
        Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(2.dp)) {
            Text(title,color=fg,fontSize=19.sp,fontWeight=FontWeight.ExtraBold)
            Text(subtitle,color=secondary,fontSize=11.sp)
        }
    }
}

@Composable private fun EmptyCollectionHint(title:String,subtitle:String,icon:androidx.compose.ui.graphics.vector.ImageVector,secondary:Color) {
    Column(Modifier.fillMaxWidth().padding(14.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(8.dp)) {
        Box(Modifier.size(58.dp).clip(RoundedCornerShape(19.dp)).background(AccentPurple.copy(alpha=.12f)),contentAlignment=Alignment.Center) {
            Icon(icon,null,tint=AccentLavender,modifier=Modifier.size(29.dp))
        }
        Text(title,color=MaterialTheme.colorScheme.onSurface,fontWeight=FontWeight.Bold)
        Text(subtitle,color=secondary,fontSize=12.sp,textAlign=androidx.compose.ui.text.style.TextAlign.Center)
    }
}

@Composable private fun HomeTile(title:String,sub:String,icon:androidx.compose.ui.graphics.vector.ImageVector,modifier:Modifier,accent:Color,dark:Boolean,fg:Color,secondary:Color,onClick:()->Unit){
    val tileSurface = if (dark) LunoraColors.surfaceAccentDark else LunoraColors.surfaceAccentLight
    Card(
        modifier=modifier.heightIn(min=76.dp).clickable(onClick=onClick),
        colors=CardDefaults.cardColors(containerColor=tileSurface, contentColor=fg),
        shape=RoundedCornerShape(18.dp),
        border=androidx.compose.foundation.BorderStroke(1.dp, if(dark) Color.White.copy(alpha=.07f) else LunoraColors.outlineLight.copy(alpha=.8f))
    ) {
        Row(Modifier.fillMaxWidth().padding(horizontal=13.dp, vertical=12.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(11.dp)) {
            Box(Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(accent.copy(alpha=.16f)),contentAlignment=Alignment.Center) {
                Icon(icon,null,tint=accent,modifier=Modifier.size(23.dp))
            }
            Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(2.dp)) {
                Text(title,color=fg,fontWeight=FontWeight.Bold,fontSize=13.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
                Text(sub,color=secondary,fontSize=10.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
            }
            Icon(Icons.Default.ChevronRight,null,tint=secondary.copy(alpha=.8f),modifier=Modifier.size(19.dp))
        }
    }
}
@Composable private fun PlaylistGalleryCard(playlist: Playlist, modifier: Modifier, fg: Color, secondary: Color, dark: Boolean, onClick: () -> Unit) {
    Column(modifier.clip(RoundedCornerShape(18.dp)).clickable(onClick = onClick).background((if (dark) LunoraColors.surfaceAccentDark else LunoraColors.surfaceAccentLight).copy(alpha=.48f)).padding(9.dp)) {
        if (playlist.cover.isNotBlank()) {
            PlaylistCoverImage(playlist.cover,Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(13.dp)),"Portada de ${playlist.name}",(if (dark) LunoraColors.surfaceAccentDark else LunoraColors.surfaceAccentLight),42.dp)
        } else {
            Box(Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(13.dp)).background(Brush.linearGradient(listOf(AccentPurple.copy(alpha=.24f),(if (dark) LunoraColors.surfaceAccentDark else LunoraColors.surfaceAccentLight)))),contentAlignment=Alignment.Center) {
                Icon(Icons.Default.QueueMusic,contentDescription=null,tint=AccentLavender,modifier=Modifier.size(42.dp))
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(playlist.name,color=fg,fontWeight=FontWeight.Bold,maxLines=1,overflow=TextOverflow.Ellipsis)
        Text("${playlist.songs.size} canciones",color=secondary,fontSize=12.sp,maxLines=1)
    }
}

@Composable private fun HomeRow(title:String,sub:String,icon:androidx.compose.ui.graphics.vector.ImageVector,fg:Color,secondary:Color,cover:String="",dark:Boolean,onClick:()->Unit){
    Row(
        Modifier.fillMaxWidth().padding(horizontal=12.dp,vertical=3.dp)
            .clip(RoundedCornerShape(17.dp)).clickable(onClick=onClick)
            .background((if (dark) LunoraColors.surfaceAccentDark else LunoraColors.surfaceAccentLight).copy(alpha=.58f))
            .padding(horizontal=13.dp,vertical=10.dp),
        verticalAlignment=Alignment.CenterVertically
    ){
        if(cover.isNotBlank()) PlaylistCoverImage(cover,Modifier.size(50.dp).clip(RoundedCornerShape(12.dp)),"Portada de $title",AccentPurple.copy(alpha=.12f),26.dp)
        else Box(Modifier.size(50.dp).clip(RoundedCornerShape(14.dp)).background(AccentPurple.copy(alpha=.14f)),contentAlignment=Alignment.Center){Icon(icon,null,tint=AccentPurple,modifier=Modifier.size(25.dp))}
        Spacer(Modifier.width(13.dp))
        Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(3.dp)){
            Text(title,color=fg,fontWeight=FontWeight.Bold,maxLines=1,overflow=TextOverflow.Ellipsis)
            Text(sub,color=secondary,fontSize=12.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
        }
        Icon(Icons.Default.ChevronRight,null,tint=secondary)
    }
}

@Composable
private fun PlaylistDialog(title:String,initialName:String,initialDesc:String,initialCover:String,onDismiss:()->Unit,onSave:(String,String,String)->Unit) {
    var name by remember { mutableStateOf(initialName) }
    var desc by remember { mutableStateOf(initialDesc) }
    var cover by remember { mutableStateOf(initialCover) }
    val context=LocalContext.current
    val scope=rememberCoroutineScope()
    var coverLoading by remember { mutableStateOf(false) }
    var coverError by remember { mutableStateOf(false) }
    val picker=rememberLauncherForActivityResult(ActivityResultContracts.GetContent()){uri->if(uri!=null){coverLoading=true;coverError=false;scope.launch{val saved=withContext(Dispatchers.IO){copyPlaylistCover(context,uri)};if(saved!=null)cover=saved else coverError=true;coverLoading=false}}}
    androidx.compose.ui.window.Dialog(onDismissRequest={if(!coverLoading) onDismiss()},properties=androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth=false)) {
        Surface(modifier=Modifier.fillMaxWidth(0.92f).heightIn(max=640.dp),shape=RoundedCornerShape(26.dp),color=Panel,tonalElevation=10.dp) {
            Column(Modifier.padding(22.dp),verticalArrangement=Arrangement.spacedBy(14.dp)) {
                Row(verticalAlignment=Alignment.CenterVertically) {
                    Box(Modifier.size(48.dp).clip(RoundedCornerShape(15.dp)).background(AccentPurple.copy(alpha=.18f)),contentAlignment=Alignment.Center) {
                        Icon(Icons.Default.QueueMusic,null,tint=AccentLavender,modifier=Modifier.size(27.dp))
                    }
                    Spacer(Modifier.width(13.dp))
                    Column(Modifier.weight(1f)) {
                        Text(title,color=Color.White,fontSize=22.sp,fontWeight=FontWeight.ExtraBold)
                        Text(if(initialName.isBlank()) "Crea un espacio para tu música" else "Personaliza tu colección",color=Gray,fontSize=12.sp)
                    }
                    IconButton(onClick=onDismiss){Icon(Icons.Default.Close,"Cerrar",tint=Gray)}
                }
                Box(Modifier.fillMaxWidth().height(110.dp).clip(RoundedCornerShape(18.dp)).background(Brush.linearGradient(listOf(LunoraColors.infoSurfaceDark,LunoraColors.dialogGradientEnd))),contentAlignment=Alignment.Center) {
                    if(cover.isNotBlank()) PlaylistCoverImage(cover,Modifier.fillMaxSize(),"Vista previa de portada",LunoraColors.inputSurfaceDark,35.dp)
                    else Column(horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(5.dp)) { Icon(Icons.Default.MusicNote,null,tint=AccentLavender,modifier=Modifier.size(35.dp)); Text("Tu playlist",color=Color.White,fontWeight=FontWeight.SemiBold); Text("Puedes cambiar la portada cuando quieras",color=Gray,fontSize=11.sp) }
                }
                OutlinedTextField(value=name,onValueChange={name=it},modifier=Modifier.fillMaxWidth(),label={Text("Nombre de la playlist")},placeholder={Text("Por ejemplo: Favoritas de noche")},singleLine=true,shape=RoundedCornerShape(14.dp),leadingIcon={Icon(Icons.Default.Edit,null)},colors=OutlinedTextFieldDefaults.colors(focusedTextColor=Color.White,unfocusedTextColor=Color.White,focusedContainerColor=LunoraColors.inputSurfaceDark,unfocusedContainerColor=LunoraColors.inputSurfaceDark,focusedBorderColor=AccentPurple,unfocusedBorderColor=Gray.copy(alpha=.5f),focusedLabelColor=AccentPurple,unfocusedLabelColor=Gray,cursorColor=AccentPurple))
                OutlinedTextField(value=desc,onValueChange={desc=it},modifier=Modifier.fillMaxWidth(),label={Text("Descripción (opcional)")},placeholder={Text("¿Qué canciones reúne?")},minLines=2,maxLines=3,shape=RoundedCornerShape(14.dp),colors=OutlinedTextFieldDefaults.colors(focusedTextColor=Color.White,unfocusedTextColor=Color.White,focusedContainerColor=LunoraColors.inputSurfaceDark,unfocusedContainerColor=LunoraColors.inputSurfaceDark,focusedBorderColor=AccentPurple,unfocusedBorderColor=Gray.copy(alpha=.5f),focusedLabelColor=AccentPurple,unfocusedLabelColor=Gray,cursorColor=AccentPurple))
                OutlinedButton(onClick={picker.launch("image/*")},enabled=!coverLoading,modifier=Modifier.fillMaxWidth(),shape=RoundedCornerShape(14.dp)) {
                    Icon(Icons.Default.Image,null);Spacer(Modifier.width(8.dp));Text(when { coverLoading -> "Guardando portada…"; cover.isBlank() -> "Elegir imagen de portada"; else -> "Cambiar imagen de portada" })
                }
                if (coverError) Text("No se pudo guardar la imagen seleccionada.", color=AccentPink, fontSize=12.sp)
                Row(horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick=onDismiss,enabled=!coverLoading,modifier=Modifier.weight(1f),shape=RoundedCornerShape(14.dp)){Text("Cancelar")}
                    Button(onClick={onSave(name.trim(),desc.trim(),cover)},enabled=name.isNotBlank()&&!coverLoading,modifier=Modifier.weight(1f),shape=RoundedCornerShape(14.dp),colors=ButtonDefaults.buttonColors(containerColor=AccentPurple,contentColor=Color.White)){Icon(Icons.Default.Check,null);Spacer(Modifier.width(6.dp));Text("Guardar")}
                }
            }
        }
    }
}

@Composable
private fun SettingsPage(
    theme: String, section: String?, onSection: (String?) -> Unit, onTheme: (String) -> Unit,
    crossfade: Float, onCrossfade: (Float) -> Unit, mono: Boolean, onMono: (Boolean) -> Unit,
    normalize: Boolean, onNormalize: (Boolean) -> Unit, volume: String, onVolume: (String) -> Unit,
    eq: Boolean, onEq: (Boolean) -> Unit, eqBands: List<Float>, onBand: (Int, Float) -> Unit, songCount: Int, songBytes: Long, appBytes: Long,
    cacheBytes: Long, storageRefreshKey: Int, onCache: () -> Unit, onClearData: () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val dark = when (theme) { "light" -> false; "system" -> systemDark; else -> true }
    val fg = if (dark) Color.White else LunoraColors.textPrimarySettingsLight
    val sec = if (dark) LunoraColors.textSecondaryDark else LunoraColors.textSecondarySettingsLight
    val card = if (dark) Panel else Color.White
    val storage = remember(storageRefreshKey) {
        runCatching {
            val stat = StatFs(Environment.getDataDirectory().path)
            val totalBytes = stat.blockCountLong * stat.blockSizeLong
            val freeBytes = stat.availableBlocksLong * stat.blockSizeLong
            Triple(totalBytes, freeBytes, (totalBytes - freeBytes).coerceAtLeast(0L))
        }.getOrElse { Triple(0L, 0L, 0L) }
    }
    val total = storage.first
    val free = storage.second
    val used = storage.third
    val usage = if (total > 0L) (used.toFloat() / total.toFloat()).coerceIn(0f, 1f) else 0f

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (section != null) IconButton(onClick = { onSection(null) }) { Icon(Icons.Default.ArrowBack, "Volver", tint = fg) }
                Column(Modifier.weight(1f)) {
                    Text(if (section == null) "Configuración" else section, color = fg, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
                    Text(if (section == null) "Personaliza Lunora" else "Ajustes de " + section, color = sec, fontSize = 13.sp)
                }
            }
        }
        if (section == null) {
            item { SettingsCategory("Apariencia", "Tema y aspecto de la aplicación", Icons.Default.Palette, fg, sec, card, dark) { onSection("Apariencia") } }
            item { SettingsCategory("Reproducción", "Fundido entre canciones, normalización, audio mono y ecualizador", Icons.Default.GraphicEq, fg, sec, card, dark) { onSection("Reproducción") } }
            item { SettingsCategory("Almacenamiento", "Espacio del dispositivo, música y caché", Icons.Default.Storage, fg, sec, card, dark) { onSection("Almacenamiento") } }
            item { SettingsCategory("Datos y privacidad", "Borrar caché o datos locales", Icons.Default.Security, fg, sec, card, dark) { onSection("Datos y privacidad") } }
            item { SettingsCategory("Acerca de", "Versión y detalles de Lunora", Icons.Default.Info, fg, sec, card, dark) { onSection("Acerca de") } }
        } else when (section) {
            "Apariencia" -> item {
                Card(colors = CardDefaults.cardColors(containerColor = card)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Tema de la aplicación", color = fg, fontWeight = FontWeight.Bold)
                        listOf("Sistema" to "system", "Oscuro" to "dark", "Claro" to "light").forEach { (label, key) ->
                            Row(Modifier.fillMaxWidth().clickable { onTheme(key) }.padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(label, color = fg, modifier = Modifier.weight(1f))
                                RadioButton(selected = theme == key, onClick = { onTheme(key) }, colors = RadioButtonDefaults.colors(selectedColor = AccentPurple))
                            }
                        }
                        HorizontalDivider(color = AccentLavender.copy(alpha = .25f))
                        Text("Identidad Lunora", color = fg, fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(24.dp).clip(RoundedCornerShape(6.dp)).background(AccentPurple))
                            Box(Modifier.size(24.dp).clip(RoundedCornerShape(6.dp)).background(AccentSky))
                            Box(Modifier.size(24.dp).clip(RoundedCornerShape(6.dp)).background(AccentPink))
                            Text("Morado con detalles celestes y rosas", color = sec)
                        }
                    }
                }
            }
            "Reproducción" -> item {
                Card(colors = CardDefaults.cardColors(containerColor = card)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Fundido entre canciones: " + crossfade.toInt() + " s", color = fg, fontWeight = FontWeight.SemiBold)
                        Slider(value = crossfade, onValueChange = onCrossfade, valueRange = 0f..12f, steps = 11, colors = SliderDefaults.colors(thumbColor = AccentPurple, activeTrackColor = AccentPurple))
                        Text("Baja el volumen al final de la canción y lo recupera gradualmente al empezar la siguiente. No superpone dos canciones.", color = sec, fontSize = 12.sp)
                        HorizontalDivider(color = AccentLavender.copy(alpha = .2f))
                        SettingsSwitch("Audio mono", "Mezcla los canales izquierdo y derecho y reproduce la mezcla por ambos lados.", mono, onMono, fg, sec)
                        SettingsSwitch("Normalización de sonoridad", "Ajusta la ganancia durante la reproducción para reducir diferencias de volumen entre canciones y limitar picos.", normalize, onNormalize, fg, sec)
                        Text("Nivel de volumen", color = fg, fontWeight = FontWeight.SemiBold)
                        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Bajo", "Normal", "Alto").forEach { FilterChip(selected = volume == it, onClick = { onVolume(it) }, label = { Text(it) }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AccentPurple.copy(alpha = .2f), selectedLabelColor = fg)) }
                        }
                        SettingsSwitch("Ecualizador", "Ajusta el sonido durante la reproducción.", eq, onEq, fg, sec)
                        if (eq) {
                            Text("Ecualizador",color=fg,fontSize=18.sp,fontWeight=FontWeight.Bold)
                            val eqRange = PlaybackAudioEffects.bandLevelRangeDb() ?: (-15f..15f)
                            val actualFrequencies = PlaybackAudioEffects.bandCenterFrequenciesHz()
                            val fallbackFrequencies = listOf(60, 230, 910, 3600, 14000)
                            val frequencies = (actualFrequencies.ifEmpty { fallbackFrequencies }).take(eqBands.size)
                            val presets=listOf("Normal" to listOf(0,0,0,0,0),"Rock" to listOf(5,3,-1,3,5),"Pop" to listOf(-2,2,4,2,-1),"Bajos" to listOf(7,5,2,0,0),"Voz" to listOf(-2,0,3,4,3))
                            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(7.dp)){presets.forEach{(name,values)->
                                val supportedValues = values.take(frequencies.size).map { it.toFloat().coerceIn(eqRange.start, eqRange.endInclusive) }
                                FilterChip(selected=eqBands.take(frequencies.size).map{it.toInt()}==supportedValues.map{it.toInt()},onClick={supportedValues.forEachIndexed{index,value->onBand(index,value)}},label={Text(name)})
                            }}
                            Row(Modifier.fillMaxWidth().height(320.dp),horizontalArrangement=Arrangement.SpaceEvenly,verticalAlignment=Alignment.CenterVertically) {
                                eqBands.take(frequencies.size).forEachIndexed { index,value ->
                                    val frequencyLabel = if (frequencies[index] >= 1000) "%.1fk".format(Locale.getDefault(), frequencies[index] / 1000f).removeSuffix(".0k") else frequencies[index].toString()
                                    Column(Modifier.weight(1f),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center) {
                                        Text("%+.0f dB".format(Locale.getDefault(), value.coerceIn(eqRange.start, eqRange.endInclusive)),color=AccentPurple,fontSize=12.sp,fontWeight=FontWeight.Bold)
                                        VerticalEqualizerSlider(
                                            value = value.coerceIn(eqRange.start, eqRange.endInclusive),
                                            onValueChange = { onBand(index, it.coerceIn(eqRange.start, eqRange.endInclusive)) },
                                            modifier = Modifier.fillMaxWidth().height(290.dp),
                                            valueRange = eqRange
                                        )
                                        Text(frequencyLabel,color=sec,fontSize=11.sp,fontWeight=FontWeight.SemiBold)
                                    }
                                }
                            }
                            Text("Ajustes aplicados al efecto Equalizer de Android cuando el dispositivo lo admite.",color=sec,fontSize=11.sp)
                        }
                    }
                }
            }
            "Almacenamiento" -> item {
                Card(colors = CardDefaults.cardColors(containerColor = card)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Almacenamiento del dispositivo", color = fg, fontWeight = FontWeight.Bold)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Usado", color = sec, fontSize = 13.sp)
                            Text(if (total > 0) bytes(used) else "No disponible", color = fg, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        }
                        val appFraction=if(total>0)(appBytes.toFloat()/total.toFloat()).coerceIn(0f,1f) else 0f
                        val songFraction=if(total>0)(songBytes.toFloat()/total.toFloat()).coerceIn(0f,1f) else 0f
                        val otherFraction=(usage-appFraction-songFraction).coerceIn(0f,1f)
                        val freeFraction=(1f-appFraction-songFraction-otherFraction).coerceIn(0f,1f)
                        val segmentSum=(appFraction+songFraction+otherFraction+freeFraction).coerceAtLeast(0.0001f)
                        Row(Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(8.dp))){
                            Box(Modifier.weight((appFraction/segmentSum).coerceAtLeast(0.0001f)).fillMaxHeight().background(LunoraColors.storageApp))
                            Box(Modifier.weight((songFraction/segmentSum).coerceAtLeast(0.0001f)).fillMaxHeight().background(LunoraColors.storageMusic))
                            Box(Modifier.weight((otherFraction/segmentSum).coerceAtLeast(0.0001f)).fillMaxHeight().background(AccentPurple.copy(alpha=.65f)))
                            Box(Modifier.weight((freeFraction/segmentSum).coerceAtLeast(0.0001f)).fillMaxHeight().background(AccentLavender.copy(alpha=.12f)))
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(if (total > 0) (usage * 100).toInt().toString() + "% utilizado" else "Sin datos", color = AccentPurple, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Text("Disponible: " + if (total > 0) bytes(free) else "—", color = sec, fontSize = 12.sp)
                        }
                        Text("Capacidad total: " + if (total > 0) bytes(total) else "No disponible", color = sec, fontSize = 12.sp)
                        HorizontalDivider(color = AccentLavender.copy(alpha = .2f))
                        StorageRow("Canciones indexadas", songCount.toString(), fg, sec)
                        StorageRow("Tamaño de canciones", bytes(songBytes), fg, sec)
                        StorageRow("Datos internos de la app", bytes(appBytes), fg, sec)
                        StorageRow("Caché de la app", bytes(cacheBytes), fg, sec)
                        Text("La barra refleja el almacenamiento que Android expone para el volumen principal; puede incluir datos del sistema y otras aplicaciones.", color = sec, fontSize = 12.sp)
                        OutlinedButton(onClick = onCache, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.DeleteSweep, null); Spacer(Modifier.width(8.dp)); Text("Limpiar caché") }
                    }
                }
            }
            "Datos y privacidad" -> item {
                Card(colors = CardDefaults.cardColors(containerColor = card)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Administración de datos", color = fg, fontWeight = FontWeight.Bold)
                        Text("Limpiar caché elimina archivos temporales. Limpiar los datos locales restablece playlists, favoritos y preferencias; no borra las canciones originales.", color = sec, fontSize = 13.sp)
                        OutlinedButton(onClick = onCache, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.DeleteSweep, null); Spacer(Modifier.width(8.dp)); Text("Limpiar caché") }
                        Button(onClick = onClearData, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = AccentPurple, contentColor = Color.White)) { Icon(Icons.Default.DeleteForever, null); Spacer(Modifier.width(8.dp)); Text("Restablecer datos de la app") }
                    }
                }
            }
            "Acerca de" -> item {
                Card(colors = CardDefaults.cardColors(containerColor = card)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Image(painter = painterResource(R.drawable.lunora_imagotipo), contentDescription = "Imagotipo de Lunora", modifier = Modifier.fillMaxWidth().height(112.dp), contentScale = androidx.compose.ui.layout.ContentScale.Fit)
                        Text("Versión 0.1.0 Beta", color = AccentPurple, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsCategory(title: String, description: String, icon: androidx.compose.ui.graphics.vector.ImageVector, fg: Color, sec: Color, card: Color, dark: Boolean, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick), colors = CardDefaults.cardColors(containerColor = card), shape = RoundedCornerShape(16.dp)) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(46.dp).clip(RoundedCornerShape(13.dp)).background(AccentPurple.copy(alpha = .14f)), contentAlignment = Alignment.Center) { Icon(icon, null, tint = AccentPurple) }
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) { Text(title, color = fg, fontWeight = FontWeight.SemiBold); Spacer(Modifier.height(3.dp)); Text(description, color = sec, fontSize = 12.sp) }
            Icon(Icons.Default.ChevronRight, null, tint = sec)
        }
    }
}

@Composable
private fun SettingsSwitch(title: String, description: String, checked: Boolean, onChecked: (Boolean) -> Unit, fg: Color, sec: Color) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f).padding(end = 10.dp)) { Text(title, color = fg, fontWeight = FontWeight.SemiBold); Text(description, color = sec, fontSize = 12.sp) }
        Switch(checked = checked, onCheckedChange = onChecked, colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = AccentPurple))
    }
}

@Composable
private fun StorageRow(label: String, value: String, fg: Color, sec: Color) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text(label, color = sec, fontSize = 13.sp); Text(value, color = fg, fontWeight = FontWeight.SemiBold, fontSize = 13.sp) }
}
