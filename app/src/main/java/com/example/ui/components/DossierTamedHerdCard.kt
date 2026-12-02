package com.example.ui.components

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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.TamedSpecimenEntity
import com.example.ui.theme.ArkAmber
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkBrown
import com.example.ui.theme.InkFaded
import com.example.ui.theme.JournalLeatherDark
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.ParchmentTan
import com.example.ui.theme.StampViolent
import com.example.ui.theme.TekCyan

@Composable
fun DossierTamedHerdCard(
    creatureName: String,
    creatureId: String,
    specimens: List<TamedSpecimenEntity>,
    onAddSpecimen: (String, Int, String, String, String) -> Unit,
    onDeleteSpecimen: (TamedSpecimenEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddDialog by remember { mutableStateOf(false) }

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
            // Header with Add Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Pets,
                        contentDescription = null,
                        tint = ArkAmber,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "MY TAMED HERD (${specimens.size})",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = InkBlack
                    )
                }

                Button(
                    onClick = { showAddDialog = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ArkAmber,
                        contentColor = JournalLeatherDark
                    ),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.testTag("add_tamed_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Log Tame",
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "LOG TAME",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (specimens.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ParchmentLight.copy(alpha = 0.7f), RoundedCornerShape(6.dp))
                        .border(1.dp, InkBrown.copy(alpha = 0.2f), RoundedCornerShape(6.dp))
                        .padding(14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No tamed $creatureName recorded in your survivor log.\nTap 'Log Tame' to record your captured specimens, levels, and breeding stats.",
                        fontSize = 12.sp,
                        color = InkBrown,
                        fontFamily = FontFamily.SansSerif,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    specimens.forEach { specimen ->
                        TamedSpecimenItem(
                            specimen = specimen,
                            onDelete = { onDeleteSpecimen(specimen) }
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddTamedSpecimenDialog(
            creatureName = creatureName,
            onDismiss = { showAddDialog = false },
            onConfirm = { nickname, level, gender, stats, notes ->
                onAddSpecimen(nickname, level, gender, stats, notes)
                showAddDialog = false
            }
        )
    }
}

@Composable
fun TamedSpecimenItem(
    specimen: TamedSpecimenEntity,
    onDelete: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(ParchmentLight.copy(alpha = 0.9f), RoundedCornerShape(6.dp))
            .border(1.dp, ArkAmber.copy(alpha = 0.3f), RoundedCornerShape(6.dp))
            .padding(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = specimen.nickname,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkBlack
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "LVL ${specimen.level}",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Black,
                        color = ArkAmber
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "[${specimen.gender}]",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        color = InkFaded
                    )
                }

                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "Stats: ${specimen.baseStatSummary}",
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    color = InkBrown
                )

                if (specimen.notes.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Note: ${specimen.notes}",
                        fontSize = 11.sp,
                        color = InkBlack
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.CalendarToday,
                        contentDescription = null,
                        tint = InkFaded,
                        modifier = Modifier.size(10.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Tamed: ${specimen.tamedDate}",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        color = InkFaded
                    )
                }
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete specimen",
                    tint = StampViolent.copy(alpha = 0.7f),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
fun AddTamedSpecimenDialog(
    creatureName: String,
    onDismiss: () -> Unit,
    onConfirm: (String, Int, String, String, String) -> Unit
) {
    var nickname by remember { mutableStateOf("") }
    var levelText by remember { mutableStateOf("150") }
    var gender by remember { mutableStateOf("Female") }
    var statsText by remember { mutableStateOf("HP: 14k, Stam: 2.2k, Melee: 480%") }
    var notesText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "LOG TAMED $creatureName".uppercase(),
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = nickname,
                    onValueChange = { nickname = it },
                    label = { Text("Specimen Nickname / Code") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tamed_nickname_input")
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = levelText,
                        onValueChange = { levelText = it },
                        label = { Text("Level") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tamed_level_input")
                    )

                    OutlinedTextField(
                        value = gender,
                        onValueChange = { gender = it },
                        label = { Text("Gender") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = statsText,
                    onValueChange = { statsText = it },
                    label = { Text("Notable Stats / Mutations") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = notesText,
                    onValueChange = { notesText = it },
                    label = { Text("Survivor Notes (e.g., Boss Breeder)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val lvl = levelText.toIntOrNull() ?: 150
                    onConfirm(nickname, lvl, gender, statsText, notesText)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = ArkAmber,
                    contentColor = JournalLeatherDark
                ),
                modifier = Modifier.testTag("confirm_log_tame_button")
            ) {
                Text("SAVE TO HERD")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCEL")
            }
        }
    )
}
