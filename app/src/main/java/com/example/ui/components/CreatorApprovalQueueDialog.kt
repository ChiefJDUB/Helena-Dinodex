package com.example.ui.components

import android.widget.Toast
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.CommunityPreferences
import com.example.data.DossierSubmissionEntity
import com.example.ui.theme.ArkAmber
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkBrown
import com.example.ui.theme.InkFaded
import com.example.ui.theme.JournalLeatherDark
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.ParchmentTan
import com.example.ui.theme.StampModded
import com.example.ui.theme.StampPassive
import com.example.ui.theme.StampViolent
import com.example.ui.theme.TekCyan
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CreatorApprovalQueueDialog(
    submissions: List<DossierSubmissionEntity>,
    communityPreferences: CommunityPreferences,
    isCreatorUnlocked: Boolean,
    onSetupCreatorPin: (String, String) -> Boolean,
    onUnlockCreator: (String) -> Boolean,
    onLockCreator: () -> Unit,
    onApproveSubmission: (DossierSubmissionEntity) -> Boolean,
    onRejectSubmission: (DossierSubmissionEntity) -> Boolean,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val hasPinConfigured = communityPreferences.creatorPinHash.isNotBlank()
    var pinInput by remember { mutableStateOf("") }
    var creatorNameInput by remember(communityPreferences.creatorDisplayName) {
        mutableStateOf(communityPreferences.creatorDisplayName.ifBlank { "ChiefJDUB" })
    }
    var authError by remember { mutableStateOf<String?>(null) }

    val pendingList = remember(submissions) {
        submissions.filter { it.status == DossierSubmissionEntity.STATUS_PENDING }
    }
    val historyList = remember(submissions) {
        submissions.filter { it.status != DossierSubmissionEntity.STATUS_PENDING }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = ArkAmber,
        unfocusedBorderColor = InkBrown.copy(alpha = 0.45f),
        focusedTextColor = InkBlack,
        unfocusedTextColor = InkBlack,
        focusedLabelColor = InkBrown,
        unfocusedLabelColor = InkFaded,
        cursorColor = ArkAmber,
        focusedContainerColor = ParchmentLight,
        unfocusedContainerColor = ParchmentLight.copy(alpha = 0.7f)
    )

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
                    .heightIn(max = 680.dp)
                    .testTag("creator_approval_queue_dialog"),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = ParchmentLight),
                border = CardDefaults.outlinedCardBorder().copy(
                    brush = androidx.compose.ui.graphics.SolidColor(ArkAmber.copy(alpha = 0.85f))
                )
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                // Header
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
                            imageVector = Icons.Default.AdminPanelSettings,
                            contentDescription = null,
                            tint = ArkAmber,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "APP CREATOR APPROVAL QUEUE",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Black,
                                fontSize = 13.sp,
                                color = ArkAmber
                            )
                            Text(
                                text = "${pendingList.size} Pending Modded Dossier Edit(s) • Creator Gate",
                                fontSize = 11.sp,
                                color = ParchmentTan
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("close_creator_approval_dialog_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close Creator Approvals",
                            tint = ParchmentTan
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Creator Gate Box
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                if (isCreatorUnlocked) CashAppGreen.copy(alpha = 0.1f) else JournalLeatherDark.copy(alpha = 0.06f),
                                RoundedCornerShape(8.dp)
                            )
                            .border(
                                1.dp,
                                if (isCreatorUnlocked) CashAppGreen.copy(alpha = 0.55f) else ArkAmber.copy(alpha = 0.65f),
                                RoundedCornerShape(8.dp)
                            )
                            .padding(12.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = if (isCreatorUnlocked) Icons.Default.LockOpen else Icons.Default.Lock,
                                        contentDescription = null,
                                        tint = if (isCreatorUnlocked) StampPassive else ArkAmber,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Column {
                                        Text(
                                            text = if (isCreatorUnlocked) {
                                                "CREATOR VERIFIED: ${communityPreferences.creatorDisplayName}"
                                            } else if (!hasPinConfigured) {
                                                "SET APP CREATOR APPROVAL PIN"
                                            } else {
                                                "CREATOR LOCK ACTIVE (${communityPreferences.creatorDisplayName})"
                                            },
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 11.sp,
                                            color = InkBlack
                                        )
                                        Text(
                                            text = if (isCreatorUnlocked) {
                                                "You can accept or reject modded dino dossier edits below."
                                            } else {
                                                "Only the App Creator can accept edited dossiers before they change."
                                            },
                                            fontSize = 11.sp,
                                            color = InkBrown
                                        )
                                    }
                                }

                                if (isCreatorUnlocked) {
                                    OutlinedButton(
                                        onClick = {
                                            onLockCreator()
                                            Toast.makeText(context, "Creator Gate Locked", Toast.LENGTH_SHORT).show()
                                        },
                                        shape = RoundedCornerShape(6.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("lock_creator_mode_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Lock,
                                            contentDescription = "Lock Creator Mode",
                                            tint = InkBrown,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "LOCK",
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            color = InkBrown
                                        )
                                    }
                                }
                            }

                            if (!isCreatorUnlocked) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (!hasPinConfigured) {
                                        OutlinedTextField(
                                            value = creatorNameInput,
                                            onValueChange = { creatorNameInput = it },
                                            label = { Text("App Creator Name") },
                                            singleLine = true,
                                            colors = fieldColors,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }

                                    OutlinedTextField(
                                        value = pinInput,
                                        onValueChange = {
                                            pinInput = it
                                            authError = null
                                        },
                                        label = {
                                            Text(if (hasPinConfigured) "Enter Creator PIN" else "Create 4+ Digit PIN")
                                        },
                                        singleLine = true,
                                        visualTransformation = PasswordVisualTransformation(),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                        colors = fieldColors,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("creator_pin_input")
                                    )

                                    Button(
                                        onClick = {
                                            if (!hasPinConfigured) {
                                                if (pinInput.trim().length < 4) {
                                                    authError = "PIN must be at least 4 characters."
                                                } else {
                                                    onSetupCreatorPin(pinInput, creatorNameInput)
                                                    pinInput = ""
                                                    authError = null
                                                    Toast.makeText(context, "App Creator PIN saved & unlocked!", Toast.LENGTH_SHORT).show()
                                                }
                                            } else {
                                                if (onUnlockCreator(pinInput)) {
                                                    pinInput = ""
                                                    authError = null
                                                    Toast.makeText(context, "Creator Mode Unlocked", Toast.LENGTH_SHORT).show()
                                                } else {
                                                    authError = "Incorrect Creator PIN."
                                                }
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = ArkAmber,
                                            contentColor = JournalLeatherDark
                                        ),
                                        shape = RoundedCornerShape(6.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("unlock_creator_mode_button")
                                    ) {
                                        Text(
                                            text = if (hasPinConfigured) "UNLOCK" else "SET PIN",
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 11.sp
                                        )
                                    }
                                }

                                if (authError != null) {
                                    Text(
                                        text = authError!!,
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        color = StampViolent
                                    )
                                }
                            }
                        }
                    }

                    // Submissions List
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (pendingList.isEmpty() && historyList.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(ParchmentTan.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                        .border(1.dp, InkBrown.copy(alpha = 0.25f), RoundedCornerShape(8.dp))
                                        .padding(24.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(
                                            imageVector = Icons.Default.Verified,
                                            contentDescription = null,
                                            tint = InkBrown.copy(alpha = 0.6f),
                                            modifier = Modifier.size(32.dp)
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = "NO PENDING DOSSIER EDITS",
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 12.sp,
                                            color = InkBlack
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Any edited dossier submitted on a modded dino will appear here for your acceptance before changing.",
                                            fontSize = 11.sp,
                                            color = InkBrown
                                        )
                                    }
                                }
                            }
                        } else {
                            if (pendingList.isNotEmpty()) {
                                item {
                                    Text(
                                        text = "AWAITING APP CREATOR ACCEPTANCE (${pendingList.size})",
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 11.sp,
                                        color = InkBrown
                                    )
                                }
                                items(pendingList, key = { it.submissionId }) { submission ->
                                    SubmissionReviewCard(
                                        submission = submission,
                                        isCreatorUnlocked = isCreatorUnlocked,
                                        onApprove = {
                                            if (onApproveSubmission(submission)) {
                                                Toast.makeText(
                                                    context,
                                                    "Accepted & updated ${submission.creatureName} dossier!",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        },
                                        onReject = {
                                            if (onRejectSubmission(submission)) {
                                                Toast.makeText(
                                                    context,
                                                    "Rejected edit for ${submission.creatureName}.",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        }
                                    )
                                }
                            }

                            if (historyList.isNotEmpty()) {
                                item {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    HorizontalDivider(color = InkBrown.copy(alpha = 0.25f))
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "REVIEW HISTORY (${historyList.size})",
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = InkFaded
                                    )
                                }
                                items(historyList, key = { it.submissionId }) { submission ->
                                    SubmissionReviewCard(
                                        submission = submission,
                                        isCreatorUnlocked = isCreatorUnlocked,
                                        onApprove = {},
                                        onReject = {}
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
}

@Composable
private fun SubmissionReviewCard(
    submission: DossierSubmissionEntity,
    isCreatorUnlocked: Boolean,
    onApprove: () -> Unit,
    onReject: () -> Unit
) {
    val context = LocalContext.current
    val dateFormat = remember { SimpleDateFormat("MMM dd, h:mm a", Locale.getDefault()) }
    val submittedDate = dateFormat.format(Date(submission.submittedAtMillis))
    val isPending = submission.status == DossierSubmissionEntity.STATUS_PENDING

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(ParchmentTan.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
            .border(
                1.dp,
                when (submission.status) {
                    DossierSubmissionEntity.STATUS_APPROVED -> StampPassive.copy(alpha = 0.6f)
                    DossierSubmissionEntity.STATUS_REJECTED -> StampViolent.copy(alpha = 0.5f)
                    else -> ArkAmber.copy(alpha = 0.7f)
                },
                RoundedCornerShape(8.dp)
            )
            .padding(12.dp)
            .testTag("submission_card_${submission.submissionId}"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = submission.creatureName.uppercase(),
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp,
                    color = InkBlack
                )
                Text(
                    text = "${submission.modName.ifBlank { "Modded" }} • By ${submission.submittedBy} • $submittedDate",
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    color = InkBrown
                )
            }

            DossierStamp(
                label = submission.status,
                color = when (submission.status) {
                    DossierSubmissionEntity.STATUS_APPROVED -> StampPassive
                    DossierSubmissionEntity.STATUS_REJECTED -> StampViolent
                    else -> StampModded
                },
                angle = -1.0f
            )
        }

        if (submission.submitterNote.isNotBlank()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ParchmentLight.copy(alpha = 0.7f), RoundedCornerShape(4.dp))
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "Edit Note: \"${submission.submitterNote}\"",
                    fontSize = 11.sp,
                    fontStyle = FontStyle.Italic,
                    color = InkBlack
                )
            }
        }

        val previewImg = submission.localImageUri?.takeIf { it.isNotBlank() }
            ?: submission.dossierUrl?.takeIf { it.isNotBlank() && it != com.example.data.CreatureEntity.BLANK_DOSSIER_URL }

        if (previewImg != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .border(1.dp, InkBrown.copy(alpha = 0.4f), RoundedCornerShape(6.dp)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.bg_dossier_parchment),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                SubcomposeAsyncImage(
                    model = ImageRequest.Builder(context).data(previewImg).crossfade(true).build(),
                    contentDescription = "Submitted Dossier Artwork",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(6.dp)
                )
            }
        }

        // Proposed Field Summary
        val summaryParts = buildList {
            if (submission.speciesName.isNotBlank()) add("Species: ${submission.speciesName}")
            if (submission.diet.isNotBlank()) add("Diet: ${submission.diet}")
            if (submission.temperament.isNotBlank()) add("Temperament: ${submission.temperament}")
            if (submission.tamingMethod.isNotBlank()) add("Taming: ${submission.tamingMethod}")
            if (submission.baseHealth > 0) add("HP: ${submission.baseHealth}")
            if (submission.baseTorpor > 0) add("Torpor: ${submission.baseTorpor}")
        }
        if (summaryParts.isNotEmpty()) {
            Text(
                text = summaryParts.joinToString("  •  "),
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp,
                color = InkBlack
            )
        }

        if (submission.wildNotes.isNotBlank()) {
            Text(
                text = "Wild: ${submission.wildNotes.take(180)}",
                fontSize = 11.sp,
                color = InkBrown,
                lineHeight = 14.sp
            )
        }
        if (submission.domesticatedNotes.isNotBlank()) {
            Text(
                text = "Domesticated: ${submission.domesticatedNotes.take(180)}",
                fontSize = 11.sp,
                color = InkBrown,
                lineHeight = 14.sp
            )
        }

        if (isPending) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onReject,
                    enabled = isCreatorUnlocked,
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("reject_submission_button_${submission.submissionId}")
                ) {
                    Text(
                        text = "REJECT",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = if (isCreatorUnlocked) StampViolent else InkFaded
                    )
                }

                Button(
                    onClick = onApprove,
                    enabled = isCreatorUnlocked,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isCreatorUnlocked) CashAppGreen else InkBrown.copy(alpha = 0.2f),
                        contentColor = JournalLeatherDark
                    ),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .weight(1.4f)
                        .heightIn(min = 48.dp)
                        .testTag("accept_submission_button_${submission.submissionId}")
                ) {
                    Icon(
                        imageVector = if (isCreatorUnlocked) Icons.Default.CheckCircle else Icons.Default.Schedule,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isCreatorUnlocked) "ACCEPT & APPLY" else "CREATOR LOCKED",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Black,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}
