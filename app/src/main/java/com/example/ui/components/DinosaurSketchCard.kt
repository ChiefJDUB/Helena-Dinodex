package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PanTool
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CreatureEntity
import com.example.ui.theme.ArkAmber
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkBrown
import com.example.ui.theme.InkFaded
import com.example.ui.theme.JournalLeatherDark
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.ParchmentTan
import com.example.ui.theme.StampCarnivore
import com.example.ui.theme.StampHerbivore
import com.example.ui.theme.StampModded
import com.example.ui.theme.TekCyan

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.OutlinedButton
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput

enum class DossierViewSize(val label: String, val heightDp: Int) {
    STANDARD("1x Normal", 220),
    LARGE("1.5x Large", 340),
    EXPANDED("2x Expanded", 480)
}

/**
 * Authentic Ark Survival Ascended style Field Sketch Card.
 * Renders Helena Walker's hand-drawn anatomical field sketch pinned onto weathered parchment,
 * complete with anatomical callouts, track footprint identification, and scale comparison.
 * All dossier images share the same uniform default size (1x Normal, 100% zoom), with interactive
 * controls to zoom in, change container size, reset to default size, or view fullscreen.
 */
@Composable
fun DinosaurSketchCard(
    creature: CreatureEntity,
    onUpdateLocalImageUri: ((String?) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var viewSize by remember(creature.id) { mutableStateOf(DossierViewSize.STANDARD) }
    var zoomScale by remember(creature.id) { mutableStateOf(1.0f) }
    var panOffsetX by remember(creature.id) { mutableStateOf(0f) }
    var panOffsetY by remember(creature.id) { mutableStateOf(0f) }
    var showFullscreenViewer by remember(creature.id) { mutableStateOf(false) }
    var showAnatomicalNotes by remember { mutableStateOf(true) }

    val resetToDefaultSize = {
        viewSize = DossierViewSize.STANDARD
        zoomScale = 1.0f
        panOffsetX = 0f
        panOffsetY = 0f
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onUpdateLocalImageUri?.invoke(uri.toString())
        }
    }

    val isBlank = creature.isBlankDossier()
    val callouts = remember(creature.id, isBlank) {
        if (isBlank) emptyList() else getAnatomicalCallouts(creature)
    }
    val scaleInfo = remember(creature.id, isBlank) {
        if (isBlank) "" else getScaleComparison(creature)
    }

    if (showFullscreenViewer) {
        DossierFullscreenViewerDialog(
            creature = creature,
            onDismissRequest = { showFullscreenViewer = false }
        )
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("dinosaur_sketch_card"),
        colors = CardDefaults.cardColors(containerColor = ParchmentTan.copy(alpha = 0.85f)),
        shape = RoundedCornerShape(8.dp),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = androidx.compose.ui.graphics.SolidColor(InkBrown.copy(alpha = 0.45f))
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            // Header: Field Sketch Title and Corner Masking Tape
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Brush,
                        contentDescription = null,
                        tint = InkBrown,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "HELENA'S ANATOMICAL SKETCH",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = InkBlack,
                        letterSpacing = 0.5.sp
                    )
                }

                // Masking tape corner tag
                Box(
                    modifier = Modifier
                        .rotate(-3f)
                        .background(Color(0xFFE8D8A6).copy(alpha = 0.85f), RoundedCornerShape(2.dp))
                        .border(1.dp, Color(0xFFC4B07B), RoundedCornerShape(2.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "STUDY #0${creature.pageNumber}",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp,
                        color = InkBrown
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Uniform Size Control Bar (Default 1x, 1.5x Large, 2x Expanded, Fullscreen)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(InkBrown.copy(alpha = 0.08f), RoundedCornerShape(4.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "IMAGE SIZE:",
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = InkBrown
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DossierViewSize.values().forEach { sizeOption ->
                        val isSelected = viewSize == sizeOption
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(3.dp))
                                .background(if (isSelected) ArkAmber else Color.Transparent)
                                .border(
                                    1.dp,
                                    if (isSelected) ArkAmber else InkBrown.copy(alpha = 0.35f),
                                    RoundedCornerShape(3.dp)
                                )
                                .clickable {
                                    viewSize = sizeOption
                                    if (sizeOption == DossierViewSize.STANDARD) {
                                        zoomScale = 1.0f
                                        panOffsetX = 0f
                                        panOffsetY = 0f
                                    }
                                }
                                .padding(horizontal = 6.dp, vertical = 3.dp)
                                .testTag("size_option_${sizeOption.name.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = sizeOption.label,
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) JournalLeatherDark else InkBrown
                            )
                        }
                    }

                    // Fullscreen Lightbox Button
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(3.dp))
                            .background(TekCyan.copy(alpha = 0.2f))
                            .border(1.dp, TekCyan, RoundedCornerShape(3.dp))
                            .clickable { showFullscreenViewer = true }
                            .padding(horizontal = 6.dp, vertical = 3.dp)
                            .testTag("fullscreen_dossier_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AspectRatio,
                                contentDescription = "View Fullscreen",
                                tint = TekCyan,
                                modifier = Modifier.size(11.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "EXPAND",
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = TekCyan
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Dedicated Zoom In / Zoom Out & Reset to App Default Size Bar
            val isAtAppDefault = viewSize == DossierViewSize.STANDARD && zoomScale == 1.0f && panOffsetX == 0f && panOffsetY == 0f
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(InkBrown.copy(alpha = 0.06f), RoundedCornerShape(4.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isAtAppDefault) "ZOOM: 100% (DEFAULT)" else "ZOOM: ${(zoomScale * 100).toInt()}% (${viewSize.label})",
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = InkBrown
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Zoom Out (-)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(3.dp))
                            .background(if (zoomScale > 1.0f) InkBrown.copy(alpha = 0.14f) else Color.Transparent)
                            .border(1.dp, InkBrown.copy(alpha = 0.35f), RoundedCornerShape(3.dp))
                            .clickable {
                                zoomScale = (zoomScale - 0.25f).coerceAtLeast(1.0f)
                                if (zoomScale <= 1.0f) {
                                    panOffsetX = 0f
                                    panOffsetY = 0f
                                }
                            }
                            .padding(horizontal = 6.dp, vertical = 3.dp)
                            .testTag("inline_zoom_out_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.ZoomOut,
                                contentDescription = "Zoom Out",
                                tint = InkBrown,
                                modifier = Modifier.size(11.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = "ZOOM -",
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = InkBrown
                            )
                        }
                    }

                    // Zoom In (+)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(3.dp))
                            .background(ArkAmber.copy(alpha = 0.22f))
                            .border(1.dp, ArkAmber, RoundedCornerShape(3.dp))
                            .clickable {
                                zoomScale = (zoomScale + 0.25f).coerceAtMost(3.0f)
                            }
                            .padding(horizontal = 6.dp, vertical = 3.dp)
                            .testTag("inline_zoom_in_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.ZoomIn,
                                contentDescription = "Zoom In",
                                tint = InkBlack,
                                modifier = Modifier.size(11.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = "ZOOM +",
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = InkBlack
                            )
                        }
                    }

                    // Reset to Default Size
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(3.dp))
                            .background(if (!isAtAppDefault) TekCyan.copy(alpha = 0.2f) else InkBrown.copy(alpha = 0.08f))
                            .border(
                                1.dp,
                                if (!isAtAppDefault) TekCyan else InkBrown.copy(alpha = 0.35f),
                                RoundedCornerShape(3.dp)
                            )
                            .clickable { resetToDefaultSize() }
                            .padding(horizontal = 6.dp, vertical = 3.dp)
                            .testTag("reset_image_size_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Reset Image to Default Size",
                                tint = if (!isAtAppDefault) TekCyan else InkBrown,
                                modifier = Modifier.size(11.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = "RESET DEFAULT",
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = if (!isAtAppDefault) TekCyan else InkBrown
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Main Field Sketch Image Container (Strictly uniform default size: 220dp, expandable & zoomable by user)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(viewSize.heightDp.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(ParchmentLight)
                    .border(1.5.dp, InkBrown.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                    .pointerInput(creature.id) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            val newScale = (zoomScale * zoom).coerceIn(1.0f, 3.0f)
                            zoomScale = newScale
                            if (newScale > 1.0f) {
                                val maxX = (size.width * (newScale - 1f)) / 2f
                                val maxY = (size.height * (newScale - 1f)) / 2f
                                panOffsetX = (panOffsetX + pan.x * newScale).coerceIn(-maxX, maxX)
                                panOffsetY = (panOffsetY + pan.y * newScale).coerceIn(-maxY, maxY)
                            } else {
                                panOffsetX = 0f
                                panOffsetY = 0f
                            }
                        }
                    }
                    .clickable {
                        viewSize = when (viewSize) {
                            DossierViewSize.STANDARD -> DossierViewSize.LARGE
                            DossierViewSize.LARGE -> DossierViewSize.EXPANDED
                            DossierViewSize.EXPANDED -> {
                                zoomScale = 1.0f
                                panOffsetX = 0f
                                panOffsetY = 0f
                                DossierViewSize.STANDARD
                            }
                        }
                    }
                    .testTag("sketch_image_box")
            ) {
                DinosaurDossierIllustration(
                    creature = creature,
                    isThumbnail = false,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer(
                            scaleX = zoomScale,
                            scaleY = zoomScale,
                            translationX = panOffsetX,
                            translationY = panOffsetY
                        )
                )

                // Overlay Vignette Border
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.15f),
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.25f)
                                )
                            )
                        )
                )

                // Top Left: Scientific Specimen Stamp
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                        .background(ParchmentTan.copy(alpha = 0.88f), RoundedCornerShape(4.dp))
                        .border(1.dp, InkBrown.copy(alpha = 0.4f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 3.dp)
                ) {
                    Column {
                        Text(
                            text = creature.name.uppercase(),
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = InkBlack
                        )
                        if (creature.speciesName.isNotBlank()) {
                            Text(
                                text = creature.speciesName,
                                fontSize = 9.sp,
                                fontStyle = FontStyle.Italic,
                                color = InkBrown
                            )
                        } else if (isBlank) {
                            Text(
                                text = "Blank Dossier • TBD",
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                color = InkFaded
                            )
                        }
                    }
                }

                // Top Right: Current Size & Tap Indicator
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .clickable { showFullscreenViewer = true },
                    shape = RoundedCornerShape(4.dp),
                    color = InkBlack.copy(alpha = 0.72f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.AspectRatio,
                            contentDescription = null,
                            tint = ArkAmber,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${viewSize.label} (${(zoomScale * 100).toInt()}%) • Tap to scale",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 9.sp,
                            color = Color.White
                        )
                    }
                }

                // Bottom Overlay: Track Footprint & Diet Stamp (omitted on blank dossiers)
                if (!isBlank) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Box(
                            modifier = Modifier
                                .background(InkBlack.copy(alpha = 0.65f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "🐾 Track: ${getTrackDescription(creature)}",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 9.sp,
                                color = Color.White
                            )
                        }

                        Box(
                            modifier = Modifier
                                .background(
                                    when (creature.diet.lowercase()) {
                                        "carnivore" -> StampCarnivore
                                        "herbivore" -> StampHerbivore
                                        else -> ArkAmber
                                    }.copy(alpha = 0.85f),
                                    RoundedCornerShape(4.dp)
                                )
                                .padding(horizontal = 6.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = creature.diet.uppercase(),
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            // Local Custom Sketch Photo Picker Action Row
            if (onUpdateLocalImageUri != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (creature.localImageUri != null) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = TekCyan,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "CUSTOM SKETCH PINNED",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = TekCyan
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                modifier = Modifier
                                    .height(26.dp)
                                    .testTag("change_sketch_button"),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                            ) {
                                Text("Change", fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = InkBrown)
                            }
                            OutlinedButton(
                                onClick = { onUpdateLocalImageUri(null) },
                                modifier = Modifier
                                    .height(26.dp)
                                    .testTag("revert_sketch_button"),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                            ) {
                                Text("Revert", fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = StampCarnivore)
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            OutlinedButton(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                modifier = Modifier
                                    .height(26.dp)
                                    .testTag("pick_local_sketch_button"),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Image,
                                    contentDescription = null,
                                    tint = ArkAmber,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Pin Local Sketch Image",
                                    fontSize = 9.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = InkBrown
                                )
                            }
                        }
                    }
                }
            }

            if (!isBlank) {
                Spacer(modifier = Modifier.height(10.dp))

                // Scale Comparison Bar (Human Survivor vs Dinosaur)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ParchmentLight.copy(alpha = 0.7f), RoundedCornerShape(6.dp))
                        .border(1.dp, InkBrown.copy(alpha = 0.25f), RoundedCornerShape(6.dp))
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Straighten,
                        contentDescription = null,
                        tint = ArkAmber,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "FIELD SCALE COMPARISON (ESTIMATED)",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp,
                            color = InkBrown
                        )
                        Text(
                            text = "🧍 Human Survivor: 1.8m  |  🦕 ${creature.name}: ${scaleInfo}",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = InkBlack
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Anatomical Callout Indicators
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showAnatomicalNotes = !showAnatomicalNotes },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "SPECIMEN ANATOMICAL OBSERVATIONS",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        color = InkBlack
                    )
                    Text(
                        text = if (showAnatomicalNotes) "Hide Notes ▲" else "Show Notes ▼",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 9.sp,
                        color = InkBrown
                    )
                }

                AnimatedVisibility(visible = showAnatomicalNotes) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        callouts.forEach { callout ->
                            Row(
                                verticalAlignment = Alignment.Top,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "• ",
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = ArkAmber,
                                    fontSize = 12.sp
                                )
                                Text(
                                    text = callout,
                                    fontFamily = FontFamily.SansSerif,
                                    fontSize = 11.sp,
                                    lineHeight = 15.sp,
                                    color = InkBlack
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Returns authentic Helena Walker anatomical field observations tailored
 * to the species taxonomy and physical archetype.
 */
private fun getAnatomicalCallouts(creature: CreatureEntity): List<String> {
    val name = creature.name.lowercase()
    val diet = creature.diet.lowercase()

    return when {
        name.contains("rex") || name.contains("tyranno") || name.contains("mapu") || name.contains("giganoto") -> listOf(
            "Cranial Structure: Deep skull with fused nasals capable of delivering massive bone-crushing bite force.",
            "Visual Apparatus: Forward-facing stereoscopic orbits provide acute binocular depth perception.",
            "Locomotion: Heavily muscled pelvic girdle and columnar femur built for formidable terrestrial pursuit.",
            "Integument: Thick dermal scutes and epidermal scales providing passive resistance against rival carnivores."
        )
        name.contains("spino") || name.contains("baryonyx") || name.contains("suchus") -> listOf(
            "Neural Spine Keel: Massive dorsal sail hypothesized to regulate thermoregulation and aquatic stabilization.",
            "Conical Dentition: Interlocking crocodile-like teeth optimized for securing slippery piscivorous prey.",
            "Sub-aquatic Webbing: Broad foot pads and flattened tail designed for dual amphibious mobility."
        )
        name.contains("raptor") || name.contains("utah") || name.contains("deinon") -> listOf(
            "Pedal Digit II: Hyperextendable, hypertrophied sickle claw utilized for latching onto oversized targets.",
            "Caudal Stabilizer: Rigid, rod-like caudal vertebrae balancing aggressive pounces and rapid directional cuts.",
            "Social Communication: Vocal resonance sacs indicating coordinated pack behavior and coordinated flanking."
        )
        name.contains("trike") || name.contains("triceratops") || name.contains("nasuto") || name.contains("eotrico") -> listOf(
            "Cranial Shield: Solid solid-bone parietosquamosal frill protecting vulnerable cervical vertebrae.",
            "Keratin Brow Horns: Elongated frontal horn cores capable of impaling charging carnivores.",
            "Dental Battery: Continuously replacing cheek teeth designed for pulverizing dense prehistoric foliage."
        )
        name.contains("bronto") || name.contains("diplodocus") || name.contains("titan") -> listOf(
            "Pneumatized Vertebrae: Hollowed-out cervical vertebrae containing internal air sacs to reduce neck mass.",
            "Graviportal Limbs: Column-like leg architecture supporting several dozen metric tons of body mass.",
            "Whip Caudal: Terminal tail vertebrae forming a supersonic whip mechanism capable of shattering bone."
        )
        name.contains("haast") -> listOf(
            "Tiger-Claw-Sized Talons: Massive heavy talons delivering fatal bone-crushing impact during 80+ km/h dives.",
            "Powerful Beak: Sharply curved raptorial beak optimized for cleanly tearing quarry tissue.",
            "Muscular Wingspan: Broad, powerful wings built for high-speed agile dives through rugged alpine forests.",
            "Alpine Warmth Aura: Thick thermal mantle protecting rider from extreme sub-zero mountain temperatures."
        )
        name.contains("pteranodon") || name.contains("quetzal") || name.contains("cryo") || name.contains("eagle") -> listOf(
            "Hypertrophied Digit IV: Extreme elongation of fourth finger supporting vast patagial flight membrane.",
            "Cranial Sagittal Keel: Aerodynamic head crest functioning as an in-flight rudder and sexual display organ.",
            "Pneumatic Skeleton: Ultra-light honeycomb bone matrix optimizing thermal updraft gliding."
        )
        name.contains("ankylo") || name.contains("doedic") || name.contains("stego") -> listOf(
            "Osteoderm Armor: Heavily fused bony dermal plates impenetrable to standard predator dentition.",
            "Thagomizer / Caudal Club: Distal tail vertebrae fused into a dense solid-bone impact bludgeon.",
            "Low Center of Gravity: Broad, compact stance designed to brace against being overturned."
        )
        diet.contains("herbivore") -> listOf(
            "Digestive Architecture: Extensive fermentation gut suited to breaking down tough cellulose fibers.",
            "Peripheral Vision: Lateral eye placement offering near 360-degree situational awareness of predators.",
            "Defensive Posture: Herd cohesion and defensive rings deployed when juveniles are threatened."
        )
        else -> listOf(
            "Serrated Dentition: Sharp cutting carinae along teeth designed to cleanly shear through prey tissue.",
            "Muscular Core: Compact, dense musculature affording quick bursts of explosive speed.",
            "Environmental Adaptation: Dermal hide resilience suited to the harsh climactic extremes of the ARKs."
        )
    }
}

/**
 * Returns estimated physical dimensions for Helena's scale comparison.
 */
private fun getScaleComparison(creature: CreatureEntity): String {
    val name = creature.name.lowercase()
    return when {
        name.contains("bronto") || name.contains("titan") -> "Length ~26m, Height ~12m, Mass ~30t"
        name.contains("rex") || name.contains("giga") || name.contains("mapu") -> "Length ~13m, Height ~5.2m, Mass ~9t"
        name.contains("spino") -> "Length ~15m, Height ~5.8m (Sail), Mass ~8.5t"
        name.contains("trike") || name.contains("nasuto") || name.contains("eotrico") -> "Length ~8.5m, Height ~3.2m, Mass ~7t"
        name.contains("quetzal") || name.contains("cryo") -> "Wingspan ~11.5m, Standing Height ~5.5m"
        name.contains("raptor") -> "Length ~4.2m, Height ~1.8m, Mass ~350kg"
        name.contains("pteranodon") -> "Wingspan ~6.0m, Standing Height ~1.6m"
        name.contains("ankylo") -> "Length ~6.5m, Height ~2.1m, Mass ~4.5t"
        name.contains("eagle") -> "Wingspan ~3.2m, Mass ~18kg (Raptorial Apex)"
        creature.diet.lowercase() == "carnivore" -> "Length ~6-10m, Apex Predator Scale"
        else -> "Length ~5-8m, Robust Herbivore Scale"
    }
}

/**
 * Footprint track description based on creature morphology.
 */
private fun getTrackDescription(creature: CreatureEntity): String {
    val name = creature.name.lowercase()
    return when {
        name.contains("raptor") -> "Tridactyl with raised sickle digit imprint"
        name.contains("rex") || name.contains("carno") || name.contains("mapu") || creature.diet.lowercase() == "carnivore" -> "Large 3-toed clawed tridactyl pad"
        name.contains("bronto") || name.contains("titan") -> "Enormous circular sauropod pad print"
        name.contains("trike") || name.contains("ankylo") || name.contains("stego") -> "Four-toed hooved quadrupedal impressions"
        name.contains("pteranodon") || name.contains("quetzal") || name.contains("cryo") -> "Tri-digit manus wing-walk tracks"
        else -> "Bipedal/quadrupedal fossilized track"
    }
}
