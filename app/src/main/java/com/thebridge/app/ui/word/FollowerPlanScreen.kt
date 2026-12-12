package com.thebridge.app.ui.word

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.thebridge.app.domain.plan.FollowerPlanCatalog
import com.thebridge.app.domain.plan.FollowerPlanDay

private val Charcoal = Color(0xFF0A0500)
private val Gold = Color(0xFFD4AF37)
private val Parchment = Color(0xFFF5E8C7)

@Composable
fun FollowerPlanScreen(
    completedKeys: Set<String>,
    onMarkRead: (FollowerPlanDay) -> Unit,
    onBack: () -> Unit,
) {
    var selectedDay by remember { mutableStateOf<FollowerPlanDay?>(null) }

    Surface(modifier = Modifier.fillMaxSize(), color = Charcoal) {
        val current = selectedDay
        if (current != null) {
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(text = "TODAY", color = Gold, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Text(text = current.title, color = Parchment, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text(text = current.scriptureRef, color = Gold, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                Text(text = current.scriptureText, color = Parchment, fontSize = 17.sp, lineHeight = 25.sp)
                Text(text = current.promptLine, color = Parchment.copy(alpha = 0.85f), fontSize = 15.sp)

                Spacer(modifier = Modifier.weight(1f))

                Button(
                    onClick = {
                        onMarkRead(current)
                        selectedDay = null
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Charcoal),
                ) {
                    Text("That is enough", fontWeight = FontWeight.SemiBold)
                }

                OutlinedButton(
                    onClick = { selectedDay = null },
                    modifier = Modifier.fillMaxWidth().height(46.dp),
                ) {
                    Text("The mornings", color = Parchment)
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(text = "Thirty mornings", color = Gold, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Text(
                    text = "A short reading, in ordinary words. Stop whenever you need to. It stays on this device.",
                    color = Parchment.copy(alpha = 0.85f),
                    fontSize = 14.sp,
                )
                Text(text = "The mornings", color = Gold.copy(alpha = 0.8f), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(FollowerPlanCatalog.entries, key = { it.contentKey }) { day ->
                        val isRead = completedKeys.contains(day.contentKey)
                        Surface(
                            modifier = Modifier.fillMaxWidth().clickable { selectedDay = day },
                            color = Color(0xFF160D04),
                            border = BorderStroke(1.dp, Gold.copy(alpha = if (isRead) 0.15f else 0.35f)),
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = day.title,
                                    color = if (isRead) Parchment.copy(alpha = 0.55f) else Parchment,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium,
                                )
                                Text(
                                    text = day.scriptureRef,
                                    color = Gold.copy(alpha = if (isRead) 0.5f else 0.85f),
                                    fontSize = 12.sp,
                                )
                            }
                        }
                    }
                }

                Text(text = "Kept on this device.", color = Parchment.copy(alpha = 0.55f), fontSize = 12.sp)
                OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth().height(46.dp)) {
                    Text("Back to Sanctuary", color = Parchment)
                }
            }
        }
    }
}
