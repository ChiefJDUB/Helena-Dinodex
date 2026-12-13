package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.ParchmentTan
import com.example.ui.theme.TekCyan

/**
 * Fullscreen Dossier Lightbox.
 * Fits Helena Walker's dossier cleanly to the screen with uniform proportions and no zoom/resize controls.
 */
@Composable
fun DossierFullscreenViewerDialog(
    creature: CreatureEntity,
    onDismissRequest: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.94f))
                .testTag("dossier_fullscreen_viewer")
        ) {
            // Top Control Bar: Title & Close Button
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .background(JournalLeatherDark.copy(alpha = 0.88f))
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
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
                                text = "SCREEN FIT",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                color = TekCyan
                            )
                        }
                    }
                    val speciesLabel = creature.listDisplaySpecies()
                    Text(
                        text = if (speciesLabel.isNotBlank()) speciesLabel else "Blank Dossier • TBD",
                        fontSize = 11.sp,
                        fontStyle = FontStyle.Italic,
                        color = ParchmentTan
                    )
                }

                IconButton(
                    onClick = onDismissRequest,
                    modifier = Modifier
                        .size(48.dp)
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

            // Centered Uniform Fit-to-Screen Dossier Container
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 76.dp, bottom = 20.dp, start = 16.dp, end = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                val targetWidth = maxWidth.coerceAtMost(720.dp)
                val fitHeight = minOf(targetWidth * 0.74f, maxHeight.coerceAtLeast(240.dp))
                val fitWidth = minOf(targetWidth, fitHeight / 0.74f)

                Box(
                    modifier = Modifier
                        .width(fitWidth)
                        .height(fitHeight)
                        .clip(RoundedCornerShape(8.dp))
                        .background(ParchmentLight)
                        .border(1.5.dp, InkBrown.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                        .testTag("fullscreen_dossier_frame")
                ) {
                    DinosaurDossierIllustration(
                        creature = creature,
                        isThumbnail = false,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

