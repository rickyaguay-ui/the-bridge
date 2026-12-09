package com.thebridge.app.ui.home

import android.content.Context
import android.content.Intent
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Charcoal = Color(0xFF0A0500)
private val Gold = Color(0xFFD4AF37)
private val Parchment = Color(0xFFF5E8C7)

/**
 * Pure template formatter for "Ask Further" (supersedes in-app Mode 2 AI chat).
 * Populates an editable handoff note for the Android share sheet.
 */
object AskFurtherTemplate {
    fun format(
        scriptureRef: String,
        category: String,
        sittingWith: String,
    ): String {
        val ref = scriptureRef.trim().ifEmpty { "None selected" }
        val cat = category.trim().ifEmpty { "General Reflection" }
        val context = sittingWith.trim().ifEmpty { "Seeking clarity and peace today." }
        return buildString {
            appendLine("A question to carry")
            appendLine("Scripture: $ref")
            appendLine("Category: $cat")
            appendLine("What I was sitting with:")
            appendLine(context)
            appendLine()
            append("Carried from The Bridge")
        }
    }

    fun launchShareSheet(context: Context, text: String) {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val chooser = Intent.createChooser(sendIntent, "Carry this question with you")
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }
}

@Composable
fun AskFurtherScreen(
    onShared: (category: String, scriptureRef: String) -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    var scriptureRef by remember { mutableStateOf("Ephesians 6:10-18") }
    var category by remember { mutableStateOf("Daily Walk") }
    var sittingWith by remember { mutableStateOf("") }
    var shareText by remember {
        mutableStateOf(AskFurtherTemplate.format(scriptureRef, category, sittingWith))
    }
    var sharedNote by remember { mutableStateOf(false) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = Gold,
        unfocusedBorderColor = Gold.copy(alpha = 0.4f),
        focusedTextColor = Parchment,
        unfocusedTextColor = Parchment,
        focusedLabelColor = Gold,
        unfocusedLabelColor = Parchment.copy(alpha = 0.7f),
    )

    Surface(modifier = Modifier.fillMaxSize(), color = Charcoal) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(text = "Ask Further", color = Gold, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Text(
                text = "Carry this question with you. Change any line, then share it with an app you already use.",
                color = Parchment.copy(alpha = 0.85f),
                fontSize = 14.sp,
            )

            OutlinedTextField(
                value = scriptureRef,
                onValueChange = {
                    scriptureRef = it
                    shareText = AskFurtherTemplate.format(it, category, sittingWith)
                },
                label = { Text("Scripture") },
                modifier = Modifier.fillMaxWidth(),
                colors = fieldColors,
            )

            OutlinedTextField(
                value = category,
                onValueChange = {
                    category = it
                    shareText = AskFurtherTemplate.format(scriptureRef, it, sittingWith)
                },
                label = { Text("Category") },
                modifier = Modifier.fillMaxWidth(),
                colors = fieldColors,
            )

            OutlinedTextField(
                value = sittingWith,
                onValueChange = {
                    sittingWith = it
                    shareText = AskFurtherTemplate.format(scriptureRef, category, it)
                },
                label = { Text("What I was sitting with") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                colors = fieldColors,
            )

            OutlinedTextField(
                value = shareText,
                onValueChange = { shareText = it },
                label = { Text("Editable Share Note") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 5,
                colors = fieldColors,
            )

            if (sharedNote) {
                Text(text = "Sent with your words.", color = Gold, fontSize = 13.sp)
            }

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = {
                    onShared(category, scriptureRef)
                    sharedNote = true
                    AskFurtherTemplate.launchShareSheet(context, shareText)
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Charcoal),
            ) {
                Text(text = "Share", fontWeight = FontWeight.SemiBold)
            }

            OutlinedButton(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth().height(46.dp),
                shape = RoundedCornerShape(10.dp),
            ) {
                Text(text = "Back to Sanctuary", color = Parchment)
            }
        }
    }
}
