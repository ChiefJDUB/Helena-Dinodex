package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FitScreen
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.CreatureEntity
import com.example.ui.theme.ArkAmber
import com.example.ui.theme.InkBrown
import com.example.ui.theme.JournalLeatherDark
import com.example.ui.theme.ParchmentDark
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.ParchmentTan
import com.example.ui.theme.TekCyan

/**
 * Fullscreen Interactive Dossier Image Lightbox.
 * Allows survivors to examine Helena Walker's high-resolution anatomical field sketches
 * at full screen size with intuitive pinch-to-zoom, panning, and quick zoom preset buttons.
 */
@Composable
fun DossierFullscreenViewerDialog(
    creature: CreatureEntity,
    onDismissRequest: () -> Unit
) {
    var scale by remember(creature.id) { mutableFloatStateOf(1.0f) }
    var offsetX by remember(creature.id) { mutableFloatStateOf(0f) }
    var offsetY by remember(creature.id) { mutableFloatStateOf(0f) }

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.94f))
                .testTag("dossier_fullscreen_viewer")
        ) {
            // Interactive Pan & Zoom Image Container
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            scale = (scale * zoom).coerceIn(1.0f, 4.5f)
                            if (scale > 1.0f) {
                                val maxOffsetX = (size.width * (scale - 1f)) / 2f
                                val maxOffsetY = (size.height * (scale - 1f)) / 2f
                                offsetX = (offsetX + pan.x * scale).coerceIn(-maxOffsetX, maxOffsetX)
                                offsetY = (offsetY + pan.y * scale).coerceIn(-maxOffsetY, maxOffsetY)
                            } else {
                                offsetX = 0f
                                offsetY = 0f
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.96f)
                        .height(520.dp)
                        .graphicsLayer(
                            scaleX = scale,
                            scaleY = scale,
                            translationX = offsetX,
                            translationY = offsetY
                        )
                        .clip(RoundedCornerShape(8.dp))
                        .background(ParchmentLight)
                        .border(1.5.dp, InkBrown.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                ) {
                    DinosaurDossierIllustration(
                        creature = creature,
                        isThumbnail = false,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            // Top Control Bar: Title & Close Button
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .background(JournalLeatherDark.copy(alpha = 0.88f))
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = creature.listDisplayName().uppercase(),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                            color = ArkAmber,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .background(TekCyan.copy(alpha = 0.2f), RoundedCornerShape(3.dp))
                                .border(1.dp, TekCyan, RoundedCornerShape(3.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "HIGH-RES VIEW",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                color = TekCyan
                            )
                        }
                    }
                    val speciesLabel = creature.listDisplaySpecies()
                    Text(
                        text = if (speciesLabel.isNotBlank()) {
                            "$speciesLabel • Pinch to zoom or use controls below"
                        } else {
                            "Blank Dossier • TBD • Pinch to zoom or use controls below"
                        },
                        fontSize = 11.sp,
                        fontStyle = FontStyle.Italic,
                        color = ParchmentTan
                    )
                }

                IconButton(
                    onClick = onDismissRequest,
                    modifier = Modifier
                        .size(38.dp)
                        .background(Color.White.copy(alpha = 0.15f), CircleShape)
                        .testTag("close_fullscreen_dossier_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close Fullscreen Viewer",
                        tint = Color.White
                    )
                }
            }

            // Bottom Floating Zoom Control Bar
            Card(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
                    .testTag("dossier_zoom_controls"),
                colors = CardDefaults.cardColors(containerColor = JournalLeatherDark.copy(alpha = 0.92f)),
                shape = RoundedCornerShape(24.dp),
                border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(ArkAmber.copy(alpha = 0.5f)))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Zoom Out
                    IconButton(
                        onClick = {
                            scale = (scale - 0.5f).coerceAtLeast(1.0f)
                            if (scale <= 1.0f) {
                                offsetX = 0f
                                offsetY = 0f
                            }
                        },
                        enabled = scale > 1.0f,
                        modifier = Modifier.size(36.dp).testTag("zoom_out_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ZoomOut,
                            contentDescription = "Zoom Out",
                            tint = if (scale > 1.0f) ArkAmber else Color.Gray,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // Preset: 1x (Standard Default)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (scale == 1.0f) ArkAmber else Color.Transparent)
                            .clickable {
                                scale = 1.0f
                                offsetX = 0f
                                offsetY = 0f
                            }
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                            .testTag("zoom_1x_default_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "1.0x",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = if (scale == 1.0f) JournalLeatherDark else ParchmentTan
                        )
                    }

                    // Preset: 2x (Enlarged)
                    Button(
                        onClick = { scale = 2.0f },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (scale == 2.0f) ArkAmber else Color.White.copy(alpha = 0.1f)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(28.dp).testTag("zoom_2x_button"),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                    ) {
                        Text(
                            text = "2.0x",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = if (scale == 2.0f) JournalLeatherDark else ParchmentTan
                        )
                    }

                    // Preset: 3x (Maximum Detail)
                    Button(
                        onClick = { scale = 3.0f },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (scale == 3.0f) ArkAmber else Color.White.copy(alpha = 0.1f)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(28.dp).testTag("zoom_3x_button"),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                    ) {
                        Text(
                            text = "3.0x",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = if (scale == 3.0f) JournalLeatherDark else ParchmentTan
                        )
                    }

                    // Zoom In
                    IconButton(
                        onClick = { scale = (scale + 0.5f).coerceAtMost(4.5f) },
                        enabled = scale < 4.5f,
                        modifier = Modifier.size(36.dp).testTag("zoom_in_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ZoomIn,
                            contentDescription = "Zoom In",
                            tint = if (scale < 4.5f) ArkAmber else Color.Gray,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // Reset Button
                    IconButton(
                        onClick = {
                            scale = 1.0f
                            offsetX = 0f
                            offsetY = 0f
                        },
                        modifier = Modifier.size(36.dp).testTag("zoom_reset_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Reset Zoom",
                            tint = TekCyan,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
