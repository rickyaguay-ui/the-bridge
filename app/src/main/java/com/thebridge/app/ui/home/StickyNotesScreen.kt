package com.thebridge.app.ui.home

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.thebridge.app.data.local.StickyNoteEntity
import com.thebridge.app.data.local.StickyTopic
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState

private val Charcoal = Color(0xFF0A0500)
private val Gold = Color(0xFFD4AF37)
private val Parchment = Color(0xFFF5E8C7)

object StickyNoteExporter {
    fun formatForShare(noteText: String, categoryTag: String): String {
        val tag = categoryTag.trim().ifEmpty { "Sticky Note" }
        return "[$tag]\n${noteText.trim()}\n\n— Shared from The Bridge"
    }

    fun shareNote(context: Context, noteText: String, categoryTag: String) {
        val payload = formatForShare(noteText, categoryTag)
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, payload)
            setPackage("com.whatsapp")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val fallbackChooser = Intent.createChooser(
            Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, payload)
            },
            "Share Sticky Note",
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        runCatching { context.startActivity(sendIntent) }
            .onFailure { context.startActivity(fallbackChooser) }
    }
}

@Composable
fun StickyNotesScreen(
    notes: List<StickyNoteEntity>,
    onAddNote: (noteText: String, categoryTag: String) -> Unit,
    onArchiveNote: (Long) -> Unit,
    onSharedNote: (String) -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    var noteText by remember { mutableStateOf("") }
    var categoryTag by remember { mutableStateOf("Prayer") }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = Gold,
        unfocusedBorderColor = Gold.copy(alpha = 0.4f),
        focusedTextColor = Parchment,
        unfocusedTextColor = Parchment,
        focusedLabelColor = Gold,
        unfocusedLabelColor = Parchment.copy(alpha = 0.7f),
    )

    Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF2B1D12)) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(text = "Sticky Note Ministries", color = Gold, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Text(
                text = "Leave a short note on your board, or share it outward.",
                color = Parchment.copy(alpha = 0.85f),
                fontSize = 14.sp,
            )

            Text("Answered Prayer ? Set Stone of Remembrance?", color = Gold, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)

            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                StickyTopic.entries.forEach { topic ->
                    val selected = categoryTag.equals(topic.label, ignoreCase = true)
                    OutlinedButton(
                        onClick = { categoryTag = topic.label },
                        border = BorderStroke(1.5.dp, Color(topic.colorHex)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (selected) Color(topic.colorHex).copy(alpha = 0.3f) else Color.Transparent,
                        ),
                    ) {
                        Text(topic.label, color = Parchment, fontSize = 12.sp)
                    }
                }
            }

            OutlinedTextField(
                value = categoryTag,
                onValueChange = { categoryTag = it },
                label = { Text("Tag") },
                modifier = Modifier.fillMaxWidth(),
                colors = fieldColors,
            )
            OutlinedTextField(
                value = noteText,
                onValueChange = { noteText = it },
                label = { Text("Your note") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                colors = fieldColors,
            )

            Button(
                onClick = {
                    if (noteText.isNotBlank()) {
                        onAddNote(noteText.trim(), categoryTag.trim().ifEmpty { "Prayer" })
                        noteText = ""
                    }
                },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Charcoal),
            ) {
                Text("Pin to corkboard", fontWeight = FontWeight.SemiBold)
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(notes, key = { it.id }) { note ->
                    var burning by remember(note.id) { mutableStateOf(false) }
                    val lift by animateFloatAsState(if (burning) -36f else 0f, label = "burnLift")
                    val fade by animateFloatAsState(if (burning) 0.15f else 1f, label = "burnFade")
                    Surface(
                        modifier = Modifier.offset { IntOffset(0, lift.roundToInt()) }.alpha(fade),
                        color = listOf(Color(0xFFFDF6E3), Color(0xFFF5E6C8), Color(0xFFE8EFE6))[((note.id % 3 + 3) % 3).toInt()],
                        border = BorderStroke(1.dp, Gold.copy(alpha = 0.35f)),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(text = note.categoryTag, color = Color(0xFF62451F), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                Text("?", color = Color(0xFFB08D45), fontSize = 14.sp)
                            }
                            Text(text = note.noteText, color = Color(0xFF332718), fontSize = 15.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                if (note.categoryTag.contains("prayer", ignoreCase = true)) {
                                    TextButton(onClick = { burning = true; onArchiveNote(note.id) }) {
                                        Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = Gold)
                                        Text("Offer Up / Burn", color = Gold, fontSize = 12.sp)
                                    }
                                }
                                TextButton(onClick = {
                                    onSharedNote(note.categoryTag)
                                    StickyNoteExporter.shareNote(context, note.noteText, note.categoryTag)
                                }) {
                                    Text("Share to WhatsApp", color = Gold, fontSize = 12.sp)
                                }
                                TextButton(onClick = { onArchiveNote(note.id) }) {
                                    Text("Archive", color = Parchment.copy(alpha = 0.6f), fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }

            OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth().height(46.dp)) {
                Text("Back to Sanctuary", color = Parchment)
            }
        }
    }
}
