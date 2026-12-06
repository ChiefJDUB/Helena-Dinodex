package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.outlined.StarOutline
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CreatureEntity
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
import com.example.ui.theme.StampPassive
import com.example.ui.theme.TekCyan
import com.example.ui.theme.StampPiscivore
import com.example.ui.theme.StampViolent
import com.example.ui.theme.TorporColor

@Composable
fun DinosaurCardGrid(
    creatures: List<CreatureEntity>,
    totalCreaturesCount: Int,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    selectedDiet: String,
    onSelectDiet: (String) -> Unit,
    selectedModOrigin: String,
    onSelectModOrigin: (String) -> Unit,
    selectedMap: String = "All",
    onSelectMap: (String) -> Unit = {},
    favoritesOnly: Boolean,
    onToggleFavoritesOnly: () -> Unit,
    favoriteCount: Int,
    onCreatureClick: (Int) -> Unit,
    onToggleFavorite: (CreatureEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var previewCreature by remember { mutableStateOf<CreatureEntity?>(null) }
    var isSearchExpanded by remember { mutableStateOf(searchQuery.isNotBlank()) }
    val showSearchInput = isSearchExpanded || searchQuery.isNotBlank()

    val currentPreview = previewCreature
    if (currentPreview != null) {
        DossierFullscreenViewerDialog(
            creature = currentPreview,
            onDismissRequest = { previewCreature = null }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(JournalLeatherDark)
    ) {
        // 1. TOP SEARCH BAR CONTAINER (Collapsed into a Search Button by default unless active query)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            if (!showSearchInput) {
                OutlinedButton(
                    onClick = { isSearchExpanded = true },
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ArkAmber.copy(alpha = 0.65f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = JournalLeatherCard,
                        contentColor = ParchmentLight
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("open_grid_search_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search dinosaurs",
                        tint = ArkAmber,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "SEARCH DINOSAURS...",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        letterSpacing = 1.sp,
                        color = ParchmentTan
                    )
                }
            } else {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = {
                        Text(
                            text = "Search dinosaurs by name, species, diet, mod...",
                            color = InkFaded,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.SansSerif
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = ArkAmber,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    trailingIcon = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = { onSearchQueryChange("") },
                                    modifier = Modifier
                                        .size(36.dp)
                                        .testTag("clear_grid_search_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Clear search",
                                        tint = ParchmentDark,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            IconButton(
                                onClick = {
                                    onSearchQueryChange("")
                                    isSearchExpanded = false
                                },
                                modifier = Modifier
                                    .size(36.dp)
                                    .testTag("close_grid_search_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Close search bar",
                                    tint = ArkAmber,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("grid_search_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = ParchmentLight,
                        unfocusedTextColor = ParchmentLight,
                        focusedBorderColor = ArkAmber,
                        unfocusedBorderColor = InkBrown.copy(alpha = 0.6f),
                        focusedContainerColor = JournalLeatherCard,
                        unfocusedContainerColor = JournalLeatherCard
                    )
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 2. QUICK FILTER CHIPS (Favorites, Types, Mod Origin)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // FAVORITES FILTER CHIP
                FilterChip(
                    selected = favoritesOnly,
                    onClick = onToggleFavoritesOnly,
                    label = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (favoritesOnly) Icons.Default.Star else Icons.Outlined.StarOutline,
                                contentDescription = null,
                                tint = if (favoritesOnly) JournalLeatherDark else ArkAmber,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Favorites ($favoriteCount)",
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ArkAmber,
                        selectedLabelColor = JournalLeatherDark,
                        containerColor = JournalLeatherCard,
                        labelColor = ArkAmber
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = favoritesOnly,
                        borderColor = ArkAmber,
                        selectedBorderColor = ArkAmber
                    ),
                    modifier = Modifier
                        .height(30.dp)
                        .testTag("filter_favorites_chip")
                )

                // DIET / TYPE CHIPS (All Ark Diet Types)
                com.example.ui.viewmodel.JournalViewModel.ALL_DIET_FILTERS.forEach { diet ->
                    val isSelected = selectedDiet == diet
                    val chipColor = when {
                        diet.contains("Carnivore") || diet.contains("Blood") -> StampCarnivore
                        diet.contains("Herbivore") || diet.contains("Chitin") -> StampHerbivore
                        diet.contains("Piscivore") -> TekCyan
                        diet.contains("Omnivore") || diet.contains("Carrion") || diet.contains("Mineral") -> ArkAmber
                        else -> ArkAmber
                    }
                    val safeTag = diet.lowercase().replace(" / ", "_").replace(" ", "_")
                    FilterChip(
                        selected = isSelected,
                        onClick = { onSelectDiet(if (isSelected && diet != "All") "All" else diet) },
                        label = {
                            Text(
                                text = if (diet == "All") "All Diets" else diet,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = chipColor,
                            selectedLabelColor = if (chipColor == TekCyan || chipColor == ArkAmber) JournalLeatherDark else Color.White,
                            containerColor = JournalLeatherCard,
                            labelColor = ParchmentTan
                        ),
                        modifier = Modifier
                            .height(30.dp)
                            .testTag("filter_diet_$safeTag")
                    )
                }

                // MOD ORIGIN CHIPS
                listOf("Official Only", "Modded Only").forEach { origin ->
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
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                }
                                Text(
                                    text = origin,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = if (origin.contains("Modded")) StampModded else TekCyan,
                            selectedLabelColor = JournalLeatherDark,
                            containerColor = JournalLeatherCard,
                            labelColor = ParchmentTan
                        ),
                        modifier = Modifier.height(30.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // 3. MAP FILTER CHIPS ROW (All 17+ Ark Maps)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(end = 2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Explore,
                        contentDescription = null,
                        tint = ArkAmber,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "MAP:",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = ArkAmber
                    )
                }

                listOf(
                    "All Maps",
                    "The Island",
                    "Scorched Earth",
                    "The Center",
                    "Aberration",
                    "Extinction",
                    "Genesis Part 1",
                    "Genesis Part 2",
                    "Lost Colony",
                    "Ragnarok",
                    "Valguero",
                    "Astraeos",
                    "Crystal Isles",
                    "Lost Island",
                    "Fjordor",
                    "Thaloria",
                    "The Volcano",
                    "Aquatica"
                ).forEach { mapName ->
                    val isSelected = (selectedMap == "All" && mapName == "All Maps") ||
                            selectedMap.equals(mapName, ignoreCase = true) ||
                            (mapName == "Fjordor" && (selectedMap.equals("fjordur", ignoreCase = true) || selectedMap.equals("fjordor", ignoreCase = true))) ||
                            (mapName == "Aquatica" && (selectedMap.equals("aquaria", ignoreCase = true) || selectedMap.equals("aquatica", ignoreCase = true)))

                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            if (mapName == "All Maps") {
                                onSelectMap("All")
                            } else {
                                onSelectMap(if (isSelected) "All" else mapName)
                            }
                        },
                        label = {
                            Text(
                                text = mapName,
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ArkAmber,
                            selectedLabelColor = Color.White,
                            containerColor = JournalLeatherCard,
                            labelColor = ParchmentTan
                        ),
                        modifier = Modifier
                            .height(26.dp)
                            .testTag("filter_map_${mapName.lowercase().replace(" ", "_")}")
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, start = 2.dp, end = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (favoritesOnly) {
                        "Viewing $favoriteCount Favorited Species"
                    } else {
                        "Showing ${creatures.size} of $totalCreaturesCount Cataloged Dinosaurs"
                    },
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    color = InkFaded
                )

                if (searchQuery.isNotBlank() || selectedDiet != "All" || selectedModOrigin != "All" || favoritesOnly) {
                    Text(
                        text = "Filtered",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        color = ArkAmber,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // 3. LAZY VERTICAL GRID OF DINOSAUR CARDS
        if (creatures.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = if (favoritesOnly) Icons.Default.Star else Icons.Default.Search,
                        contentDescription = null,
                        tint = ArkAmber,
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = if (favoritesOnly) "NO FAVORITE DINOSAURS PINNED" else "NO DINOSAURS MATCH SEARCH",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = ParchmentLight
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (favoritesOnly) {
                            "Tap the bookmark star (★) on any dinosaur card to save it to your favorites."
                        } else {
                            "Try searching for another dinosaur name (e.g. 'Rex', 'Spino', 'Brachio') or clear filters."
                        },
                        fontSize = 11.sp,
                        color = InkFaded,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = {
                            onSearchQueryChange("")
                            onSelectDiet("All")
                            onSelectModOrigin("All")
                            if (favoritesOnly) onToggleFavoritesOnly()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ArkAmber,
                            contentColor = JournalLeatherDark
                        ),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = "RESET ALL FILTERS",
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 165.dp),
                contentPadding = PaddingValues(start = 10.dp, end = 10.dp, bottom = 12.dp, top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("dinosaur_card_grid")
            ) {
                itemsIndexed(creatures, key = { _, item -> item.id }) { index, creature ->
                    DinosaurJournalCard(
                        creature = creature,
                        index = index + 1,
                        onClick = { onCreatureClick(index) },
                        onToggleFavorite = { onToggleFavorite(creature) },
                        onOpenPreview = { previewCreature = it }
                    )
                }
            }
        }
    }
}

@Composable
fun DinosaurJournalCard(
    creature: CreatureEntity,
    index: Int,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onOpenPreview: (CreatureEntity) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val dietColor = when {
        creature.diet.contains("Carnivore", ignoreCase = true) -> StampCarnivore
        creature.diet.contains("Herbivore", ignoreCase = true) -> StampHerbivore
        creature.diet.contains("Piscivore", ignoreCase = true) -> StampPiscivore
        else -> StampOmnivore
    }

    val favoriteColor by animateColorAsState(
        targetValue = if (creature.isFavorite) ArkAmber else InkFaded.copy(alpha = 0.5f),
        label = "fav_color_anim"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("dino_card_${creature.id}"),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = ParchmentLight),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = androidx.compose.ui.graphics.SolidColor(
                if (creature.isFavorite) ArkAmber.copy(alpha = 0.7f) else InkBrown.copy(alpha = 0.40f)
            )
        )
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Weathered parchment texture overlay
            Image(
                painter = painterResource(id = R.drawable.bg_dossier_parchment),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
                alpha = 0.35f
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp)
            ) {
                // Top Card Row: Specimen Stamp & Favorite Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Specimen Number Stamp
                    Box(
                        modifier = Modifier
                            .background(InkBrown.copy(alpha = 0.1f), RoundedCornerShape(3.dp))
                            .border(1.dp, InkBrown.copy(alpha = 0.35f), RoundedCornerShape(3.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "DOSSIER №${String.format("%02d", index)}",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp,
                            color = InkBrown
                        )
                    }

                    // FAVORITE FEATURE TOGGLE BUTTON
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (creature.isFavorite) ArkAmber.copy(alpha = 0.15f) else Color.Transparent)
                            .clickable(onClick = onToggleFavorite)
                            .padding(4.dp)
                            .testTag("card_fav_${creature.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (creature.isFavorite) Icons.Default.Star else Icons.Outlined.StarOutline,
                            contentDescription = if (creature.isFavorite) "Remove from favorites" else "Add to favorites",
                            tint = favoriteColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Dinosaur Field Sketch Illustration Thumbnail Box
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(125.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(ParchmentLight)
                        .border(1.dp, InkBrown.copy(alpha = 0.25f), RoundedCornerShape(6.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    DinosaurDossierIllustration(
                        creature = creature,
                        isThumbnail = true,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Origin badge in corner if Modded
                    if (creature.isModded) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(4.dp)
                                .background(StampModded.copy(alpha = 0.9f), RoundedCornerShape(3.dp))
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Extension,
                                    contentDescription = "Modded",
                                    tint = Color.White,
                                    modifier = Modifier.size(9.dp)
                                )
                                Spacer(modifier = Modifier.width(2.dp))
                                Text(
                                    text = "MOD",
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.Monospace,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    // Quick-Zoom View Button on Bottom End
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(4.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(InkBlack.copy(alpha = 0.70f))
                            .clickable { onOpenPreview(creature) }
                            .padding(horizontal = 5.dp, vertical = 3.dp)
                            .testTag("grid_zoom_button_${creature.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.ZoomIn,
                                contentDescription = "Enlarge Dossier",
                                tint = TekCyan,
                                modifier = Modifier.size(11.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = "ZOOM",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Common Name (leave mod name out before clicking into dossier)
                Text(
                    text = creature.listDisplayName().uppercase(),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    color = InkBlack,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    letterSpacing = 0.3.sp
                )

                val isBlank = creature.isBlankDossier()

                // Latin Scientific Name / Blank Subtitle
                Text(
                    text = if (isBlank) "Blank Dossier • TBD" else creature.listDisplaySpecies(),
                    fontSize = 10.sp,
                    fontStyle = FontStyle.Italic,
                    color = InkBrown,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(6.dp))

                if (isBlank) {
                    // Blank Dossier Ink Stamp Badges Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .rotate(-1.2f)
                                .border(1.dp, InkBrown.copy(alpha = 0.7f), RoundedCornerShape(2.dp))
                                .background(InkBrown.copy(alpha = 0.08f), RoundedCornerShape(2.dp))
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = "BLANK DOSSIER",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = FontFamily.Monospace,
                                color = InkBrown
                            )
                        }

                        Box(
                            modifier = Modifier
                                .rotate(1.0f)
                                .border(1.dp, ArkAmber.copy(alpha = 0.85f), RoundedCornerShape(2.dp))
                                .background(ArkAmber.copy(alpha = 0.12f), RoundedCornerShape(2.dp))
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = "TBD",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = FontFamily.Monospace,
                                color = ArkAmber
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Awaiting Doc / Create Dossier",
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = InkBrown,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                } else {
                    // Ink Stamp Badges Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Diet Stamp
                        Box(
                            modifier = Modifier
                                .rotate(-1.2f)
                                .border(1.dp, dietColor.copy(alpha = 0.8f), RoundedCornerShape(2.dp))
                                .background(dietColor.copy(alpha = 0.08f), RoundedCornerShape(2.dp))
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = creature.diet.take(4).uppercase(),
                                fontSize = 8.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = FontFamily.Monospace,
                                color = dietColor
                            )
                        }

                        // Taming Stamp
                        val isPassive = creature.tamingMethod.contains("Passive", ignoreCase = true)
                        val tamingColor = if (isPassive) StampPassive else StampViolent
                        Box(
                            modifier = Modifier
                                .rotate(1.0f)
                                .border(1.dp, tamingColor.copy(alpha = 0.8f), RoundedCornerShape(2.dp))
                                .background(tamingColor.copy(alpha = 0.08f), RoundedCornerShape(2.dp))
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = if (isPassive) "PASSIVE" else "KNOCKOUT",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = FontFamily.Monospace,
                                color = tamingColor
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Quick Attribute Pills: HP, Torpor & Saddle Lvl
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Favorite,
                                contentDescription = null,
                                tint = HealthColor,
                                modifier = Modifier.size(10.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = "${creature.baseHealth}",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = InkBlack
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = null,
                                tint = TorporColor,
                                modifier = Modifier.size(10.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = "${creature.baseTorpor}",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = InkBlack
                            )
                        }

                        if (creature.saddleLevel > 0) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Build,
                                    contentDescription = null,
                                    tint = ArkAmber,
                                    modifier = Modifier.size(10.dp)
                                )
                                Spacer(modifier = Modifier.width(2.dp))
                                Text(
                                    text = "L${creature.saddleLevel}",
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = ArkAmber
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
