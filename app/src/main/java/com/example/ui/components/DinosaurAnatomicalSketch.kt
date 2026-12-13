package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.CreatureEntity
import com.example.ui.theme.ArkAmber
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkBrown
import com.example.ui.theme.InkFaded
import com.example.ui.theme.ParchmentDark
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.ParchmentTan
import com.example.ui.theme.StampCarnivore
import com.example.ui.theme.StampHerbivore
import com.example.ui.theme.StampModded
import com.example.ui.theme.StampOmnivore
import com.example.ui.theme.StampPiscivore
import com.example.ui.theme.TekCyan

/**
 * Authentic Helena Walker Dossier Illustration Composable.
 * Renders the official Ark Survival Ascended and Evolved creature dossiers
 * without crude procedural doodles.
 *
 * Priority Resolution:
 * 1. Checks for localImageUri (stored local photo picker URI path in Room)
 * 2. Checks local bundled high-res drawable assets
 * 3. Checks official Ark Wiki Dossier direct CDN URL with Mobile User-Agent
 * 4. Checks Prehistoric Beasts Steam Guide UGC URL
 * 5. Falls back to Helena's authentic handwritten dossier page layout.
 */
@Composable
fun DinosaurDossierIllustration(
    creature: CreatureEntity,
    isThumbnail: Boolean,
    modifier: Modifier = Modifier
) {
    val isBlank = creature.isBlankDossier()
    val localUri = creature.localImageUri
    if (isBlank && localUri.isNullOrBlank()) {
        BlankDossierParchmentCanvas(
            creature = creature,
            isThumbnail = isThumbnail,
            modifier = modifier
        )
        return
    }

    val customModDrawable = remember(creature.id, creature.name, creature.dossierUrl) {
        getCustomModDossierDrawable(creature)
    }
    val exactDrawable = remember(creature.id, creature.name) {
        getExactDossierSketchDrawable(creature)
    }
    val officialDossierUrl = remember(creature.id, creature.name) {
        getOfficialDossierUrl(creature)
    }
    val pbUrl = remember(creature.id, creature.name, creature.iconKey) {
        com.example.data.PrehistoricBeastsImageUrls.getPrehistoricBeastImageUrl(creature)
    }
    val dinoWikiUrl = remember(creature.id, creature.name) {
        getWikiCreatureRenderUrl(creature)
    }

    val isPrehistoricBeast = remember(creature.id, creature.modName) {
        creature.id.startsWith("pb_") || creature.modName.contains("Prehistoric Beasts", ignoreCase = true)
    }

    val resolvedUrl = when {
        !localUri.isNullOrBlank() -> localUri
        isBlank -> null
        customModDrawable != null -> null
        isPrehistoricBeast && !pbUrl.isNullOrBlank() -> pbUrl
        !officialDossierUrl.isNullOrBlank() -> officialDossierUrl
        !pbUrl.isNullOrBlank() -> pbUrl
        !creature.dossierUrl.isNullOrBlank() &&
            !creature.dossierUrl.startsWith("drawable://") &&
            !creature.dossierUrl.contains("placeholder", ignoreCase = true) &&
            !(creature.dossierUrl.contains("Dossier_Rex.png") && !creature.name.contains("rex", ignoreCase = true) && creature.id != "rex") -> creature.dossierUrl
        !dinoWikiUrl.isNullOrBlank() -> dinoWikiUrl
        else -> null
    }

    val scaleMode = if (isThumbnail) ContentScale.Crop else ContentScale.Fit

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ParchmentLight),
        contentAlignment = Alignment.Center
    ) {
        // Always layer artwork on top of the authentic Ark blank dossier parchment
        Image(
            painter = painterResource(id = R.drawable.bg_dossier_parchment),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
            alpha = if (isThumbnail) 0.40f else 0.65f
        )
        if (!localUri.isNullOrBlank()) {
            // High priority: Local URI path stored in Room database from Photo Picker or Creator Upload
            // Layered directly over the Ark blank dossier parchment with authentic full-color fidelity
            SubcomposeAsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(localUri)
                    .crossfade(true)
                    .build(),
                contentDescription = "Helena Walker dossier sketch from local storage for ${creature.name}",
                contentScale = scaleMode,
                loading = {
                    HelenaDossierLoadingPlaceholder(
                        creature = creature,
                        isThumbnail = isThumbnail,
                        modifier = Modifier.fillMaxSize()
                    )
                },
                error = {
                    HelenaAuthenticDossierDesign(
                        creature = creature,
                        isThumbnail = isThumbnail,
                        modifier = Modifier.fillMaxSize()
                    )
                },
                modifier = Modifier.fillMaxSize()
            )
            if (!isThumbnail && creature.iconKey == "creator_verified_dossier") {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .background(InkBrown.copy(alpha = 0.85f), RoundedCornerShape(4.dp))
                        .border(1.dp, ArkAmber, RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "OFFICIAL CREATOR DOSSIER",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Black,
                        fontSize = 9.sp,
                        color = ArkAmber
                    )
                }
            }
        } else if (customModDrawable != null) {
            // Dedicated 1:1 custom Helena Walker field dossier drawable for custom expansion/mod creatures
            Image(
                painter = painterResource(id = customModDrawable),
                contentDescription = "Helena Walker Ark Ascended dossier sketch of ${creature.name}",
                contentScale = scaleMode,
                modifier = Modifier.fillMaxSize()
            )
        } else if (!isThumbnail && creature.isModded && !resolvedUrl.isNullOrBlank() && !resolvedUrl.contains("Dossier", ignoreCase = true)) {
            // Frame modded creature photos inside Helena Walker's Expedition Archive Dossier layout
            HelenaAuthenticDossierDesign(
                creature = creature,
                isThumbnail = false,
                modifier = Modifier.fillMaxSize()
            )
        } else if (!resolvedUrl.isNullOrBlank()) {
            // Official Wiki Dossier or Prehistoric Beasts Steam UGC with User-Agent header
            SubcomposeAsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(resolvedUrl)
                    .setHeader("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36")
                    .crossfade(true)
                    .build(),
                contentDescription = "Helena Walker Ark Ascended dossier sketch of ${creature.name}",
                contentScale = scaleMode,
                loading = {
                    HelenaDossierLoadingPlaceholder(
                        creature = creature,
                        isThumbnail = isThumbnail,
                        modifier = Modifier.fillMaxSize()
                    )
                },
                error = {
                    if (exactDrawable != null) {
                        Image(
                            painter = painterResource(id = exactDrawable),
                            contentDescription = "Helena Walker Ark Ascended dossier sketch of ${creature.name}",
                            contentScale = scaleMode,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        HelenaAuthenticDossierDesign(
                            creature = creature,
                            isThumbnail = isThumbnail,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        } else if (exactDrawable != null) {
            // Offline fallback: Direct bundled Helena Walker dossier artwork
            Image(
                painter = painterResource(id = exactDrawable),
                contentDescription = "Helena Walker Ark Ascended dossier sketch of ${creature.name}",
                contentScale = scaleMode,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            // Authentic Helena Dossier Design layout with family/genus matched sketch
            HelenaAuthenticDossierDesign(
                creature = creature,
                isThumbnail = isThumbnail,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

/**
 * Authentic in-game Helena Walker Dossier Design layout.
 * Used for authentic presentation without crude vector doodles.
 */
@Composable
fun HelenaAuthenticDossierDesign(
    creature: CreatureEntity,
    isThumbnail: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(6.dp))
            .background(ParchmentLight)
            .border(1.dp, InkBrown.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
            .testTag("helena_dossier_design_${creature.id}")
    ) {
        // Weathered Parchment Background Texture
        Image(
            painter = painterResource(id = R.drawable.bg_dossier_parchment),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
            alpha = 0.55f
        )

        val exactSketch = remember(creature.id, creature.name, creature.dossierUrl) {
            getCustomModDossierDrawable(creature) ?: getExactDossierSketchDrawable(creature)
        }
        val directDinoImageUrl = remember(creature.id, creature.name, creature.dossierUrl) {
            creature.dossierUrl?.takeIf {
                it.isNotBlank() && !it.startsWith("drawable://") && !it.contains("placeholder") && !(it.contains("Dossier_Rex.png") && !creature.name.contains("rex", ignoreCase = true) && creature.id != "rex")
            } ?: com.example.data.PrehistoricBeastsImageUrls.getPrehistoricBeastImageUrl(creature)?.takeIf { !it.startsWith("drawable://") }
            ?: getWikiCreatureRenderUrl(creature)
        }

        if (isThumbnail) {
            // Uniform full-bleed thumbnail presentation for Grid Cards - matches Rex and Argentavis exactly
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                if (exactSketch != null) {
                    Image(
                        painter = painterResource(id = exactSketch),
                        contentDescription = "Helena Walker dossier sketch of ${creature.name}",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else if (!directDinoImageUrl.isNullOrBlank()) {
                    SubcomposeAsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(directDinoImageUrl)
                            .setHeader("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36")
                            .crossfade(true)
                            .build(),
                        contentDescription = "Dinosaur image of ${creature.name}",
                        contentScale = ContentScale.Crop,
                        loading = {
                            HelenaDossierLoadingPlaceholder(
                                creature = creature,
                                isThumbnail = true,
                                modifier = Modifier.fillMaxSize()
                            )
                        },
                        error = {
                            SpeciesIdentityParchmentThumbnail(creature = creature)
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    SpeciesIdentityParchmentThumbnail(creature = creature)
                }
            }
        } else {
            // Full Detailed Dossier Field Card (Single-Page View)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Ribbon: Helena's Field Research Seal & Study Number
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Description,
                            contentDescription = null,
                            tint = InkBrown,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "HELENA WALKER • EXPEDITION ARCHIVE",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = InkBrown
                        )
                    }

                    Box(
                        modifier = Modifier
                            .rotate(-2f)
                            .background(Color(0xFFE8D8A6).copy(alpha = 0.90f), RoundedCornerShape(2.dp))
                            .border(1.dp, Color(0xFFC4B07B), RoundedCornerShape(2.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "DOSSIER #${String.format("%03d", creature.pageNumber)}",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp,
                            color = InkBrown
                        )
                    }
                }

                // Centerpiece: Helena's Anatomical Illustration Frame & Taxonomy
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        // Anatomical Sketch Window
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .clip(RoundedCornerShape(4.dp))
                                .border(1.dp, InkBrown.copy(alpha = 0.4f), RoundedCornerShape(4.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (exactSketch != null) {
                                Image(
                                    painter = painterResource(id = exactSketch),
                                    contentDescription = "Helena Walker dossier sketch of ${creature.name}",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else if (!directDinoImageUrl.isNullOrBlank()) {
                                SubcomposeAsyncImage(
                                    model = ImageRequest.Builder(LocalContext.current)
                                        .data(directDinoImageUrl)
                                        .setHeader("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36")
                                        .crossfade(true)
                                        .build(),
                                    contentDescription = "Dinosaur image of ${creature.name}",
                                    contentScale = ContentScale.Fit,
                                    loading = {
                                        HelenaDossierLoadingPlaceholder(
                                            creature = creature,
                                            isThumbnail = false,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    },
                                    error = {
                                        SpeciesIdentityParchmentThumbnail(creature = creature)
                                    },
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                SpeciesIdentityParchmentThumbnail(creature = creature)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = (if (isThumbnail) creature.listDisplayName() else creature.name).uppercase(),
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Black,
                            fontSize = 17.sp,
                            color = InkBlack,
                            letterSpacing = 1.sp
                        )

                        Text(
                            text = if (isThumbnail) creature.listDisplaySpecies() else creature.speciesName,
                            fontSize = 12.sp,
                            fontStyle = FontStyle.Italic,
                            fontWeight = FontWeight.Medium,
                            color = InkBrown
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "EPOCH: ${creature.timePeriod.uppercase()}  •  TEMPERAMENT: ${creature.temperament.uppercase()}",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp,
                            color = InkFaded
                        )
                    }
                }

                // Bottom Ink Stamps & Habitat Callout
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Diet Stamp
                    val dietColor = when {
                        creature.diet.contains("Carnivore", ignoreCase = true) -> StampCarnivore
                        creature.diet.contains("Herbivore", ignoreCase = true) -> StampHerbivore
                        creature.diet.contains("Piscivore", ignoreCase = true) -> StampPiscivore
                        else -> StampOmnivore
                    }

                    Box(
                        modifier = Modifier
                            .background(dietColor.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                            .border(1.dp, dietColor, RoundedCornerShape(4.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "DIET: ${creature.diet.uppercase()}",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp,
                            color = dietColor
                        )
                    }

                    // Taming Method Stamp
                    Box(
                        modifier = Modifier
                            .background(TekCyan.copy(alpha = 0.12f), RoundedCornerShape(4.dp))
                            .border(1.dp, TekCyan.copy(alpha = 0.45f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "METHOD: ${creature.tamingMethod.uppercase()}",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp,
                            color = TekCyan
                        )
                    }
                }
            }
        }
    }
}

/**
 * Loading state presentation that keeps the aged parchment aesthetic intact while
 * fetching official high-resolution dossiers from ark.wiki.gg.
 */
@Composable
fun HelenaDossierLoadingPlaceholder(
    creature: CreatureEntity,
    isThumbnail: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "shimmer_pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(6.dp))
            .background(ParchmentLight)
            .border(1.dp, InkBrown.copy(alpha = 0.35f), RoundedCornerShape(6.dp)),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.bg_dossier_parchment),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
            alpha = 0.45f
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(12.dp)
        ) {
            CircularProgressIndicator(
                color = ArkAmber.copy(alpha = pulseAlpha),
                strokeWidth = 2.dp,
                modifier = Modifier.size(if (isThumbnail) 18.dp else 26.dp)
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "RETRIEVING DOSSIER...",
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = if (isThumbnail) 8.sp else 10.sp,
                color = InkBrown.copy(alpha = pulseAlpha)
            )
        }
    }
}

@Composable
fun BlankDossierParchmentCanvas(
    creature: CreatureEntity,
    isThumbnail: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(6.dp))
            .background(ParchmentLight)
            .border(1.dp, InkBrown.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
            .testTag("blank_dossier_canvas_${creature.id}"),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.bg_dossier_parchment),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
            alpha = 0.45f
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(if (isThumbnail) 8.dp else 16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Description,
                contentDescription = "Blank dossier for ${creature.listDisplayName()}",
                tint = InkBrown.copy(alpha = 0.65f),
                modifier = Modifier.size(if (isThumbnail) 24.dp else 36.dp)
            )
            Spacer(modifier = Modifier.height(if (isThumbnail) 4.dp else 8.dp))
            Text(
                text = creature.listDisplayName().uppercase(),
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Black,
                fontSize = if (isThumbnail) 11.sp else 16.sp,
                color = InkBlack
            )
            Spacer(modifier = Modifier.height(2.dp))
            Box(
                modifier = Modifier
                    .background(InkBrown.copy(alpha = 0.1f), RoundedCornerShape(3.dp))
                    .border(1.dp, InkBrown.copy(alpha = 0.35f), RoundedCornerShape(3.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "BLANK DOSSIER • TBD",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (isThumbnail) 8.sp else 10.sp,
                    color = InkBrown
                )
            }
            if (!isThumbnail) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Awaiting Mod Documentation • Photo/Info: Wikipedia (TBD)",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    color = InkFaded
                )
            }
        }
    }
}

/**
 * Species-specific parchment emblem shown only if offline and no local drawable is bundled,
 * ensuring another dinosaur's named dossier is never displayed over a different species.
 */
@Composable
fun SpeciesIdentityParchmentThumbnail(
    creature: CreatureEntity,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ParchmentLight)
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Pets,
                contentDescription = creature.listDisplayName(),
                tint = InkBrown.copy(alpha = 0.7f),
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = creature.listDisplayName().uppercase(),
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = InkBlack
            )
            Text(
                text = creature.listDisplaySpecies(),
                fontStyle = FontStyle.Italic,
                fontSize = 9.sp,
                color = InkBrown
            )
        }
    }
}

/**
 * Backward compatibility stub: delegates directly to Helena's authentic dossier design.
 */
@Composable
fun DinosaurAnatomicalSketch(
    creature: CreatureEntity,
    isThumbnail: Boolean = false,
    modifier: Modifier = Modifier
) {
    HelenaAuthenticDossierDesign(
        creature = creature,
        isThumbnail = isThumbnail,
        modifier = modifier
    )
}

/**
 * Resolves direct 1:1 exact bundled high-resolution dossier illustrations from res/drawable.
 */
fun getExactDossierSketchDrawable(creature: CreatureEntity): Int? {
    if (creature.isBlankDossier()) return null
    val id = creature.id.lowercase().trim()
    val name = creature.name.lowercase().trim()

    return when {
        id == "rex" || name == "tyrannosaurus rex" || name == "t-rex" || id == "mod_paleo_rex" || name == "paleo tyrannosaurus" || name == "paleo tyrannosaurus rex" ->
            R.drawable.img_dossier_rex

        id == "therizinosaurus" || id == "therizino" || name == "therizinosaurus" || name == "therizinosaur" ->
            R.drawable.img_dossier_therizino

        id == "carcharodontosaurus" || id == "carcharo" || name == "carcharodontosaurus" ->
            R.drawable.img_dossier_carcharo

        id == "gigantoraptor" || id == "giganto" || name == "gigantoraptor" ->
            R.drawable.img_dossier_giganto

        id == "fasolasuchus" || id == "fasola" || name == "fasolasuchus" ->
            R.drawable.img_dossier_fasola

        id == "spinosaurus" || id == "spino" || name == "spinosaurus" ->
            R.drawable.img_dossier_spino

        id == "utahraptor" || id == "raptor" || name == "raptor" || name == "utahraptor" ->
            R.drawable.img_dossier_raptor

        id == "nasutoceratops" || id == "nasuto" || name == "nasutoceratops" ->
            R.drawable.img_dossier_nasuto

        id == "triceratops" || id == "trike" || name == "triceratops" ->
            R.drawable.img_dossier_trike

        id == "stegosaurus" || id == "stego" || name == "stegosaurus" ->
            R.drawable.img_dossier_stego

        id == "giganotosaurus" || id == "giga" || name == "giganotosaurus" ->
            R.drawable.img_dossier_giga

        id == "brontosaurus" || id == "bronto" || name == "brontosaurus" ->
            R.drawable.img_dossier_bronto

        id == "ankylosaurus" || id == "anky" || name == "ankylosaurus" ->
            R.drawable.img_dossier_anky

        id == "allosaurus" || id == "allo" || name == "allosaurus" ->
            R.drawable.img_dossier_allo

        id == "carnotaurus" || id == "carno" || name == "carnotaurus" ->
            R.drawable.img_dossier_carno

        id == "argentavis" || id == "argy" || name == "argentavis" ->
            R.drawable.img_dossier_argy

        id == "pteranodon" || id == "ptero" || name == "pteranodon" ->
            R.drawable.img_dossier_pteranodon

        id == "parasaur" || name == "parasaur" || name == "parasaurolophus" ->
            R.drawable.img_dossier_parasaur

        id == "mammoth" || name == "mammoth" || name == "woolly mammoth" ->
            R.drawable.img_dossier_mammoth

        id == "megalodon" || name == "megalodon" ->
            R.drawable.img_dossier_megalodon

        id == "rock_drake" || id == "rockdrake" || name == "rock drake" ->
            R.drawable.img_dossier_rockdrake

        id == "yutyrannus" || id == "yuty" || name == "yutyrannus" ->
            R.drawable.img_dossier_yuty

        id == "pb_haast_eagle" || name == "haast's eagle" || name == "haast eagle" ->
            R.drawable.img_dossier_haast

        id == "gsc_segnosaurus" || name == "segnosaurus" ->
            R.drawable.img_dossier_segnosaurus

        id == "gsc_sinosauropteryx" || name == "sinosauropteryx" ->
            R.drawable.img_dossier_sinosauropteryx

        else -> null
    }
}

/**
 * Resolves dedicated 1:1 custom Helena Walker field dossier drawables for custom expansion/mod creatures
 * so they never display another mod's creature (e.g. ARKOLOGY or Sunken World).
 */
fun getCustomModDossierDrawable(creature: CreatureEntity): Int? {
    if (creature.isBlankDossier()) return null
    val id = creature.id.lowercase().trim()
    val name = creature.name.lowercase().trim()
    val url = creature.dossierUrl.orEmpty().lowercase().trim()

    return when {
        id == "gsc_segnosaurus" || name == "segnosaurus" || url == "drawable://img_dossier_segnosaurus" ->
            R.drawable.img_dossier_segnosaurus
        id == "gsc_sinosauropteryx" || name == "sinosauropteryx" || url == "drawable://img_dossier_sinosauropteryx" ->
            R.drawable.img_dossier_sinosauropteryx
        id == "pb_haast_eagle" || name == "haast's eagle" || name == "haast eagle" || url == "drawable://img_dossier_haast" ->
            R.drawable.img_dossier_haast
        id == "aquaria_abyssal_leviathan" || name == "abyssal leviathan" || url == "drawable://img_dossier_abyssal_leviathan" ->
            R.drawable.img_dossier_abyssal_leviathan
        id == "aquaria_hydrodrake" || name == "hydrodrake" || url == "drawable://img_dossier_hydrodrake" ->
            R.drawable.img_dossier_hydrodrake
        id == "aquaria_sirenocetus" || name == "sirenocetus" || url == "drawable://img_dossier_sirenocetus" ->
            R.drawable.img_dossier_sirenocetus
        id == "tides_sea_serpent" || name == "tidal sea serpent" || url == "drawable://img_dossier_sea_serpent" ->
            R.drawable.img_dossier_sea_serpent
        id == "moro_supercephalosornis" || id == "mod_moro_supercephalosornis" || name == "supercephalosornis" || name == "super" || url.startsWith("drawable://img_dossier_supercephalosornis") ->
            R.drawable.img_dossier_supercephalosornis_1794895599270
        id == "bw_giant_spino" || name == "giant spino" || name == "giant spinosaurus" ->
            R.drawable.img_bw_giant_spino
        id == "bw_torvosaurus" || name == "torvosaurus" ->
            R.drawable.img_bw_torvosaurus
        id == "bw_shonisaurus" || (name == "shonisaurus" && creature.modId == com.example.data.BirdwatcherSparkyDrakyrosWildArkData.BIRDWATCHER_MOD_ID) ->
            R.drawable.img_bw_shonisaurus
        id == "bw_saurophaganax" || name == "birdwatcher saurophaganax" ->
            R.drawable.img_bw_saurophaganax
        id == "bw_austroraptor" || name == "birdwatcher austroraptor" ->
            R.drawable.img_bw_austroraptor
        id == "bw_maip" || name == "maip" ->
            R.drawable.img_bw_maip
        id == "bw_dilophosaurus" || name == "birdwatcher dilophosaurus" ->
            R.drawable.img_bw_dilophosaurus
        else -> null
    }
}

/**
 * Resolves local bundled high-resolution dossier illustrations from res/drawable,
 * matching exact creatures or morphological families so every single dinosaur
 * has a high-quality Helena Walker field illustration.
 */
fun getDossierSketchDrawable(creature: CreatureEntity): Int? {
    // Strictly return exact 1:1 match only
    return getExactDossierSketchDrawable(creature)
}

@Suppress("unused")
private fun legacyUnusedFamilySketch(creature: CreatureEntity): Int? {
    val id = creature.id.lowercase().trim()
    val name = creature.name.lowercase().trim()

    return when {
        // Pterosaurs, Giant Hybrid Azhdarchids & Aerial Apex Predators
        id.contains("superceph") || name.contains("superceph") ||
        id.contains("quetzal") || name.contains("quetzal") ||
        id.contains("pteranodon") || name.contains("pteranodon") ||
        id.contains("tapejara") || name.contains("tapejara") ||
        id.contains("cryodrakon") || name.contains("cryodrakon") ||
        id.contains("rhyniognatha") || name.contains("rhyniognatha") ||
        id.contains("sinomacrops") || name.contains("sinomacrops") ||
        id.contains("tropeognathus") || name.contains("tropeognathus") ||
        id.contains("dimorphodon") || name.contains("dimorphodon") ->
            R.drawable.img_dossier_pteranodon

        // Tyrannosaurids & Apex Hunters (Rex, Indomitable, Tarbo, Lythronax, S-Rex, Reaper)
        id.contains("rex") || name.contains("rex") ||
        id.contains("indomit") || name.contains("indomit") ||
        id.contains("tarbosaurus") || name.contains("tarbosaurus") ||
        id.contains("lythronax") || name.contains("lythronax") ||
        id.contains("dilong") || name.contains("dilong") ||
        id.contains("shiny") || name.contains("shiny") ||
        id.contains("reaper") || name.contains("reaper") ->
            R.drawable.img_dossier_rex

        // Marine Apex, Whales, Mosasaurs & Colossal Ocean Predators
        id.contains("tylosaur") || name.contains("tylosaur") ||
        id.contains("livyatan") || name.contains("livyatan") ||
        id.contains("megalodon") || name.contains("megalodon") ||
        id.contains("mosasaur") || name.contains("mosasaur") ||
        id.contains("basilosaur") || name.contains("basilosaur") ||
        id.contains("plesiosaur") || name.contains("plesiosaur") ||
        id.contains("dunkleosteus") || name.contains("dunkleosteus") ||
        id.contains("xiphactinus") || name.contains("xiphactinus") ||
        id.contains("helicoprion") || name.contains("helicoprion") ||
        id.contains("deinosuchus") || name.contains("deinosuchus") ||
        id.contains("archelon") || name.contains("archelon") ||
        id.contains("sarco") || name.contains("sarco") ||
        id.contains("kaprosuchus") || name.contains("kaprosuchus") ||
        id.contains("shastasaurus") || name.contains("shastasaurus") ||
        id.contains("hyneria") || name.contains("hyneria") ||
        id.contains("thresher") || name.contains("thresher") ||
        id.contains("slug") || name.contains("slug") ||
        id.contains("axel") || name.contains("axel") ||
        id.contains("baculites") || name.contains("baculites") ->
            R.drawable.img_dossier_megalodon

        // Spinosaurids & Semi-Aquatic Crocodylomorph Hunters
        id.contains("spino") || name.contains("spino") ||
        id.contains("baryonyx") || name.contains("baryonyx") ||
        id.contains("suchomimus") || name.contains("suchomimus") ||
        id.contains("nothosaur") || name.contains("nothosaur") ||
        id.contains("koolasuchus") || name.contains("koolasuchus") ||
        id.contains("fasolasuchus") || name.contains("fasolasuchus") ||
        id.contains("titanoboa") || name.contains("titanoboa") ||
        id.contains("basilisk") || name.contains("basilisk") ->
            R.drawable.img_dossier_spino

        // Dromaeosaurids, Small Pack Hunters & Feathered Raptors
        id.contains("raptor") || name.contains("raptor") ||
        id.contains("deinonychus") || name.contains("deinonychus") ||
        id.contains("troodon") || name.contains("troodon") ||
        id.contains("achero") || name.contains("achero") ||
        id.contains("microraptor") || name.contains("microraptor") ||
        id.contains("sinornithoides") || name.contains("sinornithoides") ||
        id.contains("compy") || name.contains("compy") ||
        id.contains("dilophosaur") || name.contains("dilophosaur") ||
        id.contains("velonasaur") || name.contains("velonasaur") ||
        id.contains("yi_ling") || name.contains("yi ling") ||
        id.contains("glowtail") || name.contains("glowtail") ->
            R.drawable.img_dossier_raptor

        // Allosauroids & Carnivorous Heavyweights
        id.contains("allo") || name.contains("allo") ||
        id.contains("saurophaganax") || name.contains("saurophaganax") ||
        id.contains("neovenator") || name.contains("neovenator") ||
        id.contains("concavenator") || name.contains("concavenator") ||
        id.contains("yangchuano") || name.contains("yangchuano") ||
        id.contains("dracovenator") || name.contains("dracovenator") ->
            R.drawable.img_dossier_allo

        // Abelisaurids & Horned Theropods
        id.contains("carno") || name.contains("carno") ||
        id.contains("ceratosaurus") || name.contains("ceratosaurus") ||
        id.contains("majunga") || name.contains("majunga") ||
        id.contains("postosuchus") || name.contains("postosuchus") ||
        id.contains("genyodectes") || name.contains("genyodectes") ->
            R.drawable.img_dossier_carno

        // Carcharodontosaurids & Colossal Land Carnivores
        id.contains("giga") || name.contains("giga") ||
        id.contains("carcharo") || name.contains("carcharo") ||
        id.contains("acrocantho") || name.contains("acrocantho") ||
        id.contains("mapusaurus") || name.contains("mapusaurus") ->
            R.drawable.img_dossier_giga

        // Feathered Apex & Crested Theropods (Including Enigmasaur)
        id.contains("enigma") || name.contains("enigma") ||
        id.contains("yuty") || name.contains("yuty") ||
        id.contains("cryolophosaurus") || name.contains("cryolophosaurus") ||
        id.contains("gigantoraptor") || name.contains("gigantoraptor") ||
        id.contains("therizino") || name.contains("therizino") ->
            R.drawable.img_dossier_yuty

        // Large Sauropods & Gigantic Herbivores
        id.contains("deinotherium") || name.contains("deinotherium") ||
        id.contains("bronto") || name.contains("bronto") ||
        id.contains("brachio") || name.contains("brachio") ||
        id.contains("diplo") || name.contains("diplo") ||
        id.contains("titanosaur") || name.contains("titanosaur") ||
        id.contains("dreadnoughtus") || name.contains("dreadnoughtus") ||
        id.contains("amargasaurus") || name.contains("amargasaurus") ||
        id.contains("oasisaur") || name.contains("oasisaur") ||
        id.contains("venenosaurus") || name.contains("venenosaurus") ->
            R.drawable.img_dossier_bronto

        // Ceratopsians & Horned Herbivores
        id.contains("trike") || name.contains("trike") ||
        id.contains("triceratops") || name.contains("triceratops") ||
        id.contains("nasuto") || name.contains("nasuto") ||
        id.contains("pachyrhino") || name.contains("pachyrhino") ||
        id.contains("eotri") || name.contains("eotri") ||
        id.contains("zuni") || name.contains("zuni") ||
        id.contains("morellatops") || name.contains("morellatops") ->
            R.drawable.img_dossier_trike

        // Stegosaurs & Plated Dinosaurs
        id.contains("stego") || name.contains("stego") ||
        id.contains("kentrosaurus") || name.contains("kentrosaurus") ||
        id.contains("jiangjuno") || name.contains("jiangjuno") ->
            R.drawable.img_dossier_stego

        // Ankylosaurs, Heavy Armored Beasts & Chitinous Fauna
        id.contains("anky") || name.contains("anky") ||
        id.contains("doedi") || name.contains("doedi") ||
        id.contains("carbonemys") || name.contains("carbonemys") ||
        id.contains("scorpion") || name.contains("scorpion") ||
        id.contains("pulmono") || name.contains("pulmono") ||
        id.contains("arthro") || name.contains("arthro") ||
        id.contains("araneo") || name.contains("araneo") ||
        id.contains("mantis") || name.contains("mantis") ||
        id.contains("karkinos") || name.contains("karkinos") ||
        id.contains("golem") || name.contains("golem") ||
        id.contains("magmasaur") || name.contains("magmasaur") ->
            R.drawable.img_dossier_anky

        // Avian Raptors, Great Birds & Griffins
        id.contains("argy") || name.contains("argy") ||
        id.contains("argentavis") || name.contains("argentavis") ||
        id.contains("griffin") || name.contains("griffin") ||
        id.contains("gryphon") || name.contains("gryphon") ||
        id.contains("pelagornis") || name.contains("pelagornis") ||
        id.contains("terror") || name.contains("terror") ||
        id.contains("snow_owl") || name.contains("snow owl") ||
        id.contains("phoenix") || name.contains("phoenix") ||
        id.contains("vulture") || name.contains("vulture") ||
        id.contains("dodo") || name.contains("dodo") ||
        id.contains("kairuku") || name.contains("kairuku") ||
        id.contains("fjordhawk") || name.contains("fjordhawk") ->
            R.drawable.img_dossier_argy

        // Hadrosaurs, Duckbills & Herbivorous Walkers
        id.contains("parasaur") || name.contains("parasaur") ||
        id.contains("edmonto") || name.contains("edmonto") ||
        id.contains("iguanodon") || name.contains("iguanodon") ||
        id.contains("tsintao") || name.contains("tsintao") ||
        id.contains("angulo") || name.contains("angulo") ||
        id.contains("pachy") || name.contains("pachy") ||
        id.contains("gallimimus") || name.contains("gallimimus") ||
        id.contains("lystro") || name.contains("lystro") ||
        id.contains("moschops") || name.contains("moschops") ||
        id.contains("phiomia") || name.contains("phiomia") ||
        id.contains("chalicotherium") || name.contains("chalicotherium") ||
        id.contains("ovis") || name.contains("ovis") ||
        id.contains("procoptodon") || name.contains("procoptodon") ||
        id.contains("gasbags") || name.contains("gasbags") ->
            R.drawable.img_dossier_parasaur

        // Ancient Mammals, Horses, Canines, Felines & Mega-Fauna
        id.contains("mammoth") || name.contains("mammoth") ||
        id.contains("rhino") || name.contains("rhino") ||
        id.contains("horse") || name.contains("horse") ||
        id.contains("marnii") || name.contains("marnii") ||
        id.contains("equus") || name.contains("equus") ||
        id.contains("qilin") || name.contains("qilin") ||
        id.contains("pegasus") || name.contains("pegasus") ||
        id.contains("saber") || name.contains("saber") ||
        id.contains("direwolf") || name.contains("direwolf") ||
        id.contains("dire_bear") || name.contains("dire bear") ||
        id.contains("thylacoleo") || name.contains("thylacoleo") ||
        id.contains("daeodon") || name.contains("daeodon") ||
        id.contains("hyaenodon") || name.contains("hyaenodon") ||
        id.contains("purlovia") || name.contains("purlovia") ||
        id.contains("paracer") || name.contains("paracer") ||
        id.contains("megatherium") || name.contains("megatherium") ||
        id.contains("andrewsarchus") || name.contains("andrewsarchus") ||
        id.contains("castoroides") || name.contains("castoroides") ||
        id.contains("megaloceros") || name.contains("megaloceros") ||
        id.contains("otter") || name.contains("otter") ||
        id.contains("ferox") || name.contains("ferox") ||
        id.contains("shadowmane") || name.contains("shadowmane") ||
        id.contains("gigantopithecus") || name.contains("gigantopithecus") ||
        id.contains("mesopithecus") || name.contains("mesopithecus") ||
        id.contains("dinopithecus") || name.contains("dinopithecus") ->
            R.drawable.img_dossier_mammoth

        // Wyverns, Mythical Reptiles & Dragons
        id.contains("rock_drake") || name.contains("rock drake") ||
        id.contains("wyvern") || name.contains("wyvern") ||
        id.contains("dragon") || name.contains("dragon") ||
        id.contains("drake") || name.contains("drake") ||
        id.contains("hydrodrake") || name.contains("hydrodrake") ||
        id.contains("serpent") || name.contains("serpent") ||
        id.contains("glaucus") || name.contains("glaucus") ||
        id.contains("umbra") || name.contains("umbra") ||
        id.contains("lumina") || name.contains("lumina") ||
        id.contains("gargantar") || name.contains("gargantar") ||
        id.contains("xeranox") || name.contains("xeranox") ||
        id.contains("khoron") || name.contains("khoron") ||
        id.contains("zuffin") || name.contains("zuffin") ||
        id.contains("silvanor") || name.contains("silvanor") ||
        id.contains("vitryon") || name.contains("vitryon") ||
        id.contains("nanuqo") || name.contains("nanuqo") ||
        id.contains("pyraxus") || name.contains("pyraxus") ||
        id.contains("drathorak") || name.contains("drathorak") ||
        id.contains("managarmr") || name.contains("managarmr") ->
            R.drawable.img_dossier_rockdrake

        else -> R.drawable.img_dino_sketch_default
    }
}

/**
 * Returns an authentic image URL of the dinosaur (from Prehistoric Beasts guides or official Ark Wiki renders)
 * when no Helena Walker handwritten dossier exists for that creature.
 */
fun getWikiCreatureRenderUrl(creature: CreatureEntity): String? {
    if (creature.isBlankDossier()) return null
    // 1. Prehistoric Beasts Steam UGC direct image
    val pbUrl = com.example.data.PrehistoricBeastsImageUrls.getPrehistoricBeastImageUrl(creature)
    if (!pbUrl.isNullOrBlank()) return pbUrl

    // 2. Format official Wiki render image filename: e.g. "Therizinosaurus.png" or "Baryonyx.png"
    val cleanName = creature.name.trim()
    if (cleanName.isNotBlank()) {
        val formattedName = cleanName.replace(" ", "_")
        return "https://ark.wiki.gg/images/$formattedName.png"
    }
    return null
}

/**
 * Returns the official Ark Wiki Helena Walker Dossier URL strictly matching
 * the dinosaur's authentic identity.
 */
fun getOfficialDossierUrl(creature: CreatureEntity): String? {
    if (creature.isBlankDossier()) return null
    val name = creature.name.lowercase().trim()
    val id = creature.id.lowercase().trim()

    val filename = when {
        // Officially Integrated Additions in Base Game
        id == "ceratosaurus" || name == "ceratosaurus" -> "Cerato_Dossier.png"
        id == "deinosuchus" || name == "deinosuchus" -> "Dossier_Deinosuchus.png"
        id == "brachiosaurus" || name == "brachiosaurus" -> "Mod_ARK_Additions_Dossier_Brachiosaurus.png"
        id == "archelon" || name == "archelon" -> "Dossier_Archelon.png"
        id == "xiphactinus" || name == "xiphactinus" -> "Dossier_Xiphactinus.png"
        id == "acrocanthosaurus" || name == "acrocanthosaurus" -> "Dossier_Acrocanthosaurus.png"
        id == "concavenator" || name == "concavenator" -> "Dossier_Concavenator.png"
        id == "cryolophosaurus" || name == "cryolophosaurus" -> "Dossier_Cryolophosaurus.png"
        id == "helicoprion" || name == "helicoprion" -> "Dossier_Helicoprion.png"
        id == "deinotherium" || name == "deinotherium" -> "Dossier_Deinotherium.png"

        // Ark Ascended & Community Releases
        id == "rhyniognatha" || name == "rhyniognatha" -> "Dossier_Rhyniognatha.png"
        id == "fasolasuchus" || name == "fasolasuchus" -> "Dossier_Fasolasuchus.png"
        id == "gigantoraptor" || name == "gigantoraptor" -> "Dossier_Gigantoraptor.png"
        id == "oasisaur" || name == "oasisaur" -> "Dossier_Oasisaur.png"
        id == "shastasaurus" || name == "shastasaurus" -> "Dossier_Shastasaurus.png"
        id == "dreadnoughtus" || name == "dreadnoughtus" -> "Dossier_Dreadnoughtus.png"
        id == "yi_ling" || name == "yi ling" || id == "yiling" -> "Dossier_Yi_Ling.png"
        id == "pyromane" || name == "pyromane" -> "Dossier_Pyromane.png"
        id == "armadoggo" || name == "armadoggo" -> "Dossier_Armadoggo.png"
        id == "cosmo" || name == "cosmo" -> "Dossier_Cosmo.png"
        id == "dreadmare" || name == "dreadmare" -> "Dossier_Dreadmare.png"
        id == "enigmasaurus" || id == "enigmasaur" || name == "enigmasaur" -> "Dossier_Enigmasaur.png"
        id == "bison" || name == "bison" -> "Dossier_Bison.png"
        id == "cerberax" || name == "cerberax" -> "Dossier_Cerberax.png"
        id == "burrowbuck" || name == "burrowbuck" -> "Dossier_Burrowbuck.png"
        id == "drakeling" || name == "drakeling" -> "Dossier_Drakeling.png"

        // Core Apex & Large Carnivores
        id == "rex" || name == "tyrannosaurus rex" || name == "t-rex" || id == "mod_paleo_rex" || name == "paleo tyrannosaurus" || name == "paleo tyrannosaurus rex" -> "Dossier_Rex.png"
        id == "spinosaurus" || id == "spino" || name == "spinosaurus" || name == "spino" -> "Dossier_Spino.png"
        id == "carcharodontosaurus" || name == "carcharodontosaurus" -> "Dossier_Carcharodontosaurus.png"
        id == "giganotosaurus" || id == "giga" || name == "giganotosaurus" -> "Dossier_Giganotosaurus.png"
        id == "therizinosaurus" || id == "therizino" || name == "therizinosaurus" || name == "therizinosaur" -> "Dossier_Therizinosaur.png"
        id == "baryonyx" || name == "baryonyx" -> "Dossier_Baryonyx.png"
        id == "yutyrannus" || id == "yuty" || name == "yutyrannus" -> "Dossier_Yutyrannus.png"
        id == "allosaurus" || id == "allo" || name == "allosaurus" -> "Dossier_Allosaurus.png"
        id == "carnotaurus" || id == "carno" || name == "carnotaurus" -> "Dossier_Carnotaurus.png"
        id == "megalosaurus" || name == "megalosaurus" -> "Dossier_Megalosaurus.png"

        // Herbivores & Large Sauropods
        id == "triceratops" || id == "trike" || name == "triceratops" -> "Dossier_Triceratops.png"
        id == "stegosaurus" || id == "stego" || name == "stegosaurus" -> "Dossier_Stegosaurus.png"
        id == "ankylosaurus" || id == "anky" || name == "ankylosaurus" -> "Dossier_Ankylosaurus.png"
        id == "brontosaurus" || id == "bronto" || name == "brontosaurus" -> "Dossier_Brontosaurus.png"
        id == "diplodocus" || name == "diplodocus" -> "Dossier_Diplodocus.png"
        id == "titanosaur" || name == "titanosaur" || name == "titanosaurus" -> "Dossier_Titanosaur.png"
        id == "paraceratherium" || name == "paraceratherium" || name == "paracer" -> "Dossier_Paraceratherium.png"
        id == "doedicurus" || name == "doedicurus" -> "Dossier_Doedicurus.png"
        id == "mammoth" || name == "mammoth" || name == "woolly mammoth" -> "Dossier_Mammoth.png"
        id == "woolly_rhino" || name == "woolly rhino" || name == "woolly rhinoceros" -> "Dossier_Woolly_Rhino.png"
        id == "megatherium" || name == "megatherium" -> "Dossier_Megatherium.png"
        id == "chalicotherium" || name == "chalicotherium" -> "Dossier_Chalicotherium.png"
        id == "iguanodon" || name == "iguanodon" -> "Dossier_Iguanodon.png"
        id == "parasaur" || name == "parasaur" || name == "parasaurolophus" -> "Dossier_Parasaur.png"
        id == "pachyrhinosaurus" || name == "pachyrhinosaurus" -> "Dossier_Pachyrhinosaurus.png"
        id == "pachy" || id == "pachycephalosaurus" || name == "pachy" || name == "pachycephalosaurus" -> "Dossier_Pachy.png"
        id == "gallimimus" || name == "gallimimus" -> "Dossier_Gallimimus.png"

        // Flyers & Pterosaurs
        id == "argentavis" || id == "argy" || name == "argentavis" -> "Dossier_Argentavis.png"
        id == "pteranodon" || id == "ptero" || name == "pteranodon" -> "Dossier_Pteranodon.png"
        id == "quetzalcoatlus" || id == "quetzal" || name == "quetzal" || name == "quetzalcoatlus" -> "Dossier_Quetzal.png"
        id == "tapejara" || name == "tapejara" -> "Dossier_Tapejara.png"
        id == "pelagornis" || name == "pelagornis" -> "Dossier_Pelagornis.png"
        id == "archaeopteryx" || name == "archaeopteryx" -> "Dossier_Archaeopteryx.png"
        id == "dimorphodon" || name == "dimorphodon" -> "Dossier_Dimorphodon.png"
        id == "microraptor" || name == "microraptor" -> "Dossier_Microraptor.png"
        id == "ichthyornis" || name == "ichthyornis" -> "Dossier_Ichthyornis.png"

        // Aquatic & Ocean Pelagics
        id == "megalodon" || name == "megalodon" -> "Dossier_Megalodon.png"
        id == "mosasaurus" || name == "mosasaurus" -> "Dossier_Mosasaurus.png"
        id == "tusoteuthis" || name == "tusoteuthis" -> "Dossier_Tusoteuthis.png"
        id == "dunkleosteus" || name == "dunkleosteus" -> "Dossier_Dunkleosteus.png"
        id == "plesiosaur" || name == "plesiosaur" || name == "plesiosaurus" -> "Dossier_Plesiosaur.png"
        id == "basilosaurus" || name == "basilosaurus" -> "Dossier_Basilosaurus.png"
        id == "ichthyosaurus" || name == "ichthyosaurus" -> "Dossier_Ichthyosaurus.png"
        id == "manta" || name == "manta" -> "Dossier_Manta.png"
        id == "electrophorus" || name == "electrophorus" -> "Dossier_Electrophorus.png"
        id == "anglerfish" || id == "angler" || name == "anglerfish" || name == "angler" -> "Dossier_Angler.png"
        id == "liopleurodon" || name == "liopleurodon" -> "Dossier_Liopleurodon.png"
        id == "leedsichthys" || name == "leedsichthys" -> "Dossier_Leedsichthys.png"

        // Reptiles & Amphibians
        id == "kaprosuchus" || name == "kaprosuchus" -> "Dossier_Kaprosuchus.png"
        id == "sarcosuchus" || id == "sarco" || name == "sarcosuchus" || name == "sarco" -> "Dossier_Sarco.png"
        id == "titanoboa" || name == "titanoboa" -> "Dossier_Titanoboa.png"
        id == "carbonemys" || name == "carbonemys" -> "Dossier_Carbonemys.png"
        id == "beelzebufo" || name == "beelzebufo" -> "Dossier_Beelzebufo.png"
        id == "diplocaulus" || name == "diplocaulus" -> "Dossier_Diplocaulus.png"
        id == "dimetrodon" || name == "dimetrodon" -> "Dossier_Dimetrodon.png"
        id == "dilophosaur" || id == "dilophosaurus" || name == "dilophosaur" || name == "dilophosaurus" -> "Dossier_Dilophosaur.png"

        // Small Pack & Cave Predators
        id == "utahraptor" || id == "raptor" || name == "raptor" || name == "utahraptor" -> "Dossier_Raptor.png"
        id == "troodon" || name == "troodon" -> "Dossier_Troodon.png"
        id == "compy" || id == "compsognathus" || name == "compy" || name == "compsognathus" -> "Dossier_Compy.png"
        id == "pulmonoscorpius" || name == "pulmonoscorpius" -> "Dossier_Pulmonoscorpius.png"
        id == "araneo" || name == "araneo" || name == "araneomorphus" -> "Dossier_Araneo.png"
        id == "arthropleura" || name == "arthropleura" || name == "arthropluera" -> "Dossier_Arthropluera.png"

        // Mammals & Pack Hunters
        id == "sabertooth" || name == "sabertooth" -> "Dossier_Sabertooth.png"
        id == "direwolf" || name == "direwolf" || name == "dire wolf" -> "Dossier_Direwolf.png"
        id == "dire_bear" || name == "dire bear" || name == "direbear" -> "Dossier_Dire_Bear.png"
        id == "thylacoleo" || name == "thylacoleo" -> "Dossier_Thylacoleo.png"
        id == "daeodon" || name == "daeodon" -> "Dossier_Daeodon.png"
        id == "hyaenodon" || name == "hyaenodon" -> "Dossier_Hyaenodon.png"
        id == "purlovia" || name == "purlovia" -> "Dossier_Purlovia.png"
        id == "equus" || name == "equus" -> "Dossier_Equus.png"
        id == "castoroides" || name == "castoroides" || name == "castoroides (giant beaver)" -> "Dossier_Castoroides.png"
        id == "megaloceros" || name == "megaloceros" -> "Dossier_Megaloceros.png"
        id == "terror_bird" || name == "terror bird" -> "Dossier_Terror_Bird.png"
        id == "ovis" || name == "ovis" -> "Dossier_Ovis.png"
        id == "procoptodon" || name == "procoptodon" -> "Dossier_Procoptodon.png"
        id == "otter" || name == "otter" -> "Dossier_Otter.png"
        id == "kairuku" || name == "kairuku" -> "Dossier_Kairuku.png"
        id == "mesopithecus" || name == "mesopithecus" -> "Dossier_Mesopithecus.png"
        id == "gigantopithecus" || name == "gigantopithecus" -> "Dossier_Gigantopithecus.png"
        id == "dodo" || name == "dodo" -> "Dossier_Dodo.png"
        id == "lystrosaurus" || name == "lystrosaurus" -> "Dossier_Lystrosaurus.png"
        id == "moschops" || name == "moschops" -> "Dossier_Moschops.png"
        id == "phiomia" || name == "phiomia" -> "Dossier_Phiomia.png"
        id == "pegomastax" || name == "pegomastax" -> "Dossier_Pegomastax.png"
        id == "oviraptor" || name == "oviraptor" -> "Dossier_Oviraptor.png"

        // Scorched Earth Creatures
        id == "wyvern" || name == "wyvern" || name == "fire wyvern" || name == "lightning wyvern" || name == "poison wyvern" -> "Dossier_Wyvern.png"
        id == "rock_elemental" || name == "rock elemental" || name == "rock golem" || name == "rock elemental (golem)" -> "Dossier_Rock_Elemental.png"
        id == "jerboa" || name == "jerboa" -> "Dossier_Jerboa.png"
        id == "thorny_dragon" || name == "thorny dragon" -> "Dossier_Thorny_Dragon.png"
        id == "morellatops" || name == "morellatops" -> "Dossier_Morellatops.png"
        id == "mantis" || name == "mantis" -> "Dossier_Mantis.png"
        id == "deathworm" || name == "deathworm" -> "Dossier_Deathworm.png"
        id == "vulture" || name == "vulture" -> "Dossier_Vulture.png"
        id == "phoenix" || name == "phoenix" -> "Dossier_Phoenix.png"
        id == "lymantria" || name == "lymantria" -> "Dossier_Lymantria.png"

        // Aberration Creatures
        id == "rock_drake" || name == "rock drake" -> "Dossier_Rock_Drake.png"
        id == "reaper" || name == "reaper" || name == "reaper king" || name == "reaper queen" -> "Dossier_Reaper.png"
        id == "karkinos" || name == "karkinos" -> "Dossier_Karkinos.png"
        id == "basilisk" || name == "basilisk" -> "Dossier_Basilisk.png"
        id == "ravager" || name == "ravager" -> "Dossier_Ravager.png"
        id == "roll_rat" || name == "roll rat" -> "Dossier_Roll_Rat.png"
        id == "bulbdog" || name == "bulbdog" -> "Dossier_Bulbdog.png"
        id == "featherlight" || name == "featherlight" -> "Dossier_Featherlight.png"
        id == "glowtail" || name == "glowtail" -> "Dossier_Glowtail.png"
        id == "shinehorn" || name == "shinehorn" -> "Dossier_Shinehorn.png"

        // Extinction Creatures
        id == "managarmr" || name == "managarmr" -> "Dossier_Managarmr.png"
        id == "snow_owl" || name == "snow owl" -> "Dossier_Snow_Owl.png"
        id == "velonasaur" || name == "velonasaur" -> "Dossier_Velonasaur.png"
        id == "gacha" || name == "gacha" -> "Dossier_Gacha.png"
        id == "gasbags" || name == "gasbags" -> "Dossier_Gasbags.png"

        // Genesis Part 1 & 2 Creatures
        id == "bloodstalker" || name == "bloodstalker" -> "Bloodstalker.png"
        id == "magmasaur" || name == "magmasaur" -> "Magmasaur.png"
        id == "ferox" || name == "ferox" -> "Ferox.png"
        id == "megachelon" || name == "megachelon" -> "Megachelon.png"
        id == "astrocetus" || name == "astrocetus" -> "Astrocetus.png"
        id == "shadowmane" || name == "shadowmane" -> "Shadowmane_Image.png"
        id == "maewing" || name == "maewing" -> "Maewing.png"

        // Expansion & Community Maps
        id == "griffin" || name == "griffin" -> "Dossier_Griffin.png"
        id == "deinonychus" || name == "deinonychus" -> "Dossier_Deinonychus.png"
        id == "amargasaurus" || name == "amargasaurus" -> "Dossier_Amargasaurus.png"
        id == "andrewsarchus" || name == "andrewsarchus" -> "Dossier_Andrewsarchus.png"
        id == "desmodus" || name == "desmodus" -> "Dossier_Desmodus.png"
        id == "onychonycteris" || id == "onyc" || name == "onychonycteris" || name == "onyc" -> "Dossier_Onyc.png"
        id == "fjordhawk" || name == "fjordhawk" -> "Dossier_Fjordhawk.png"
        id == "sinomacrops" || name == "sinomacrops" -> "Dossier_Sinomacrops.png"
        id == "dinopithecus" || name == "dinopithecus" -> "Dossier_Dinopithecus.png"
        id == "tropeognathus" || name == "tropeognathus" -> "Dossier_Tropeognathus.png"
        else -> null
    } ?: return null

    return "https://ark.wiki.gg/images/$filename"
}
