package com.nightline.app

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.sin

private val SceneGold = Color(0xFFC6A36A)
private val SceneTeal = Color(0xFF78A9A5)

@Composable
internal fun LocationArtwork(scene: String) {
    val freight = scene == "FREIGHT"
    val hospital = scene == "HOSPITAL"
    val skyTop = when {
        freight -> Color(0xFF172A35)
        hospital -> Color(0xFF202A36)
        else -> Color(0xFF251E2C)
    }
    val skyBottom = when {
        freight -> Color(0xFF080F17)
        hospital -> Color(0xFF0B111A)
        else -> Color(0xFF100D16)
    }
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp))
            .background(Color(0xFF101820))
    ) {
        Canvas(Modifier.fillMaxWidth().height(178.dp)) {
            val w = size.width
            val h = size.height
            drawRect(Brush.verticalGradient(listOf(skyTop, skyBottom)), size = size)
            for (i in 0..8) {
                val x = w * (i + 0.5f) / 9f
                drawLine(Color(0xFFB6C4C9).copy(alpha = 0.10f), Offset(x, 0f), Offset(x - 12f, h), 1f)
            }
            if (freight) {
                // Container stacks, gantry crane, wet rails and distant sodium lamps.
                drawRect(Color(0xFF263C48), Offset(w*.04f,h*.43f), Size(w*.25f,h*.36f))
                drawRect(Color(0xFF344D57), Offset(w*.31f,h*.34f), Size(w*.22f,h*.45f))
                drawRect(Color(0xFF1C303B), Offset(w*.57f,h*.48f), Size(w*.35f,h*.31f))
                for (x in listOf(.07f,.15f,.34f,.42f,.62f,.75f,.86f)) {
                    drawLine(Color(0xFF8CA0A3).copy(alpha=.24f), Offset(w*x,h*.46f), Offset(w*x,h*.77f), 2f)
                }
                drawLine(Color(0xFF71858A), Offset(w*.18f,h*.28f), Offset(w*.83f,h*.28f), 3f)
                drawLine(Color(0xFF71858A), Offset(w*.24f,h*.28f), Offset(w*.24f,h*.62f), 3f)
                drawLine(Color(0xFF71858A), Offset(w*.78f,h*.28f), Offset(w*.78f,h*.62f), 3f)
                drawLine(SceneGold.copy(alpha=.8f), Offset(w*.51f,h*.28f), Offset(w*.51f,h*.46f), 2f)
                drawCircle(SceneGold.copy(alpha=.7f), 5f, Offset(w*.51f,h*.49f))
                drawRect(Color(0xFF080D12), Offset(0f,h*.79f), Size(w,h*.21f))
                for (i in 0..4) drawLine(Color(0xFF8CA0A3).copy(alpha=.25f), Offset(w*(.08f+i*.2f),h*.82f), Offset(w*(.02f+i*.2f),h), 2f)
                drawCircle(Color(0xFFFFC77A).copy(alpha=.75f), 4f, Offset(w*.13f,h*.40f))
                drawCircle(Color(0xFFFFC77A).copy(alpha=.65f), 3f, Offset(w*.88f,h*.44f))
            } else if (hospital) {
                // Long ward perspective, ceiling lights, observation glass and empty bed.
                drawRect(Color(0xFF263440), Offset(w*.08f,h*.16f), Size(w*.84f,h*.66f))
                drawRect(Color(0xFF101923), Offset(w*.15f,h*.24f), Size(w*.70f,h*.55f))
                drawLine(Color(0xFF71868B).copy(alpha=.6f), Offset(w*.5f,h*.24f), Offset(w*.5f,h*.79f), 2f)
                for (i in 0..3) {
                    val y = h*(.29f+i*.13f)
                    drawLine(Color(0xFF8EA4A8).copy(alpha=.22f), Offset(w*.18f,y), Offset(w*.82f,y), 1f)
                }
                drawRect(Color(0xFF8BA0A4).copy(alpha=.22f), Offset(w*.22f,h*.52f), Size(w*.56f,h*.17f))
                drawRect(Color(0xFFCAD4D0).copy(alpha=.22f), Offset(w*.28f,h*.47f), Size(w*.40f,h*.08f))
                drawLine(SceneTeal.copy(alpha=.8f), Offset(w*.32f,h*.68f), Offset(w*.32f,h*.82f), 3f)
                drawLine(SceneTeal.copy(alpha=.8f), Offset(w*.68f,h*.68f), Offset(w*.68f,h*.82f), 3f)
                drawRect(Color(0xFF0B1118), Offset(w*.77f,h*.30f), Size(w*.09f,h*.34f))
                drawLine(Color(0xFF9CC4C0).copy(alpha=.6f), Offset(w*.81f,h*.44f), Offset(w*.81f,h*.52f), 2f)
                drawCircle(SceneTeal.copy(alpha=.75f), 3f, Offset(w*.81f,h*.42f))
                for (i in 0..2) drawRect(Color(0xFFB7C9C5).copy(alpha=.65f), Offset(w*(.25f+i*.24f),h*.10f), Size(w*.12f,4f))
            } else {
                // Abandoned broadcast studio, acoustic panels, desk, reel deck and ON AIR lamp.
                drawRect(Color(0xFF322A38), Offset(w*.08f,h*.15f), Size(w*.84f,h*.65f))
                for (i in 0..5) {
                    val x = w*(.12f+i*.13f)
                    drawRect(Color(0xFF171923), Offset(x,h*.20f), Size(w*.075f,h*.37f))
                    drawLine(Color(0xFF5D5362).copy(alpha=.5f), Offset(x+4f,h*.24f), Offset(x+4f,h*.53f), 1f)
                }
                drawRect(Color(0xFF0B1118), Offset(w*.20f,h*.61f), Size(w*.61f,h*.12f))
                drawLine(Color(0xFF7D777E), Offset(w*.28f,h*.73f), Offset(w*.25f,h*.87f), 3f)
                drawLine(Color(0xFF7D777E), Offset(w*.73f,h*.73f), Offset(w*.76f,h*.87f), 3f)
                drawRect(Color(0xFF4B3034), Offset(w*.39f,h*.49f), Size(w*.22f,h*.10f))
                drawCircle(Color(0xFFB7A18B).copy(alpha=.7f), 10f, Offset(w*.45f,h*.54f))
                drawCircle(Color(0xFFB7A18B).copy(alpha=.7f), 10f, Offset(w*.55f,h*.54f))
                drawLine(SceneGold, Offset(w*.50f,h*.50f), Offset(w*.50f,h*.32f), 2f)
                drawCircle(Color(0xFFFF4B43).copy(alpha=.9f), 6f, Offset(w*.50f,h*.17f))
                drawRect(Color(0xFF080B11), Offset(0f,h*.86f), Size(w,h*.14f))
            }
            // Rain/glass streaks give all three scenes a shared Blackwater atmosphere.
            for (i in 0..26) {
                val x = (i * 47 % 997) / 997f * w
                val y = (i * 71 % 173) / 173f * h
                drawLine(Color(0xFFB8C7C9).copy(alpha=.13f), Offset(x,y), Offset(x-5f,y+13f), 1f)
            }
            drawRect(Brush.verticalGradient(listOf(Color.Transparent, Color(0xAA05090E))), Offset(0f,h*.68f), Size(w,h*.32f))
        }
        Row(Modifier.fillMaxWidth().padding(horizontal=12.dp, vertical=9.dp), verticalAlignment=Alignment.CenterVertically) {
            Text(
                when { freight -> "NORTHLINE • YARD C-9"; hospital -> "CENTRAL HOSPITAL • EAST WING"; else -> "OLD BLACKWATER • STUDIO A" },
                color=SceneGold, fontSize=9.sp, letterSpacing=1.15.sp, fontWeight=FontWeight.Bold
            )
            Spacer(Modifier.weight(1f))
            Text("FIELD VISUAL / NIGHTLINE", color=Color(0xFF8995A3), fontSize=8.sp)
        }
    }
}

private class NightlineDrone(scene: String) {
    private val sampleRate = 22050
    private val frames = sampleRate * 7
    private val track: AudioTrack
    init {
        val buffer = ShortArray(frames)
        val notes = when(scene) {
            "FREIGHT" -> doubleArrayOf(55.0, 82.41, 110.0)
            "HOSPITAL" -> doubleArrayOf(49.0, 73.42, 98.0)
            else -> doubleArrayOf(58.27, 87.31, 116.54)
        }
        for (i in buffer.indices) {
            val t = i.toDouble() / sampleRate
            val swell = .62 + .38 * sin(2.0 * PI * t / 7.0)
            val tone = sin(2.0*PI*notes[0]*t) * .22 +
                sin(2.0*PI*notes[1]*t + .4) * .12 +
                sin(2.0*PI*notes[2]*t + 1.1) * .07 +
                sin(2.0*PI*(notes[0]*2.01)*t) * .025
            val fade = minOf(1.0, t/.8, (7.0-t)/.8).coerceAtLeast(0.0)
            buffer[i] = (tone * swell * fade * 2100.0).toInt().toShort()
        }
        track = AudioTrack.Builder()
            .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build())
            .setAudioFormat(AudioFormat.Builder().setEncoding(AudioFormat.ENCODING_PCM_16BIT).setSampleRate(sampleRate).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
            .setBufferSizeInBytes(buffer.size * 2)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()
        track.write(buffer, 0, buffer.size)
        track.setLoopPoints(0, buffer.size, -1)
        track.setVolume(.48f)
    }
    fun start() { try { track.play() } catch (_: Exception) {} }
    fun stop() { try { track.pause(); track.flush(); track.release() } catch (_: Exception) {} }
}

private fun playOriginalCue(scene: String) {
    val rate = 22050
    val duration = if (scene == "HOSPITAL") .9 else .55
    val count = (rate * duration).toInt()
    val pcm = ShortArray(count)
    val base = when(scene) { "FREIGHT" -> 92.0; "HOSPITAL" -> 440.0; else -> 174.0 }
    for (i in pcm.indices) {
        val t = i.toDouble()/rate
        val envelope = (1.0 - i.toDouble()/count).coerceAtLeast(0.0)
        val wave = if(scene == "FREIGHT") sin(2*PI*base*t) + .35*sin(2*PI*base*1.51*t) else sin(2*PI*base*t) + .18*sin(2*PI*base*2.0*t)
        pcm[i] = (wave * envelope * 2100.0).toInt().toShort()
    }
    try {
        val track = AudioTrack.Builder()
            .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
            .setAudioFormat(AudioFormat.Builder().setEncoding(AudioFormat.ENCODING_PCM_16BIT).setSampleRate(rate).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
            .setBufferSizeInBytes(pcm.size*2).setTransferMode(AudioTrack.MODE_STATIC).build()
        track.write(pcm,0,pcm.size)
        track.setNotificationMarkerPosition(pcm.size)
        track.setPlaybackPositionUpdateListener(object: AudioTrack.OnPlaybackPositionUpdateListener {
            override fun onMarkerReached(player: AudioTrack) { player.release() }
            override fun onPeriodicNotification(player: AudioTrack) {}
        })
        track.play()
    } catch (_: Exception) {}
}

@Composable
internal fun ChapterAtmosphere(scene: String) {
    var playing by remember(scene) { mutableStateOf(false) }
    var drone by remember(scene) { mutableStateOf<NightlineDrone?>(null) }
    DisposableEffect(scene) {
        onDispose { drone?.stop(); drone = null }
    }
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0xFF111923)).padding(11.dp)) {
        Text("ORIGINAL FIELD AUDIO", color=SceneGold, fontSize=9.sp, letterSpacing=1.2.sp, fontWeight=FontWeight.Bold)
        Spacer(Modifier.height(5.dp))
        Text("A low, original ambient drone composed for this location. Optional playback; no network or external audio service.", color=Color(0xFF8995A3), fontSize=10.sp, lineHeight=15.sp)
        Spacer(Modifier.height(9.dp))
        Row(horizontalArrangement=Arrangement.spacedBy(8.dp), verticalAlignment=Alignment.CenterVertically) {
            Text(if(playing) "PAUSE AMBIENCE" else "PLAY AMBIENCE", Modifier.clip(RoundedCornerShape(8.dp)).background(Color(0xFF263642)).clickable {
                if (playing) { drone?.stop(); drone = null; playing = false }
                else { val d = NightlineDrone(scene); drone = d; d.start(); playing = true }
            }.padding(horizontal=12.dp, vertical=9.dp), color=Color(0xFFE9E5DC), fontSize=9.sp, fontWeight=FontWeight.Bold)
            Text("PLAY LOCATION CUE", Modifier.clip(RoundedCornerShape(8.dp)).background(Color(0xFF263642)).clickable {
                playOriginalCue(scene)
            }.padding(horizontal=12.dp, vertical=9.dp), color=SceneTeal, fontSize=9.sp, fontWeight=FontWeight.Bold)
        }
    }
}
