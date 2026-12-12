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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.thebridge.app.data.local.StoneOfRemembranceEntity

private val Charcoal = Color(0xFF0A0500)
private val Gold = Color(0xFFD4AF37)
private val Parchment = Color(0xFFF5E8C7)

@Composable
fun StonesOfRemembranceScreen(
    stones: List<StoneOfRemembranceEntity>,
    onLayStone: (whatIAsked: String, whatGodDid: String, rememberedOnLabel: String) -> Unit,
    onDeleteStone: (Long) -> Unit,
    onBack: () -> Unit,
) {
    var showForm by remember { mutableStateOf(false) }
    var whatIAsked by remember { mutableStateOf("") }
    var whatGodDid by remember { mutableStateOf("") }
    var rememberedOnLabel by remember { mutableStateOf("Today") }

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
            modifier = Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(text = "Stones of Remembrance", color = Gold, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Text(text = "What God has already done.", color = Parchment.copy(alpha = 0.85f), fontSize = 14.sp)

            if (showForm) {
                OutlinedTextField(
                    value = whatIAsked,
                    onValueChange = { whatIAsked = it },
                    label = { Text("What I asked") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = fieldColors,
                )
                OutlinedTextField(
                    value = whatGodDid,
                    onValueChange = { whatGodDid = it },
                    label = { Text("What God did") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    colors = fieldColors,
                )
                OutlinedTextField(
                    value = rememberedOnLabel,
                    onValueChange = { rememberedOnLabel = it },
                    label = { Text("The day") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = fieldColors,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = {
                            if (whatIAsked.isNotBlank() && whatGodDid.isNotBlank()) {
                                onLayStone(whatIAsked.trim(), whatGodDid.trim(), rememberedOnLabel.trim().ifEmpty { "Today" })
                                whatIAsked = ""
                                whatGodDid = ""
                                showForm = false
                            }
                        },
                        modifier = Modifier.weight(1f).height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Charcoal),
                    ) {
                        Text("Lay this stone", fontWeight = FontWeight.SemiBold)
                    }
                    OutlinedButton(
                        onClick = { showForm = false },
                        modifier = Modifier.height(48.dp),
                    ) {
                        Text("Cancel", color = Parchment)
                    }
                }
            } else {
                Button(
                    onClick = { showForm = true },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Charcoal),
                ) {
                    Text("Set a stone", fontWeight = FontWeight.SemiBold)
                }
            }

            if (stones.isEmpty() && !showForm) {
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    color = Color(0xFF160D04),
                    border = BorderStroke(1.dp, Gold.copy(alpha = 0.25f)),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(text = "The bank is still.", color = Gold, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        Text(
                            text = "When a prayer is answered, set a stone here so you remember.",
                            color = Parchment.copy(alpha = 0.8f),
                            fontSize = 14.sp,
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(stones, key = { it.id }) { stone ->
                    Surface(
                        color = Color(0xFF21170D),
                        border = BorderStroke(2.dp, Gold.copy(alpha = 0.42f)),
                        shape = RoundedCornerShape(18.dp),
                    ) {
                        Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Answered · ${stone.rememberedOnLabel}",
                                color = Gold,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(text = stone.whatGodDid, color = Parchment, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                            Text(text = "Asked: ${stone.whatIAsked}", color = Parchment.copy(alpha = 0.7f), fontSize = 13.sp)
                            TextButton(onClick = { onDeleteStone(stone.id) }) {
                                Text("Remove this stone", color = Parchment.copy(alpha = 0.6f), fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth().height(46.dp)) {
                Text("Back to Sanctuary", color = Parchment)
            }
        }
    }
}
