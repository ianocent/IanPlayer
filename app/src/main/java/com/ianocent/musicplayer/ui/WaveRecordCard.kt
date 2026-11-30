package com.ianocent.musicplayer.ui
import androidx.compose.material.icons.rounded.Stop
import com.ianocent.musicplayer.R
import com.ianocent.musicplayer.data.RemoteErrorLogger
import com.ianocent.musicplayer.ui.glass.nounIcon



import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioRecord
import android.media.AudioFormat
import android.media.AudioPlaybackCaptureConfiguration
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaCodecList
import android.media.MediaFormat
import android.media.MediaMuxer
import android.media.MediaRecorder
import android.media.audiofx.Visualizer
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.provider.MediaStore
import timber.log.Timber
import android.view.Surface
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.layout.ContentScale
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresPermission
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.ianocent.musicplayer.data.LyricLine
import com.ianocent.musicplayer.data.Song
import com.ianocent.musicplayer.player.WaveProjectionService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.runtime.withFrameNanos
import java.io.File
import java.nio.ByteBuffer
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.sqrt

// ---------- ANIMATED LYRIC ----------
// Smooth per-line lyric: each time the active line changes the old line slides
// out while the new one slides in (with a soft fade), instead of the previous
// jittery "fade to zero, wait 50ms, swap the text" trick that read as a blink.
// AnimatedContent keeps the outgoing line alive during the transition so the
// motion is continuous — this is what makes it look smooth on the card.

@Composable
fun AnimatedLyricLine(syncedLyric: List<LyricLine>?, plainLyric: String?, currentPosition: Long, accentColor: Color, modifier: Modifier = Modifier) {
    val activeIndex: Int
    val text: String
    if (!syncedLyric.isNullOrEmpty()) {
        activeIndex = syncedLyric.indexOfLast { it.timeMs <= currentPosition }
        text = if (activeIndex >= 0) syncedLyric[activeIndex].text else ""
    } else if (!plainLyric.isNullOrBlank()) {
        val lines = plainLyric.lines().filter { it.isNotBlank() }
        activeIndex = ((currentPosition % 5000L).toFloat() / 5000f * lines.size)
            .toInt()
            .coerceIn(0, (lines.size - 1).coerceAtLeast(0))
        text = lines.getOrElse(activeIndex) { "" }
    } else {
        activeIndex = -1
        text = ""
    }

    AnimatedContent(
        targetState = activeIndex to text,
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
        label = "wave_lyric",
        transitionSpec = {
            // Forward: the new line rises from below, old line slides up out.
            val dir = if (targetState.first >= initialState.first) 1f else -1f
            (slideInVertically(
                animationSpec = tween(340, easing = FastOutSlowInEasing)
            ) { h -> (h / 3f * dir).toInt() } + fadeIn(tween(300)))
                .togetherWith(
                    slideOutVertically(
                        animationSpec = tween(240, easing = FastOutSlowInEasing)
                    ) { h -> (-h / 3f * dir).toInt() } + fadeOut(tween(180))
                )
        }
    ) { (_, lineText) ->
        Text(
            text = lineText.ifEmpty { "\u266A" },
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            textAlign = TextAlign.Center,
            lineHeight = 30.sp,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

// ---------- CARD ----------

@Composable
fun WaveRecordContent(song: Song?, syncedLyric: List<LyricLine>?, plainLyric: String?, currentPosition: Long, albumArt: android.graphics.Bitmap?, accentColor: Color, modifier: Modifier = Modifier) {
    val hl = !syncedLyric.isNullOrEmpty() || !plainLyric.isNullOrBlank()
    Box(modifier.width(360.dp).height(250.dp).clip(RoundedCornerShape(20.dp))) {
        if (albumArt != null) Image(albumArt.asImageBitmap(), null, Modifier.fillMaxSize().blur(30.dp), contentScale = ContentScale.Crop)
        else Box(Modifier.fillMaxSize().background(accentColor))
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Black.copy(0.3f), Color.Black.copy(0.85f)))))
        Column(Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 16.dp), verticalArrangement = Arrangement.Bottom) {
            if (hl) {
//                Text(
//                    "\u201C",
//                    fontSize = 56.sp,
//                    color = Color.White.copy(alpha = 0.4f),
//                    fontWeight = FontWeight.Black,
//                    textAlign = TextAlign.Start
//                )
                Box(Modifier.weight(1f).fillMaxWidth(), Alignment.Center) {
                    AnimatedLyricLine(syncedLyric, plainLyric, currentPosition, accentColor, Modifier.fillMaxWidth()) 
                }
            } else {
                Spacer(Modifier.weight(1f))
            }
            
            Spacer(Modifier.height(4.dp))

            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(4.dp, 24.dp).background(Color.White, RoundedCornerShape(2.dp)))
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(text = song?.title ?: "", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, maxLines = 1)
                    Text(text = song?.artist ?: "", color = Color.White.copy(0.7f), fontSize = 12.sp, maxLines = 1)
                }
                Text(text = "ıanocent", color = Color.White.copy(0.5f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ---------- AV RECORDER (video frames + system audio) ----------

private const val VP9_MIME = "video/x-vnd.on2.vp9"
private const val VP8_MIME = "video/x-vnd.on2.vp8"
private const val AVC_MIME = "video/avc"

/** A video encoder the platform said it can run, plus its matching container. */
private data class VideoEncoder(
    val mime: String,
    val container: String
)

private class AvRecorder(
    private val width: Int,
    private val height: Int,
    private val bitRate: Int = 10_000_000,
    private val frameRate: Int = 60,
    private val sampleRate: Int = 44100,
    private val mediaProjection: MediaProjection? = null,
    private val useSystemAudio: Boolean = false
) {
    private var videoCodec: MediaCodec? = null
    private var audioCodec: MediaCodec? = null
    private var muxer: MediaMuxer? = null
    private var inputSurface: Surface? = null
    private var audioRecord: AudioRecord? = null
    private var videoTrack = -1
    private var audioTrack = -1
    var isMuxerStarted = false
    private var videoFormatReady = false
    private var audioFormatReady = false
    private var ptsUs = 0L
    private var audioPtsUs = 0L
    private var startNs = -1L
    private val drainLock = Any()
    @Volatile var isRunning = false
    private var audioFeedJob: kotlinx.coroutines.Job? = null
    private val audioFeedScope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Default)

    // Single dedicated encoder thread. Frame readback→Surface→MediaCodec→muxer all
    // happen here so the UI thread is never blocked while recording (that blocking
    // is what made the on-screen lyric animation stutter during capture).
    private val encodeExec = Executors.newSingleThreadExecutor { r ->
        Thread(r, "wave-encode").apply { priority = Thread.NORM_PRIORITY + 1 }
    }
    private val frameBusy = AtomicBoolean(false)

    fun setStartTime(ns: Long) {
        startNs = ns
    }

    /**
     * Encoder actually in use. Not every device can encode VP9 (and Profile 2 —
     * 10-bit — is rejected outright by most MediaTek encoders), so the choice is
     * capability-driven instead of assumed.
     */
    var activeEncoder: VideoEncoder? = null
        private set

    /** Human-readable reason the last [startVideo] failed; null on success. */
    var lastError: String? = null
        private set

    /** First encoder/frame failure seen while recording, for the UI message. */
    var lastFrameError: String? = null
        private set

    /** Container extension matching [activeEncoder]; "webm" until one is chosen. */
    val outputExtension: String get() = activeEncoder?.container ?: "webm"

    fun startVideo(): Boolean {
        lastError = null
        val paramSets = listOf(
            bitRate to frameRate,
            (bitRate / 2).coerceAtLeast(2_000_000) to 30
        )
        for ((br, fr) in paramSets) {
            if (tryStartVideo(br, fr)) return true
        }
        if (lastError == null) lastError = "tidak ada encoder video yang bisa dipakai"
        Timber.e("wave: no usable video encoder ($lastError)")
        return false
    }

    private fun tryStartVideo(br: Int, fr: Int): Boolean {
        for (candidate in candidateEncoders()) {
            try {
                val codec = MediaCodec.createEncoderByType(candidate.mime)
                val format = MediaFormat.createVideoFormat(candidate.mime, width, height).apply {
                    setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
                    setInteger(MediaFormat.KEY_BIT_RATE, br)
                    setInteger(MediaFormat.KEY_FRAME_RATE, fr)
                    setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 2)
                }
                codec.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
                inputSurface = codec.createInputSurface()
                codec.start()
                videoCodec = codec
                activeEncoder = candidate
                Timber.d("wave: encoder ${candidate.mime} ${width}x${height} @${br}bps/${fr}fps container=${candidate.container}")
                return true
            } catch (e: Exception) {
                Timber.w(e, "wave: encoder ${candidate.mime} @${br}bps/${fr}fps unavailable")
                lastError = "${candidate.mime}: ${e.message ?: e.javaClass.simpleName}"
                try { inputSurface?.release() } catch (_: Exception) {}
                inputSurface = null
                try { videoCodec?.release() } catch (_: Exception) {}
                videoCodec = null
            }
        }
        return false
    }

    private fun candidateEncoders(): List<VideoEncoder> = buildList {
        if (supportsSurfaceEncoding(VP9_MIME)) add(VideoEncoder(VP9_MIME, "webm"))
        if (supportsSurfaceEncoding(VP8_MIME)) add(VideoEncoder(VP8_MIME, "webm"))
        if (supportsSurfaceEncoding(AVC_MIME)) add(VideoEncoder(AVC_MIME, "mp4"))
    }

    private fun supportsSurfaceEncoding(mime: String): Boolean = try {
        MediaCodecList(MediaCodecList.REGULAR_CODECS).codecInfos.any { info ->
            info.isEncoder &&
                info.supportedTypes.any { it.equals(mime, true) } &&
                info.getCapabilitiesForType(mime).colorFormats
                    .any { it == MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface }
        }
    } catch (_: Exception) {
        false
    }

    fun startAudio(): Boolean {
        // VP9/WebM alpha: skip audio, video-only more reliable
        return false
    }

    fun startAudioFeed() {
        audioFeedJob = audioFeedScope.launch {
            while (isRunning) {
                if (audioRecord == null) {
                    delay(50)
                    continue
                }
                feedAudioOnce()
            }
        }
    }

    private fun feedAudioOnce() {
        if (audioRecord == null || audioCodec == null || !isRunning) return
        try {
            val buf = ByteArray(4096)
            val read = audioRecord!!.read(buf, 0, buf.size)
            if (read <= 0) return
            val idx = audioCodec!!.dequeueInputBuffer(0L)
            if (idx < 0) return
            val bb = audioCodec!!.getInputBuffer(idx) ?: return
            bb.clear(); bb.put(buf, 0, read)
            
            val currentPtsUs = if (startNs > 0) (System.nanoTime() - startNs) / 1000 else audioPtsUs
            audioCodec!!.queueInputBuffer(idx, 0, read, currentPtsUs, 0)
            
            // Still increment ideal PTS to maintain continuity if system clock jitters
            audioPtsUs += (read.toLong() * 1_000_000L / (sampleRate * 2L * 2L))
            drainAudio(false)
        } catch (_: Exception) {}
    }

    fun startMuxer(path: String) {
        val format = if (outputExtension == "mp4") {
            MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4
        } else {
            MediaMuxer.OutputFormat.MUXER_OUTPUT_WEBM
        }
        muxer = MediaMuxer(path, format)
        isMuxerStarted = false
    }

    fun frame(bitmap: ImageBitmap, presentationTimeUs: Long) {
        // Called on the main thread — must return immediately. If the encoder is
        // still busy with the previous frame we drop this one rather than queue
        // (a bounded, real-time capture) so the UI keeps rendering at full rate.
        if (!frameBusy.compareAndSet(false, true)) return
        try {
            encodeExec.execute {
                try { encodeFrame(bitmap, presentationTimeUs) }
                catch (e: Exception) {
                    if (lastFrameError == null) lastFrameError = e.message ?: e.javaClass.simpleName
                    Timber.w(e, "wave: frame encode failed")
                }
                finally { frameBusy.set(false) }
            }
        } catch (_: Exception) {
            frameBusy.set(false)
        }
    }

    private fun encodeFrame(bitmap: ImageBitmap, presentationTimeUs: Long) {
        val s = inputSurface ?: return
        val c = s.lockHardwareCanvas() ?: return
        c.drawColor(0xFF00B140.toInt())
        val paint = android.graphics.Paint().apply { isFilterBitmap = true }
        val srcW = bitmap.width
        val srcH = bitmap.height
        val scale = minOf(width.toFloat() / srcW, height.toFloat() / srcH)
        val dstW = (srcW * scale).toInt()
        val dstH = (srcH * scale).toInt()
        val left = (width - dstW) / 2
        val top = (height - dstH) / 2
        c.drawBitmap(bitmap.asAndroidBitmap(), null, android.graphics.Rect(left, top, left + dstW, top + dstH), paint)
        s.unlockCanvasAndPost(c)
        ptsUs = presentationTimeUs
        drainVideo(false)
    }

    fun stop() {
        isRunning = false
        audioFeedJob?.cancel()
        // Let every queued frame finish encoding BEFORE we signal end-of-stream,
        // otherwise the tail of the clip is dropped.
        encodeExec.shutdown()
        try { encodeExec.awaitTermination(3, TimeUnit.SECONDS) } catch (_: Exception) {}
        try { videoCodec?.signalEndOfInputStream() } catch (_: Exception) {}
        try { audioCodec?.signalEndOfInputStream() } catch (_: Exception) {}
        try { audioRecord?.stop() } catch (_: Exception) {}
        drainVideo(true)
        drainAudio(true)
        try { videoCodec?.stop() } catch (_: Exception) {}
        try { videoCodec?.release() } catch (_: Exception) {}
        try { audioCodec?.stop() } catch (_: Exception) {}
        try { audioCodec?.release() } catch (_: Exception) {}
        try { audioRecord?.release() } catch (_: Exception) {}
        if (isMuxerStarted) { try { muxer?.stop() } catch (_: Exception) {} }
        try { muxer?.release() } catch (_: Exception) {}
        videoCodec = null; audioCodec = null; inputSurface = null; audioRecord = null; muxer = null
        videoTrack = -1; audioTrack = -1; isMuxerStarted = false
    }

    private fun drainVideo(eos: Boolean) {
        val c = videoCodec ?: return
        val m = muxer ?: return
        var consecutiveEmpty = 0
        while (true) {
            val info = MediaCodec.BufferInfo()
            // Non-blocking while streaming (never stall the encoder thread on a
            // waiting dequeue); allow a short wait only while flushing EOS.
            val idx = c.dequeueOutputBuffer(info, if (eos) 5_000L else 0L)
            when {
                idx == MediaCodec.INFO_TRY_AGAIN_LATER -> {
                    if (!eos) return
                    consecutiveEmpty++
                    if (consecutiveEmpty > 10) return
                }
                idx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> synchronized(drainLock) { if (!isMuxerStarted && !videoFormatReady) { videoTrack = m.addTrack(c.outputFormat); videoFormatReady = true; if (audioFormatReady || audioCodec == null) { m.start(); isMuxerStarted = true } } }
                idx >= 0 -> {
                    consecutiveEmpty = 0
                    val buf = c.getOutputBuffer(idx) ?: return
                    if (videoTrack >= 0 && info.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG == 0) { info.presentationTimeUs = ptsUs; synchronized(drainLock) { m.writeSampleData(videoTrack, buf, info) } }
                    c.releaseOutputBuffer(idx, false)
                    if (info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) return
                }
            }
        }
    }

    private fun drainAudio(eos: Boolean) {
        val c = audioCodec ?: return
        val m = muxer ?: return
        var consecutiveEmpty = 0
        while (true) {
            val info = MediaCodec.BufferInfo()
            val idx = c.dequeueOutputBuffer(info, 10_000L)
            when {
                idx == MediaCodec.INFO_TRY_AGAIN_LATER -> {
                    if (!eos) return
                    consecutiveEmpty++
                    if (consecutiveEmpty > 10) return
                }
                idx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> synchronized(drainLock) { if (!isMuxerStarted && !audioFormatReady) { audioTrack = m.addTrack(c.outputFormat); audioFormatReady = true; if (videoFormatReady) { m.start(); isMuxerStarted = true } } }
                idx >= 0 -> {
                    consecutiveEmpty = 0
                    if (audioTrack < 0) { c.releaseOutputBuffer(idx, false); continue }
                    val buf = c.getOutputBuffer(idx) ?: return
                    if (info.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG == 0) synchronized(drainLock) { m.writeSampleData(audioTrack, buf, info) }
                    c.releaseOutputBuffer(idx, false)
                    if (info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) return
                }
            }
        }
    }
}

// ---------- SHEET ----------
// FIX BUG A: sebelumnya seluruh siklus record (setup -> loop -> stop -> save ke MediaStore)
// dibungkus LaunchedEffect(isRecording). Begitu tombol Stop mengubah isRecording ke false,
// Compose langsung me-restart/cancel LaunchedEffect itu SEBELUM baris rec.stop() dan proses
// save-to-gallery sempat jalan -> makanya file gapernah kesimpen (coroutine kepotong duluan).
// Sekarang proses record dijalanin lewat coroutineScope.launch biasa (startRecording()),
// yang independen dari recomposition/key change, jadi rec.stop() + save pasti kelar duluan
// sebelum job selesai.

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WaveRecordSheet(
    song: Song?,
    syncedLyric: List<LyricLine>?,
    plainLyric: String?,
    currentPositionValue: Long, // Reactive value from parent
    currentPosition: () -> Long,
    albumArt: android.graphics.Bitmap?,
    accentColor: Color,
    isPlaying: Boolean,
    audioSessionId: Int,
    onDismiss: () -> Unit
) {
    val graphicsLayer = rememberGraphicsLayer()
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    val density = LocalDensity.current

    var isRecording by remember { mutableStateOf(false) }
    var recordError by remember { mutableStateOf<String?>(null) }
    var recordingJob = remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }
    var recorderRef = remember { mutableStateOf<AvRecorder?>(null) }
    var mediaProjection by remember { mutableStateOf<MediaProjection?>(null) }

    // Observed position for recomposition during recording
    var observedPosition by remember { mutableStateOf(0L) }
    
    // Use currentPositionValue as base when not recording
    val displayPosition = if (isRecording) observedPosition else currentPositionValue

    val projLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK && result.data != null) {
            try {
                val mgr = context.getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
                mediaProjection = mgr.getMediaProjection(result.resultCode, result.data!!)
            } catch (e: Exception) {
                Timber.e(e, "MediaProjection init failed")
                recordError = "Screen capture gagal di device ini: ${e.message ?: e.javaClass.simpleName}"
                coroutineScope.launch {
                    RemoteErrorLogger.logThrowable(context, e, "waverecord/projection")
                }
            }
        } else {
            recordError = "Izin screen capture ditolak"
        }
    }
    val recordAudioPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            try {
                ContextCompat.startForegroundService(context, Intent(context, WaveProjectionService::class.java))
                val mgr = context.getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
                projLauncher.launch(mgr.createScreenCaptureIntent())
            } catch (e: Exception) {
                Timber.e(e, "Screen capture intent launch failed")
                recordError = "Gagal mulai screen capture: ${e.message ?: e.javaClass.simpleName}"
            }
        } else {
            Timber.w("RECORD_AUDIO denied, recording without system audio")
        }
    }

    fun startRecording() {
        recordError = null
        recordingJob.value = coroutineScope.launch {
            try {

            val cardW = with(density) { 360.dp.toPx().toInt().coerceAtMost(720).let { it - (it % 16) } }
            val cardH = with(density) { 250.dp.toPx().toInt().coerceAtMost(500).let { it - (it % 16) } }
            val bps = (4_000_000L * cardW * cardH / (360 * 480)).toInt().coerceIn(3_000_000, 10_000_000)
            val rec = AvRecorder(cardW, cardH, bitRate = bps, frameRate = 60, mediaProjection = mediaProjection, useSystemAudio = true)

            if (!rec.startVideo()) {
                recordError = "Perekam video tidak didukung di device ini" +
                    (rec.lastError?.let { " ($it)" } ?: "")
                coroutineScope.launch {
                    RemoteErrorLogger.logThrowable(
                        context,
                        Exception(recordError ?: "startVideo failed"),
                        "waverecord/startVideo"
                    )
                }
                isRecording = false
                recordingJob.value = null
                return@launch
            }
            rec.startAudio()

            // Container follows the encoder that actually started (webm or mp4).
            val tempPath = context.cacheDir.resolve("wave_temp.${rec.outputExtension}").absolutePath

            val startNs = System.nanoTime()
            rec.setStartTime(startNs)
            rec.isRunning = true
            rec.startMuxer(tempPath)
            recorderRef.value = rec
            isRecording = true

            try {
                // Skip first frame (graphicsLayer might be stale)
                withFrameNanos { }
                withFrameNanos { }
            } catch (_: Exception) {}

            var lastNs = 0L
            val intervalNs = 1_000_000_000L / 60 // 60 FPS target
            while (isActive && isRecording) {
                try {
                    val frameNs = withFrameNanos { it }
                    if (frameNs - lastNs >= intervalNs) {
                        lastNs = frameNs
                        val ptsUs = (frameNs - startNs) / 1000
                        // Update observed position to trigger recomposition with latest lyrics.
                        // (must run on the UI thread — cheap.)
                        observedPosition = currentPosition()
                        // Snapshot readback happens here (UI thread) but the heavy
                        // Surface→MediaCodec→muxer work is handed off by rec.frame().
                        rec.frame(graphicsLayer.toImageBitmap(), ptsUs)
                    }
                } catch (_: Exception) { break }
            }

            // Bagian ini sekarang SELALU jalan sampai selesai, gak lagi ke-cancel
            // duluan oleh recomposition/key change dari isRecording.
            // rec.stop() blocks briefly while flushing the encoder → keep it off
            // the UI thread so the sheet stays responsive.
            withContext(Dispatchers.Default) { rec.stop() }
            context.stopService(Intent(context, WaveProjectionService::class.java))
            val muxerWasStarted = rec.isMuxerStarted
            recorderRef.value = null

            // Save to gallery
            var saveFailure: String? = null
            withContext(Dispatchers.IO) {
                try {
                    val f = File(tempPath)
                    Timber.d("save: file exists=${f.exists()} size=${f.length()} muxerStarted=$muxerWasStarted")
                    if (!f.exists() || f.length() == 0L) {
                        Timber.e("save: empty file, skipping")
                        if (!muxerWasStarted) {
                            saveFailure = rec.lastFrameError?.let { "Frame gagal di-encode ($it)" }
                                ?: "Frame tidak tertangkap — coba lagi"
                        }
                        return@withContext
                    }
                    val ext = rec.outputExtension
                    val mime = if (ext == "mp4") "video/mp4" else "video/webm"
                    val filename = "wave_${System.currentTimeMillis()}.$ext"
                    val cv = ContentValues().apply {
                        put(MediaStore.Video.Media.DISPLAY_NAME, filename)
                        put(MediaStore.Video.Media.MIME_TYPE, mime)
                        put(MediaStore.Video.Media.RELATIVE_PATH, "Pictures/IanPlayer")
                    }
                    val uri = context.contentResolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, cv)
                    Timber.d("save: uri=$uri")
                    uri?.let {
                        context.contentResolver.openOutputStream(it)?.use { out ->
                            f.inputStream().use { inp -> inp.copyTo(out) }
                        }
                        Timber.d("save: copied to media store")
                    }
                    f.delete()
                    Timber.d("save: done")
                } catch (e: Exception) { Timber.e(e, "save failed") }
            }
            saveFailure?.let { recordError = it }
            if (saveFailure != null) {
                coroutineScope.launch {
                    RemoteErrorLogger.logThrowable(
                        context,
                        Exception(saveFailure!!),
                        "waverecord/noFrame"
                    )
                }
            }
            recordingJob.value = null
            } catch (e: Exception) {
                Timber.e(e, "record failed")
                recordError = e.message ?: e.javaClass.simpleName
                coroutineScope.launch {
                    RemoteErrorLogger.logThrowable(context, e, "waverecord/record")
                }
                isRecording = false
                recorderRef.value = null
                recordingJob.value = null
            }
        }
    }

    // MediaProjection didapat async lewat callback projLauncher. Begitu mediaProjection
    // ke-set dan belum ada recording jalan, langsung trigger startRecording().
    LaunchedEffect(mediaProjection) {
        if (mediaProjection != null && recorderRef.value == null && !isRecording) {
            startRecording()
        }
    }

    ModalBottomSheet(onDismissRequest = {
        isRecording = false
        context.stopService(Intent(context, WaveProjectionService::class.java))
        onDismiss()
    }) {
        Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                shadowElevation = 12.dp,
                color = Color.Transparent,
                modifier = Modifier.wrapContentSize()
            ) {
                Box(Modifier.drawWithContent {
                    graphicsLayer.record {
                        drawRect(Color.Transparent, size = this.size, blendMode = BlendMode.Src)
                        val radiusPx = with(density) { 20.dp.toPx() }
                        // Mask blurred background bleed → rounded corners in saved video frames
                        clipPath(Path().apply {
                            addRoundRect(RoundRect(0f, 0f, size.width, size.height, radiusPx, radiusPx))
                        }) {
                            this@drawWithContent.drawContent()
                        }
                    }
                    drawContent()
                }) {
                    WaveRecordContent(song, syncedLyric, plainLyric, displayPosition, albumArt, accentColor)
                }
            }
            Spacer(Modifier.height(24.dp))
            recordError?.let { message ->
                Text(
                    text = message,
                    color = Color(0xFFFF6B6B),
                    fontSize = 12.sp,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                )
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (!isRecording) {
                    Button(
                        onClick = {
                            val hasAudioPerm = ContextCompat.checkSelfPermission(context, android.Manifest.permission.RECORD_AUDIO) ==
                                    android.content.pm.PackageManager.PERMISSION_GRANTED
                            when {
                                mediaProjection != null && hasAudioPerm -> startRecording()
                                mediaProjection != null -> recordAudioPermLauncher.launch(android.Manifest.permission.RECORD_AUDIO)
                                hasAudioPerm -> {
                                    try {
                                        ContextCompat.startForegroundService(context, Intent(context, WaveProjectionService::class.java))
                                    } catch (e: Exception) {
                                        Timber.e(e, "startForegroundService failed")
                                    }
                                    val mgr = context.getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
                                    projLauncher.launch(mgr.createScreenCaptureIntent())
                                }
                                else -> recordAudioPermLauncher.launch(android.Manifest.permission.RECORD_AUDIO)
                            }
                        },
                        modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = Color.White)
                    ) {
                        Icon(nounIcon(R.drawable.noun_record), null, Modifier.size(20.dp)); Spacer(Modifier.width(8.dp)); Text("Record")
                    }
                } else {
                    Button(
                        onClick = {
                            isRecording = false
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White)
                    ) {
                        Icon(Icons.Rounded.Stop, null, Modifier.size(20.dp)); Spacer(Modifier.width(8.dp)); Text("Stop")
                    }
                }
                if (!isRecording) {
                    OutlinedButton(onClick = {
                        coroutineScope.launch {
                            try { saveBitmapToGallery(context, graphicsLayer.toImageBitmap().asAndroidBitmap()) }
                            catch (e: Exception) { Timber.w(e, "img fail") }
                        }
                    }, modifier = Modifier.weight(1f)) { Text("Save to Gallery") }
                }
            }
        }
    }
}