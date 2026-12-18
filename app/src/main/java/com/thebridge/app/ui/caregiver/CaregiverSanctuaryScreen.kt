package com.thebridge.app.ui.caregiver

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.thebridge.app.data.local.CaregiverSanctuaryEntity

private val Charcoal = Color(0xFF0A0500)
private val CardBg = Color(0xFF1A120B)
private val Gold = Color(0xFFD4AF37)
private val Parchment = Color(0xFFF5E8C7)

@Composable
fun CaregiverSanctuaryScreen(
    config: CaregiverSanctuaryEntity,
    onSaveConfig: (CaregiverSanctuaryEntity) -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    var churchName by remember(config) { mutableStateOf(config.localChurchName) }
    var youtubeUrl by remember(config) { mutableStateOf(config.youtubeChannelUrl) }
    var customImageUri by remember(config) { mutableStateOf(config.customSanctuaryImageUri) }
    var highContrast by remember(config) { mutableStateOf(config.highContrastEnabled) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri: Uri? ->
        if (uri != null) {
            customImageUri = uri.toString()
            onSaveConfig(
                config.copy(
                    localChurchName = churchName,
                    youtubeChannelUrl = youtubeUrl,
                    customSanctuaryImageUri = customImageUri,
                    highContrastEnabled = highContrast,
                    updatedAtEpochMillis = System.currentTimeMillis(),
                ),
            )
        }
    }

    val bg = if (highContrast) Color.Black else Charcoal
    val fg = if (highContrast) Color.White else Parchment

    Surface(modifier = Modifier.fillMaxSize(), color = bg) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(onClick = onBack) {
                    Text("Back", color = Gold, fontSize = if (highContrast) 18.sp else 15.sp)
                }
                Text(
                    text = "Caregiver Home Sanctuary",
                    color = Gold,
                    fontSize = if (highContrast) 22.sp else 19.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(modifier = Modifier.padding(4.dp))
            }

            Text(
                text = "Worship from home with your own local church photos and direct YouTube livestream link.",
                color = fg.copy(alpha = 0.85f),
                fontSize = if (highContrast) 17.sp else 14.sp,
            )

            Surface(
                color = CardBg,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Gold.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    OutlinedTextField(
                        value = churchName,
                        onValueChange = { churchName = it },
                        label = { Text("Local Church / Ministry Name") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Gold,
                            unfocusedBorderColor = Gold.copy(alpha = 0.4f),
                            focusedTextColor = fg,
                            unfocusedTextColor = fg,
                            focusedLabelColor = Gold,
                            unfocusedLabelColor = fg.copy(alpha = 0.7f),
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )

                    OutlinedTextField(
                        value = youtubeUrl,
                        onValueChange = { youtubeUrl = it },
                        label = { Text("Church YouTube Channel or Livestream URL") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Gold,
                            unfocusedBorderColor = Gold.copy(alpha = 0.4f),
                            focusedTextColor = fg,
                            unfocusedTextColor = fg,
                            focusedLabelColor = Gold,
                            unfocusedLabelColor = fg.copy(alpha = 0.7f),
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("High-Contrast Accessible Mode", color = fg, fontSize = 15.sp)
                        Switch(
                            checked = highContrast,
                            onCheckedChange = { highContrast = it },
                        )
                    }

                    Text(
                        text = if (customImageUri != null) {
                            "Custom sanctuary photo selected (stored locally)."
                        } else {
                            "Using C4 Ministries sanctuary fallback backdrop."
                        },
                        color = fg.copy(alpha = 0.75f),
                        fontSize = 13.sp,
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = {
                                photoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                                )
                            },
                            border = BorderStroke(1.dp, Gold),
                        ) {
                            Text("Choose Church Photo", color = Gold)
                        }

                        Button(
                            onClick = {
                                onSaveConfig(
                                    config.copy(
                                        localChurchName = churchName.trim().ifEmpty { "C4 Ministries" },
                                        youtubeChannelUrl = youtubeUrl.trim(),
                                        customSanctuaryImageUri = customImageUri,
                                        highContrastEnabled = highContrast,
                                        updatedAtEpochMillis = System.currentTimeMillis(),
                                    ),
                                )
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Gold,
                                contentColor = Charcoal,
                            ),
                        ) {
                            Text("Save Sanctuary")
                        }
                    }
                }
            }

            if (youtubeUrl.isNotBlank()) {
                Button(
                    onClick = {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(youtubeUrl.trim()))
                        context.startActivity(intent)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Gold,
                        contentColor = Charcoal,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                ) {
                    Text(
                        text = "Open $churchName Livestream on YouTube",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}
