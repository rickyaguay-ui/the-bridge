package com.thebridge.app.ui.home

import android.content.Intent
import android.media.MediaPlayer
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.thebridge.app.data.local.UserMode
import com.thebridge.app.R
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow

private val Charcoal = Color(0xFF0A0500)
private val Gold = Color(0xFFD4AF37)
private val Parchment = Color(0xFFF5E8C7)

@Composable
fun HomeScreen(
    selectedMode: UserMode?,
    stoneCount: Int,
    recentEventCount: Int,
    onOpenSanctuary: () -> Unit,
    onOpenFollowerPlan: () -> Unit,
    onOpenPsalmsProverbs: () -> Unit,
    onOpenStickyNotes: () -> Unit,
    onOpenStones: () -> Unit,
    onOpenMyWalk: () -> Unit = {},
    onOpenCaregiverSanctuary: () -> Unit = {},
    onOpenAskFurther: () -> Unit,
) {
    val context = LocalContext.current
    var isPlaying by remember { mutableStateOf(false) }
    val player = remember { MediaPlayer.create(context, R.raw.wind_down_prayer) }
    DisposableEffect(player) {
        player?.setOnCompletionListener { isPlaying = false }
        onDispose { player?.release() }
    }
    Surface(modifier = Modifier.fillMaxSize(), color = Charcoal) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(text = "TODAY", color = Gold, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Text(text = "Sanctuary", color = Parchment, fontSize = 30.sp, fontWeight = FontWeight.Bold)
            Text(
                text = if (recentEventCount > 0) {
                    "You have been here before. Begin again."
                } else {
                    "Come in. Let the day wait outside."
                },
                color = Parchment.copy(alpha = 0.85f),
                fontSize = 15.sp,
            )

            Surface(modifier = Modifier.fillMaxWidth(), color = Color(0xFF160D04), border = BorderStroke(1.dp, Gold.copy(alpha = .4f)), shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Image(painterResource(R.drawable.porch_door_scene), "Sanctuary porch", Modifier.fillMaxWidth().height(180.dp))
                    Text("Sanctuary Porch", color = Gold, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text("Come in. Let the day wait outside.", color = Parchment)
                    Button(onClick = onOpenSanctuary) { Text("Enter Sanctuary") }
                }
            }
            Surface(modifier = Modifier.fillMaxWidth(), color = Color(0xFF160D04), shape = RoundedCornerShape(14.dp)) {
                androidx.compose.foundation.layout.Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.MusicNote, null, tint = Gold)
                    Text("Wind-Down Audio", Modifier.weight(1f).padding(start = 8.dp), color = Parchment)
                    IconButton(onClick = { if (isPlaying) { player?.pause(); isPlaying = false } else { player?.start(); isPlaying = true } }) {
                        Icon(if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, "Toggle playback", tint = Gold)
                    }
                }
            }
            androidx.compose.foundation.layout.Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(onClick = { runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("spotify:search:worship"))) } }) { Text("Spotify") }
                Button(onClick = { runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://music.apple.com/search?term=worship"))) } }) { Text("Apple Music") }
                Button(onClick = { runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://music.youtube.com/search?q=worship"))) } }) { Text("YouTube Music") }
            }

            HomeFeatureCard(
                title = "Thirty mornings",
                subtitle = "One short Bible reading. Then you can stop.",
                actionLabel = "Begin",
                onClick = onOpenFollowerPlan,
            )

            HomeFeatureCard(
                title = "Psalms & Proverbs",
                subtitle = "A few verses for what you are carrying.",
                actionLabel = "Open",
                onClick = onOpenPsalmsProverbs,
            )

            HomeFeatureCard(
                title = "Armor of God",
                subtitle = "Six pieces. One quiet yes at a time.",
                actionLabel = "Begin",
                onClick = onOpenSanctuary,
            )

            HomeFeatureCard(
                title = "Sticky Note Ministries",
                subtitle = "Leave what you need to say.",
                actionLabel = "Open",
                onClick = onOpenStickyNotes,
            )

            HomeFeatureCard(
                title = "Stones of Remembrance",
                subtitle = if (stoneCount == 0) {
                    "What God has already done."
                } else {
                    "What God has already done."
                },
                actionLabel = "Open",
                onClick = onOpenStones,
            )

            HomeFeatureCard(
                title = "My Walk • C4 Mosaic",
                subtitle = "Light stained-glass stones along your walk.",
                actionLabel = "Open",
                onClick = onOpenMyWalk,
            )

            HomeFeatureCard(
                title = "Caregiver Home Sanctuary",
                subtitle = "Upload your local church photo and open YouTube streams.",
                actionLabel = "Open",
                onClick = onOpenCaregiverSanctuary,
            )

            HomeFeatureCard(
                title = "Ask Further",
                subtitle = "Carry a scripture question to any external app you already use.",
                actionLabel = "Prepare Note",
                onClick = onOpenAskFurther,
            )

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = "Mode: ${selectedMode?.name ?: "FOLLOWER"} · Kept on this device.",
                color = Parchment.copy(alpha = 0.55f),
                fontSize = 12.sp,
            )
        }
    }
}

@Composable
private fun HomeFeatureCard(
    title: String,
    subtitle: String,
    actionLabel: String,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color(0xFF160D04),
        border = BorderStroke(1.dp, Gold.copy(alpha = 0.35f)),
        shape = RoundedCornerShape(14.dp),
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = title, color = Gold, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            Text(text = subtitle, color = Parchment.copy(alpha = 0.85f), fontSize = 14.sp)
            Button(
                onClick = onClick,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Charcoal),
            ) {
                Text(text = actionLabel, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
