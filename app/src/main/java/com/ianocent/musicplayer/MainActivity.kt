package com.ianocent.musicplayer
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.VerticalAlignBottom
import androidx.compose.material.icons.rounded.VerticalAlignTop
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DragHandle
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MicNone
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.SentimentDissatisfied
import androidx.compose.material.icons.rounded.SentimentVerySatisfied
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SlowMotionVideo
import com.ianocent.musicplayer.ui.glass.glassIconBackdrop
import com.ianocent.musicplayer.ui.glass.isAppInDark
import com.ianocent.musicplayer.ui.glass.nounIcon
import com.ianocent.musicplayer.data.IanDeepLinks



import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.IntentSenderRequest
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateOffsetAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size as GeomSize
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.zIndex
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import com.ianocent.musicplayer.data.Song
import com.ianocent.musicplayer.data.SettingsStore
import com.ianocent.musicplayer.data.StreamSources
import com.ianocent.musicplayer.data.ElementRect
import com.ianocent.musicplayer.ui.AddSongsToPlaylistDialog
import com.ianocent.musicplayer.ui.AlbumRow
import com.ianocent.musicplayer.ui.ArtistRow
import com.ianocent.musicplayer.ui.CreatePlaylistDialog
import com.ianocent.musicplayer.ui.EditPlaylistDialog
import com.ianocent.musicplayer.ui.NowPlayingScreen
import com.ianocent.musicplayer.ui.player.PlayerHost
import com.ianocent.musicplayer.ui.PlaylistSelectionDialog
import com.ianocent.musicplayer.ui.NavState
import com.ianocent.musicplayer.ui.VolumeSliderPanel
import com.ianocent.musicplayer.ui.tabs.StreamTabContent
import com.ianocent.musicplayer.ui.SongRow
import com.ianocent.musicplayer.ui.SortAndSmartPlaylistRow
import com.ianocent.musicplayer.ui.SwipeablePlaylistCard
import com.ianocent.musicplayer.ui.SwipeableSongRow
import com.ianocent.musicplayer.ui.theme.IanPlayerTheme
import com.ianocent.musicplayer.ui.glass.IanGlassConfig
import com.ianocent.musicplayer.ui.glass.IanGlassSurface
import com.ianocent.musicplayer.ui.glass.rememberGlassConfig
import com.ianocent.musicplayer.viewmodel.MusicViewModel
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState
import java.util.concurrent.TimeUnit
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.ui.unit.IntOffset
import com.ianocent.musicplayer.ui.motion.MotionTokens
import androidx.compose.ui.graphics.compositeOver
import kotlin.math.roundToInt
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalConfiguration
import androidx.activity.compose.BackHandler
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarResult
import androidx.compose.ui.tooling.preview.Preview
import timber.log.Timber

private data class SocialMenuItem(val label: String, val url: String, val bgColor: Color, val textColor: Color)
private val socialMenuItems = listOf(
    SocialMenuItem("Facebook", "https://web.facebook.com/ianocents", Color(0xFF1877F2), Color(0xFF1877F2)),
    SocialMenuItem("Instagram", "https://www.instagram.com/ianocent/", Color(0xFFE4405F), Color(0xFFE4405F)),
    SocialMenuItem("TikTok", "https://www.tiktok.com/@ianocent", Color(0xFF010101), Color.Transparent),
)

@Composable
private fun FacebookIcon(modifier: Modifier = Modifier, tint: Color = Color(0xFF1877F2)) {
    Canvas(modifier = modifier) {
        val w = size.width
        val corner = w * 0.28f
        val sw = w * 0.12f
        drawRoundRect(tint, cornerRadius = CornerRadius(corner))
        drawRoundRect(Color.White, topLeft = Offset(w * 0.43f, w * 0.20f), size = GeomSize(sw, w * 0.60f), cornerRadius = CornerRadius(sw / 2))
        drawRoundRect(Color.White, topLeft = Offset(w * 0.43f, w * 0.35f), size = GeomSize(w * 0.32f, sw), cornerRadius = CornerRadius(sw / 2))
        drawRoundRect(Color.White, topLeft = Offset(w * 0.43f, w * 0.50f), size = GeomSize(w * 0.20f, sw), cornerRadius = CornerRadius(sw / 2))
    }
}

@Composable
private fun InstagramIcon(modifier: Modifier = Modifier, tint: Color = Color(0xFFE4405F)) {
    Canvas(modifier = modifier) {
        val w = size.width
        val stroke = w * 0.08f
        val inset = stroke / 2 + w * 0.04f
        val sz = w - inset * 2
        drawRoundRect(tint, topLeft = Offset(inset, inset), size = GeomSize(sz, sz), cornerRadius = CornerRadius(w * 0.25f), style = Stroke(stroke))
        drawCircle(tint, radius = w * 0.18f, center = Offset(w / 2, w / 2), style = Stroke(stroke))
        drawCircle(tint, radius = w * 0.04f, center = Offset(w * 0.74f, w * 0.26f))
    }
}

@Composable
private fun TikTokIcon(modifier: Modifier = Modifier, tint: Color = Color.White) {
    Canvas(modifier = modifier) {
        val w = size.width
        val path = Path().apply {
            addOval(Rect(offset = Offset(w * 0.25f, w * 0.48f), size = GeomSize(w * 0.30f, w * 0.26f)))
            moveTo(w * 0.48f, w * 0.50f)
            lineTo(w * 0.48f, w * 0.15f)
            moveTo(w * 0.48f, w * 0.15f)
            cubicTo(w * 0.65f, w * 0.18f, w * 0.72f, w * 0.32f, w * 0.54f, w * 0.40f)
        }
        drawPath(path, tint, style = Stroke(width = w * 0.10f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

class MainActivity : ComponentActivity() {
    /** Raw deep-link URI waiting to be consumed by the Compose tree. */
    private val pendingDeepLink = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Only consume the launch link on a fresh start; config changes (rotation)
        // recreate the activity with the same intent and must not replay it.
        if (savedInstanceState == null) pendingDeepLink.value = intent?.dataString
        enableEdgeToEdge()
        setContent {
            val viewModel: MusicViewModel = viewModel()
            val systemUiController = rememberSystemUiController()
            val isDarkMode by viewModel.isDarkMode.collectAsState()

            LaunchedEffect(isDarkMode) {
                systemUiController.setSystemBarsColor(
                    color = Color.Transparent,
                    darkIcons = !isDarkMode,
                    isNavigationBarContrastEnforced = false
                )
            }

            IanPlayerTheme(darkTheme = isDarkMode, dynamicColor = false) {
                val animatedScaffoldBg by animateColorAsState(
                    targetValue = MaterialTheme.colorScheme.background,
                    animationSpec = tween(500),
                    label = "scaffoldBgAnim"
                )

                val snackbarHostState = remember { SnackbarHostState() }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = animatedScaffoldBg,
                    snackbarHost = { SnackbarHost(snackbarHostState) }
                ) { innerPadding ->
                    AppNavHost(
                        viewModel = viewModel,
                        innerPadding = innerPadding,
                        snackbarHostState = snackbarHostState,
                        deepLink = pendingDeepLink.value,
                        onDeepLinkHandled = { pendingDeepLink.value = null }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        // Only replace the pending link when this intent actually carries one;
        // otherwise launcher taps would wipe a link that is still being handled.
        intent.dataString?.let { pendingDeepLink.value = it }
    }
}

@Composable
fun FastScroller(
    listState: androidx.compose.foundation.lazy.LazyListState,
    letters: List<String>,
    color: Color,
    modifier: Modifier = Modifier
) {
    if (listState.layoutInfo.totalItemsCount <= 0 || letters.isEmpty()) return

    var isDragging by remember { mutableStateOf(false) }
    var tooltipLetter by remember { mutableStateOf("") }
    var containerHeightPx by remember { mutableStateOf(0f) }
    val coroutineScope = rememberCoroutineScope()
    val density = androidx.compose.ui.platform.LocalDensity.current

    val scrollFraction by remember {
        derivedStateOf {
            val idx = listState.firstVisibleItemIndex / listState.layoutInfo.totalItemsCount.toFloat()
            idx.coerceIn(0f, 1f)
        }
    }

    val letterFraction by remember(listState) {
        derivedStateOf {
            val total = listState.layoutInfo.totalItemsCount
            if (total <= 0) 0f
            else listState.firstVisibleItemIndex.toFloat() / total
        }
    }

    Box(
        modifier = modifier
            .fillMaxHeight()
            .width(36.dp)
            .onGloballyPositioned { containerHeightPx = it.size.height.toFloat() }
            .pointerInput(letters) {
                detectVerticalDragGestures(
                    onDragStart = { isDragging = true },
                    onDragEnd = { isDragging = false },
                    onDragCancel = { isDragging = false },
                    onVerticalDrag = { change, _ ->
                        change.consume()
                        if (containerHeightPx > 0) {
                            val fraction = (change.position.y / containerHeightPx).coerceIn(0f, 1f)
                            val letterIdx = (fraction * (letters.size - 1)).toInt()
                                .coerceIn(0, letters.size - 1)
                            tooltipLetter = letters[letterIdx]
                            coroutineScope.launch {
                                val targetIdx =
                                    listState.layoutInfo.totalItemsCount * fraction.toDouble()
                                listState.scrollToItem(targetIdx.toInt())
                            }
                        }
                    }
                )
            },
        contentAlignment = Alignment.TopCenter
    ) {
        val totalItems = listState.layoutInfo.totalItemsCount
        val visibleCount = listState.layoutInfo.visibleItemsInfo.size.coerceAtLeast(1)
        val thumbFraction = (visibleCount.toFloat() / totalItems).coerceIn(0.06f, 1f)
        val thumbHeightDp = with(density) { (containerHeightPx * thumbFraction).toDp() }
        val offsetYDp = with(density) { (containerHeightPx * letterFraction * (1 - thumbFraction)).toDp() }
        val tooltipOffsetY = with(density) { (-(containerHeightPx / 2f) + containerHeightPx * letterFraction).toDp() }

        Box(
            modifier = Modifier
                .padding(end = 12.dp)
                .offset(y = offsetYDp)
                .width(4.dp)
                .height(thumbHeightDp.coerceAtLeast(32.dp))
                .clip(RoundedCornerShape(2.dp))
                .background(color.copy(alpha = if (isDragging) 0.9f else 0.35f))
        )

        if (isDragging && tooltipLetter.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(x = (-28).dp, y = tooltipOffsetY)
                    .size(52.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(color),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    tooltipLetter,
                    fontWeight = FontWeight.Bold,
                    fontSize = MaterialTheme.typography.headlineSmall.fontSize,
                    color = Color.White
                )
            }
        }
    }
}


@Composable
fun AppNavHost(
    viewModel: MusicViewModel,
    innerPadding: PaddingValues,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    deepLink: String? = null,
    onDeepLinkHandled: () -> Unit = {}
) {
    var showNowPlaying by remember { mutableStateOf(false) }
    var miniAlbumArtRect by remember { mutableStateOf<ElementRect?>(null) }
    // Motion prefs toggle with the player transition so accessibility settings
    // rewire the open/close animation instead of jumping back to the raw one.
    val reduceMotion by viewModel.reduceMotion.collectAsState()
    val motionScale by viewModel.motionScale.collectAsState()

    LaunchedEffect(deepLink) {
        val raw = deepLink ?: return@LaunchedEffect
        onDeepLinkHandled()

        val uri = runCatching { Uri.parse(raw) }.getOrNull()
        val request = uri?.let { IanDeepLinks.parse(it) }
        if (request == null) {
            snackbarHostState.showSnackbar("Link IanPlayer tidak dikenali")
            return@LaunchedEffect
        }

        val song = viewModel.resolveDeepLinkSong(request.videoId, request.preferVideo)
        if (song == null) {
            snackbarHostState.showSnackbar("Gagal membuka link. Cek koneksi lalu coba lagi.")
            return@LaunchedEffect
        }

        viewModel.setQueue(listOf(song), startSong = song)
        showNowPlaying = true
    }

    Box(modifier = Modifier.fillMaxSize()) {
        ListingScreen(
            isNowPlayingVisible = showNowPlaying,
            snackbarHostState = snackbarHostState,
            viewModel = viewModel,
            modifier = Modifier.padding(innerPadding),
            onNowPlayingClick = { showNowPlaying = true },
            onMiniPlayerLayout = { albumRect, _ ->
                miniAlbumArtRect = albumRect
            }
        )

        AnimatedVisibility(
            visible = showNowPlaying,
            enter = fadeIn(
                animationSpec = MotionTokens.scaledTween<Float>(MotionTokens.STANDARD, motionScale, reduceMotion)
            ) + slideInVertically(
                // The hero morph inside the player carries the artwork; the
                // host transition only eases the rest of the screen up so the
                // two read as one continuous gesture, not two competing fades.
                // T infers from slideInVertically's IntOffset spec position.
                animationSpec = MotionTokens.scaledTween(MotionTokens.EXPRESSIVE, motionScale, reduceMotion),
                initialOffsetY = { it / 24 }
            ),
            exit = fadeOut(
                animationSpec = MotionTokens.scaledTween<Float>(MotionTokens.EXPRESSIVE, motionScale, reduceMotion, easing = MotionTokens.easeInOut)
            ),
            modifier = Modifier.zIndex(1f)
        ) {
            PlayerHost(
                viewModel = viewModel,
                onBack = { showNowPlaying = false },
                initialAlbumArtRect = miniAlbumArtRect
            )
        }
    }
}

@Composable
fun ListingScreen(
    viewModel: MusicViewModel,
    modifier: Modifier = Modifier,
    onNowPlayingClick: () -> Unit,
    onMiniPlayerLayout: (albumArtRect: ElementRect, progressRect: ElementRect) -> Unit = { _, _ -> },
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    isNowPlayingVisible: Boolean = false
) {
    var hasPermission by remember { mutableStateOf(false) }
    val ctx = androidx.compose.ui.platform.LocalContext.current

    val storagePermission = if (Build.VERSION.SDK_INT >= 33)
        Manifest.permission.READ_MEDIA_AUDIO
    else
        Manifest.permission.READ_EXTERNAL_STORAGE

    // Unified permission request — storage + notifications
    val requiredPermissions = buildList {
        add(storagePermission)
        if (Build.VERSION.SDK_INT >= 33) {
            add(Manifest.permission.POST_NOTIFICATIONS)
        }
    }.toTypedArray()

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val storageGranted = results[storagePermission] == true
        val notifGranted = results[Manifest.permission.POST_NOTIFICATIONS] != false

        Timber.d("Permissions: storage=$storageGranted, notifications=$notifGranted")
        hasPermission = storageGranted
        if (storageGranted) viewModel.loadSongs()
    }

    LaunchedEffect(Unit) {
        // Check if all permissions already granted
        val allGranted = requiredPermissions.all {
            ctx.checkSelfPermission(it) == PackageManager.PERMISSION_GRANTED
        }
        if (allGranted) {
            Timber.d("All permissions already granted")
            hasPermission = true
            viewModel.loadSongs()
        } else {
            Timber.d("Requesting permissions")
            permissionLauncher.launch(requiredPermissions)
        }
    }

    val songs by viewModel.songs.collectAsState()
    val isLoadingSongs by viewModel.isLoadingSongs.collectAsState()
    val currentSong by viewModel.currentSong.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val currentPosition by viewModel.currentPosition.collectAsState()
    val duration by viewModel.duration.collectAsState()
    val isDarkMode by viewModel.isDarkMode.collectAsState()
    val ambientColor by viewModel.ambientColor.collectAsState()
    val showRecapBanner by viewModel.showRecapBanner.collectAsState()
    val monthlyRecap by viewModel.monthlyRecap.collectAsState()
    val showRecapCard by viewModel.showRecapCard.collectAsState()
    val mostPlayedSongs by viewModel.mostPlayedSongs.collectAsState()
    val recentlyAddedSongs by viewModel.recentlyAddedSongs.collectAsState()
    val neverPlayedSongs by viewModel.neverPlayedSongs.collectAsState()
    var selectedSmartPlaylist by remember { mutableIntStateOf(-1) }

    val navState = remember { NavState() }
    var searchQuery by remember { mutableStateOf("") }
    var isSearchActive by remember { mutableStateOf(false) }

    val showListeningPill = viewModel.showListeningPill.collectAsState().value
    val miniLayoutIndex = viewModel.miniLayoutIndex.collectAsState().value
    val isPillAtBottom = viewModel.isPillAtBottom.collectAsState().value
    val isVoiceAssistantEnabled by viewModel.isVoiceAssistantEnabled.collectAsState()
    val userName by viewModel.userName.collectAsState()
    val avatarUri by viewModel.avatarUri.collectAsState()
    val bannerUri by viewModel.bannerUri.collectAsState()
    val tabOrder by viewModel.tabOrder.collectAsState()
    val reduceMotion by viewModel.reduceMotion.collectAsState()
    val motionScale by viewModel.motionScale.collectAsState()
    val crossfadeMs by viewModel.crossfadeMs.collectAsState()
    val glassEnabled by viewModel.glassEnabled.collectAsState()
    val glassBlur by viewModel.glassBlur.collectAsState()
    val glassVibrancy by viewModel.glassVibrancy.collectAsState()
    val canvasFadeBeforeUpnext by viewModel.canvasFadeBeforeUpnext.collectAsState()
    val spotifySpDc by viewModel.spotifySpDc.collectAsState()
    val parsedTabOrder = remember(tabOrder) { tabOrder.split(",") }
    var showPlaylistSelectionDialog by remember { mutableStateOf<Song?>(null) }

    val isPreview = androidx.compose.ui.platform.LocalInspectionMode.current

    // ---- Voice Search ----
    var isListening by remember { mutableStateOf(false) }
    var isIdentifying by remember { mutableStateOf(false) }
    val voicePermission = Manifest.permission.RECORD_AUDIO
    var rmsLevel by remember { mutableFloatStateOf(0f) }
    var voiceText by remember { mutableStateOf("") }

    val musicRecognitionManager = remember {
        if (isPreview) null else MusicRecognitionManager(ctx)
    }

    // Use var to break circular reference between startSongRecognition and voiceManager
    var _voiceManager: VoiceRecognitionManager? = null

    fun startSongRecognition() {
        isListening = false
        isIdentifying = true
        voiceText = ""
        _voiceManager?.stopListening()
        musicRecognitionManager?.start(
            durationMs = 8_000,
            onResult = { result ->
                isIdentifying = false
                if (result != null) {
                    searchQuery = "${result.artist} ${result.title}"
                    isSearchActive = true
                    navState.selectTab(parsedTabOrder.indexOf("stream").coerceAtLeast(0))
                }
            },
            onRmsChanged = { level -> rmsLevel = level }
        )
    }

    val voiceManager = remember {
        if (isPreview) null
        else VoiceRecognitionManager(
            context = ctx,
            onResults = { text ->
                searchQuery = text
                isSearchActive = true
                navState.selectTab(parsedTabOrder.indexOf("stream").coerceAtLeast(0))
            },
            onPartialResults = { text -> voiceText = text },
            onError = { isListening = false },
            onRmsChanged = { level -> rmsLevel = level },
            onListeningStateChanged = { listening -> isListening = listening },
            onSpeechFailed = { startSongRecognition() }
        ).also { _voiceManager = it }
    }

    val voicePermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            voiceText = ""
            rmsLevel = 0f
            voiceManager?.startListening()
        }
    }

    // ---- SAF (Storage Access Framework) permission handler for edit/delete ----
    val safLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            // Permission granted — retry pending operation
            viewModel.pendingUpdateInfo?.let { pending ->
                viewModel.updateSongInfo(pending.id, pending.title, pending.artist, pending.uri)
            }
            viewModel.pendingDeleteSong?.let { song ->
                viewModel.pendingDeleteSong = null
                viewModel.deleteSong(song)
            }
        } else {
            // User denied — clear pending so song stays in UI
            viewModel.pendingDeleteSong = null
        }
    }

    // Collect delete IntentSender from RecoverableSecurityException
    LaunchedEffect(Unit) {
        viewModel.deleteIntentSender.collect { intentSender ->
            safLauncher.launch(
                androidx.activity.result.IntentSenderRequest.Builder(intentSender).build()
            )
        }
    }

    // Collect edit IntentSender from RecoverableSecurityException
    LaunchedEffect(Unit) {
        viewModel.editIntentSender.collect { intentSender ->
            safLauncher.launch(
                androidx.activity.result.IntentSenderRequest.Builder(intentSender).build()
            )
        }
    }

    // 1-minute auto-stop timeout
    LaunchedEffect(isListening) {
        if (!isListening) return@LaunchedEffect
        delay(60_000)
        if (isListening) {
            voiceManager?.stopListening()
            isListening = false
        }
    }

    // Stop identifying if it takes too long (15 seconds)
    LaunchedEffect(isIdentifying) {
        if (!isIdentifying) return@LaunchedEffect
        delay(15_000)
        if (isIdentifying) {
            musicRecognitionManager?.stop()
            isIdentifying = false
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            voiceManager?.destroy()
            musicRecognitionManager?.destroy()
        }
    }

    var showCreateDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var editingPlaylist by remember { mutableStateOf<com.ianocent.musicplayer.data.Playlist?>(null) }
    val playlists by viewModel.playlists.collectAsState()
    val selectedPlaylist = remember(playlists, navState.selectedPlaylistId) {
        playlists.find { it.id == navState.selectedPlaylistId }
    }
    val isShuffleOn by viewModel.isShuffleOn.collectAsState()
    val repeatMode by viewModel.repeatMode.collectAsState()

    val isUpdateAvailable by viewModel.isUpdateAvailable.collectAsState()
    val updateInfo by viewModel.updateInfo.collectAsState()
    val isDownloading by viewModel.isDownloading.collectAsState()
    val isDownloaded by viewModel.isDownloaded.collectAsState()

    val sortMode by viewModel.sortMode.collectAsState()

    val currentGenre by viewModel.selectedGenre.collectAsState()

    BackHandler(
        enabled = navState.hasOpenDetail || currentGenre != null || isSearchActive
    ) {
        when {
            navState.back() -> {}
            currentGenre != null -> viewModel.clearGenre()
            isSearchActive -> { isSearchActive = false; searchQuery = "" }
        }
    }

    val paletteColors by viewModel.paletteColors.collectAsState()
    var controlBgColor by remember { mutableStateOf<Color?>(null) }
    var currentPaletteIndex by remember { mutableStateOf(0) }
    var showVolumeControl by remember { mutableStateOf(false) }

    val context = androidx.compose.ui.platform.LocalContext.current
    val audioManager = remember { context.getSystemService(android.content.Context.AUDIO_SERVICE) as android.media.AudioManager }
    val maxVolume = audioManager.getStreamMaxVolume(android.media.AudioManager.STREAM_MUSIC)
    var currentVolume by remember { mutableStateOf(audioManager.getStreamVolume(android.media.AudioManager.STREAM_MUSIC)) }

    val importPlaylistLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let { viewModel.importPlaylistFromM3u(it) }
    }

    val isBuffering by viewModel.isBuffering.collectAsState()

    val rawAdaptiveColor = remember(ambientColor, isDarkMode) {
        com.ianocent.musicplayer.data.getAdaptiveControlColor(ambientColor, isDarkMode)
    }
    val adaptiveColor by animateColorAsState(rawAdaptiveColor, tween(500), label = "adaptiveColor")
    val rawMinibarTextColor = remember(rawAdaptiveColor) {
        if (rawAdaptiveColor.luminance() > 0.5f) Color.Black else Color.White
    }
    val minibarTextColor by animateColorAsState(rawMinibarTextColor, tween(500), label = "minibarTextColor")

    val filteredSongs = remember(songs, searchQuery) {
        if (searchQuery.isBlank()) songs
        else songs.filter { it.title.contains(searchQuery, true) || it.artist.contains(searchQuery, true) }
    }

    val sortedSongs = remember(filteredSongs, sortMode) {
        viewModel.applySort(filteredSongs)
    }

    val lastDeletedSong by viewModel.lastDeletedSong.collectAsState()
    LaunchedEffect(lastDeletedSong) {
        val song = lastDeletedSong ?: return@LaunchedEffect
        val result = snackbarHostState.showSnackbar(
            message = "\"${song.title}\" deleted",
            actionLabel = "Undo",
            duration = SnackbarDuration.Short
        )
        if (result == SnackbarResult.ActionPerformed) {
            viewModel.undoDelete()
        }
    }

    if (!hasPermission) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    // Animasi perubahan warna background — ikut adaptive color album art,
    // bukan warna dasar thema (dark/light), biar Glass UI punya sumber ambiance.
    val animatedBgColor by animateColorAsState(
        targetValue = if (isDarkMode) {
            ambientColor.copy(alpha = 0.22f).compositeOver(Color(0xFF121212))
        } else {
            ambientColor.copy(alpha = 0.12f).compositeOver(Color.White)
        },
        animationSpec = tween(500),
        label = "bgAnim"
    )

    val animatedContainerColor by animateColorAsState(
        targetValue = if (isDarkMode) Color(0xFF1C1C1E) else Color(0xFFF2F2F7),
        animationSpec = tween(500),
        label = "containerAnim"
    )

    // Glass config untuk home: tint ikut adaptive color album art biar serasi
    // dengan background dan terlihat "glass" di semua section/tab.
    val homeGlassConfig = rememberGlassConfig(glassEnabled, glassBlur, glassVibrancy)
        .copy(tint = adaptiveColor.copy(alpha = 0.10f), cornerRadius = 32f)

    // Shared backdrop source for every home glass panel. The gradient behind
    // reality: Haze blurs whatever this layer draws (see root Box below).
    val homeHazeState = rememberHazeState(blurEnabled = glassEnabled)
    val homeBackdropBrush = remember(animatedBgColor, isDarkMode) {
        Brush.linearGradient(
            listOf(
                animatedBgColor,
                animatedBgColor.copy(alpha = 0.72f),
                if (isDarkMode) Color(0xFF121212) else Color.White
            )
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        // Backdrop layer — a SIBLING of the content Column (not an ancestor of the
        // glass panels), so Haze sources the blur exclusively from this layer.
        Box(
            Modifier
                .matchParentSize()
                .hazeSource(homeHazeState)
                .background(homeBackdropBrush)
        ) {}

        Column(
            modifier = modifier.fillMaxSize()
        ) {
            // ---------- 1. HEADER ----------
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Animasi Search Bar muncul dari samping
                AnimatedContent(
                    targetState = isSearchActive,
                    transitionSpec = {
                        (fadeIn(tween(200)) + scaleIn(tween(200), initialScale = 0.95f))
                            .togetherWith(fadeOut(tween(150)))
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = "header_transition"
                ) { searching ->
                    if (searching) {
                        // Custom Search Bar yang Simetris
                        IanGlassSurface(
                            config = homeGlassConfig.copy(cornerRadius = 26f),
                            state = homeHazeState,
                            shape = CircleShape,
                            fallbackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                            // Icon Search dengan background rounded full
                            Box(
                                modifier = Modifier
                                    .padding(6.dp)
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .glassIconBackdrop(dark = isAppInDark(), accent = adaptiveColor), // Background ngikutin warna dominan
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(nounIcon(R.drawable.noun_search), contentDescription = null, tint = adaptiveColor)
                            }

                            // Input Text Area
                            BasicTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 8.dp),
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyLarge.copy(
                                    color = MaterialTheme.colorScheme.onBackground
                                ),
                                cursorBrush = SolidColor(adaptiveColor),
                                enabled = !isIdentifying,
                                decorationBox = { innerTextField ->
                                    if (searchQuery.isEmpty()) {
                                        val hint = when {
                                            isIdentifying -> "Mengidentifikasi lagu..."
                                            else -> "Search songs..."
                                        }
                                        Text(hint, color = Color.Gray, style = MaterialTheme.typography.bodyLarge)
                                    }
                                    innerTextField()
                                }
                            )

                            // Voice Search Button
                            if (isListening || isIdentifying) {
                                VoiceSpectrum(
                                    rmsLevel = rmsLevel,
                                    accentColor = adaptiveColor,
                                    modifier = Modifier.padding(end = 4.dp)
                                )
                            } else {
                                IconButton(
                                    onClick = {
                                        if (ctx.checkSelfPermission(voicePermission) == PackageManager.PERMISSION_GRANTED) {
                                            voiceText = ""
                                            rmsLevel = 0f
                                            voiceManager?.startListening()
                                        } else {
                                            voicePermissionLauncher.launch(voicePermission)
                                        }
                                    },
                                    modifier = Modifier.padding(end = 4.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.MicNone,
                                        contentDescription = "Voice search",
                                        tint = Color.Gray
                                    )
                                }
                            }

                            // Icon Close
                            IconButton(
                                onClick = { isSearchActive = false; searchQuery = "" },
                                modifier = Modifier.padding(end = 4.dp)
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.Gray)
                            }
                        }
                        }
                    } else {
                        var showSocialMenu by remember { mutableStateOf(false) }
                        var socialMenuVisibleItems by remember { mutableIntStateOf(0) }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val searchIconTint by animateColorAsState(
                                targetValue = MaterialTheme.colorScheme.onBackground,
                                animationSpec = tween(400), label = "search_tint"
                            )
                            GlassIconButton(
                                icon = nounIcon(R.drawable.noun_search),
                                contentDescription = "Search",
                                onClick = { isSearchActive = true },
                                glassConfig = homeGlassConfig,
                                state = homeHazeState,
                                tint = searchIconTint,
                                accent = adaptiveColor
                            )
                            var anchorHeightPx by remember { mutableIntStateOf(0) }
                            var startShine by remember { mutableStateOf(false) }
                            LaunchedEffect(Unit) {
                                while (true) {
                                    delay(90000) // 1 menit 30 detik
                                    startShine = true
                                    delay(5000) // Durasi kilauan lewat
                                    startShine = false
                                }
                            }
                            val shineProgress by animateFloatAsState(
                                targetValue = if (startShine) 1f else 0f,
                                animationSpec = if (startShine) tween(2000) else tween(500),
                                label = "shine"
                            )

                            val animatedBlur by animateFloatAsState(
                                targetValue = if (startShine) 16f else 4f,
                                animationSpec = tween(1000),
                                label = "blur"
                            )
                            val animatedShadowColor by animateColorAsState(
                                targetValue = if (startShine) Color(0xFFFFD700).copy(alpha = 0.6f) else Color.Black.copy(alpha = 0.2f),
                                animationSpec = tween(1000), label = "shadowColor"
                            )
                            val animatedShadowOffset by animateOffsetAsState(
                                targetValue = if (startShine) Offset(0f, 0f) else Offset(0f, 2f),
                                animationSpec = tween(1000), label = "shadowOffset"
                            )

                            Box(
                                modifier = Modifier
                                    .weight(0.5f)
                                    .onGloballyPositioned { anchorHeightPx = it.size.height },
                                contentAlignment = Alignment.Center
                            ) {
                                val baseTextColor = MaterialTheme.colorScheme.onBackground
                                Text(
                                    "ıanplayer.",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        shadow = Shadow(
                                            color = animatedShadowColor,
                                            offset = animatedShadowOffset,
                                            blurRadius = animatedBlur
                                        ),
                                        brush = if (startShine) {
                                            androidx.compose.ui.graphics.Brush.linearGradient(
                                                colors = listOf(
                                                    baseTextColor,
                                                    Color(0xFFFFD700), // Gold
                                                    Color.White,       // Sparkle
                                                    Color(0xFFFFD700), // Gold
                                                    baseTextColor
                                                ),
                                                start = Offset(shineProgress * 400f - 200f, 0f),
                                                end = Offset(shineProgress * 400f, 0f)
                                            )
                                        } else null
                                    ),
                                    color = if (startShine) Color.Unspecified else baseTextColor,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.clickable { showSocialMenu = true }
                                )
                                LaunchedEffect(showSocialMenu) {
                                    if (showSocialMenu) {
                                        socialMenuItems.forEachIndexed { index, _ ->
                                            delay(60)
                                            socialMenuVisibleItems = index + 1
                                        }
                                    } else {
                                        socialMenuVisibleItems = 0
                                    }
                                }
                                if (showSocialMenu) {
                                    val density = LocalDensity.current
                                    Popup(
                                        onDismissRequest = { showSocialMenu = false },
                                        alignment = Alignment.TopCenter,
                                        offset = IntOffset(0, anchorHeightPx + with(density) { 8.dp.roundToPx() }),
                                        properties = PopupProperties(focusable = true)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            shadowElevation = 8.dp,
                                            color = MaterialTheme.colorScheme.surface,
                                            tonalElevation = 4.dp
                                        ) {
                                            val contextPopup = androidx.compose.ui.platform.LocalContext.current
                                            Row(
                                                modifier = Modifier.padding(8.dp),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                socialMenuItems.forEachIndexed { idx, item ->
                                                    AnimatedVisibility(
                                                        visible = idx < socialMenuVisibleItems,
                                                        enter = fadeIn(tween(200)) + scaleIn(tween(200), initialScale = 0.8f)
                                                    ) {
                                                        val iconTint = if (item.label == "TikTok" && isDarkMode) Color.White else item.bgColor
                                                        Box(
                                                            modifier = Modifier
                                                                .size(40.dp)
                                                                .clip(CircleShape)
                                                                .background(item.bgColor.copy(alpha = 0.1f))
                                                                .clickable {
                                                                    showSocialMenu = false
                                                                    try {
                                                                        contextPopup.startActivity(
                                                                            android.content.Intent(
                                                                                android.content.Intent.ACTION_VIEW,
                                                                                android.net.Uri.parse(
                                                                                    item.url
                                                                                )
                                                                            )
                                                                        )
                                                                    } catch (_: Exception) {
                                                                    }
                                                                },
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            when (item.label) {
                                                                "Facebook" -> FacebookIcon(modifier = Modifier.size(24.dp), tint = iconTint)
                                                                "Instagram" -> InstagramIcon(modifier = Modifier.size(24.dp), tint = iconTint)
                                                                "TikTok" -> TikTokIcon(modifier = Modifier.size(24.dp), tint = iconTint)
                                                            }
                                                        }
                                                    }
                                                }

                                            }
                                        }
                                    }
                                }
                            }
                            GlassIconButton(
                                icon = nounIcon(R.drawable.noun_gear),
                                contentDescription = "Settings",
                                onClick = { showSettingsSheet = true },
                                glassConfig = homeGlassConfig,
                                state = homeHazeState,
                                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                                accent = adaptiveColor
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            val listeningPill = @Composable {
                AnimatedVisibility(
                    visible = showListeningPill && currentSong != null && !isPillAtBottom,
                    enter = expandVertically(
                        expandFrom = Alignment.Top,
                        animationSpec = spring(dampingRatio = 0.7f, stiffness = 400f)
                    ) + fadeIn(animationSpec = tween(300)),
                    exit = shrinkVertically(
                        shrinkTowards = Alignment.Top,
                        animationSpec = tween(250)
                    ) + fadeOut(animationSpec = tween(200))
                ) {
                    currentSong?.let { song ->
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 24.dp, vertical = 8.dp)
                                .fillMaxWidth()
                                .height(56.dp)
                                .clip(RoundedCornerShape(28.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                .pointerInput(Unit) {
                                    detectVerticalDragGestures { change, dragAmount ->
                                        if (dragAmount > 25) {
                                            viewModel.setPillAtBottom(true)
                                            change.consume()
                                        }
                                    }
                                }
                                .pointerInput(Unit) {
                                    detectHorizontalDragGestures { change, dragAmount ->
                                        if (dragAmount < -20) { // Swipe left to show volume
                                            showVolumeControl = true
                                            change.consume()
                                        }
                                    }
                                }
                                .padding(horizontal = 12.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            AnimatedContent(
                                targetState = showVolumeControl,
                                transitionSpec = {
                                    (fadeIn(tween(200)) + slideInHorizontally(tween(200)) { it / 2 })
                                        .togetherWith(fadeOut(tween(150)) + slideOutHorizontally(tween(150)) { -it / 2 })
                                },
                                label = "pill_content"
                            ) { showVol ->
                                if (showVol) {
                                    VolumeSliderPanel(
                                        currentVolume = currentVolume,
                                        maxVolume = maxVolume,
                                        adaptiveColor = adaptiveColor,
                                        onVolumeChange = { v ->
                                            currentVolume = v
                                            audioManager.setStreamVolume(android.media.AudioManager.STREAM_MUSIC, v, 0)
                                        },
                                        onCollapse = { showVolumeControl = false },
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Row(
                                        modifier = Modifier.fillMaxSize(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        var targetArt by remember(song.id) { mutableStateOf<ImageBitmap?>(null) }
                                        LaunchedEffect(song.id) {
                                            viewModel.getCachedArt(song) { bitmap -> targetArt = bitmap?.asImageBitmap() }
                                        }

                                        val rotationAnim = remember { androidx.compose.animation.core.Animatable(0f) }
                                        LaunchedEffect(isPlaying) {
                                            if (isPlaying) {
                                                rotationAnim.animateTo(
                                                    targetValue = rotationAnim.value + 360f,
                                                    animationSpec = infiniteRepeatable(
                                                        animation = tween(8000, easing = LinearEasing),
                                                        repeatMode = RepeatMode.Restart
                                                    )
                                                )
                                            } else {
                                                rotationAnim.stop()
                                            }
                                        }

                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .graphicsLayer { rotationZ = rotationAnim.value }
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.primaryContainer)
                                                .clickable { onNowPlayingClick() },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (targetArt != null) {
                                                Image(
                                                    bitmap = targetArt!!,
                                                    contentDescription = null,
                                                    modifier = Modifier.fillMaxSize(),
                                                    contentScale = ContentScale.Crop
                                                )
                                            } else {
                                                Icon(Icons.Rounded.MusicNote, contentDescription = null, modifier = Modifier.size(20.dp))
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Listening to: ${song.title}",
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    // Center the glyph in its line box —
                                                    // M3's default parks leading space
                                                    // below the text, which is why the
                                                    // text+slider pair drifted low in the
                                                    // glass pill.
                                                    lineHeight = 16.sp,
                                                    lineHeightStyle = LineHeightStyle(
                                                        alignment = LineHeightStyle.Alignment.Center,
                                                        trim = LineHeightStyle.Trim.Both
                                                    )
                                                ),
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            val animatedProgress by animateFloatAsState(
                                                targetValue = if (duration > 0) currentPosition.toFloat() / duration.toFloat() else 0f,
                                                animationSpec = tween(durationMillis = 500)
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(4.dp)
                                                    .clip(RoundedCornerShape(2.dp))
                                                    .background(Color.Gray.copy(alpha = 0.3f))
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth(animatedProgress.coerceIn(0f, 1f))
                                                        .fillMaxHeight()
                                                        .clip(RoundedCornerShape(2.dp))
                                                        .background(adaptiveColor)
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(16.dp))
                                        val minutes = java.util.concurrent.TimeUnit.MILLISECONDS.toMinutes(currentPosition)
                                        val seconds = java.util.concurrent.TimeUnit.MILLISECONDS.toSeconds(currentPosition) % 60
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier.padding(end = 8.dp)
                                        ) {
                                            Text(text = String.format("%02d", minutes), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                            Text(text = String.format("%02d", seconds), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (!isPillAtBottom) listeningPill()

            val topSpacerHeight by animateDpAsState(
                targetValue = if (isPillAtBottom) 0.dp else 8.dp,
                animationSpec = spring(dampingRatio = 0.8f, stiffness = 300f),
                label = "topSpacer"
            )
            Spacer(modifier = Modifier.height(topSpacerHeight))

            // ---------- 3. TABS ----------

            val tabPageCount = (parsedTabOrder.size + 1) / 2
            val tabPage = if (navState.tab >= tabPageCount) 1 else 0

            AnimatedContent(
                targetState = tabPage,
                transitionSpec = {
                    if (targetState > initialState) {
                        (slideInHorizontally { width -> width } + fadeIn()).togetherWith(slideOutHorizontally { width -> -width } + fadeOut())
                    } else {
                        (slideInHorizontally { width -> -width } + fadeIn()).togetherWith(slideOutHorizontally { width -> width } + fadeOut())
                    }
                },
                label = "tab_paging_animation"
            ) { page ->
                val startIdx = page * tabPageCount
                val endIdx = minOf(startIdx + tabPageCount, parsedTabOrder.size)
                val tabsForPage = parsedTabOrder.subList(startIdx, endIdx)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (page == 1) {
                        GlassIconButton(
                            icon = nounIcon(R.drawable.noun_arrow_left),
                            contentDescription = "Previous Tabs",
                            onClick = { navState.selectTab(0) },
                            glassConfig = homeGlassConfig,
                            state = homeHazeState,
                            accent = adaptiveColor
                        )
                    }

                    tabsForPage.forEachIndexed { localIdx, tabId ->
                        val globalIdx = startIdx + localIdx
                        val label = when (tabId) {
                            "songs" -> "Songs"
                            "albums" -> "Albums"
                            "stream" -> "Stream"
                            "playlists" -> "Playlists"
                            else -> tabId
                        }
                        TabItem(label, navState.tab == globalIdx, adaptiveColor, { navState.selectTab(globalIdx) }, homeGlassConfig, homeHazeState)
                    }

                    if (page == 0 && endIdx < parsedTabOrder.size) {
                        GlassIconButton(
                            icon = nounIcon(R.drawable.noun_arrow_right),
                            contentDescription = "More Tabs",
                            onClick = { navState.selectTab(endIdx) },
                            glassConfig = homeGlassConfig,
                            state = homeHazeState,
                            accent = adaptiveColor
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            val streamSongs by viewModel.streamSongs.collectAsState()
            val isSearchingRemote by viewModel.isSearchingRemote.collectAsState()
            val streamParsingFailed by viewModel.streamParsingFailed.collectAsState()
            LaunchedEffect(searchQuery, navState.tab, tabOrder) {
                val currentTabContent = parsedTabOrder.getOrElse(navState.tab) { "songs" }
                if (currentTabContent == "stream") {
                    viewModel.searchRemoteSongs(searchQuery)
                }
            }

            // ---------- 4. MAIN FLOATING LIST CONTAINER (glass) ----------
            val homeGlassShape = RoundedCornerShape(32.dp)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp)
                    .clip(homeGlassShape)
                    .pointerInput(navState.tab, parsedTabOrder) {
                        var totalX = 0f
                        detectHorizontalDragGestures(
                            onDragStart = { totalX = 0f },
                            onDragEnd = {
                                if (kotlin.math.abs(totalX) > 100) {
                                    val maxTab = parsedTabOrder.size - 1
                                    val newTab = if (totalX > 0) (navState.tab - 1).coerceIn(0, maxTab)
                                    else (navState.tab + 1).coerceIn(0, maxTab)
                                    if (newTab != navState.tab) {
                                        navState.selectTab(newTab)
                                    }
                                }
                            },
                            onHorizontalDrag = { change, dragAmount ->
                                change.consume()
                                totalX += dragAmount
                            }
                        )
                    }
            ) {
                IanGlassSurface(
                    config = homeGlassConfig,
                    shape = homeGlassShape,
                    modifier = Modifier.fillMaxSize(),
                    state = homeHazeState,
                    fallbackColor = animatedContainerColor
                ) {
                    Crossfade(
                        targetState = navState.tab,
                        // FastOutSlowIn over a fixed beat keeps the glass panels
                        // from ghost-fading over each other on quick tab taps
                        // (the default spring alpha dawdles then snaps).
                        animationSpec = MotionTokens.scaledTween<Float>(MotionTokens.STANDARD, motionScale, reduceMotion)
                    ) { tab ->
                        val tabContent = parsedTabOrder.getOrElse(tab) { "songs" }
                        when (tabContent) {
                            "songs" -> { // SONGS
                                val listState = rememberLazyListState()
                                var showFavoritesOnly by remember { mutableStateOf(false) }
                                val favoriteIds by viewModel.favoriteIds.collectAsState()

                                val displaySongs = remember(sortedSongs, showFavoritesOnly, favoriteIds, selectedSmartPlaylist, mostPlayedSongs, recentlyAddedSongs, neverPlayedSongs) {
                                    when (selectedSmartPlaylist) {
                                        0 -> mostPlayedSongs
                                        1 -> recentlyAddedSongs
                                        2 -> neverPlayedSongs
                                        else -> if (showFavoritesOnly) sortedSongs.filter { favoriteIds.contains(it.id) } else sortedSongs
                                    }
                                }

                                Column(modifier = Modifier.fillMaxSize()) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 20.dp, end = 12.dp, top = 8.dp, bottom = 4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            // DEBUG: trigger recap card manual, tanpa nunggu interval 30 hari asli.
                                            IconButton(
                                                onClick = { viewModel.debugTriggerRecap() },
                                                modifier = Modifier.size(36.dp)
                                            ) {
                                                Icon(
                                                    nounIcon(R.drawable.noun_chart), "Debug Recap",
                                                    tint = adaptiveColor,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                            // Favorites filter toggle
                                            IconButton(
                                                onClick = { showFavoritesOnly = !showFavoritesOnly },
                                                modifier = Modifier.size(36.dp)
                                            ) {
                                                Icon(
                                                    imageVector = if (showFavoritesOnly) nounIcon(R.drawable.noun_love) else nounIcon(R.drawable.noun_love_outline),
                                                    contentDescription = "Favorites",
                                                    tint = if (showFavoritesOnly) Color(0xFFE91E63) else adaptiveColor,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }

                                        SortAndSmartPlaylistRow(
                                            sortMode = sortMode,
                                            onSortModeChange = { viewModel.setSortMode(it) },
                                            selectedSmartPlaylist = selectedSmartPlaylist,
                                            onSmartPlaylistChange = { selectedSmartPlaylist = it },
                                            mostPlayedCount = mostPlayedSongs.size,
                                            recentlyAddedCount = recentlyAddedSongs.size,
                                            neverPlayedCount = neverPlayedSongs.size,
                                            adaptiveColor = adaptiveColor
                                        )
                                    }

                                    AnimatedVisibility(
                                        visible = showRecapBanner && monthlyRecap != null,
                                        enter = fadeIn(tween(300)) + slideInVertically(
                                            animationSpec = spring(dampingRatio = 0.7f, stiffness = 300f)
                                        ),
                                        exit = fadeOut(tween(200)) + slideOutVertically(
                                            animationSpec = tween(250)
                                        ) + shrinkVertically(
                                            animationSpec = tween(250)
                                        )
                                    ) {
                                        monthlyRecap?.let { recap ->
                                            MusicRecapBanner(
                                                recap = recap,
                                                accentColor = adaptiveColor,
                                                onGenerateCard = { viewModel.openRecapCard() },
                                                onDismiss = { viewModel.dismissRecapBanner() }
                                            )
                                        }
                                    }

                                    if (isLoadingSongs && displaySongs.isEmpty()) {
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxWidth(),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            CircularProgressIndicator(color = adaptiveColor)
                                        }
                                    } else {
                                        ResponsiveSnapList(
                                            items = displaySongs,
                                            key = { it.id },
                                            scrollbarColor = adaptiveColor,
                                            modifier = Modifier.weight(1f),
                                            listState = listState
                                        ) { song, _ ->
                                            SwipeableSongRow(song, viewModel, customOnClick = {
                                                viewModel.setQueue(displaySongs, startSong = song)
                                            }, adaptiveColor = adaptiveColor,
                                                onGoToArtist = { s ->
                                                    navState.openArtist(s.artist)
                                                    navState.selectTab(parsedTabOrder.indexOf("albums").coerceAtLeast(0))
                                                },
                                                onGoToAlbum = { s ->
                                                    navState.openAlbum(s.album)
                                                    navState.selectTab(parsedTabOrder.indexOf("albums").coerceAtLeast(0))
                                                })
                                        }
                                    }
                                }
                            }

                            "albums" -> { // ALBUMS / ARTISTS
                                val albumGroups = remember(songs) {
                                    songs.groupBy { it.album }.entries.toList()
                                }
                                val artistGroups = remember(songs) {
                                    songs.groupBy { it.artist }.entries.toList()
                                }

                                if (navState.selectedAlbum != null) {
                                    val albumSongs = albumGroups.find { it.key.equals(navState.selectedAlbum, ignoreCase = true) }?.value ?: emptyList()
                                    AlbumDetailView(
                                        album = navState.selectedAlbum!!,
                                        songs = albumSongs,
                                        viewModel = viewModel,
                                        adaptiveColor = adaptiveColor,
                                        minibarTextColor = minibarTextColor,
                                        onBack = navState::closeAlbum,
                                        onShuffle = {
                                            if (albumSongs.isNotEmpty()) {
                                                if (!isShuffleOn) viewModel.toggleShuffle()
                                                viewModel.setQueue(albumSongs)
                                            }
                                        }
                                    )
                                } else if (navState.selectedArtist != null) {
                                    val artistSongList = artistGroups.find { it.key.equals(navState.selectedArtist, ignoreCase = true) }?.value ?: emptyList()
                                    ArtistDetailView(
                                        artist = navState.selectedArtist!!,
                                        songs = artistSongList,
                                        viewModel = viewModel,
                                        adaptiveColor = adaptiveColor,
                                        onBack = navState::closeArtist,
                                        onShuffle = {
                                            if (artistSongList.isNotEmpty()) {
                                                if (!isShuffleOn) viewModel.toggleShuffle()
                                                viewModel.setQueue(artistSongList)
                                            }
                                        }
                                    )
                                } else {
                                    Column(Modifier.fillMaxSize()) {
                                        // Top row: toggle icon
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(start = 20.dp, end = 12.dp, top = 8.dp, bottom = 4.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                IconButton(
                                                    onClick = { navState.toggleAlbumsArtists() },
                                                    modifier = Modifier.size(36.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = if (navState.showingArtists) Icons.Rounded.Album else nounIcon(R.drawable.noun_artist),
                                                        contentDescription = if (navState.showingArtists) "Show Albums" else "Show Artists",
                                                        tint = adaptiveColor,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                            }
                                        }

                                        val listItems = if (navState.showingArtists) artistGroups else albumGroups
                                        ResponsiveSnapList(
                                            items = listItems,
                                            key = { it.key },
                                            scrollbarColor = adaptiveColor,
                                            modifier = Modifier.weight(1f),
                                            topPadding = 4.dp
                                        ) { entry, _ ->
                                            if (navState.showingArtists) {
                                                ArtistRow(
                                                    artist = entry.key,
                                                    songs = entry.value,
                                                    viewModel = viewModel,
                                                    count = entry.value.size,
                                                    onClick = { navState.openArtist(entry.key) }
                                                )
                                            } else {
                                                AlbumRow(
                                                    album = entry.key,
                                                    songs = entry.value,
                                                    viewModel = viewModel,
                                                    count = entry.value.size,
                                                    onClick = { navState.openAlbum(entry.key) }
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            "stream" -> StreamTabContent(viewModel, searchQuery, streamSongs, isSearchingRemote, streamParsingFailed, adaptiveColor, viewModel.streamSearchHistory.collectAsState().value, { searchQuery = it })

                            "playlists" -> { // PLAYLISTS
                                Box(modifier = Modifier.fillMaxSize()) {
                                    if (selectedPlaylist != null) {
                                        PlaylistDetailView(
                                            playlist = selectedPlaylist!!,
                                            viewModel = viewModel,
                                            adaptiveColor = adaptiveColor,
                                            minibarTextColor = minibarTextColor,
                                            onBack = navState::closePlaylist,
                                            onShuffle = {
                                                val playlistSongs = viewModel.getSongsInPlaylist(selectedPlaylist!!)
                                                if (playlistSongs.isNotEmpty()) {
                                                    if (!isShuffleOn) viewModel.toggleShuffle()
                                                    viewModel.setQueue(playlistSongs)
                                                }
                                            }
                                        )
                                    } else {
                                        Column(modifier = Modifier.fillMaxSize()) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(top = 16.dp, bottom = 8.dp, start = 16.dp, end = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "Playlists",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                IconButton(onClick = {
                                                    importPlaylistLauncher.launch(
                                                        arrayOf(
                                                            "audio/x-mpegurl",
                                                            "audio/mpegurl",
                                                            "text/x-mpegurl",
                                                            "text/plain",
                                                            "application/octet-stream",
                                                            "*/*"
                                                        )
                                                    )
                                                }) {
                                                    Icon(nounIcon(R.drawable.noun_import), contentDescription = "Import M3U")
                                                }
                                                IconButton(onClick = { showCreateDialog = true }) {
                                                    Icon(nounIcon(R.drawable.noun_add), contentDescription = "Create Playlist")
                                                }
                                            }
                                            if (playlists.isEmpty()) {
                                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                                    Text("No playlists yet.", color = Color.Gray)
                                                }
                                            } else {
                                                ResponsiveSnapList(
                                                    items = playlists,
                                                    key = { it.id },
                                                    scrollbarColor = adaptiveColor,
                                                    topPadding = 8.dp
                                                ) { playlist, _ ->
                                                    SwipeablePlaylistCard(
                                                        playlist = playlist,
                                                        onClick = { navState.openPlaylist(playlist.id) },
                                                        onDelete = { viewModel.deletePlaylist(playlist) },
                                                        onEdit = {
                                                            editingPlaylist = playlist
                                                            showEditDialog = true
                                                        },
                                                        viewModel = viewModel,
                                                        accentColor = adaptiveColor
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (isPillAtBottom) listeningPill()

            // ---------- 5. MINI PLAYER BAR (Swipeable multi-layout) ----------
            Spacer(modifier = Modifier.height(6.dp))
            AnimatedVisibility(
                visible = (showListeningPill || isPillAtBottom) && currentSong != null,
                enter = expandVertically(
                    expandFrom = Alignment.Bottom,
                    animationSpec = spring(dampingRatio = 0.7f, stiffness = 400f)
                ) + fadeIn(animationSpec = tween(350, delayMillis = 100)),
                exit = shrinkVertically(
                    shrinkTowards = Alignment.Bottom,
                    animationSpec = tween(250)
                ) + fadeOut(animationSpec = tween(200))
            ) {
                val maxMiniLayout = 2
                val miniGlassConfig = homeGlassConfig.copy(
                    cornerRadius = 28f,
                    tint = adaptiveColor.copy(alpha = 0.12f)
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 10.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .pointerInput(Unit) {
                            var accDx = 0f
                            detectHorizontalDragGestures(
                                onDragEnd = {
                                    val absDx = kotlin.math.abs(accDx)
                                    val threshold = 40f

                                    if (absDx > threshold) {
                                        if (accDx > 0) {
                                            // SWIPE RIGHT → next palette
                                            if (paletteColors.isNotEmpty()) {
                                                currentPaletteIndex =
                                                    (currentPaletteIndex + 1) % paletteColors.size
                                                controlBgColor =
                                                    paletteColors[currentPaletteIndex].copy(alpha = 0.15f)
                                            }
                                        } else {
                                            // SWIPE LEFT → reset bg
                                            controlBgColor = null
                                            currentPaletteIndex = 0
                                        }
                                    }
                                    accDx = 0f
                                },
                                onDragCancel = { accDx = 0f }
                            ) { change, dragAmount ->
                                change.consume()
                                accDx += dragAmount
                            }
                        }
                        .animateContentSize(
                            animationSpec = spring(
                                dampingRatio = 0.7f,
                                stiffness = 400f
                            )
                        )
                ) {
                    IanGlassSurface(
                        config = miniGlassConfig,
                        shape = RoundedCornerShape(28.dp),
                        modifier = Modifier.matchParentSize(),
                        state = homeHazeState,
                        fallbackColor = animatedContainerColor
                    ) {}

                    val animatedControlBg by animateColorAsState(
                        targetValue = controlBgColor ?: Color.Transparent,
                        animationSpec = tween(300),
                        label = "controlBg"
                    )

                    Box(modifier = Modifier
                        .fillMaxWidth()
                        .background(animatedControlBg)) {
                        AnimatedContent(
                            targetState = showVolumeControl,
                            transitionSpec = {
                                (fadeIn(tween(200)) + slideInHorizontally(tween(200)) { it / 2 })
                                    .togetherWith(fadeOut(tween(150)) + slideOutHorizontally(tween(150)) { -it / 2 })
                            },
                            label = "pill_content"
                        ) { showVol ->
                            if (showVol) {
                                VolumeSliderPanel(
                                    currentVolume = currentVolume,
                                    maxVolume = maxVolume,
                                    adaptiveColor = adaptiveColor,
                                    onVolumeChange = { v ->
                                        currentVolume = v
                                        audioManager.setStreamVolume(android.media.AudioManager.STREAM_MUSIC, v, 0)
                                    },
                                    onCollapse = { showVolumeControl = false },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(80.dp)
                                        .padding(horizontal = 16.dp)
                                )
                            } else {
                                AnimatedContent(
                                    targetState = miniLayoutIndex,
                                    transitionSpec = {
                                        (fadeIn(tween(200)) + slideInVertically(animationSpec = tween(250)) { fullHeight -> fullHeight / 4 })
                                            .togetherWith(fadeOut(tween(150)) + slideOutVertically(animationSpec = tween(150)) { fullHeight -> -fullHeight / 4 })
                                    },
                                    label = "miniLayout",
                                    modifier = Modifier.fillMaxWidth()
                                ) { layout ->
                                    val btnTint = if (controlBgColor != null) {
                                        if (controlBgColor!!.luminance() > 0.5f) Color.Black else Color.White
                                    } else minibarTextColor
                                    val btnBg = Color.Transparent

                                    when (layout) {
                                        0 -> MiniLayoutDefault(
                                            viewModel = viewModel,
                                            isPlaying = isPlaying,
                                            isShuffleOn = isShuffleOn,
                                            repeatMode = repeatMode,
                                            btnBg = btnBg,
                                            btnTint = btnTint,
                                            hasBg = true,
                                            adaptiveColor = adaptiveColor,
                                            minibarTextColor = minibarTextColor,
                                            currentSong = currentSong,
                                            onNowPlayingClick = onNowPlayingClick,
                                            onMiniPlayerLayout = onMiniPlayerLayout,
                                            isNowPlayingVisible = isNowPlayingVisible,
                                            isBuffering = isBuffering,
                                            currentPosition = currentPosition,
                                            duration = duration,
                                            isPillAtBottom = isPillAtBottom,
                                            onToggleVolume = { showVolumeControl = true },
                                            // FIX: mini-player is the one glass surface visible on
                                            // EVERY screen, but it was never given the shared
                                            // `homeHazeState` — it always rendered the flat
                                            // "vibrancy fallback" instead of real backdrop blur,
                                            // which is why it looked weaker/inconsistent than the
                                            // list panel / tab pill right above it. Now it samples
                                            // the same backdrop, like everything else on Home.
                                            hazeState = homeHazeState
                                        )
                                        1 -> MiniLayoutFloating(
                                            viewModel = viewModel,
                                            isPlaying = isPlaying,
                                            btnTint = btnTint,
                                            adaptiveColor = adaptiveColor,
                                            minibarTextColor = minibarTextColor,
                                            isBuffering = isBuffering,
                                            currentSong = currentSong,
                                            onNowPlayingClick = onNowPlayingClick,
                                            isPillAtBottom = isPillAtBottom,
                                            currentPosition = currentPosition,
                                            duration = duration,
                                            onToggleVolume = { showVolumeControl = true },
                                            hazeState = homeHazeState
                                        )
                                        2 -> MiniLayoutQueue(
                                            viewModel = viewModel,
                                            isPlaying = isPlaying,
                                            isShuffleOn = isShuffleOn,
                                            repeatMode = repeatMode,
                                            btnTint = btnTint,
                                            adaptiveColor = adaptiveColor,
                                            minibarTextColor = minibarTextColor,
                                            currentSong = currentSong,
                                            onNowPlayingClick = onNowPlayingClick,
                                            isPillAtBottom = isPillAtBottom,
                                            currentPosition = currentPosition,
                                            duration = duration,
                                            onToggleVolume = { showVolumeControl = true },
                                            hazeState = homeHazeState
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CreatePlaylistDialog(
            songs = songs,
            onDismiss = { showCreateDialog = false },
            onCreate = { name, selectedIds ->
                viewModel.createPlaylist(name, selectedIds)
                showCreateDialog = false
            }
        )
    }

    if (showEditDialog && editingPlaylist != null) {
        EditPlaylistDialog(
            playlist = editingPlaylist!!,
            onDismiss = {
                showEditDialog = false
                editingPlaylist = null
            },
            onUpdate = { name, imageUri ->
                viewModel.updatePlaylist(editingPlaylist!!.id, newName = name, newImageUri = imageUri)
                showEditDialog = false
                editingPlaylist = null
            }
        )
    }

    if (isUpdateAvailable && updateInfo != null) {
        UpdateDialog(
            updateInfo = updateInfo!!,
            isDownloading = isDownloading,
            isDownloaded = isDownloaded,
            onUpdate = { viewModel.downloadUpdate() },
            onInstall = { viewModel.installUpdate() },
            onDismiss = { viewModel.dismissUpdate() },
            onDontShowAgain = { viewModel.dontShowUpdateAgain() }
        )
    }

    if (showRecapCard && monthlyRecap != null) {
        com.ianocent.musicplayer.ui.RecapCardSheet(
            recap = monthlyRecap!!,
            accentColor = adaptiveColor,
            viewModel = viewModel,
            onDismiss = { viewModel.closeRecapCard() }
        )
    }

    if (showPlaylistSelectionDialog != null) {
        PlaylistSelectionDialog(
            song = showPlaylistSelectionDialog!!,
            playlists = playlists,
            onDismiss = { showPlaylistSelectionDialog = null },
            onSelect = { playlist ->
                viewModel.addSongsToPlaylist(playlist, listOf(showPlaylistSelectionDialog!!.id))
                showPlaylistSelectionDialog = null
            }
        )
    }

    if (showSettingsSheet) {
        SettingsBottomSheet(
            isDarkMode = isDarkMode,
            onToggleDarkMode = { viewModel.toggleDarkMode() },
            miniLayoutIndex = miniLayoutIndex,
            onLayoutChange = { index -> viewModel.setMiniLayoutIndex(index) },
            isPillAtBottom = isPillAtBottom,
            onPillPositionChange = { viewModel.setPillAtBottom(it) },
            isVoiceAssistantEnabled = isVoiceAssistantEnabled,
            onVoiceAssistantToggle = { viewModel.toggleVoiceAssistant() },
            userName = userName,
            onUserNameChange = { viewModel.setUserName(it) },
            avatarUri = avatarUri,
            onAvatarChange = { viewModel.setAvatarUri(it) },
            bannerUri = bannerUri,
            onBannerChange = { viewModel.setBannerUri(it) },
            tabOrder = tabOrder,
            onTabOrderChange = { viewModel.setTabOrder(it) },
            reduceMotion = reduceMotion,
            onReduceMotionChange = { viewModel.setReduceMotion(it) },
            motionScale = motionScale,
            onMotionScaleChange = { viewModel.setMotionScale(it) },
            crossfadeMs = crossfadeMs,
            onCrossfadeChange = { viewModel.setCrossfade(it) },
            glassEnabled = glassEnabled,
            glassBlur = glassBlur,
            glassVibrancy = glassVibrancy,
            onGlassEnabledChange = { viewModel.setGlassEnabled(it) },
            onGlassBlurChange = { viewModel.setGlassBlur(it) },
            onGlassVibrancyChange = { viewModel.setGlassVibrancy(it) },
            canvasFadeBeforeUpnext = canvasFadeBeforeUpnext,
            onCanvasFadeBeforeUpnextChange = { viewModel.setCanvasFadeBeforeUpnext(it) },
            spotifySpDc = spotifySpDc,
            onSpDcChange = { viewModel.setSpotifySpDc(it) },
            onCheckForUpdate = {
                showSettingsSheet = false
                viewModel.checkForUpdate()
            },
            onDismiss = { showSettingsSheet = false }
        )
    }
}
@Composable
fun UpdateDialog(
    updateInfo: com.ianocent.musicplayer.data.UpdateInfo,
    isDownloading: Boolean,
    isDownloaded: Boolean,
    onUpdate: () -> Unit,
    onInstall: () -> Unit,
    onDismiss: () -> Unit,
    onDontShowAgain: () -> Unit
) {
    var dontShowAgain by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(28.dp),
        title = {
            Text("Update Available", fontWeight = FontWeight.Bold)
        },
        text = {
            Column {
                Text(
                    "Version ${updateInfo.versionName} is available!",
                    style = MaterialTheme.typography.bodyLarge
                )
                if (updateInfo.releaseNotes.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        updateInfo.releaseNotes,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { dontShowAgain = !dontShowAgain }
                        .padding(vertical = 4.dp)
                ) {
                    Checkbox(
                        checked = dontShowAgain,
                        onCheckedChange = { dontShowAgain = it },
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Don't show again", style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (isDownloaded) {
                        onInstall()
                    } else {
                        onUpdate()
                    }
                    if (dontShowAgain) onDontShowAgain()
                },
                enabled = !isDownloading,
                shape = RoundedCornerShape(16.dp)
            ) {
                if (isDownloading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Downloading...")
                } else if (isDownloaded) {
                    Text("Install")
                } else {
                    Text("Update")
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    if (dontShowAgain) onDontShowAgain()
                    onDismiss()
                },
                enabled = !isDownloading
            ) { Text("Later") }
        }
    )
}
@Composable
fun TabItem(text: String, isSelected: Boolean, adaptiveColor: Color, onClick: () -> Unit) {
    val bg by animateColorAsState(
        targetValue = if (isSelected) adaptiveColor.copy(alpha = 0.2f) else Color.Transparent,
        label = "tab_bg_$text"
    )
    Text(
        text = text,
        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
        color = if (isSelected) adaptiveColor else Color.Gray,
        modifier = Modifier
            .clip(CircleShape)
            .background(bg)
            .clickable { onClick() }
            .padding(horizontal = 24.dp, vertical = 10.dp)
    )
}
@Composable
fun RowScope.TabItem(text: String, isSelected: Boolean, adaptiveColor: Color, onClick: () -> Unit, glassConfig: IanGlassConfig, state: dev.chrisbanes.haze.HazeState? = null) {
    val selectedTint by animateColorAsState(
        targetValue = adaptiveColor.copy(alpha = if (isSelected) 0.22f else 0.05f),
        label = "tab_tint_$text"
    )
    IanGlassSurface(
        config = glassConfig.copy(tint = selectedTint, cornerRadius = 20f),
        state = state,
        modifier = Modifier
            // Clip before the clickable so the press ripple takes the pill
            // shape — a clickable placed before any clip draws a square ripple.
            .clip(RoundedCornerShape(20.dp))
            .clickable { onClick() }
            .animateContentSize() // Bikin animasi pas ngelebar/ngecil
            .then(if (isSelected) Modifier.weight(1f) else Modifier) // Otomatis ngisi ruang kosong kalo aktif
    ) {
        Text(
            text = text,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
            color = if (isSelected) adaptiveColor else Color.Gray,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 24.dp, vertical = 10.dp)
        )
    }
}
@Composable
fun GlassIconButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    glassConfig: IanGlassConfig,
    state: dev.chrisbanes.haze.HazeState? = null,
    modifier: Modifier = Modifier,
    tint: Color = Color.Gray,
    size: Dp = 44.dp,
    iconSize: Dp = 22.dp,
    fallbackColor: Color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
    accent: Color = Color.Unspecified,
    active: Boolean = false,
    onLongClick: (() -> Unit)? = null
) {
    val dark = isAppInDark()
    IanGlassSurface(
        config = glassConfig.copy(cornerRadius = size.value / 2f),
        state = state,
        shape = CircleShape,
        fallbackColor = fallbackColor,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .then(
                if (onLongClick != null) {
                    Modifier.pointerInput(Unit) {
                        detectTapGestures(
                            onTap = { onClick() },
                            onLongPress = { onLongClick() }
                        )
                    }
                } else {
                    Modifier.clickable { onClick() }
                }
            )
    ) {
        // Layered glass slab over the Haze blur (or the fallback): sheen,
        // accent wash from the album palette, hairline ring, active glow.
        Box(
            Modifier
                .fillMaxSize()
                .glassIconBackdrop(dark = dark, accent = accent, active = active)
        )
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription, tint = tint, modifier = Modifier.size(iconSize))
        }
    }
}
@Composable
fun MiniControlButton(
    icon: ImageVector,
    onClick: () -> Unit,
    bg: Color = Color.Gray,
    tint: Color = Color.White,
    size: androidx.compose.ui.unit.Dp,
    accent: Color = Color.Unspecified,
    active: Boolean = false
) {
    val dark = isAppInDark()
    Box(
        modifier = Modifier
            .size(size) // Size sekarang dinamis
            .glassIconBackdrop(dark = dark, accent = accent, active = active, shape = CircleShape)
            .clip(CircleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(size * 0.6f))
    }
}
@Composable
fun GroupRow(name: String, count: Int) {
    val animatedTitleColor by animateColorAsState(
        targetValue = MaterialTheme.colorScheme.onSurface,
        animationSpec = tween(500),
        label = "titleColor"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(nounIcon(R.drawable.noun_artist), contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(
                name,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = animatedTitleColor // <- Pake warna yang dianimasikan
            )
            Text("$count songs", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
        }
    }
}

@Composable
fun AlbumDetailView(
    album: String,
    songs: List<Song>,
    viewModel: MusicViewModel,
    adaptiveColor: Color,
    minibarTextColor: Color,
    onBack: () -> Unit,
    onShuffle: () -> Unit
) {
    val lazyListState = rememberLazyListState()

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            Text(
                text = album,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp, bottom = 16.dp),
                textAlign = TextAlign.Center
            )

            if (songs.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No songs in this album", color = Color.Gray)
                }
            } else {
                Box(modifier = Modifier.fillMaxSize()) {
                    LazyColumn(
                        state = lazyListState,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 12.dp),
                        contentPadding = PaddingValues(bottom = 120.dp, end = 20.dp)
                    ) {
                        items(songs, key = { it.id }) { song ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(
                                        alpha = 0.3f
                                    )
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                SongRow(
                                    song = song,
                                    viewModel = viewModel,
                                    customOnClick = {
                                        viewModel.setQueue(songs, startSong = song)
                                    }
                                )
                            }
                        }
                    }
                    DraggableScrollbar(lazyListState, adaptiveColor)
                }
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            var isMenuExpanded by remember { mutableStateOf(false) }

            AnimatedVisibility(
                visible = isMenuExpanded,
                enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 }),
                exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 2 })
            ) {
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SmallFloatingActionButton(
                        onClick = onBack,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    ) { Icon(nounIcon(R.drawable.noun_arrow_left), contentDescription = "Back") }

                    SmallFloatingActionButton(
                        onClick = {
                            if (songs.isNotEmpty()) {
                                viewModel.setQueue(songs)
                            }
                            isMenuExpanded = false
                        },
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    ) { Icon(nounIcon(R.drawable.noun_play), contentDescription = "Play All") }

                    SmallFloatingActionButton(
                        onClick = { onShuffle(); isMenuExpanded = false },
                        containerColor = adaptiveColor,
                        contentColor = minibarTextColor
                    ) { Icon(nounIcon(R.drawable.noun_shuffle), contentDescription = "Shuffle") }
                }
            }

            FloatingActionButton(
                onClick = { isMenuExpanded = !isMenuExpanded },
                containerColor = if (isMenuExpanded) MaterialTheme.colorScheme.surfaceVariant else adaptiveColor,
                contentColor = if (isMenuExpanded) MaterialTheme.colorScheme.onSurfaceVariant else minibarTextColor,
                shape = CircleShape
            ) {
                Icon(
                    imageVector = if (isMenuExpanded) Icons.Rounded.Close else Icons.Rounded.Menu,
                    contentDescription = "Menu"
                )
            }
        }
    }
}

@Composable
fun ArtistDetailView(
    artist: String,
    songs: List<Song>,
    viewModel: MusicViewModel,
    adaptiveColor: Color,
    onBack: () -> Unit,
    onShuffle: () -> Unit
) {
    val lazyListState = rememberLazyListState()

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Inline header: back | title | shuffle menu
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp, bottom = 16.dp, start = 4.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .glassIconBackdrop(dark = isAppInDark())
                ) {
                    Icon(nounIcon(R.drawable.noun_arrow_left), contentDescription = "Back", modifier = Modifier.size(22.dp))
                }
                Text(
                    text = artist,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center
                )
                Box {
                    var menuExpanded by remember { mutableStateOf(false) }
                    IconButton(
                        onClick = { menuExpanded = true },
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .glassIconBackdrop(dark = isAppInDark())
                    ) {
                        Icon(nounIcon(R.drawable.noun_threedot), contentDescription = "Menu", modifier = Modifier.size(20.dp))
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Play All") },
                            modifier = Modifier.padding(vertical = 4.dp),
                            onClick = {
                                menuExpanded = false
                                if (songs.isNotEmpty()) viewModel.setQueue(songs)
                            },
                            leadingIcon = { Icon(nounIcon(R.drawable.noun_play), null) }
                        )
                        DropdownMenuItem(
                            text = { Text("Shuffle") },
                            modifier = Modifier.padding(vertical = 4.dp),
                            onClick = { menuExpanded = false; onShuffle() },
                            leadingIcon = { Icon(nounIcon(R.drawable.noun_shuffle), null) }
                        )
                    }
                }
            }

            if (songs.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No songs by this artist", color = Color.Gray)
                }
            } else {
                Box(modifier = Modifier.fillMaxSize()) {
                    LazyColumn(
                        state = lazyListState,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 12.dp),
                        contentPadding = PaddingValues(bottom = 120.dp, end = 20.dp)
                    ) {
                        items(songs, key = { it.id }) { song ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(
                                        alpha = 0.3f
                                    )
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                SongRow(
                                    song = song,
                                    viewModel = viewModel,
                                    customOnClick = {
                                        viewModel.setQueue(songs, startSong = song)
                                    }
                                )
                            }
                        }
                    }
                    DraggableScrollbar(lazyListState, adaptiveColor)
                }
            }
        }
    }
}

@Composable
fun PlaylistDetailView(
    playlist: com.ianocent.musicplayer.data.Playlist,
    viewModel: MusicViewModel,
    adaptiveColor: Color,
    minibarTextColor: Color,
    onBack: () -> Unit,
    onShuffle: () -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var showCardSheet by remember { mutableStateOf(false) }
    var songCardTarget by remember { mutableStateOf<com.ianocent.musicplayer.data.Song?>(null) }
    var songCardArt by remember { mutableStateOf<Bitmap?>(null) }
    var swipeDeleteSong by remember { mutableStateOf<com.ianocent.musicplayer.data.Song?>(null) }

    val exportContext = androidx.compose.ui.platform.LocalContext.current
    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("audio/x-mpegurl")
    ) { uri ->
        uri?.let {
            viewModel.exportPlaylistM3u(playlist, it) { count ->
                android.widget.Toast.makeText(
                    exportContext,
                    if (count > 0) "Exported $count songs to M3U" else "Export failed",
                    android.widget.Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    // Gunakan mutableStateList agar UI tahu kapan harus update saat item digeser
    val playlistSongs = remember(playlist.songIds) {
        viewModel.getSongsInPlaylist(playlist).toMutableStateList()
    }

    val lazyListState = rememberLazyListState()

    // Perbaikan: Hapus 'onDragEnd' yang error, gunakan logic update di 'onMove'
    val reorderableState = rememberReorderableLazyListState(
        lazyListState = lazyListState,
        onMove = { from, to ->
            // 1. Update UI secara instan
            playlistSongs.add(to.index, playlistSongs.removeAt(from.index))

            // 2. Kirim update ke ViewModel secara real-time
            val newIds = playlistSongs.map { it.id }
            viewModel.savePlaylistOrder(playlist, newIds)
        }
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp, bottom = 16.dp, start = 16.dp, end = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .glassIconBackdrop(dark = isAppInDark())
                ) {
                    Icon(nounIcon(R.drawable.noun_arrow_left), contentDescription = "Back", modifier = Modifier.size(22.dp))
                }
                Text(
                    text = playlist.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center
                )
                Box {
                    var menuExpanded by remember { mutableStateOf(false) }
                    IconButton(
                        onClick = { menuExpanded = true },
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .glassIconBackdrop(dark = isAppInDark())
                    ) {
                        Icon(nounIcon(R.drawable.noun_threedot), contentDescription = "Menu", modifier = Modifier.size(20.dp))
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Add Songs") },
                            modifier = Modifier.padding(vertical = 4.dp),
                            onClick = { menuExpanded = false; showAddDialog = true },
                            leadingIcon = { Icon(nounIcon(R.drawable.noun_queue), null) }
                        )
                        DropdownMenuItem(
                            text = { Text("Share") },
                            modifier = Modifier.padding(vertical = 4.dp),
                            onClick = { menuExpanded = false; showCardSheet = true },
                            leadingIcon = { Icon(Icons.Rounded.Share, null) }
                        )
                        DropdownMenuItem(
                            text = { Text("Export M3U") },
                            modifier = Modifier.padding(vertical = 4.dp),
                            onClick = {
                                menuExpanded = false
                                exportLauncher.launch("${playlist.name}.m3u")
                            },
                            leadingIcon = { Icon(nounIcon(R.drawable.noun_import), null) }
                        )
                        DropdownMenuItem(
                            text = { Text("Shuffle") },
                            modifier = Modifier.padding(vertical = 4.dp),
                            onClick = { menuExpanded = false; onShuffle() },
                            leadingIcon = { Icon(nounIcon(R.drawable.noun_shuffle), null) }
                        )
                    }
                }
            }

            if (playlistSongs.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text("This playlist is empty", color = Color.Gray)
                }
            } else {
                Box(modifier = Modifier.fillMaxSize()) {
                    LazyColumn(
                        state = lazyListState,
                        flingBehavior = rememberSnapFlingBehavior(lazyListState = lazyListState),
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 12.dp),
                        contentPadding = PaddingValues(bottom = 120.dp, end = 20.dp)
                    ) {
                        items(playlistSongs, key = { it.id }) { song ->
                            val density = LocalDensity.current
                            val swipeThresholdPx = with(density) { 72.dp.toPx() }
                            val maxSwipePx = with(density) { 88.dp.toPx() }

                            var offsetX by remember { mutableStateOf(0f) }
                            var isSwipedOpen by remember { mutableStateOf(false) }

                            val animatedOffsetX by animateFloatAsState(
                                targetValue = offsetX,
                                animationSpec = spring(dampingRatio = 0.8f, stiffness = 400f),
                                label = "swipe_offset"
                            )
                            val revealProgress = (offsetX / swipeThresholdPx).coerceIn(0f, 1f)
                            val revealProgressRight = (-offsetX / swipeThresholdPx).coerceIn(0f, 1f)

                            ReorderableItem(reorderableState, key = song.id) { isDragging ->
                                val elevation by animateDpAsState(
                                    if (isDragging) 8.dp else 0.dp,
                                    label = "drag_elevation"
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                ) {
                                    // Right swipe (negative) -> Delete
                                    if (offsetX < -4f) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.CenterEnd)
                                                .padding(end = 16.dp)
                                                .size(40.dp)
                                                .graphicsLayer {
                                                    alpha = revealProgressRight
                                                    scaleX = 0.6f + 0.4f * revealProgressRight
                                                    scaleY = 0.6f + 0.4f * revealProgressRight
                                                }
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(Color.Red.copy(alpha = 0.2f))
                                                .clickable(enabled = isSwipedOpen) {
                                                    swipeDeleteSong = song
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(nounIcon(R.drawable.noun_delete), "Delete", tint = Color.Red, modifier = Modifier.size(24.dp))
                                        }
                                    }

                                    // Left swipe -> Song Card
                                    if (offsetX > 4f) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.CenterStart)
                                                .padding(start = 16.dp)
                                                .size(40.dp)
                                                .graphicsLayer {
                                                    alpha = revealProgress
                                                    scaleX = 0.6f + 0.4f * revealProgress
                                                    scaleY = 0.6f + 0.4f * revealProgress
                                                }
                                                .clip(RoundedCornerShape(12.dp))
                                                .glassIconBackdrop(dark = isAppInDark(), accent = adaptiveColor)
                                                .clickable(enabled = isSwipedOpen) {
                                                    songCardTarget = song
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(nounIcon(R.drawable.noun_image), "Song Card", tint = adaptiveColor, modifier = Modifier.size(24.dp))
                                        }
                                    }

                                    Box(
                                        modifier = Modifier
                                            .offset { IntOffset(animatedOffsetX.roundToInt(), 0) }
                                            .fillMaxWidth()
                                            .pointerInput(song.id) {
                                                detectHorizontalDragGestures(
                                                    onDragEnd = {
                                                        offsetX = if (offsetX <= -swipeThresholdPx) {
                                                            isSwipedOpen = true
                                                            -swipeThresholdPx
                                                        } else if (offsetX >= swipeThresholdPx) {
                                                            isSwipedOpen = true
                                                            swipeThresholdPx
                                                        } else {
                                                            isSwipedOpen = false
                                                            0f
                                                        }
                                                    },
                                                    onDragCancel = {
                                                        offsetX = if (isSwipedOpen) {
                                                            if (offsetX < 0) -swipeThresholdPx else swipeThresholdPx
                                                        } else 0f
                                                    }
                                                ) { change, dragAmount ->
                                                    change.consume()
                                                    offsetX = (offsetX + dragAmount).coerceIn(-maxSwipePx, maxSwipePx)
                                                }
                                            }
                                    ) {
                                        Card(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp)
                                                .shadow(elevation, RoundedCornerShape(12.dp)),
                                            colors = CardDefaults.cardColors(
                                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(
                                                    alpha = 0.3f
                                                )
                                            ),
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(24.dp)
                                                        .clip(CircleShape)
                                                        .glassIconBackdrop(dark = isAppInDark(), accent = adaptiveColor)
                                                        .draggableHandle(),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(Icons.Rounded.DragHandle, "Drag", tint = adaptiveColor, modifier = Modifier.size(16.dp))
                                                }
                                                Spacer(Modifier.width(8.dp))
                                                SongRow(
                                                    song = song,
                                                    viewModel = viewModel,
                                                    customOnClick = {
                                                        if (isSwipedOpen) {
                                                            offsetX = 0f
                                                            isSwipedOpen = false
                                                        } else {
                                                            viewModel.setQueue(playlistSongs, startSong = song)
                                                        }
                                                    },
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                        }
                                    }

                                    if (swipeDeleteSong != null) {
                                        AlertDialog(
                                            onDismissRequest = { swipeDeleteSong = null; offsetX = 0f; isSwipedOpen = false },
                                            containerColor = MaterialTheme.colorScheme.surface,
                                            shape = RoundedCornerShape(24.dp),
                                            title = { Text("Remove from Playlist", fontWeight = FontWeight.Bold) },
                                            text = { Text("Remove \"${swipeDeleteSong!!.title}\" from this playlist?") },
                                            confirmButton = {
                                                TextButton(onClick = {
                                                    viewModel.savePlaylistOrder(playlist, playlistSongs.filter { it.id != swipeDeleteSong!!.id }.map { it.id })
                                                    swipeDeleteSong = null
                                                    offsetX = 0f
                                                    isSwipedOpen = false
                                                }) { Text("Remove", color = Color.Red) }
                                            },
                                            dismissButton = { TextButton(onClick = { swipeDeleteSong = null }) { Text("Cancel") } }
                                        )
                                    }
                                }
                            }
                        }
                    }
                    DraggableScrollbar(lazyListState, adaptiveColor)
                }
            }
        }

    }

    if (showAddDialog) {
        AddSongsToPlaylistDialog(
            playlist = playlist,
            allSongs = viewModel.getAllSongsForDialog(),
            onDismiss = { showAddDialog = false },
            onAdd = { ids ->
                viewModel.addSongsToPlaylist(playlist, ids)
                showAddDialog = false
            }
        )
    }

    if (showCardSheet) {
        com.ianocent.musicplayer.ui.PlaylistCardSheet(
            playlist = playlist,
            viewModel = viewModel,
            accentColor = adaptiveColor,
            onDismiss = { showCardSheet = false }
        )
    }

    songCardTarget?.let { target ->
        LaunchedEffect(target.id) {
            songCardArt = null
            viewModel.getHighResArt(target) { songCardArt = it }
        }
        com.ianocent.musicplayer.ui.SongCardSheet(
            song = target,
            albumArt = songCardArt,
            accentColor = adaptiveColor,
            onDismiss = { songCardTarget = null }
        )
    }
}
@Composable
fun MusicRecapBanner(
    recap: com.ianocent.musicplayer.data.MonthlyRecap,
    accentColor: Color,
    onGenerateCard: () -> Unit,
    onDismiss: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = accentColor.copy(alpha = 0.08f)
        )
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = recap.monthLabel,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = accentColor
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Your Recap",
                        style = MaterialTheme.typography.labelSmall,
                        color = accentColor.copy(alpha = 0.6f)
                    )
                    Spacer(Modifier.width(8.dp))
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Close,
                            contentDescription = "Dismiss",
                            tint = accentColor.copy(alpha = 0.5f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                RecapStat(label = "Plays", value = "${recap.totalPlays}", accentColor = accentColor)
                RecapStat(label = "Minutes", value = "${recap.totalMinutes}", accentColor = accentColor)
                RecapStat(label = "Artists", value = "${recap.topArtists.size}", accentColor = accentColor)
            }

            Spacer(Modifier.height(14.dp))

            if (recap.topSongs.isNotEmpty()) {
                Text(
                    "Top Songs",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = accentColor
                )
                Spacer(Modifier.height(6.dp))
                recap.topSongs.take(5).forEach { song ->
                    Row(
                        modifier = Modifier.padding(vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.MusicNote,
                            contentDescription = null,
                            tint = accentColor.copy(alpha = 0.7f),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "${song.title} — ${song.artist}",
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            if (recap.topArtists.isNotEmpty()) {
                Text(
                    "Top Artists",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = accentColor
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    recap.topArtists.take(4).forEach { (artist, _) ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = accentColor.copy(alpha = 0.12f)
                        ) {
                            Text(
                                text = artist,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                color = accentColor
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            val commentScrollState = rememberScrollState()
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 70.dp),
                shape = RoundedCornerShape(16.dp),
                color = accentColor.copy(alpha = 0.06f)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Text(
                        text = recap.tasteComment,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .padding(end = 12.dp)
                            .verticalScroll(commentScrollState),
                        style = MaterialTheme.typography.bodySmall,
                        lineHeight = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                        fontStyle = FontStyle.Italic
                    )

                    if (commentScrollState.maxValue > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .padding(end = 4.dp, top = 8.dp, bottom = 8.dp)
                                .fillMaxHeight()
                                .width(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(accentColor.copy(alpha = 0.1f))
                        ) {
                            val scrollFraction = commentScrollState.value.toFloat() / commentScrollState.maxValue.toFloat()
                            val thumbHeightFraction = 0.3f

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .fillMaxHeight(thumbHeightFraction)
                                    .align(Alignment.TopCenter)
                                    .graphicsLayer {
                                        translationY =
                                            (size.height * (1f - thumbHeightFraction) * scrollFraction)
                                    }
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(accentColor.copy(alpha = 0.5f))
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            Button(
                onClick = onGenerateCard,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                shape = RoundedCornerShape(12.dp)
            ) {
//                Icon(nounIcon(R.drawable.noun_image), contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Save to Gallery")
            }
        }
    }
}

@Composable
fun RecapStat(label: String, value: String, accentColor: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = accentColor
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
        )
    }
}

@Composable
fun MiniSongInfo(
    song: Song,
    viewModel: MusicViewModel,
    adaptiveColor: Color,
    onNowPlayingClick: () -> Unit = {},
    onMiniPlayerLayout: (ElementRect, ElementRect) -> Unit = { _, _ -> },
    isNowPlayingVisible: Boolean = false,
    isPlaying: Boolean = false,
    isBuffering: Boolean = false,
    currentPosition: Long = 0,
    duration: Long = 0,
    isPillAtBottom: Boolean,
    onToggleVolume: () -> Unit,
    hazeState: dev.chrisbanes.haze.HazeState? = null
) {
    var art by remember(song.id) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(song.id) {
        viewModel.getCachedArt(song) { bitmap -> art = bitmap?.asImageBitmap() }
    }

    val rotationAnim = remember { androidx.compose.animation.core.Animatable(0f) }
    LaunchedEffect(isPlaying) {
        if (isPlaying) {
            rotationAnim.animateTo(
                targetValue = rotationAnim.value + 360f,
                animationSpec = infiniteRepeatable(
                    animation = tween(8000, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                )
            )
        } else {
            rotationAnim.stop()
        }
    }

    val glassConfig = rememberGlassConfig(viewModel)
    IanGlassSurface(
        config = glassConfig.copy(cornerRadius = 28f),
        modifier = Modifier.fillMaxWidth().padding(start = 8.dp, end = 8.dp, top = 8.dp),
        shape = RoundedCornerShape(28.dp),
        state = hazeState,
        fallbackColor = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .pointerInput(isPillAtBottom) {
                    var accDx = 0f
                    var accDy = 0f
                    detectDragGestures(
                        onDragEnd = {
                            val absDx = kotlin.math.abs(accDx)
                            val absDy = kotlin.math.abs(accDy)
                            val threshold = 30f

                            if (absDy > absDx && absDy > threshold) {
                                if (accDy < 0 && isPillAtBottom) {
                                    // Swipe up when at bottom -> move to top
                                    viewModel.setPillAtBottom(false)
                                } else if (accDy > 0 && !isPillAtBottom) {
                                    // Swipe down when at top -> move to bottom
                                    viewModel.setPillAtBottom(true)
                                }
                            } else if (absDx > absDy && absDx > threshold) {
                                if (accDx < -threshold) {
                                    // Swipe left -> show volume
                                    onToggleVolume()
                                }
                            }
                            accDx = 0f
                            accDy = 0f
                        },
                        onDragCancel = { accDx = 0f; accDy = 0f }
                    ) { change, dragAmount ->
                        change.consume()
                        accDx += dragAmount.x
                        accDy += dragAmount.y
                    }
                },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .graphicsLayer {
                        if (isNowPlayingVisible) {
                            alpha = 0f
                        } else {
                            rotationZ = rotationAnim.value
                            alpha = 1f
                        }
                    }
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .clickable { onNowPlayingClick() }
                    .onGloballyPositioned { coords ->
                        val pos = coords.positionInWindow()
                        val sz = coords.size
                        onMiniPlayerLayout(
                            ElementRect(
                                center = androidx.compose.ui.geometry.Offset(
                                    pos.x + sz.width / 2f,
                                    pos.y + sz.height / 2f
                                ),
                                size = androidx.compose.ui.geometry.Size(
                                    sz.width.toFloat(),
                                    sz.height.toFloat()
                                )
                            ),
                            ElementRect(
                                center = androidx.compose.ui.geometry.Offset.Zero,
                                size = androidx.compose.ui.geometry.Size.Zero
                            )
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                if (art != null) {
                    Image(
                        bitmap = art!!,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(Icons.Rounded.MusicNote, contentDescription = null, modifier = Modifier.size(20.dp))
                }

                if (isBuffering) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.3f)),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    }
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Listening to: ${song.title}",
                    style = MaterialTheme.typography.labelLarge.copy(
                        // M3 lines park the extra leading BELOW the glyphs, which
                        // is why the text+slider block read slightly low inside
                        // the glass. Centering in the line box fixes the balance.
                        lineHeight = 16.sp,
                        lineHeightStyle = LineHeightStyle(
                            alignment = LineHeightStyle.Alignment.Center,
                            trim = LineHeightStyle.Trim.Both
                        )
                    ),
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                val animatedProgress by animateFloatAsState(
                    targetValue = if (duration > 0) currentPosition.toFloat() / duration.toFloat() else 0f,
                    animationSpec = tween(durationMillis = 500)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color.Gray.copy(alpha = 0.3f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedProgress.coerceIn(0f, 1f))
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(2.dp))
                            .background(adaptiveColor)
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Timer Vertikal dipojok kanan
            val minutes = java.util.concurrent.TimeUnit.MILLISECONDS.toMinutes(currentPosition)
            val seconds = java.util.concurrent.TimeUnit.MILLISECONDS.toSeconds(currentPosition) % 60
            val minStr = String.format("%02d", minutes)
            val secStr = String.format("%02d", seconds)

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.width(44.dp)
            ) {
                Text(text = minStr, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                Text(text = secStr, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun rememberGlassConfig(viewModel: MusicViewModel): IanGlassConfig {
    val enabled by viewModel.glassEnabled.collectAsState()
    val blur by viewModel.glassBlur.collectAsState()
    val vibrancy by viewModel.glassVibrancy.collectAsState()
    return rememberGlassConfig(enabled, blur, vibrancy)
}

@Composable
fun MiniLayoutDefault(
    viewModel: MusicViewModel,
    isPlaying: Boolean,
    isShuffleOn: Boolean,
    repeatMode: Int,
    btnBg: Color,
    btnTint: Color,
    hasBg: Boolean,
    adaptiveColor: Color,
    minibarTextColor: Color,
    currentSong: Song? = null,
    onNowPlayingClick: () -> Unit = {},
    onMiniPlayerLayout: (ElementRect, ElementRect) -> Unit = { _, _ -> },
    isNowPlayingVisible: Boolean = false,
    isBuffering: Boolean = false,
    currentPosition: Long = 0,
    duration: Long = 0,
    isPillAtBottom: Boolean = false,
    onToggleVolume: () -> Unit = {},
    hazeState: dev.chrisbanes.haze.HazeState? = null
) {
    val activeBg = adaptiveColor.copy(alpha = 0.35f)
    val inactBg = adaptiveColor.copy(alpha = 0.18f)
    val inactTint = minibarTextColor.copy(alpha = 0.75f)
    Column(modifier = Modifier.fillMaxWidth()) {
        if (currentSong != null && isPillAtBottom) {
            MiniSongInfo(
                song = currentSong,
                viewModel = viewModel,
                adaptiveColor = adaptiveColor,
                onNowPlayingClick = onNowPlayingClick,
                onMiniPlayerLayout = onMiniPlayerLayout,
                isNowPlayingVisible = isNowPlayingVisible,
                isPlaying = isPlaying,
                isBuffering = isBuffering,
                currentPosition = currentPosition,
                duration = duration,
                isPillAtBottom = true,
                onToggleVolume = onToggleVolume,
                hazeState = hazeState
            )
        }
        Box(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp)
                    .pointerInput(Unit) {
                        var accDx = 0f
                        var accDy = 0f
                        detectDragGestures(
                            onDragEnd = {
                                val absDx = kotlin.math.abs(accDx)
                                val absDy = kotlin.math.abs(accDy)
                                val threshold = 40f

                                if (absDy > absDx && absDy > threshold) {
                                    if (accDy < 0) {
                                        // SWIPE UP → NowPlayingScreen
                                        onNowPlayingClick()
                                    } else {
                                        // SWIPE DOWN → cycle layout
                                        viewModel.setMiniLayoutIndex((viewModel.miniLayoutIndex.value + 1) % 3)
                                    }
                                }
                                accDx = 0f
                                accDy = 0f
                            },
                            onDragCancel = { accDx = 0f; accDy = 0f }
                        ) { change, dragAmount ->
                            change.consume()
                            accDx += dragAmount.x
                            accDy += dragAmount.y
                        }
                    }
            ) {
                MiniControlButton(
                    icon = if (isPlaying) nounIcon(R.drawable.noun_pause) else nounIcon(R.drawable.noun_play),
                    onClick = { viewModel.togglePlayPause() },
                    bg = adaptiveColor.copy(alpha = 0.2f), tint = adaptiveColor, size = 44.dp,
                    accent = adaptiveColor
                )
                MiniControlButton(nounIcon(R.drawable.noun_prev), { viewModel.playPrevious() },
                    adaptiveColor.copy(alpha = 0.2f), adaptiveColor, 44.dp, accent = adaptiveColor)
                MiniControlButton(nounIcon(R.drawable.noun_next), { viewModel.playNext() },
                    adaptiveColor.copy(alpha = 0.2f), adaptiveColor, 44.dp, accent = adaptiveColor)
                MiniControlButton(
                    nounIcon(R.drawable.noun_shuffle), { viewModel.toggleShuffle() },
                    if (isShuffleOn) activeBg else inactBg,
                    if (isShuffleOn) adaptiveColor else inactTint, 44.dp,
                    accent = adaptiveColor, active = isShuffleOn
                )
                MiniControlButton(
                    if (repeatMode == androidx.media3.common.Player.REPEAT_MODE_ONE) nounIcon(R.drawable.noun_repeat_one) else nounIcon(R.drawable.noun_repeat),
                    { viewModel.toggleRepeat() },
                    if (repeatMode != androidx.media3.common.Player.REPEAT_MODE_OFF) activeBg else inactBg,
                    if (repeatMode != androidx.media3.common.Player.REPEAT_MODE_OFF) adaptiveColor else inactTint, 44.dp,
                    accent = adaptiveColor, active = repeatMode != androidx.media3.common.Player.REPEAT_MODE_OFF
                )
            }
        }
    }
}

@Composable
fun MiniLayoutFloating(
    viewModel: MusicViewModel,
    isPlaying: Boolean,
    btnTint: Color,
    adaptiveColor: Color,
    minibarTextColor: Color,
    isBuffering: Boolean,
    currentSong: Song? = null,
    onNowPlayingClick: () -> Unit = {},
    isPillAtBottom: Boolean = false,
    currentPosition: Long = 0,
    duration: Long = 0,
    onToggleVolume: () -> Unit = {},
    hazeState: dev.chrisbanes.haze.HazeState? = null
) {
    val shuffleOn by viewModel.isShuffleOn.collectAsState()
    val repeat by viewModel.repeatMode.collectAsState()
    val inactTint = minibarTextColor.copy(alpha = 0.75f)
    val inactBg = adaptiveColor.copy(alpha = 0.18f)
    val activeBg = adaptiveColor.copy(alpha = 0.35f)
    Column(modifier = Modifier.fillMaxWidth()) {
        if (currentSong != null && isPillAtBottom) {
            MiniSongInfo(
                song = currentSong,
                viewModel = viewModel,
                adaptiveColor = adaptiveColor,
                onNowPlayingClick = onNowPlayingClick,
                isPillAtBottom = true,
                isPlaying = isPlaying,
                isBuffering = isBuffering,
                currentPosition = currentPosition,
                duration = duration,
                onToggleVolume = onToggleVolume,
                hazeState = hazeState
            )
        }
        Box(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .pointerInput(Unit) {
                        var accDx = 0f
                        var accDy = 0f
                        detectDragGestures(
                            onDragEnd = {
                                val absDx = kotlin.math.abs(accDx)
                                val absDy = kotlin.math.abs(accDy)
                                val threshold = 40f

                                if (absDy > absDx && absDy > threshold) {
                                    if (accDy < 0) {
                                        // SWIPE UP → NowPlayingScreen
                                        onNowPlayingClick()
                                    } else {
                                        // SWIPE DOWN → cycle layout
                                        viewModel.setMiniLayoutIndex((viewModel.miniLayoutIndex.value + 1) % 3)
                                    }
                                }
                                accDx = 0f
                                accDy = 0f
                            },
                            onDragCancel = { accDx = 0f; accDy = 0f }
                        ) { change, dragAmount ->
                            change.consume()
                            accDx += dragAmount.x
                            accDy += dragAmount.y
                        }
                    },
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MiniControlButton(nounIcon(R.drawable.noun_shuffle), { viewModel.toggleShuffle() },
                    bg = if (shuffleOn) activeBg else inactBg,
                    tint = if (shuffleOn) adaptiveColor else inactTint, size = 44.dp,
                    accent = adaptiveColor, active = shuffleOn)
                MiniControlButton(nounIcon(R.drawable.noun_prev), { viewModel.playPrevious() },
                    adaptiveColor.copy(alpha = 0.2f), adaptiveColor, 44.dp, accent = adaptiveColor)
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .glassIconBackdrop(dark = isAppInDark(), accent = adaptiveColor)
                        .clickable { viewModel.togglePlayPause() },
                    contentAlignment = Alignment.Center
                ) {
                    if (isBuffering) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp, color = adaptiveColor)
                    } else {
                        Icon(
                            if (isPlaying) nounIcon(R.drawable.noun_pause) else nounIcon(R.drawable.noun_play),
                            null, tint = adaptiveColor, modifier = Modifier.size(28.dp)
                        )
                    }
                }
                MiniControlButton(nounIcon(R.drawable.noun_next), { viewModel.playNext() },
                    adaptiveColor.copy(alpha = 0.2f), adaptiveColor, 44.dp, accent = adaptiveColor)
                MiniControlButton(
                    if (repeat == androidx.media3.common.Player.REPEAT_MODE_ONE) nounIcon(R.drawable.noun_repeat_one) else nounIcon(R.drawable.noun_repeat),
                    { viewModel.toggleRepeat() },
                    bg = if (repeat != androidx.media3.common.Player.REPEAT_MODE_OFF) activeBg else inactBg,
                    tint = if (repeat != androidx.media3.common.Player.REPEAT_MODE_OFF) adaptiveColor else inactTint, size = 44.dp,
                    accent = adaptiveColor, active = repeat != androidx.media3.common.Player.REPEAT_MODE_OFF)
            }
        }
    }
}

@Composable
fun MiniLayoutQueue(
    viewModel: MusicViewModel,
    isPlaying: Boolean,
    isShuffleOn: Boolean,
    repeatMode: Int,
    btnTint: Color,
    adaptiveColor: Color,
    minibarTextColor: Color,
    currentSong: Song? = null,
    onNowPlayingClick: () -> Unit = {},
    isPillAtBottom: Boolean = false,
    currentPosition: Long = 0,
    duration: Long = 0,
    onToggleVolume: () -> Unit = {},
    hazeState: dev.chrisbanes.haze.HazeState? = null
) {
    val inactTint = minibarTextColor.copy(alpha = 0.75f)
    val activeBg = adaptiveColor.copy(alpha = 0.35f)

    Column(modifier = Modifier.fillMaxWidth()) {
        if (currentSong != null && isPillAtBottom) {
            MiniSongInfo(
                song = currentSong,
                viewModel = viewModel,
                adaptiveColor = adaptiveColor,
                onNowPlayingClick = onNowPlayingClick,
                isPillAtBottom = true,
                isPlaying = isPlaying,
                isBuffering = false,
                currentPosition = currentPosition,
                duration = duration,
                onToggleVolume = onToggleVolume,
                hazeState = hazeState
            )
        }

        Box(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 12.dp)
                    .pointerInput(Unit) {
                        var accDx = 0f
                        var accDy = 0f
                        detectDragGestures(
                            onDragEnd = {
                                val absDx = kotlin.math.abs(accDx)
                                val absDy = kotlin.math.abs(accDy)
                                val threshold = 40f

                                if (absDy > absDx && absDy > threshold) {
                                    if (accDy < 0) onNowPlayingClick()
                                    else viewModel.setMiniLayoutIndex((viewModel.miniLayoutIndex.value + 1) % 3)
                                }
                                accDx = 0f; accDy = 0f
                            },
                            onDragCancel = { accDx = 0f; accDy = 0f }
                        ) { change, dragAmount ->
                            change.consume()
                            accDx += dragAmount.x
                            accDy += dragAmount.y
                        }
                    },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Mode
                IconButton(
                    onClick = { viewModel.toggleShuffle() },
                    modifier = Modifier.size(36.dp).clip(CircleShape).glassIconBackdrop(
                        dark = isAppInDark(), accent = adaptiveColor, active = isShuffleOn
                    )
                ) {
                    Icon(nounIcon(R.drawable.noun_shuffle), null, tint = if (isShuffleOn) adaptiveColor else inactTint, modifier = Modifier.size(22.dp))
                }

                // Center Group
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .glassIconBackdrop(dark = isAppInDark(), accent = adaptiveColor)
                            .clickable { viewModel.playPrevious() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            nounIcon(R.drawable.noun_prev), null, tint = adaptiveColor,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .glassIconBackdrop(dark = isAppInDark(), accent = adaptiveColor)
                            .clickable { viewModel.togglePlayPause() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            if (isPlaying) nounIcon(R.drawable.noun_pause) else nounIcon(R.drawable.noun_play),
                            null, tint = adaptiveColor, modifier = Modifier.size(30.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .glassIconBackdrop(dark = isAppInDark(), accent = adaptiveColor)
                            .clickable { viewModel.playNext() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            nounIcon(R.drawable.noun_next), null, tint = adaptiveColor,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                // Right Mode
                IconButton(
                    onClick = { viewModel.toggleRepeat() },
                    modifier = Modifier.size(36.dp).clip(CircleShape).glassIconBackdrop(
                        dark = isAppInDark(),
                        accent = adaptiveColor,
                        active = repeatMode != androidx.media3.common.Player.REPEAT_MODE_OFF
                    )
                ) {
                    Icon(
                        if (repeatMode == androidx.media3.common.Player.REPEAT_MODE_ONE) nounIcon(R.drawable.noun_repeat_one) else nounIcon(R.drawable.noun_repeat),
                        null, tint = if (repeatMode != androidx.media3.common.Player.REPEAT_MODE_OFF) adaptiveColor else inactTint, modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun TrendingCard(
    song: com.ianocent.musicplayer.data.Song,
    viewModel: MusicViewModel,
    adaptiveColor: Color,
    modifier: Modifier = Modifier
) {
    var highResArt by remember(song.id) { mutableStateOf<android.graphics.Bitmap?>(null) }
    var isLoaded by remember(song.id) { mutableStateOf(false) }
    LaunchedEffect(song.id) {
        viewModel.getHighResArt(song) { b -> highResArt = b; isLoaded = true }
    }

    val isPlaceholder = StreamSources.needsResolution(song)
    var showFormatDialog by remember { mutableStateOf(false) }
    var formats by remember { mutableStateOf<List<com.ianocent.musicplayer.data.AudioFormat>>(emptyList()) }
    val trendingSongs = viewModel.trendingSongs.collectAsState().value

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .clickable {
                if (isPlaceholder) {
                    viewModel.getAudioFormats(song) { f ->
                        formats = f
                        showFormatDialog = true
                    }
                } else {
                    val others = trendingSongs.filter { it.id != song.id }
                    viewModel.setQueue(listOf(song) + others, startSong = song)
                }
            },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
        ),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(24.dp))
            ) {
                if (isLoaded && highResArt != null) {
                    Image(
                        bitmap = highResArt!!.asImageBitmap(),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(adaptiveColor.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.MusicNote,
                            null,
                            tint = adaptiveColor.copy(alpha = 0.4f),
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }

                // Play icon overlay
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(10.dp)
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.5f))
                        .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (isPlaceholder) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                    } else {
                        Icon(
                            nounIcon(R.drawable.noun_play),
                            null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                Text(
                    song.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    song.artist,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
        }
    }

    if (showFormatDialog) {
        AlertDialog(
            onDismissRequest = { showFormatDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(28.dp),
            title = { Text("Play Stream", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Choose quality:", style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(12.dp))
                    formats.forEach { fmt ->
                        TextButton(
                            onClick = {
                                showFormatDialog = false
                                val others = trendingSongs.filter { it.id != song.id }
                                viewModel.setQueue(listOf(song) + others, startSong = song)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(fmt.qualityLabel)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showFormatDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun CategoryCard(
    category: MusicViewModel.Category,
    isLoading: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MusicViewModel? = null,
    artSong: Song? = null
) {
    var artBitmap by remember(artSong?.id) { mutableStateOf<ImageBitmap?>(null) }

    LaunchedEffect(artSong?.id) {
        if (artSong != null && viewModel != null) {
            viewModel.getHighResArt(artSong) { bitmap ->
                artBitmap = bitmap?.asImageBitmap()
            }
        }
    }

    Card(
        modifier = modifier
            .clip(RoundedCornerShape(28.dp))
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent
        ),
        shape = RoundedCornerShape(28.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
        ) {
            // Background Image with Gradient
            if (artBitmap != null) {
                Image(
                    bitmap = artBitmap!!,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(accentColor.copy(alpha = 0.3f), accentColor.copy(alpha = 0.1f))
                            )
                        )
                )
            }

            // Glassmorphism-style overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.2f),
                                Color.Black.copy(alpha = 0.7f)
                            )
                        )
                    )
            )

            // Content
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.Bottom,
                horizontalAlignment = Alignment.Start
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = Color.White
                    )
                    Spacer(Modifier.height(4.dp))
                }

                Text(
                    category.name,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    style = if (category.isMood) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (!category.isMood) {
                    Text(
                        "Collection",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                }
            }

            // Decorative top-right icon
            if (category.isMood) {
                val moodIcon = when(category.name) {
                    "Sad" -> Icons.Rounded.SentimentDissatisfied
                    "Energetic" -> Icons.Rounded.Bolt
                    "Chill" -> Icons.Rounded.SelfImprovement
                    "Happy" -> Icons.Rounded.SentimentVerySatisfied
                    "Romantic" -> nounIcon(R.drawable.noun_love)
                    "Dark" -> Icons.Rounded.NightsStay
                    else -> Icons.Rounded.MusicNote
                }
                Icon(
                    moodIcon,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.4f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .size(24.dp)
                )
            }
        }
    }
}

@Composable
fun VoiceSpectrum(
    rmsLevel: Float,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val barCount = 7
    val infiniteTransition = rememberInfiniteTransition(label = "spectrum")
    val barHeights = remember { List(barCount) { 0f } }

    // Each bar gets its own animated float with different phase
    val bars = barHeights.mapIndexed { index, _ ->
        infiniteTransition.animateFloat(
            initialValue = 4f,
            targetValue = (4f + rmsLevel * 28f * (0.5f + (index * 0.15f))).coerceIn(4f, 48f),
            animationSpec = infiniteRepeatable(
                animation = tween(300 + index * 50, delayMillis = index * 80),
                repeatMode = RepeatMode.Reverse
            ),
            label = "bar$index"
        )
    }

    Box(
        modifier = modifier.size(40.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            bars.forEach { barValue ->
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(barValue.value.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(accentColor.copy(alpha = 0.8f))
                )
            }
        }
    }
}
@Preview(showBackground = true, name = "Mini Player Default")
@Composable
fun MiniPlayerPreview() {
    IanPlayerTheme(darkTheme = true) {
        Box(modifier = Modifier.padding(16.dp).background(Color.Black)) {
            MiniLayoutDefault(
                viewModel = viewModel(),
                isPlaying = true,
                isShuffleOn = false,
                repeatMode = 0,
                btnBg = Color.Transparent,
                btnTint = Color.White,
                hasBg = true,
                adaptiveColor = Color(0xFF1DB954),
                minibarTextColor = Color.White,
                currentSong = Song(1, "Sample Song Title", "Sample Artist", 300000, android.net.Uri.EMPTY),
                isPillAtBottom = true
            )
        }
    }
}

@Preview(showBackground = true, name = "Mini Player Floating")
@Composable
fun PreviewMiniPlayerFloating() {
    IanPlayerTheme(darkTheme = true) {
        Box(modifier = Modifier.padding(16.dp).background(Color.Black)) {
            MiniLayoutFloating(
                viewModel = viewModel(),
                isPlaying = false,
                btnTint = Color.White,
                adaptiveColor = Color(0xFFE91E63),
                minibarTextColor = Color.White,
                isBuffering = false,
                currentSong = Song(2, "Gerimis Mengundang", "Slam", 280000, android.net.Uri.EMPTY),
                isPillAtBottom = true
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsBottomSheet(
    isDarkMode: Boolean,
    onToggleDarkMode: () -> Unit,
    miniLayoutIndex: Int,
    onLayoutChange: (Int) -> Unit,
    isPillAtBottom: Boolean,
    onPillPositionChange: (Boolean) -> Unit,
    isVoiceAssistantEnabled: Boolean,
    onVoiceAssistantToggle: () -> Unit,
    userName: String,
    onUserNameChange: (String) -> Unit,
    avatarUri: String?,
    onAvatarChange: (String?) -> Unit,
    bannerUri: String?,
    onBannerChange: (String?) -> Unit,
    tabOrder: String,
    onTabOrderChange: (String) -> Unit,
    reduceMotion: Boolean,
    onReduceMotionChange: (Boolean) -> Unit,
    motionScale: Float,
    onMotionScaleChange: (Float) -> Unit,
    crossfadeMs: Int,
    onCrossfadeChange: (Int) -> Unit,
    glassEnabled: Boolean,
    glassBlur: Float,
    glassVibrancy: Float,
    onGlassEnabledChange: (Boolean) -> Unit,
    onGlassBlurChange: (Float) -> Unit,
    onGlassVibrancyChange: (Float) -> Unit,
    canvasFadeBeforeUpnext: Boolean,
    onCanvasFadeBeforeUpnextChange: (Boolean) -> Unit,
    spotifySpDc: String,
    onSpDcChange: (String) -> Unit,
    onCheckForUpdate: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current
    val layoutNames = listOf("Default", "Floating", "Compact")
    var editingName by remember { mutableStateOf(userName) }
    var pickedAvatarUri by remember { mutableStateOf(avatarUri) }
    var pickedBannerUri by remember { mutableStateOf(bannerUri) }
    var spDcDraft by remember(spotifySpDc) { mutableStateOf(spotifySpDc) }
    val spDcSaved = spotifySpDc
    val focusManager = LocalFocusManager.current
    val tabIds = listOf("songs" to "Songs", "albums" to "Albums", "stream" to "Stream", "playlists" to "Playlists")
    var currentTabOrder by remember { mutableStateOf(tabOrder.split(",")) }

    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            try {
                context.contentResolver.takePersistableUriPermission(
                    it, Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {}
            pickedAvatarUri = it.toString()
            onAvatarChange(it.toString())
        }
    }

    val bannerPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            try {
                context.contentResolver.takePersistableUriPermission(
                    it, Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {}
            pickedBannerUri = it.toString()
            onBannerChange(it.toString())
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            // Support Developer
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable {
                        try {
                            context.startActivity(
                                android.content.Intent(
                                    android.content.Intent.ACTION_VIEW,
                                    android.net.Uri.parse("https://saweria.co/ianocent")
                                )
                            )
                        } catch (_: Exception) {}
                    }
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = nounIcon(R.drawable.noun_love),
                    contentDescription = null,
                    tint = Color(0xFFE91E63),
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Support Developer :)",
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            // User Profile Section (Banner + Avatar + Username)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
            ) {
                Text(
                    text = "Your Profile",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = 10.dp)
                )

                // Banner Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.8f),
                                    MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f)
                                )
                            )
                        )
                        .clickable { bannerPicker.launch("image/*") }
                ) {
                    if (pickedBannerUri != null) {
                        coil.compose.AsyncImage(
                            model = pickedBannerUri,
                            contentDescription = "Profile Banner",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                    // Overlay tint & banner edit prompt
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.25f)),
                        contentAlignment = Alignment.TopEnd
                    ) {
                        IconButton(
                            onClick = { bannerPicker.launch("image/*") },
                            modifier = Modifier
                                .padding(8.dp)
                                .size(32.dp)
                                .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                        ) {
                            Icon(
                                imageVector = nounIcon(R.drawable.noun_image),
                                contentDescription = "Change Banner",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    // Avatar positioned over banner bottom-left
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(start = 16.dp, bottom = 12.dp)
                            .size(60.dp)
                            .clip(CircleShape)
                            .border(2.5.dp, Color.White, CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .clickable { avatarPicker.launch("image/*") },
                        contentAlignment = Alignment.Center
                    ) {
                        if (pickedAvatarUri != null) {
                            coil.compose.AsyncImage(
                                model = pickedAvatarUri,
                                contentDescription = "Avatar",
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Text(
                                text = editingName.firstOrNull()?.uppercase() ?: "?",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Username Input
                BasicTextField(
                    value = editingName,
                    onValueChange = { editingName = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Medium
                    ),
                    singleLine = true,
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = {
                        onUserNameChange(editingName)
                        focusManager.clearFocus()
                    }),
                    decorationBox = { innerTextField ->
                        if (editingName.isEmpty()) {
                            Text(
                                "Set your username",
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                            )
                        }
                        innerTextField()
                    }
                )
            }

            HorizontalDivider(modifier = Modifier.padding(bottom = 16.dp))

            // Header
            Text(
                text = "Settings",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 20.dp)
            )

            // Dark Mode Toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onToggleDarkMode() }
                    .padding(vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (isDarkMode) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Dark Mode",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
                Switch(
                    checked = isDarkMode,
                    onCheckedChange = { onToggleDarkMode() }
                )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            // Mini Player Layout
            Text(
                text = "Mini Player Layout",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = 12.dp, top = 8.dp)
            )

            layoutNames.forEachIndexed { index, name ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onLayoutChange(index) }
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = name,
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (miniLayoutIndex == index) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurface
                    )
                    if (miniLayoutIndex == index) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Selected",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            // Pill Position
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onPillPositionChange(!isPillAtBottom) }
                    .padding(vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (isPillAtBottom) Icons.Rounded.VerticalAlignBottom else Icons.Rounded.VerticalAlignTop,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Pill Position",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            text = if (isPillAtBottom) "Bottom" else "Top",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }
                Switch(
                    checked = isPillAtBottom,
                    onCheckedChange = { onPillPositionChange(it) }
                )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            // Voice Assistant
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onVoiceAssistantToggle() }
                    .padding(vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.RecordVoiceOver,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Voice Assistant",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            text = "\"Halo Yan\" wake word",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }
                Switch(
                    checked = isVoiceAssistantEnabled,
                    onCheckedChange = { onVoiceAssistantToggle() }
                )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            // Motion
            Text(
                text = "Motion",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = 12.dp, top = 8.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onReduceMotionChange(!reduceMotion) }
                    .padding(vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.SlowMotionVideo,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Reduce Motion",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            text = "Minimize animations & effects",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }
                Switch(
                    checked = reduceMotion,
                    onCheckedChange = { onReduceMotionChange(it) }
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Animation Scale",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "${(motionScale * 100).roundToInt()}%",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
            Slider(
                value = motionScale,
                onValueChange = { onMotionScaleChange(it.coerceIn(0.5f, 2f)) },
                valueRange = 0.5f..2f,
                steps = 5
            )

            /* Crossfade — hidden for now.
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            // Crossfade
            Text(
                text = "Crossfade",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = 12.dp, top = 8.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = crossfadeMs == SettingsStore.CROSSFADE_OFF,
                    onClick = { onCrossfadeChange(SettingsStore.CROSSFADE_OFF) },
                    label = { Text("Off") },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = crossfadeMs == SettingsStore.CROSSFADE_100,
                    onClick = { onCrossfadeChange(SettingsStore.CROSSFADE_100) },
                    label = { Text("0.1s") },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = crossfadeMs == SettingsStore.CROSSFADE_300,
                    onClick = { onCrossfadeChange(SettingsStore.CROSSFADE_300) },
                    label = { Text("0.3s") },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = crossfadeMs == SettingsStore.CROSSFADE_700,
                    onClick = { onCrossfadeChange(SettingsStore.CROSSFADE_700) },
                    label = { Text("0.7s") },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = crossfadeMs == SettingsStore.CROSSFADE_1200,
                    onClick = { onCrossfadeChange(SettingsStore.CROSSFADE_1200) },
                    label = { Text("1.2s") },
                    modifier = Modifier.weight(1f)
                )
            }
            */

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            // Liquid Glass
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Liquid Glass",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .weight(1f)
                        .padding(top = 8.dp, bottom = 8.dp)
                )
                Switch(
                    checked = glassEnabled,
                    onCheckedChange = onGlassEnabledChange
                )
            }

            if (glassEnabled) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Blur",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(0.4f)
                    )
                    Slider(
                        value = glassBlur,
                        onValueChange = { onGlassBlurChange(it) },
                        valueRange = 4f..40f,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${glassBlur.roundToInt()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Vibrancy",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(0.4f)
                    )
                    Slider(
                        value = glassVibrancy,
                        onValueChange = { onGlassVibrancyChange(it) },
                        valueRange = 0.1f..1f,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${(glassVibrancy * 100).roundToInt()}%",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }

            /* Canvas Fade Before Up Next — hidden for now.
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            // Canvas Fade Before Up Next — scopes the NowPlaying canvas
            // (generative/video/ken-burns) to just the album-art + song-info +
            // lyric area, fading to transparent before the Up Next list,
            // instead of covering the whole player screen.
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Canvas Fade Before Up Next",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Canvas (termasuk video canvas) cuma nyala di area lagu, memudar sebelum Up Next",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
                Switch(
                    checked = canvasFadeBeforeUpnext,
                    onCheckedChange = onCanvasFadeBeforeUpnextChange
                )
            }
            */

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            // Spotify sp_dc cookie — enables remote Spotify Canvas video
            // lookups. Optional; when empty the canvas pipeline stays idle.
            Text(
                text = "Spotify Canvas (SP_DC)",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = 4.dp, top = 8.dp)
            )
            Text(
                text = "Cookie sp_dc dari akun Spotify Lu (login spotify.com → DevTools → Cookies → sp_dc). Isi buat nyalain canvas video remote.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                modifier = Modifier.padding(bottom = 8.dp)
            )
            BasicTextField(
                value = spDcDraft,
                onValueChange = { spDcDraft = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                textStyle = MaterialTheme.typography.bodySmall.copy(
                    color = MaterialTheme.colorScheme.onSurface
                ),
                singleLine = true,
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = {
                    onSpDcChange(spDcDraft)
                    focusManager.clearFocus()
                }),
                decorationBox = { innerTextField ->
                    if (spDcDraft.isEmpty()) {
                        Text(
                            "sp_dc cookie (optional)",
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                        )
                    }
                    innerTextField()
                }
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (spDcSaved.isBlank()) "Canvas: nonaktif (belum ada cookie)" else "Canvas: aktif",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = {
                    onSpDcChange(spDcDraft)
                    focusManager.clearFocus()
                }) { Text("Simpan") }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            // Tab Order
            Text(
                text = "Tab Order",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = 12.dp, top = 8.dp)
            )

            currentTabOrder.forEachIndexed { index, tabId ->
                val label = tabIds.find { it.first == tabId }?.second ?: tabId
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${index + 1}. $label",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.weight(1f)
                    )
                    Row {
                        IconButton(
                            onClick = {
                                if (index > 0) {
                                    val mutable = currentTabOrder.toMutableList()
                                    val temp = mutable[index]
                                    mutable[index] = mutable[index - 1]
                                    mutable[index - 1] = temp
                                    currentTabOrder = mutable
                                    onTabOrderChange(mutable.joinToString(","))
                                }
                            },
                            enabled = index > 0,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Rounded.ArrowUpward, contentDescription = "Move up", modifier = Modifier.size(18.dp))
                        }
                        IconButton(
                            onClick = {
                                if (index < currentTabOrder.size - 1) {
                                    val mutable = currentTabOrder.toMutableList()
                                    val temp = mutable[index]
                                    mutable[index] = mutable[index + 1]
                                    mutable[index + 1] = temp
                                    currentTabOrder = mutable
                                    onTabOrderChange(mutable.joinToString(","))
                                }
                            },
                            enabled = index < currentTabOrder.size - 1,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Rounded.ArrowDownward, contentDescription = "Move down", modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            // Check for Updates
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onCheckForUpdate() }
                    .padding(vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Check for Updates",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            // Social Media
            Text(
                text = "Follow Ian",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = 12.dp, top = 8.dp)
            )

            socialMenuItems.forEach { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            try {
                                context.startActivity(
                                    android.content.Intent(
                                        android.content.Intent.ACTION_VIEW,
                                        android.net.Uri.parse(item.url)
                                    )
                                )
                            } catch (_: Exception) {}
                        }
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    when (item.label) {
                        "Facebook" -> FacebookIcon(modifier = Modifier.size(24.dp))
                        "Instagram" -> InstagramIcon(modifier = Modifier.size(24.dp))
                        "TikTok" -> TikTokIcon(modifier = Modifier.size(24.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}