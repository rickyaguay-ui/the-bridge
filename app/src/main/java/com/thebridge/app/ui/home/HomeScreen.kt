package com.thebridge.app.ui.home

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.thebridge.app.data.local.UserMode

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
    onOpenAskFurther: () -> Unit,
) {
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
