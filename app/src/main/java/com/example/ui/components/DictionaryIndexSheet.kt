package com.example.ui.components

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.example.ui.theme.JournalLeatherDark
import com.example.ui.theme.JournalLeatherSurface
import com.example.ui.theme.ParchmentDark
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.ParchmentTan
import com.example.ui.theme.StampCarnivore
import com.example.ui.theme.StampHerbivore
import com.example.ui.theme.StampModded
import com.example.ui.theme.StampOmnivore
import com.example.ui.theme.TekCyan

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DictionaryIndexSheet(
    creatures: List<CreatureEntity>,
    currentIndex: Int,
    onSelectCreatureIndex: (Int) -> Unit,
    onSelectLetter: (Char) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = JournalLeatherSurface,
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.85f)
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
                        imageVector = Icons.Default.MenuBook,
                        contentDescription = null,
                        tint = ArkAmber,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "DICTIONARY INDEX (A-Z)",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp,
                        color = ArkAmber,
                        letterSpacing = 1.sp
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_index_sheet_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close Index",
                        tint = ParchmentTan
                    )
                }
            }

            Text(
                text = "Total Cataloged Species: ${creatures.size} | Tap to jump to dinosaur page",
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                color = InkFaded
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Main Index Content with Thumb Bar on the right
            Row(modifier = Modifier.fillMaxWidth()) {
                // Alphabetical List of Creatures
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("dictionary_index_list"),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    itemsIndexed(creatures) { index, creature ->
                        val isSelected = index == currentIndex
                        val dietColor = when {
                            creature.diet.contains("Carnivore", ignoreCase = true) -> StampCarnivore
                            creature.diet.contains("Herbivore", ignoreCase = true) -> StampHerbivore
                            else -> StampOmnivore
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    if (isSelected) ArkAmber.copy(alpha = 0.2f) else ParchmentLight.copy(alpha = 0.08f),
                                    RoundedCornerShape(6.dp)
                                )
                                .border(
                                    1.dp,
                                    if (isSelected) ArkAmber else InkBrown.copy(alpha = 0.25f),
                                    RoundedCornerShape(6.dp)
                                )
                                .clickable {
                                    onSelectCreatureIndex(index)
                                    onDismiss()
                                }
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = creature.listDisplayName(),
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) ArkAmber else ParchmentLight
                                        )
                                        if (creature.isModded) {
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Icon(
                                                imageVector = Icons.Default.Extension,
                                                contentDescription = "Modded",
                                                tint = StampModded,
                                                modifier = Modifier.size(12.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = creature.listDisplaySpecies(),
                                        fontSize = 11.sp,
                                        fontStyle = FontStyle.Italic,
                                        color = ParchmentDark.copy(alpha = 0.8f)
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    // Diet Tag
                                    Box(
                                        modifier = Modifier
                                            .border(1.dp, dietColor.copy(alpha = 0.7f), RoundedCornerShape(2.dp))
                                            .padding(horizontal = 5.dp, vertical = 1.dp)
                                    ) {
                                        Text(
                                            text = creature.diet.take(4).uppercase(),
                                            fontSize = 9.sp,
                                            fontFamily = FontFamily.Monospace,
                                            color = dietColor,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    // Page Number
                                    Text(
                                        text = "p.${index + 1}",
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) ArkAmber else InkFaded
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Dictionary A-Z Thumb Index Strip
                Column(
                    modifier = Modifier
                        .background(JournalLeatherDark, RoundedCornerShape(4.dp))
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceEvenly
                ) {
                    ('A'..'Z').forEach { letter ->
                        val hasEntry = creatures.any { it.listDisplayName().startsWith(letter, ignoreCase = true) }
                        Text(
                            text = letter.toString(),
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = if (hasEntry) FontWeight.Bold else FontWeight.Normal,
                            color = if (hasEntry) ArkAmber else InkFaded.copy(alpha = 0.4f),
                            modifier = Modifier
                                .clickable(enabled = hasEntry) {
                                    onSelectLetter(letter)
                                }
                                .padding(vertical = 1.dp)
                        )
                    }
                }
            }
        }
    }
}
