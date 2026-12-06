package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CreatureEntity
import com.example.data.CurseForgeModInfo
import com.example.data.CurseForgeModScanner
import com.example.data.CurseForgeScanResult
import com.example.ui.theme.ArkAmber
import com.example.ui.theme.HealthColor
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkBrown
import com.example.ui.theme.InkFaded
import com.example.ui.theme.JournalLeatherCard
import com.example.ui.theme.JournalLeatherDark
import com.example.ui.theme.ParchmentDark
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.ParchmentTan
import com.example.ui.theme.StampCarnivore
import com.example.ui.theme.StampHerbivore
import com.example.ui.theme.StampModded
import com.example.ui.theme.StampOmnivore
import com.example.ui.theme.StampPiscivore
import com.example.ui.theme.TekCyan
import com.example.ui.theme.TorporColor

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CurseForgeScannerTab(
    onImportCreatures: (List<CreatureEntity>) -> Unit
) {
    val context = LocalContext.current
    var idInput by remember { mutableStateOf(CurseForgeModScanner.DEFAULT_PREHISTORIC_BEASTS_IDS) }
    var scanResult by remember {
        mutableStateOf<CurseForgeScanResult?>(
            // Auto-run initial scan for Prehistoric Beasts I-V so user sees authentic dossiers right away
            CurseForgeModScanner.scanCurseForgeModIds(CurseForgeModScanner.DEFAULT_PREHISTORIC_BEASTS_IDS)
        )
    }

    val expandedModMap = remember { mutableStateMapOf<String, Boolean>() }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Beaconapp & CurseForge Discovery Engine Header Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    idInput = "900062, 928793, 928643, 928923"
                    scanResult = CurseForgeModScanner.scanCurseForgeModIds(idInput)
                    Toast.makeText(context, "Loaded Beacon App Top Ascended Packs", Toast.LENGTH_SHORT).show()
                }
                .testTag("beacon_discovery_banner"),
            shape = RoundedCornerShape(8.dp),
            colors = CardDefaults.cardColors(containerColor = JournalLeatherCard),
            border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(TekCyan))
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = TekCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "BEACONAPP & CURSEFORGE DISCOVERY",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Black,
                            fontSize = 12.sp,
                            color = TekCyan
                        )
                    }

                    Box(
                        modifier = Modifier
                            .background(TekCyan.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                            .border(1.dp, TekCyan, RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "ASA & ASE",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = TekCyan
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Extracts real dinosaur species, custom craftable saddles, character blueprints, and GPS spawn maps using Beacon App database intelligence.",
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    color = ParchmentLight
                )

                Spacer(modifier = Modifier.height(3.dp))

                Text(
                    text = "Tap to load: ARK Additions • Paleo ARK • Shiny Dinos • Royal Griffins",
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    color = ArkAmber
                )
            }
        }

        // Quick Preset Filter Chips Bar
        Text(
            text = "Popular Mod Collections (Tap to search / toggle):",
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace,
            color = ParchmentTan
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilterChip(
                selected = idInput == CurseForgeModScanner.DEFAULT_PREHISTORIC_BEASTS_IDS,
                onClick = {
                    idInput = CurseForgeModScanner.DEFAULT_PREHISTORIC_BEASTS_IDS
                    scanResult = CurseForgeModScanner.scanCurseForgeModIds(idInput)
                },
                label = { Text("Prehistoric Beasts I–V", fontSize = 10.sp, fontFamily = FontFamily.Monospace) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = ArkAmber,
                    selectedLabelColor = JournalLeatherDark,
                    containerColor = JournalLeatherCard,
                    labelColor = ParchmentTan
                )
            )

            listOf(
                "Moro's Superceph" to "1421976",
                "ARK Additions (9 Dinos)" to "900062",
                "Deinosuchus" to "900063",
                "Brachiosaurus" to "900064",
                "Ceratosaurus" to "900065",
                "Paleo ARK" to "928793",
                "Shiny! Dinos" to "928643",
                "Gryphons" to "928923",
                "Marnii Horses" to "930882",
                "Moros Tylosaurus" to "937248",
                "Draconis Glaucus" to "934281",
                "Pyroraptor" to "938412",
                "Edmontosaurus" to "941203",
                "Saurophaganax" to "942150"
            ).forEach { (label, id) ->
                val isSelected = idInput.contains(id)
                FilterChip(
                    selected = isSelected,
                    onClick = {
                        idInput = if (idInput.isBlank()) {
                            id
                        } else if (idInput.contains(id)) {
                            idInput.split(",").map { it.trim() }.filter { it != id }.joinToString(", ")
                        } else {
                            "$idInput, $id"
                        }
                        scanResult = CurseForgeModScanner.scanCurseForgeModIds(idInput)
                    },
                    label = { Text("$label ($id)", fontSize = 10.sp, fontFamily = FontFamily.Monospace) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = StampModded,
                        selectedLabelColor = Color.White,
                        containerColor = JournalLeatherCard,
                        labelColor = ParchmentTan
                    )
                )
            }
        }

        // Input Field for Mod IDs, Steam IDs, or Dinosaur Names
        Text(
            text = "Enter CurseForge / Steam IDs or Dinosaur Name:",
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace,
            color = ParchmentTan
        )

        OutlinedTextField(
            value = idInput,
            onValueChange = { idInput = it },
            label = { Text("Mod IDs or Dino Names (e.g. 1421976, Supercephalosornis, Deinosuchus...)", color = ParchmentDark) },
            placeholder = { Text("1421976, 900062, Supercephalosornis, Deinosuchus", color = InkFaded) },
            singleLine = false,
            maxLines = 3,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("curseforge_ids_input"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = ParchmentLight,
                unfocusedTextColor = ParchmentLight,
                focusedBorderColor = ArkAmber,
                unfocusedBorderColor = InkBrown,
                focusedContainerColor = JournalLeatherCard,
                unfocusedContainerColor = JournalLeatherCard
            ),
            trailingIcon = {
                if (idInput.isNotEmpty()) {
                    IconButton(onClick = { idInput = "" }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Clear Input",
                            tint = ParchmentDark,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        )

        // Scan Action Buttons Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    if (idInput.isBlank()) {
                        Toast.makeText(context, "Please enter at least one Mod ID or creature name", Toast.LENGTH_SHORT).show()
                    } else {
                        val result = CurseForgeModScanner.scanCurseForgeModIds(idInput)
                        scanResult = result
                        Toast.makeText(
                            context,
                            "Scanned ${result.foundMods.size} mods (${result.allCreatures.size} species found)",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ArkAmber),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("scan_curseforge_button")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = JournalLeatherDark,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "SEARCH & DISCOVER MOD CONTENT",
                        color = JournalLeatherDark,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp
                    )
                }
            }
        }

        // Scan Results Section
        scanResult?.let { result ->
            if (result.foundMods.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(6.dp),
                    colors = CardDefaults.cardColors(containerColor = JournalLeatherDark),
                    border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(TekCyan.copy(alpha = 0.5f)))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "BEACONAPP DISCOVERY RESULTS",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Black,
                                fontSize = 11.sp,
                                color = TekCyan
                            )
                            Text(
                                text = "${result.foundMods.size} Mods Identified • ${result.allCreatures.size} Total Species",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                color = ParchmentLight
                            )
                        }

                        Button(
                            onClick = {
                                onImportCreatures(result.allCreatures)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = StampModded),
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier.testTag("import_all_curseforge_mods_button")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Download,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "IMPORT ALL",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }

                // List of Scanned Mod Cards
                result.foundMods.forEach { mod ->
                    val isExpanded = expandedModMap[mod.modId] ?: true
                    CurseForgeModCard(
                        mod = mod,
                        isExpanded = isExpanded,
                        onToggleExpand = { expandedModMap[mod.modId] = !isExpanded },
                        onImportMod = {
                            onImportCreatures(mod.creatures)
                        }
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No mods found for query. Try entering IDs like 900062, 928793 or dinosaur names.",
                        color = InkFaded,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CurseForgeModCard(
    mod: CurseForgeModInfo,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onImportMod: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("curseforge_mod_card_${mod.modId}"),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = JournalLeatherCard),
        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(InkBrown.copy(alpha = 0.6f)))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Mod Title & ID Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .background(TekCyan.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                .border(1.dp, TekCyan, RoundedCornerShape(4.dp))
                                .padding(horizontal = 5.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "ID: ${mod.modId}",
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = TekCyan
                            )
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        Box(
                            modifier = Modifier
                                .background(StampModded.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                .border(1.dp, StampModded, RoundedCornerShape(4.dp))
                                .padding(horizontal = 5.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = mod.edition,
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                color = StampModded,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        Text(
                            text = mod.version,
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace,
                            color = ParchmentDark
                        )
                    }

                    Spacer(modifier = Modifier.height(3.dp))

                    Text(
                        text = mod.name,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Black,
                        fontSize = 13.sp,
                        color = ArkAmber
                    )

                    Text(
                        text = "Author: ${mod.author} • ${mod.creatureCount} Dinosaurs",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        color = InkFaded
                    )
                }

                // Import Mod Button
                Button(
                    onClick = onImportMod,
                    colors = ButtonDefaults.buttonColors(containerColor = ArkAmber),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.testTag("import_mod_${mod.modId}_button")
                ) {
                    Text(
                        text = "IMPORT",
                        color = JournalLeatherDark,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = mod.description,
                fontSize = 11.sp,
                color = ParchmentTan
            )

            // Saddles included summary
            if (mod.saddles.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "SADDLES (${mod.saddles.size}): ",
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = ArkAmber
                    )
                    Text(
                        text = mod.saddles.take(4).joinToString(", ") + if (mod.saddles.size > 4) "..." else "",
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        color = ParchmentLight,
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Expand / Collapse Species List Toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
                    .background(JournalLeatherDark.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isExpanded) "HIDE ${mod.creatureCount} SPECIES & SADDLES" else "SHOW ${mod.creatureCount} SPECIES & SADDLES",
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = ParchmentLight
                )

                Icon(
                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = ParchmentLight,
                    modifier = Modifier.size(16.dp)
                )
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    mod.creatures.forEach { creature ->
                        CurseForgeCreaturePreviewRow(creature = creature)
                    }
                }
            }
        }
    }
}

@Composable
fun CurseForgeCreaturePreviewRow(
    creature: CreatureEntity
) {
    val context = LocalContext.current
    val dietColor = when {
        creature.diet.contains("Carnivore", ignoreCase = true) -> StampCarnivore
        creature.diet.contains("Herbivore", ignoreCase = true) -> StampHerbivore
        creature.diet.contains("Piscivore", ignoreCase = true) -> StampPiscivore
        else -> StampOmnivore
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(ParchmentLight, RoundedCornerShape(6.dp))
            .border(1.dp, InkBrown.copy(alpha = 0.3f), RoundedCornerShape(6.dp))
            .padding(8.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = creature.listDisplayName().uppercase(),
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp,
                        color = InkBlack,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = creature.listDisplaySpecies(),
                        fontSize = 10.sp,
                        fontStyle = FontStyle.Italic,
                        color = InkBrown
                    )
                }

                // Diet & Taming Method Chips
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(
                        modifier = Modifier
                            .background(dietColor.copy(alpha = 0.15f), RoundedCornerShape(3.dp))
                            .border(1.dp, dietColor, RoundedCornerShape(3.dp))
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = creature.diet.uppercase(),
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = dietColor
                        )
                    }

                    Box(
                        modifier = Modifier
                            .background(InkBrown.copy(alpha = 0.1f), RoundedCornerShape(3.dp))
                            .border(1.dp, InkBrown.copy(alpha = 0.3f), RoundedCornerShape(3.dp))
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = if (creature.tamingMethod.contains("Passive", ignoreCase = true)) "PASSIVE" else "KNOCKOUT",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = InkBrown
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Stats and Saddle Information
            Text(
                text = "HP: ${creature.baseHealth} • TORPOR: ${creature.baseTorpor} • SADDLE: LVL ${creature.saddleLevel}",
                fontSize = 9.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = InkBrown
            )

            if (creature.saddleCrafting.isNotBlank()) {
                Text(
                    text = "Craft: ${creature.saddleCrafting}",
                    fontSize = 8.sp,
                    fontFamily = FontFamily.Monospace,
                    color = InkFaded,
                    maxLines = 1
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Spawn Command Bar with Quick Copy
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(InkBlack.copy(alpha = 0.06f), RoundedCornerShape(4.dp))
                    .padding(horizontal = 6.dp, vertical = 3.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = creature.spawnCommand.lines().firstOrNull() ?: "",
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace,
                    color = InkBlack,
                    maxLines = 1,
                    modifier = Modifier.weight(1f)
                )

                IconButton(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val clip = ClipData.newPlainText("Spawn Command", creature.spawnCommand)
                        clipboard.setPrimaryClip(clip)
                        Toast.makeText(context, "Copied summon command for ${creature.listDisplayName()}", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.size(20.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy Spawn Command",
                        tint = InkBrown,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }
    }
}
