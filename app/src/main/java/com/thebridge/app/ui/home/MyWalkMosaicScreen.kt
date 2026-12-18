package com.thebridge.app.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.thebridge.app.data.local.WalkMilestoneEntity
import com.thebridge.app.data.local.WalkStatus

private val Charcoal = Color(0xFF0A0500)
private val CardBg = Color(0xFF1A120B)
private val Gold = Color(0xFFD4AF37)
private val Parchment = Color(0xFFF5E8C7)
private val Emerald = Color(0xFF2E7D6B)

data class MosaicSceneSummary(
    val packId: String,
    val title: String,
    val scriptureAnchor: String,
    val totalStones: Int,
)

private val C4_MOSAIC_SCENES = listOf(
    MosaicSceneSummary("eden", "Garden of Eden", "Genesis 2:8-9", 2),
    MosaicSceneSummary("ark_rainbow", "Noah's Ark & Rainbow", "Genesis 9:13-16", 2),
    MosaicSceneSummary("tabernacle_wilderness", "Tabernacle & Wilderness", "Exodus 40:34-38", 1),
    MosaicSceneSummary("nativity", "Nativity", "Luke 2:10-12", 1),
    MosaicSceneSummary("last_supper", "Last Supper", "Luke 22:19-20", 1),
)

@Composable
fun MyWalkMosaicScreen(
    milestones: List<WalkMilestoneEntity>,
    onAddMilestone: (packId: String, stoneId: String, status: WalkStatus, note: String) -> Unit,
    onOpenStonesDetail: () -> Unit,
    onBack: () -> Unit,
) {
    Surface(modifier = Modifier.fillMaxSize(), color = Charcoal) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(onClick = onBack) {
                    Text("Back", color = Gold)
                }
                Text(
                    text = "C4 Ministries • My Walk",
                    color = Gold,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                )
                TextButton(onClick = onOpenStonesDetail) {
                    Text("Stones", color = Parchment)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Every step in your walk lights another stained-glass stone of remembrance.",
                color = Parchment.copy(alpha = 0.85f),
                fontSize = 14.sp,
            )
            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f),
            ) {
                items(C4_MOSAIC_SCENES, key = { it.packId }) { scene ->
                    val unlockedCount = milestones.count { it.mosaicPackId == scene.packId }
                    Surface(
                        color = CardBg,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Gold.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = scene.title,
                                    color = Gold,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = "${unlockedCount.coerceAtMost(scene.totalStones)}/${scene.totalStones} lit",
                                    color = Emerald,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                )
                            }
                            Text(
                                text = scene.scriptureAnchor,
                                color = Parchment.copy(alpha = 0.7f),
                                fontSize = 12.sp,
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        onAddMilestone(
                                            scene.packId,
                                            "${scene.packId}_stone_${unlockedCount + 1}",
                                            WalkStatus.STRONGHOLD_VICTORY,
                                            "Walk milestone recorded in ${scene.title}",
                                        )
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Gold,
                                        contentColor = Charcoal,
                                    ),
                                ) {
                                    Text("Light Next Stone")
                                }
                                OutlinedButton(
                                    onClick = {
                                        onAddMilestone(
                                            scene.packId,
                                            "${scene.packId}_prayer_${unlockedCount + 1}",
                                            WalkStatus.CARRIED_PRAYER,
                                            "Carried prayer revisited in ${scene.title}",
                                        )
                                    },
                                    border = BorderStroke(1.dp, Gold.copy(alpha = 0.5f)),
                                ) {
                                    Text("Carry Prayer", color = Parchment)
                                }
                            }
                        }
                    }
                }

                if (milestones.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Recent Walk Checkmarks",
                            color = Gold,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    items(milestones, key = { it.id }) { item ->
                        val icon = when (item.status) {
                            WalkStatus.STRONGHOLD_VICTORY -> Icons.Rounded.CheckCircle
                            WalkStatus.IN_PROGRESS -> Icons.Rounded.HourglassTop
                            WalkStatus.CARRIED_PRAYER -> Icons.Rounded.VolunteerActivism
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                        ) {
                            Icon(icon, contentDescription = item.status.name, tint = Gold)
                            Column {
                                Text(item.reflectionNote, color = Parchment, fontSize = 14.sp)
                                Text(
                                    text = "${item.mosaicPackId} • ${item.status.name.lowercase().replace('_', ' ')}",
                                    color = Parchment.copy(alpha = 0.6f),
                                    fontSize = 12.sp,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
