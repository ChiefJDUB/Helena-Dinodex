package com.example.ui.components

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CreatureEntity
import com.example.ui.theme.ArkAmber
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkBrown
import com.example.ui.theme.InkFaded
import com.example.ui.theme.JournalLeatherDark
import com.example.ui.theme.JournalLeatherSurface
import com.example.ui.theme.ParchmentDark
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.ParchmentTan
import com.example.ui.theme.StampModded
import com.example.ui.theme.TekCyan
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServerModImportDialog(
    onScanImport: (rawText: String, defaultModName: String) -> Int,
    onLoadPresetPack: (presetName: String) -> Int,
    onImportCreaturesList: ((List<CreatureEntity>) -> Unit)? = null,
    onAddCustomCreature: (CreatureEntity) -> Unit,
    onDualScanImport: ((gameIni: String, gameUserSettingsIni: String, defaultModName: String) -> com.example.data.ServerModParser.DualIniScanResult)? = null,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTab by remember { mutableIntStateOf(0) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = JournalLeatherSurface,
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.9f)
                .padding(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Extension,
                        contentDescription = null,
                        tint = StampModded,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "MOD & SERVER SCANNER",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp,
                        color = ArkAmber,
                        letterSpacing = 1.sp
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_mod_import_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = ParchmentTan
                    )
                }
            }

            Text(
                text = "Search CurseForge mod IDs, scan server Game.ini configs, or load creature packs.",
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                color = InkFaded
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Tab Navigation
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = JournalLeatherDark,
                contentColor = ArkAmber,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = ArkAmber
                    )
                }
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = {
                        Text(
                            text = "CURSEFORGE",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                    }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = {
                        Text(
                            text = "SERVER CONFIG",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                    }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = {
                        Text(
                            text = "PRESETS",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                    }
                )
                Tab(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    text = {
                        Text(
                            text = "CUSTOM DINO",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                    }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            when (selectedTab) {
                0 -> CurseForgeScannerTab(
                    onImportCreatures = { creatures ->
                        if (onImportCreaturesList != null) {
                            onImportCreaturesList(creatures)
                        } else {
                            creatures.forEach { onAddCustomCreature(it) }
                        }
                        Toast.makeText(context, "Imported ${creatures.size} modded species into Journal!", Toast.LENGTH_LONG).show()
                        onDismiss()
                    }
                )
                1 -> ScanServerConfigTab(
                    onScan = { raw, modName ->
                        val count = onScanImport(raw, modName)
                        if (count > 0) {
                            Toast.makeText(context, "Successfully cataloged $count modded dinosaurs!", Toast.LENGTH_LONG).show()
                            onDismiss()
                        } else {
                            Toast.makeText(context, "No creature blueprints or tags identified in text.", Toast.LENGTH_SHORT).show()
                        }
                    },
                    onDualScan = onDualScanImport?.let { dualScanFn ->
                        { gameIni, gusIni, modName ->
                            val result = dualScanFn(gameIni, gusIni, modName)
                            if (result.allCreatures.isNotEmpty()) {
                                Toast.makeText(
                                    context,
                                    "Dual Scan Success! Discovered ${result.allCreatures.size} species from server INI configs.",
                                    Toast.LENGTH_LONG
                                ).show()
                                onDismiss()
                            } else {
                                Toast.makeText(context, "No matching creature blueprints or ActiveMods found.", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                )
                2 -> ModPresetsTab(
                    onLoadPreset = { preset ->
                        val count = onLoadPresetPack(preset)
                        Toast.makeText(context, "Loaded $count creatures from $preset", Toast.LENGTH_LONG).show()
                        onDismiss()
                    }
                )
                3 -> CustomDinoEntryTab(
                    onSave = { creature ->
                        onAddCustomCreature(creature)
                        Toast.makeText(context, "Added ${creature.listDisplayName()} to Journal!", Toast.LENGTH_SHORT).show()
                        onDismiss()
                    }
                )
            }
        }
    }
}

@Composable
fun ScanServerConfigTab(
    onScan: (rawText: String, defaultModName: String) -> Unit,
    onDualScan: ((gameIni: String, gameUserSettingsIni: String, defaultModName: String) -> Unit)? = null
) {
    var gameIniText by remember { mutableStateOf("") }
    var gameUserSettingsIniText by remember { mutableStateOf("") }
    var modName by remember { mutableStateOf("Server Cluster Config") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "Select and paste both Game.ini and GameUserSettings.ini into their separate boxes below to scan for active mods and custom server creature additions simultaneously:",
            fontSize = 11.sp,
            color = ParchmentTan
        )

        // Note about base additions
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(ArkAmber.copy(alpha = 0.12f), RoundedCornerShape(4.dp))
                .border(0.8.dp, ArkAmber.copy(alpha = 0.4f), RoundedCornerShape(4.dp))
                .padding(8.dp)
        ) {
            Text(
                text = "✨ Dual INI Scanner: GameUserSettings.ini discovers ActiveMods= (including Moro's mods, Dragontopia, Aquaria) while Game.ini scans spawn entries, blueprints, and DinoSpawnWeightMultipliers.",
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                color = ArkAmber
            )
        }

        OutlinedTextField(
            value = modName,
            onValueChange = { modName = it },
            label = { Text("Server / Cluster Name", color = ParchmentDark) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = ParchmentLight,
                unfocusedTextColor = ParchmentLight,
                focusedBorderColor = ArkAmber,
                unfocusedBorderColor = InkBrown
            )
        )

        // SEPARATE BOX 1: Game.ini
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = JournalLeatherDark),
            shape = RoundedCornerShape(6.dp),
            border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(ArkAmber.copy(alpha = 0.4f)))
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "📄 BOX 1: Game.ini",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = ArkAmber
                    )
                    Text(
                        text = "Spawn Entries & Blueprints",
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        color = InkFaded
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                OutlinedTextField(
                    value = gameIniText,
                    onValueChange = { gameIniText = it },
                    label = { Text("Game.ini contents", color = ParchmentDark, fontSize = 10.sp) },
                    placeholder = {
                        Text(
                            text = "NPCSpawnEntriesContainer=(...NPCsToSpawnStrings=(\"Nasuto_Character_BP_C\",\"PaleoRex_Character_BP_C\"))\nDinoSpawnWeightMultipliers=(DinoNameTag=\"Nasuto\",SpawnWeightMultiplier=1.0)",
                            color = InkFaded,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    },
                    minLines = 4,
                    maxLines = 8,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("game_ini_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = ParchmentLight,
                        unfocusedTextColor = ParchmentLight,
                        focusedBorderColor = ArkAmber,
                        unfocusedBorderColor = InkBrown
                    )
                )
            }
        }

        // SEPARATE BOX 2: GameUserSettings.ini
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = JournalLeatherDark),
            shape = RoundedCornerShape(6.dp),
            border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(TekCyan.copy(alpha = 0.4f)))
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "📄 BOX 2: GameUserSettings.ini",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = TekCyan
                    )
                    Text(
                        text = "ActiveMods & Settings",
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        color = InkFaded
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                OutlinedTextField(
                    value = gameUserSettingsIniText,
                    onValueChange = { gameUserSettingsIniText = it },
                    label = { Text("GameUserSettings.ini contents", color = ParchmentDark, fontSize = 10.sp) },
                    placeholder = {
                        Text(
                            text = "[ServerSettings]\nActiveMods=929532,930104,1421976,935391\n[Dragontopia]\nAllowBreedDragons=True\n[MorosMods]\nEnableIndomitableSpawn=True",
                            color = InkFaded,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    },
                    minLines = 4,
                    maxLines = 8,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("game_user_settings_ini_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = ParchmentLight,
                        unfocusedTextColor = ParchmentLight,
                        focusedBorderColor = TekCyan,
                        unfocusedBorderColor = InkBrown
                    )
                )
            }
        }

        // Action Buttons: Paste Samples, Clear, Scan Both
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = {
                    modName = "ASA Official Cluster Config"
                    gameIniText = """
                        [/Script/ShooterGame.ShooterGameMode]
                        NPCSpawnEntriesContainer=(NPCSpawnEntriesContainerClassString="DinoSpawnEntriesGrassland_C",NPCSpawnEntries=((AnEntryName="Nasuto",EntryWeight=0.1,NPCsToSpawnStrings=("Nasutoceratops_Character_BP_C")),(AnEntryName="PaleoRex",EntryWeight=0.08,NPCsToSpawnStrings=("Paleo_Rex_Character_BP_C")),(AnEntryName="Superceph",EntryWeight=0.05,NPCsToSpawnStrings=("Supercephalosornis_Character_BP_C"))))
                        DinoSpawnWeightMultipliers=(DinoNameTag="Nasuto",SpawnWeightMultiplier=1.0)
                        DinoSpawnWeightMultipliers=(DinoNameTag="PaleoRex",SpawnWeightMultiplier=0.8)
                    """.trimIndent()

                    gameUserSettingsIniText = """
                        [ServerSettings]
                        ActiveMods=929532,930104,1421976,935391,928793,900062
                        DifficultyOffset=1.0
                        OverrideOfficialDifficulty=5.0
                        [MorosMods]
                        EnableSupercephalosornis=True
                        EnableIndomitableSpawn=True
                        [Dragontopia]
                        AllowBreedDragons=True
                        [Aquaria]
                        SpawnAbyssalLeviathan=True
                    """.trimIndent()
                },
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("paste_sample_dual_ini_button")
            ) {
                Text(
                    text = "PASTE SAMPLE INIs",
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace
                )
            }

            Button(
                onClick = {
                    if (onDualScan != null) {
                        onDualScan(gameIniText, gameUserSettingsIniText, modName)
                    } else {
                        val combined = "$gameIniText\n$gameUserSettingsIniText"
                        onScan(combined, modName)
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = ArkAmber,
                    contentColor = JournalLeatherDark
                ),
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("scan_both_ini_button")
                    .testTag("scan_import_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Terminal,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "SCAN BOTH INIs",
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun ModPresetsTab(
    onLoadPreset: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "Official & Popular ASA Mod Packs with pre-calculated taming & stats:",
            fontSize = 11.sp,
            color = ParchmentTan
        )

        ModPresetCard(
            title = "Ark Additions: The Ascended (Expansion Pack)",
            curseForgeId = "900062",
            author = "Garuga123",
            description = "Includes Acrocanthosaurus, Xiphactinus, and Cryolophosaurus with unique mechanics.",
            onInstall = { onLoadPreset("Ark Additions: The Ascended (Expansion Pack)") }
        )

        ModPresetCard(
            title = "Paleo ARK: Ascended (Apex Overhaul)",
            curseForgeId = "928793",
            author = "Paleo ARK Team",
            description = "Includes Paleo Giganotosaurus with reworked bone-fracture bite, roar buffs, and plumage.",
            onInstall = { onLoadPreset("Paleo ARK: Ascended (Apex Overhaul)") }
        )
    }
}

@Composable
fun ModPresetCard(
    title: String,
    curseForgeId: String,
    author: String,
    description: String,
    onInstall: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(JournalLeatherDark, RoundedCornerShape(6.dp))
            .border(1.dp, ArkAmber.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
            .padding(12.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = ArkAmber
                )
                Text(
                    text = "ID: $curseForgeId",
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    color = TekCyan
                )
            }
            Text(
                text = "Author: $author",
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                color = InkFaded
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = description,
                fontSize = 11.sp,
                color = ParchmentTan
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = onInstall,
                colors = ButtonDefaults.buttonColors(
                    containerColor = TekCyan,
                    contentColor = JournalLeatherDark
                ),
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.Download,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "IMPORT MOD PACK CREATURES",
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun CustomDinoEntryTab(
    onSave: (CreatureEntity) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var species by remember { mutableStateOf("") }
    var diet by remember { mutableStateOf("Carnivore") }
    var tamingMethod by remember { mutableStateOf("Knockout") }
    var preferredFood by remember { mutableStateOf("Exceptional Kibble > Prime Meat") }
    var modName by remember { mutableStateOf("My Server Mod") }
    var baseHealth by remember { mutableStateOf("1100") }
    var baseTorpor by remember { mutableStateOf("1500") }
    var saddleLevel by remember { mutableStateOf("65") }
    var tamingStrategy by remember { mutableStateOf("Build a 3x3 stone doorframe trap and fire Tranq Darts into its head.") }
    var wildNotes by remember { mutableStateOf("Custom modded predator encountered on this server.") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Common Name (e.g., Gorgosaurus)", color = ParchmentDark) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("custom_dino_name_input"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = ParchmentLight,
                unfocusedTextColor = ParchmentLight,
                focusedBorderColor = ArkAmber,
                unfocusedBorderColor = InkBrown
            )
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = species,
                onValueChange = { species = it },
                label = { Text("Species Name", color = ParchmentDark) },
                singleLine = true,
                modifier = Modifier.weight(1f),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = ParchmentLight,
                    unfocusedTextColor = ParchmentLight,
                    focusedBorderColor = ArkAmber,
                    unfocusedBorderColor = InkBrown
                )
            )

            OutlinedTextField(
                value = diet,
                onValueChange = { diet = it },
                label = { Text("Diet (Carnivore/Herbivore)", color = ParchmentDark) },
                singleLine = true,
                modifier = Modifier.weight(1f),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = ParchmentLight,
                    unfocusedTextColor = ParchmentLight,
                    focusedBorderColor = ArkAmber,
                    unfocusedBorderColor = InkBrown
                )
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = modName,
                onValueChange = { modName = it },
                label = { Text("Mod Name", color = ParchmentDark) },
                singleLine = true,
                modifier = Modifier.weight(1f),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = ParchmentLight,
                    unfocusedTextColor = ParchmentLight,
                    focusedBorderColor = ArkAmber,
                    unfocusedBorderColor = InkBrown
                )
            )

            OutlinedTextField(
                value = tamingMethod,
                onValueChange = { tamingMethod = it },
                label = { Text("Taming Method", color = ParchmentDark) },
                singleLine = true,
                modifier = Modifier.weight(1f),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = ParchmentLight,
                    unfocusedTextColor = ParchmentLight,
                    focusedBorderColor = ArkAmber,
                    unfocusedBorderColor = InkBrown
                )
            )
        }

        OutlinedTextField(
            value = preferredFood,
            onValueChange = { preferredFood = it },
            label = { Text("Preferred Food & Kibble", color = ParchmentDark) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = ParchmentLight,
                unfocusedTextColor = ParchmentLight,
                focusedBorderColor = ArkAmber,
                unfocusedBorderColor = InkBrown
            )
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = baseHealth,
                onValueChange = { baseHealth = it },
                label = { Text("Base Health", color = ParchmentDark) },
                singleLine = true,
                modifier = Modifier.weight(1f),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = ParchmentLight,
                    unfocusedTextColor = ParchmentLight,
                    focusedBorderColor = ArkAmber,
                    unfocusedBorderColor = InkBrown
                )
            )

            OutlinedTextField(
                value = baseTorpor,
                onValueChange = { baseTorpor = it },
                label = { Text("Base Torpor", color = ParchmentDark) },
                singleLine = true,
                modifier = Modifier.weight(1f),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = ParchmentLight,
                    unfocusedTextColor = ParchmentLight,
                    focusedBorderColor = ArkAmber,
                    unfocusedBorderColor = InkBrown
                )
            )

            OutlinedTextField(
                value = saddleLevel,
                onValueChange = { saddleLevel = it },
                label = { Text("Saddle Lvl", color = ParchmentDark) },
                singleLine = true,
                modifier = Modifier.weight(1f),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = ParchmentLight,
                    unfocusedTextColor = ParchmentLight,
                    focusedBorderColor = ArkAmber,
                    unfocusedBorderColor = InkBrown
                )
            )
        }

        OutlinedTextField(
            value = tamingStrategy,
            onValueChange = { tamingStrategy = it },
            label = { Text("Taming Strategy & Trap Guide", color = ParchmentDark) },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = ParchmentLight,
                unfocusedTextColor = ParchmentLight,
                focusedBorderColor = ArkAmber,
                unfocusedBorderColor = InkBrown
            )
        )

        OutlinedTextField(
            value = wildNotes,
            onValueChange = { wildNotes = it },
            label = { Text("Field Lore & Wild Behavior", color = ParchmentDark) },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = ParchmentLight,
                unfocusedTextColor = ParchmentLight,
                focusedBorderColor = ArkAmber,
                unfocusedBorderColor = InkBrown
            )
        )

        Spacer(modifier = Modifier.height(6.dp))

        Button(
            onClick = {
                if (name.isNotBlank()) {
                    val hp = baseHealth.toIntOrNull() ?: 1100
                    val torpor = baseTorpor.toIntOrNull() ?: 1500
                    val saddle = saddleLevel.toIntOrNull() ?: 65
                    val cleanCreatureName = CreatureEntity.formatCreatureNameWithoutMod(name, modName, isModded = true)
                    val cleanSpecies = if (species.isNotBlank()) {
                        CreatureEntity.formatSpeciesWithoutMod(species, modName, isModded = true)
                    } else {
                        "$cleanCreatureName sp."
                    }

                    val entity = CreatureEntity(
                        id = "mod_${cleanCreatureName.lowercase().replace(" ", "_")}_${UUID.randomUUID().toString().take(4)}",
                        name = cleanCreatureName,
                        speciesName = cleanSpecies,
                        timePeriod = "Modded Server Specimen",
                        diet = diet,
                        temperament = "Territorial",
                        tamingMethod = tamingMethod,
                        preferredFood = preferredFood,
                        tamingStrategy = tamingStrategy,
                        wildNotes = wildNotes,
                        domesticatedNotes = "Tamed for combat and custom server mod abilities.",
                        baseHealth = hp,
                        baseStamina = 420,
                        baseOxygen = 150,
                        baseFood = 3000,
                        baseWeight = 500,
                        baseMelee = 55,
                        baseTorpor = torpor,
                        torporDepletionRate = "Medium",
                        saddleLevel = saddle,
                        saddleCrafting = "Smithy: 350x Hide, 200x Fiber, 50x Metal Ingot",
                        specialAbilities = "• Custom mod creature abilities.\n• Server verified entry.",
                        harvestingRatings = "Raw Meat: 4/5 ★★★★☆ | Prime Meat: 4/5 ★★★★☆ | Hide: 4/5 ★★★★☆",
                        spawnCommand = "cheat summon ${name.replace(" ", "")}_Character_BP_C",
                        isModded = true,
                        modName = modName,
                        modId = "custom_mod",
                        pageNumber = 150,
                        iconKey = "custom"
                    )
                    onSave(entity)
                }
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = ArkAmber,
                contentColor = JournalLeatherDark
            ),
            shape = RoundedCornerShape(4.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("save_custom_dino_button")
        ) {
            Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "ADD TO FIELD JOURNAL",
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
