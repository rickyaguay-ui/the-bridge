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
import com.thebridge.app.domain.library.PsalmProverbCatalog
import com.thebridge.app.domain.library.PsalmProverbCategory

private val Charcoal = Color(0xFF0A0500)
private val Gold = Color(0xFFD4AF37)
private val Parchment = Color(0xFFF5E8C7)

@Composable
fun PsalmProverbLibraryScreen(
    onCategoryOpened: (PsalmProverbCategory) -> Unit,
    onBack: () -> Unit,
) {
    var selected by remember { mutableStateOf<PsalmProverbCategory?>(null) }

    Surface(modifier = Modifier.fillMaxSize(), color = Charcoal) {
        val current = selected
        if (current != null) {
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(text = "THE WORD", color = Gold, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Text(text = current.title, color = Parchment, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                val passages = current.passages.ifEmpty {
                    listOf(current.sampleReference to current.sampleLine)
                }
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(passages) { (reference, verseText) ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = Color(0xFF160D04),
                            border = BorderStroke(1.dp, Gold.copy(alpha = 0.45f)),
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(text = reference, color = Gold, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                                Text(text = verseText, color = Parchment.copy(alpha = 0.9f), fontSize = 17.sp)
                            }
                        }
                    }
                }

                OutlinedButton(
                    onClick = { selected = null },
                    modifier = Modifier.fillMaxWidth().height(46.dp),
                ) {
                    Text("All categories", color = Parchment)
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(text = "THE WORD", color = Gold, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Text(text = "Psalms & Proverbs", color = Parchment, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Text(
                    text = "Choose what you are sitting with. Read one passage. Leave when you are ready.",
                    color = Parchment.copy(alpha = 0.85f),
                    fontSize = 14.sp,
                )

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(PsalmProverbCatalog.categories, key = { it.id }) { cat ->
                        Surface(
                            modifier = Modifier.fillMaxWidth().clickable {
                                onCategoryOpened(cat)
                                selected = cat
                            },
                            color = Color(0xFF160D04),
                            border = BorderStroke(1.dp, Gold.copy(alpha = 0.35f)),
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(text = cat.title, color = Gold, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                                Text(text = cat.sampleReference, color = Parchment.copy(alpha = 0.75f), fontSize = 12.sp)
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
}
