package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import com.example.util.DiscordIntegrationHelper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CreatureEntity
import com.example.ui.theme.ArkAmber
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkBrown
import com.example.ui.theme.InkFaded
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.ParchmentTan
import com.example.ui.theme.StampCarnivore
import com.example.ui.theme.StampModded
import com.example.ui.theme.TekCyan

import androidx.compose.foundation.layout.heightIn
import com.example.ui.theme.JournalLeatherDark

@Composable
fun DossierLoreCard(
    creature: CreatureEntity,
    onUpdateLocalImageUri: ((String?) -> Unit)? = null,
    onOpenCreateDossier: (() -> Unit)? = null,
    tamingLevel: Int? = null,
    tamingRate: Float = 1.0f,
    onLevelChange: ((Int) -> Unit)? = null,
    onRateChange: ((Float) -> Unit)? = null,
    eggHatchRate: Float = 1.0f,
    babyMatureRate: Float = 1.0f,
    onEggHatchRateChange: ((Float) -> Unit)? = null,
    onBabyMatureRateChange: ((Float) -> Unit)? = null,
    onOpenFullCalculator: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isBlank = creature.isBlankDossier()
    var localLevel by remember(creature.id) { mutableStateOf(150) }
    var localRate by remember(creature.id) { mutableStateOf(tamingRate) }
    val effectiveLevel = tamingLevel ?: localLevel
    val effectiveRate = if (onRateChange != null) tamingRate else localRate
    val handleLevelChange: (Int) -> Unit = { next ->
        val clamped = next.coerceIn(1, 300)
        if (onLevelChange != null) {
            onLevelChange(clamped)
        } else {
            localLevel = clamped
        }
    }
    val handleRateChange: (Float) -> Unit = { next ->
        if (onRateChange != null) {
            onRateChange(next)
        } else {
            localRate = next
        }
    }
    val isPrehistoricBeasts = creature.modId in listOf("929532", "930104", "931557", "933454", "935391") ||
            creature.modName.contains("Prehistoric Beasts", ignoreCase = true)

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = ParchmentTan.copy(alpha = 0.65f)
        ),
        shape = RoundedCornerShape(8.dp),
        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(InkBrown.copy(alpha = 0.35f)))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Description,
                        contentDescription = null,
                        tint = ArkAmber,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "HELENA'S FIELD OBSERVATIONS",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = InkBlack
                    )
                }

                if (isPrehistoricBeasts) {
                    Box(
                        modifier = Modifier
                            .background(StampModded.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                            .border(1.dp, StampModded.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "STEAM LEGACY",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp,
                            color = StampModded
                        )
                    }
                }
            }

            // Dedicated Steam Legacy Guide Banner for Prehistoric Beasts
            if (isPrehistoricBeasts) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(InkBrown.copy(alpha = 0.08f), RoundedCornerShape(6.dp))
                        .border(1.dp, ArkAmber.copy(alpha = 0.35f), RoundedCornerShape(6.dp))
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Verified,
                        contentDescription = null,
                        tint = ArkAmber,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(
                            text = "PREHISTORIC BEASTS STEAM LEGACY ARCHIVE",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = InkBrown
                        )
                        Text(
                            text = "Authored by Queen_Crysta • Steam Guide IDs: 2251390401 (ASE) & 3175794207 (ASA)",
                            fontSize = 9.sp,
                            lineHeight = 12.sp,
                            color = InkFaded
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Authentic Dinosaur Field Sketch
            DinosaurSketchCard(
                creature = creature,
                onUpdateLocalImageUri = onUpdateLocalImageUri
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (isBlank) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ParchmentLight.copy(alpha = 0.88f), RoundedCornerShape(6.dp))
                        .border(1.dp, InkBrown.copy(alpha = 0.35f), RoundedCornerShape(6.dp))
                        .padding(12.dp)
                        .testTag("blank_lore_notice")
                ) {
                    Text(
                        text = "BLANK DOSSIER — AWAITING DOCUMENTATION",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = InkBrown
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${creature.listDisplayName()} is currently listed for ${creature.modName} with a blank dossier (Wikipedia reference pending; release & mod stats TBD).",
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        color = InkBlack
                    )
                    if (onOpenCreateDossier != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = onOpenCreateDossier,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ArkAmber,
                                contentColor = JournalLeatherDark
                            ),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("lore_create_dossier_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Create Dossier",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "CREATE DOSSIER FOR ${creature.listDisplayName().uppercase()}",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Black,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            } else {
                // Wild Notes Section
                DossierNoteBlock(
                    title = "WILD HABITAT & BEHAVIOR",
                    text = creature.wildNotes,
                    icon = Icons.Default.Pets,
                    accentColor = StampCarnivore
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Domesticated Notes Section
                DossierNoteBlock(
                    title = "DOMESTICATED UTILITY",
                    text = creature.domesticatedNotes,
                    icon = Icons.Default.Home,
                    accentColor = TekCyan
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Special Traits & Abilities
                if (creature.specialAbilities.isNotBlank()) {
                    DossierNoteBlock(
                        title = "SPECIAL TRAITS & COMBAT ABILITIES",
                        text = creature.specialAbilities,
                        icon = Icons.Default.AutoAwesome,
                        accentColor = ArkAmber
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }

                // Field Taming Strategy & Diet
                if (creature.tamingStrategy.isNotBlank()) {
                    DossierNoteBlock(
                        title = "TAMING PROTOCOL & DIETARY PREFERENCE",
                        text = "${creature.tamingStrategy}\n\n• Preferred Food: ${creature.preferredFood}",
                        icon = Icons.Default.RestaurantMenu,
                        accentColor = InkBrown
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }

                // Inline Taming Calculator (Food Items & Narcotics by Level)
                InlineDossierTamingCalculator(
                    creature = creature,
                    currentLevel = effectiveLevel,
                    tamingRate = effectiveRate,
                    onLevelChange = handleLevelChange,
                    onRateChange = handleRateChange,
                    onOpenFullCalculator = onOpenFullCalculator
                )
                Spacer(modifier = Modifier.height(10.dp))

                // Inline Breeding & Incubation Calculator (Egg Temps & Maturation Times)
                InlineDossierBreedingCalculator(
                    creature = creature,
                    hatchRate = eggHatchRate,
                    matureRate = babyMatureRate,
                    onHatchRateChange = onEggHatchRateChange,
                    onMatureRateChange = onBabyMatureRateChange
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Quick Copy Blueprint Summon Command
            if (creature.spawnCommand.isNotBlank()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val primaryCommand = creature.spawnCommand.lines().firstOrNull() ?: creature.spawnCommand
                    OutlinedButton(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("Summon Command", primaryCommand))
                            Toast.makeText(context, "Copied summon command!", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("copy_summon_button"),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = InkBrown
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Copy Summon BP",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = InkBrown
                        )
                    }

                    val saddleCommand = creature.spawnCommand.lines().find { it.contains("gfi", ignoreCase = true) }
                    if (saddleCommand != null) {
                        OutlinedButton(
                            onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                clipboard.setPrimaryClip(ClipData.newPlainText("Saddle Command", saddleCommand))
                                Toast.makeText(context, "Copied saddle command!", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("copy_saddle_button"),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = InkBrown
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Copy Saddle",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                color = InkBrown
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = {
                        val discordText = DiscordIntegrationHelper.formatDossierForDiscord(creature)
                        DiscordIntegrationHelper.shareToDiscord(context, discordText)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("share_discord_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = androidx.compose.ui.graphics.Color(0xFF5865F2) // Discord Blurple
                    ),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = androidx.compose.ui.graphics.Color.White
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Share Dossier to Discord / Tribe",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = androidx.compose.ui.graphics.Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun DossierNoteBlock(
    title: String,
    text: String,
    icon: ImageVector,
    accentColor: androidx.compose.ui.graphics.Color
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(ParchmentLight.copy(alpha = 0.85f), RoundedCornerShape(6.dp))
            .border(1.dp, accentColor.copy(alpha = 0.3f), RoundedCornerShape(6.dp))
            .padding(10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = title,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                color = accentColor,
                letterSpacing = 0.5.sp
            )
        }
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = text,
            fontSize = 12.sp,
            lineHeight = 17.sp,
            color = InkBlack,
            fontStyle = FontStyle.Normal
        )
    }
}
