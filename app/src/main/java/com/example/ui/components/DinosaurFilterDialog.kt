package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.data.ArkMapInfo
import com.example.data.ArkMapRegistry
import com.example.ui.theme.ArkAmber
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkBrown
import com.example.ui.theme.InkFaded
import com.example.ui.theme.JournalLeatherCard
import com.example.ui.theme.JournalLeatherDark
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.ParchmentTan
import com.example.ui.theme.StampCarnivore
import com.example.ui.theme.StampHerbivore
import com.example.ui.theme.StampModded
import com.example.ui.theme.TekCyan

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DinosaurFilterDialog(
    selectedMap: String,
    onSelectMap: (String) -> Unit,
    selectedDiet: String,
    onSelectDiet: (String) -> Unit,
    selectedModOrigin: String,
    onSelectModOrigin: (String) -> Unit,
    favoritesOnly: Boolean,
    onToggleFavoritesOnly: () -> Unit,
    favoriteCount: Int,
    onResetAllFilters: () -> Unit,
    onDismiss: () -> Unit
) {
    val isMapFiltered = selectedMap != "All" && selectedMap.isNotBlank()
    val isDietFiltered = selectedDiet != "All" && selectedDiet.isNotBlank()
    val isModFiltered = selectedModOrigin != "All" && selectedModOrigin.isNotBlank()
    val activeFilterCount = (if (isMapFiltered) 1 else 0) +
            (if (isDietFiltered) 1 else 0) +
            (if (isModFiltered) 1 else 0) +
            (if (favoritesOnly) 1 else 0)

    val officialMaps = remember { ArkMapRegistry.getAllAsaOfficialMaps() }
    val customMaps = remember { ArkMapRegistry.getAllCustomMaps() }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .padding(start = 8.dp, top = 6.dp, end = 8.dp, bottom = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth(0.98f)
                    .fillMaxHeight(0.94f)
                    .testTag("dinosaur_filter_dialog"),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = ParchmentLight),
                border = CardDefaults.outlinedCardBorder().copy(
                    brush = androidx.compose.ui.graphics.SolidColor(ArkAmber.copy(alpha = 0.85f))
                )
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Header Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(JournalLeatherDark)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = null,
                                tint = ArkAmber,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "SURVIVAL DEX FILTERS",
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 13.sp,
                                        color = ArkAmber
                                    )
                                    if (activeFilterCount > 0) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Box(
                                            modifier = Modifier
                                                .background(ArkAmber, RoundedCornerShape(4.dp))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = "$activeFilterCount ACTIVE",
                                                fontFamily = FontFamily.Monospace,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 9.sp,
                                                color = JournalLeatherDark
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = "All ASA Maps • Custom Realms • Diets • Origins",
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = ParchmentTan
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (activeFilterCount > 0) {
                                TextButton(
                                    onClick = onResetAllFilters,
                                    modifier = Modifier.testTag("reset_all_filters_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = null,
                                        tint = ArkAmber,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "RESET ALL",
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = ArkAmber
                                    )
                                }
                            }

                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("close_filter_dialog_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Close Filters",
                                    tint = ParchmentTan
                                )
                            }
                        }
                    }

                    // Scrollable Filter Body
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // SECTION 1: MAP FILTER (ALL ASA OFFICIAL MAPS)
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Explore,
                                        contentDescription = null,
                                        tint = ArkAmber,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "ALL MAPS FOR ASA (${officialMaps.size} OFFICIAL)",
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 11.sp,
                                        color = InkBlack
                                    )
                                }

                                if (selectedMap != "All") {
                                    TextButton(
                                        onClick = { onSelectMap("All") },
                                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                        modifier = Modifier.height(28.dp)
                                    ) {
                                        Text(
                                            text = "SHOW ALL MAPS",
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = InkBrown
                                        )
                                    }
                                }
                            }

                            // All Maps Universal Clear Button
                            FilterChip(
                                selected = selectedMap == "All" || selectedMap.isBlank(),
                                onClick = { onSelectMap("All") },
                                label = {
                                    Text(
                                        text = "All Maps (Show Every Dinosaur)",
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = if (selectedMap == "All" || selectedMap.isBlank()) FontWeight.Bold else FontWeight.Normal,
                                        fontSize = 10.sp
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Public,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp)
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ArkAmber,
                                    selectedLabelColor = JournalLeatherDark,
                                    selectedLeadingIconColor = JournalLeatherDark,
                                    containerColor = ParchmentTan.copy(alpha = 0.5f),
                                    labelColor = InkBlack
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 40.dp)
                                    .testTag("filter_map_all")
                            )

                            // Grid of Official ASA Maps
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                officialMaps.forEach { map ->
                                    val isSelected = selectedMap.equals(map.displayName, ignoreCase = true) ||
                                            selectedMap.equals(map.id, ignoreCase = true) ||
                                            (map.id == "fjordur" && selectedMap.equals("fjordor", ignoreCase = true)) ||
                                            (map.id == "genesis_1" && selectedMap.equals("Genesis Part 1", ignoreCase = true))

                                    val noteText = when (map.id) {
                                        "genesis_2" -> "(When officially added to ASA the ASA map will be added)"
                                        "crystal_isles" -> "(When officially added to ASA the ASA map will be added - For now using ASE)"
                                        "fjordur" -> "(For now use Fjordur Map from ASE)"
                                        "lost_island" -> "(For now use Lost Island Map from ASE)"
                                        else -> null
                                    }

                                    MapFilterCard(
                                        map = map,
                                        isSelected = isSelected,
                                        noteText = noteText,
                                        onClick = {
                                            onSelectMap(if (isSelected) "All" else map.displayName)
                                        }
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = InkBrown.copy(alpha = 0.2f))

                        // SECTION 2: CUSTOM MAPS SELECTION
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Map,
                                    contentDescription = null,
                                    tint = StampModded,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "CUSTOM MAPS SELECTION (${customMaps.size} REALMS)",
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 11.sp,
                                    color = InkBlack
                                )
                            }
                            Text(
                                text = "Filter dinosaurs and spawns native to custom community & modded maps",
                                fontSize = 10.sp,
                                color = InkBrown.copy(alpha = 0.8f)
                            )

                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                customMaps.forEach { map ->
                                    val isSelected = selectedMap.equals(map.displayName, ignoreCase = true) ||
                                            selectedMap.equals(map.id, ignoreCase = true) ||
                                            (map.id == "aquatica" && selectedMap.equals("aquaria", ignoreCase = true)) ||
                                            (map.id == "the_volcano" && selectedMap.equals("volcano", ignoreCase = true))

                                    MapFilterCard(
                                        map = map,
                                        isSelected = isSelected,
                                        noteText = null,
                                        onClick = {
                                            onSelectMap(if (isSelected) "All" else map.displayName)
                                        }
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = InkBrown.copy(alpha = 0.2f))

                        // SECTION 3: DIET & NOURISHMENT FILTERS
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Restaurant,
                                    contentDescription = null,
                                    tint = ArkAmber,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "DIET & FEEDING CLASSIFICATION",
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 11.sp,
                                    color = InkBlack
                                )
                            }

                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(
                                    "All",
                                    "Carnivore",
                                    "Herbivore",
                                    "Omnivore",
                                    "Piscivore",
                                    "Chitinivore",
                                    "Bloodvore",
                                    "Carrion Feeder",
                                    "Mineralvore"
                                ).forEach { diet ->
                                    val isSelected = (selectedDiet == "All" && diet == "All") || selectedDiet.equals(diet, ignoreCase = true)
                                    val chipColor = when {
                                        diet.contains("Carnivore") || diet.contains("Blood") -> StampCarnivore
                                        diet.contains("Herbivore") || diet.contains("Chitin") -> StampHerbivore
                                        diet.contains("Piscivore") -> TekCyan
                                        diet.contains("Omnivore") || diet.contains("Carrion") || diet.contains("Mineral") -> ArkAmber
                                        else -> ArkAmber
                                    }

                                    FilterChip(
                                        selected = isSelected,
                                        onClick = {
                                            onSelectDiet(if (isSelected && diet != "All") "All" else diet)
                                        },
                                        label = {
                                            Text(
                                                text = if (diet == "All") "All Diets" else diet,
                                                fontSize = 10.sp,
                                                fontFamily = FontFamily.Monospace,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = chipColor,
                                            selectedLabelColor = if (chipColor == TekCyan || chipColor == ArkAmber) JournalLeatherDark else Color.White,
                                            containerColor = ParchmentTan.copy(alpha = 0.5f),
                                            labelColor = InkBlack
                                        ),
                                        modifier = Modifier.heightIn(min = 34.dp)
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = InkBrown.copy(alpha = 0.2f))

                        // SECTION 4: MOD ORIGIN & FAVORITES
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Mod Origin
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "ORIGIN FILTER",
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    color = InkBlack
                                )
                                listOf("All", "Official Only", "Modded Only").forEach { origin ->
                                    val isSelected = selectedModOrigin == origin
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = { onSelectModOrigin(if (isSelected) "All" else origin) },
                                        label = {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                if (origin.contains("Modded")) {
                                                    Icon(
                                                        imageVector = Icons.Default.Extension,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(12.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                }
                                                Text(
                                                    text = origin,
                                                    fontSize = 10.sp,
                                                    fontFamily = FontFamily.Monospace,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                                )
                                            }
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = if (origin.contains("Modded")) StampModded else TekCyan,
                                            selectedLabelColor = JournalLeatherDark,
                                            containerColor = ParchmentTan.copy(alpha = 0.5f),
                                            labelColor = InkBlack
                                        ),
                                        modifier = Modifier.fillMaxWidth().heightIn(min = 34.dp)
                                    )
                                }
                            }

                            // Favorites Toggle
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "BOOKMARKS",
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    color = InkBlack
                                )

                                Surface(
                                    onClick = onToggleFavoritesOnly,
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (favoritesOnly) ArkAmber else ParchmentTan.copy(alpha = 0.5f),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, ArkAmber),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 68.dp)
                                        .testTag("filter_favorites_card")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(8.dp),
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = if (favoritesOnly) Icons.Default.Star else Icons.Outlined.StarOutline,
                                                contentDescription = null,
                                                tint = if (favoritesOnly) JournalLeatherDark else ArkAmber,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = if (favoritesOnly) "FAVORITES ONLY" else "ALL DINOSAURS",
                                                fontFamily = FontFamily.Monospace,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 10.sp,
                                                color = if (favoritesOnly) JournalLeatherDark else InkBlack
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "$favoriteCount Favorited",
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 9.sp,
                                            color = if (favoritesOnly) JournalLeatherDark.copy(alpha = 0.8f) else InkFaded
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Bottom Action Bar (safely elevated above phone system navigation)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ParchmentTan.copy(alpha = 0.95f))
                            .border(1.dp, InkBrown.copy(alpha = 0.25f))
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = onResetAllFilters,
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("reset_filters_footer_button")
                        ) {
                            Text(
                                text = "RESET FILTERS",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = InkBrown
                            )
                        }

                        Button(
                            onClick = onDismiss,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ArkAmber,
                                contentColor = JournalLeatherDark
                            ),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier
                                .weight(1.4f)
                                .heightIn(min = 48.dp)
                                .testTag("apply_filters_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Done,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (activeFilterCount > 0) "APPLY FILTERS ($activeFilterCount)" else "DONE",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Black,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MapFilterCard(
    map: ArkMapInfo,
    isSelected: Boolean,
    noteText: String?,
    onClick: () -> Unit
) {
    val borderColor = if (isSelected) ArkAmber else InkBrown.copy(alpha = 0.3f)
    val bgColor = if (isSelected) ArkAmber.copy(alpha = 0.16f) else ParchmentTan.copy(alpha = 0.45f)

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(6.dp),
        color = bgColor,
        border = androidx.compose.foundation.BorderStroke(if (isSelected) 1.5.dp else 1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 42.dp)
            .testTag("filter_map_option_${map.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = map.displayName,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold,
                        fontSize = 11.sp,
                        color = if (isSelected) ArkAmber else InkBlack
                    )
                    if (map.category == com.example.data.ArkMapCategory.MODDED) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .background(StampModded.copy(alpha = 0.15f), RoundedCornerShape(3.dp))
                                .border(0.5.dp, StampModded.copy(alpha = 0.5f), RoundedCornerShape(3.dp))
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = "CUSTOM",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 8.sp,
                                color = StampModded
                            )
                        }
                    } else if (map.id in listOf("lost_colony", "astraeos", "dragontopia") || map.era.contains("DLC", ignoreCase = true) || map.era.contains("Expansion", ignoreCase = true)) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .background(TekCyan.copy(alpha = 0.14f), RoundedCornerShape(3.dp))
                                .border(0.5.dp, TekCyan.copy(alpha = 0.5f), RoundedCornerShape(3.dp))
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = "OFFICIAL DLC",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 8.sp,
                                color = TekCyan
                            )
                        }
                    }
                }

                if (!noteText.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(1.dp))
                    Text(
                        text = noteText,
                        fontFamily = FontFamily.Monospace,
                        fontStyle = FontStyle.Italic,
                        fontSize = 8.5.sp,
                        color = if (isSelected) ArkAmber else InkFaded
                    )
                }
            }

            if (isSelected) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .background(ArkAmber, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Done,
                        contentDescription = "Selected",
                        tint = JournalLeatherDark,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }
    }
}
