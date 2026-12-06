package com.example.ui.components

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.CreatureEntity
import com.example.data.DossierSubmissionEntity
import com.example.ui.theme.ArkAmber
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkBrown
import com.example.ui.theme.InkFaded
import com.example.ui.theme.JournalLeatherDark
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.ParchmentTan
import com.example.ui.theme.StampModded
import com.example.ui.theme.TekCyan

@Composable
fun CreateOrEditDossierDialog(
    creature: CreatureEntity,
    initialTab: Int = 0,
    onSave: ((CreatureEntity) -> Unit)? = null,
    onSubmitForApproval: ((DossierSubmissionEntity) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val isCreatingFromBlank = creature.isBlankDossier()
    val requiresCreatorApproval = creature.isModded && onSubmitForApproval != null

    var selectedTab by remember(creature.id) {
        mutableIntStateOf(
            if (creature.iconKey == "creator_verified_dossier" || initialTab == 1) 1 else 0
        )
    }

    var selectedLocalImageUri by remember(creature.id) {
        mutableStateOf(creature.localImageUri)
    }
    var creatorHandle by remember(creature.id) {
        mutableStateOf(creature.modName.ifBlank { "Mod Author / Studio" })
    }
    var creatorVersionTag by remember(creature.id) {
        mutableStateOf("v1.0.0 Official Release")
    }
    var isCreatorVerified by remember(creature.id) {
        mutableStateOf(creature.iconKey == "creator_verified_dossier" || initialTab == 1)
    }
    var submitterNote by remember(creature.id) {
        mutableStateOf("")
    }

    var speciesName by remember(creature.id) { mutableStateOf(creature.speciesName) }
    var timePeriod by remember(creature.id) {
        mutableStateOf(if (creature.timePeriod == "TBD") "" else creature.timePeriod)
    }
    var diet by remember(creature.id) {
        mutableStateOf(if (creature.diet == "TBD" || creature.diet.isBlank()) "Carnivore" else creature.diet)
    }
    var temperament by remember(creature.id) {
        mutableStateOf(if (creature.temperament == "TBD") "" else creature.temperament)
    }
    var tamingMethod by remember(creature.id) {
        mutableStateOf(if (creature.tamingMethod == "TBD" || creature.tamingMethod.isBlank()) "Knockout" else creature.tamingMethod)
    }
    var preferredFood by remember(creature.id) { mutableStateOf(creature.preferredFood) }
    var baseHealthText by remember(creature.id) {
        mutableStateOf(if (creature.baseHealth > 0) creature.baseHealth.toString() else "")
    }
    var baseStaminaText by remember(creature.id) {
        mutableStateOf(if (creature.baseStamina > 0) creature.baseStamina.toString() else "")
    }
    var baseWeightText by remember(creature.id) {
        mutableStateOf(if (creature.baseWeight > 0) creature.baseWeight.toString() else "")
    }
    var baseMeleeText by remember(creature.id) {
        mutableStateOf(if (creature.baseMelee > 0) creature.baseMelee.toString() else "")
    }
    var baseTorporText by remember(creature.id) {
        mutableStateOf(if (creature.baseTorpor > 0) creature.baseTorpor.toString() else "")
    }
    var saddleLevelText by remember(creature.id) {
        mutableStateOf(if (creature.saddleLevel > 0) creature.saddleLevel.toString() else "")
    }
    var wildNotes by remember(creature.id) { mutableStateOf(creature.wildNotes) }
    var domesticatedNotes by remember(creature.id) { mutableStateOf(creature.domesticatedNotes) }
    var tamingStrategy by remember(creature.id) { mutableStateOf(creature.tamingStrategy) }
    var specialAbilities by remember(creature.id) { mutableStateOf(creature.specialAbilities) }
    var spawnCommand by remember(creature.id) { mutableStateOf(creature.spawnCommand) }
    var dossierUrlInput by remember(creature.id) {
        mutableStateOf(
            if (creature.dossierUrl == CreatureEntity.BLANK_DOSSIER_URL) "" else creature.dossierUrl.orEmpty()
        )
    }

    // Android Photo Picker Launcher (compliant with Google Play Creator Policy - zero storage permissions)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                selectedLocalImageUri = uri.toString()
                Toast.makeText(context, "Creator dossier artwork loaded!", Toast.LENGTH_SHORT).show()
            }
        }
    )

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = ArkAmber,
        unfocusedBorderColor = InkBrown.copy(alpha = 0.45f),
        focusedTextColor = InkBlack,
        unfocusedTextColor = InkBlack,
        focusedLabelColor = InkBrown,
        unfocusedLabelColor = InkFaded,
        cursorColor = ArkAmber,
        focusedContainerColor = ParchmentLight.copy(alpha = 0.7f),
        unfocusedContainerColor = ParchmentLight.copy(alpha = 0.55f)
    )

    val performSaveOrSubmit: () -> Unit = {
        val trimmedSpecies = speciesName.trim()
        val trimmedWild = wildNotes.trim()
        val trimmedDomesticated = domesticatedNotes.trim()
        val trimmedStrategy = tamingStrategy.trim()
        val trimmedAbilities = specialAbilities.trim()
        val trimmedSpawn = spawnCommand.trim()
        val trimmedFood = preferredFood.trim()
        val trimmedUrl = dossierUrlInput.trim()
        val trimmedCreator = creatorHandle.trim()

        val parsedHealth = baseHealthText.toIntOrNull() ?: 0
        val parsedStamina = baseStaminaText.toIntOrNull() ?: 0
        val parsedWeight = baseWeightText.toIntOrNull() ?: 0
        val parsedMelee = baseMeleeText.toIntOrNull() ?: 0
        val parsedTorpor = baseTorporText.toIntOrNull() ?: 0
        val parsedSaddle = saddleLevelText.toIntOrNull() ?: 0

        val hasPopulatedDetails = trimmedSpecies.isNotBlank() ||
            trimmedWild.isNotBlank() ||
            trimmedDomesticated.isNotBlank() ||
            trimmedStrategy.isNotBlank() ||
            trimmedAbilities.isNotBlank() ||
            trimmedSpawn.isNotBlank() ||
            trimmedFood.isNotBlank() ||
            parsedHealth > 0 ||
            parsedTorpor > 0 ||
            (trimmedUrl.isNotBlank() && trimmedUrl != CreatureEntity.BLANK_DOSSIER_URL) ||
            !selectedLocalImageUri.isNullOrBlank()

        val resolvedUrl = when {
            trimmedUrl.isNotBlank() -> trimmedUrl
            !selectedLocalImageUri.isNullOrBlank() -> ""
            hasPopulatedDetails -> ""
            else -> CreatureEntity.BLANK_DOSSIER_URL
        }

        val resolvedIconKey = when {
            isCreatorVerified || selectedTab == 1 -> "creator_verified_dossier"
            hasPopulatedDetails && creature.iconKey == "blank_dossier" -> "custom_dossier"
            else -> creature.iconKey
        }

        if (requiresCreatorApproval) {
            val submission = DossierSubmissionEntity(
                creatureId = creature.id,
                creatureName = creature.name,
                modName = creature.modName,
                modId = creature.modId,
                submissionType = if (selectedTab == 1) {
                    DossierSubmissionEntity.TYPE_CREATOR_SUBMISSION
                } else {
                    DossierSubmissionEntity.TYPE_SURVIVOR_STUDY
                },
                submittedBy = if (selectedTab == 1 && trimmedCreator.isNotBlank()) {
                    trimmedCreator
                } else {
                    "Community Survivor"
                },
                submitterNote = submitterNote.trim(),
                creatorVersionTag = if (selectedTab == 1) creatorVersionTag.trim() else "",
                markCreatorVerified = isCreatorVerified || selectedTab == 1,
                speciesName = trimmedSpecies,
                timePeriod = timePeriod.trim().ifBlank { if (hasPopulatedDetails) "Prehistoric" else "TBD" },
                diet = diet.trim().ifBlank { if (hasPopulatedDetails) "Carnivore" else "TBD" },
                temperament = temperament.trim().ifBlank { if (hasPopulatedDetails) "Territorial" else "TBD" },
                tamingMethod = tamingMethod.trim().ifBlank { if (hasPopulatedDetails) "Knockout" else "TBD" },
                preferredFood = trimmedFood,
                baseHealth = parsedHealth,
                baseStamina = parsedStamina,
                baseWeight = parsedWeight,
                baseMelee = parsedMelee,
                baseTorpor = parsedTorpor,
                saddleLevel = parsedSaddle,
                wildNotes = trimmedWild,
                domesticatedNotes = trimmedDomesticated,
                tamingStrategy = trimmedStrategy,
                specialAbilities = trimmedAbilities,
                spawnCommand = trimmedSpawn,
                localImageUri = selectedLocalImageUri,
                dossierUrl = resolvedUrl,
                status = DossierSubmissionEntity.STATUS_PENDING
            )
            onSubmitForApproval?.invoke(submission)
        } else {
            val updated = creature.copy(
                speciesName = trimmedSpecies,
                timePeriod = timePeriod.trim().ifBlank { if (hasPopulatedDetails) "Prehistoric" else "TBD" },
                diet = diet.trim().ifBlank { if (hasPopulatedDetails) "Carnivore" else "TBD" },
                temperament = temperament.trim().ifBlank { if (hasPopulatedDetails) "Territorial" else "TBD" },
                tamingMethod = tamingMethod.trim().ifBlank { if (hasPopulatedDetails) "Knockout" else "TBD" },
                preferredFood = trimmedFood,
                baseHealth = parsedHealth,
                baseStamina = parsedStamina,
                baseWeight = parsedWeight,
                baseMelee = parsedMelee,
                baseTorpor = parsedTorpor,
                saddleLevel = parsedSaddle,
                wildNotes = trimmedWild,
                domesticatedNotes = trimmedDomesticated,
                tamingStrategy = trimmedStrategy,
                specialAbilities = trimmedAbilities,
                spawnCommand = trimmedSpawn,
                localImageUri = selectedLocalImageUri,
                dossierUrl = resolvedUrl,
                iconKey = resolvedIconKey,
                modName = if (trimmedCreator.isNotBlank()) trimmedCreator else creature.modName
            )
            onSave?.invoke(updated)
        }
    }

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
                    .testTag("create_or_edit_dossier_dialog"),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = ParchmentLight),
                border = CardDefaults.outlinedCardBorder().copy(
                    brush = androidx.compose.ui.graphics.SolidColor(ArkAmber.copy(alpha = 0.8f))
                )
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Header Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(JournalLeatherDark)
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = if (selectedTab == 1) Icons.Default.CloudUpload else Icons.Default.Edit,
                            contentDescription = null,
                            tint = ArkAmber,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = if (selectedTab == 1) "OFFICIAL CREATOR SUBMISSION" else if (isCreatingFromBlank) "CREATE DOSSIER" else "EDIT DOSSIER",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Black,
                                fontSize = 13.sp,
                                color = ArkAmber
                            )
                            Text(
                                text = "${creature.listDisplayName()} • ${creature.modName.ifBlank { "Ark Core" }}",
                                fontSize = 11.sp,
                                color = ParchmentTan
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("close_create_dossier_dialog_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close Dossier Editor",
                            tint = ParchmentTan
                        )
                    }
                }

                // Workflow Mode Tabs
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = ParchmentTan.copy(alpha = 0.9f),
                    contentColor = InkBlack,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = ArkAmber,
                            height = 3.dp
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp),
                                    tint = if (selectedTab == 0) InkBlack else InkBrown
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "SURVIVOR STUDY",
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = if (selectedTab == 0) FontWeight.Black else FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = if (selectedTab == 0) InkBlack else InkBrown
                                )
                            }
                        },
                        modifier = Modifier.testTag("tab_survivor_study")
                    )

                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.CloudUpload,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp),
                                    tint = if (selectedTab == 1) ArkAmber else InkBrown
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "CREATOR SUBMISSION",
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = if (selectedTab == 1) FontWeight.Black else FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = if (selectedTab == 1) InkBlack else InkBrown
                                )
                            }
                        },
                        modifier = Modifier.testTag("tab_creator_submission")
                    )
                }

                // Scrollable Form Body
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // LIVE STUDIO PREVIEW: Layered on top of Ark Blank Dossier Parchment
                    Text(
                        text = "ARK STUDIO PREVIEW: LAYERED ON BLANK PARCHMENT",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Black,
                        fontSize = 11.sp,
                        color = InkBrown
                    )

                    ArkDossierParchmentStudioPreview(
                        creature = creature,
                        speciesName = speciesName,
                        selectedImageUri = selectedLocalImageUri,
                        dossierUrl = dossierUrlInput,
                        isCreatorVerified = isCreatorVerified,
                        creatorHandle = creatorHandle,
                        onSelectPhoto = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        onClearPhoto = {
                            selectedLocalImageUri = null
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                    )

                    if (requiresCreatorApproval) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(ArkAmber.copy(alpha = 0.14f), RoundedCornerShape(8.dp))
                                .border(1.dp, ArkAmber.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                                .padding(10.dp)
                                .testTag("creator_approval_notice_banner")
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Schedule,
                                        contentDescription = null,
                                        tint = InkBlack,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "APP CREATOR APPROVAL REQUIRED",
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 11.sp,
                                        color = InkBlack
                                    )
                                }
                                Text(
                                    text = "Edits to any modded dinosaur dossier are sent to the App Creator's approval queue and will not change the live Dex entry until accepted.",
                                    fontSize = 11.sp,
                                    color = InkBrown,
                                    lineHeight = 15.sp
                                )
                                OutlinedTextField(
                                    value = submitterNote,
                                    onValueChange = { submitterNote = it },
                                    label = { Text("Edit Summary / Notes for App Creator") },
                                    placeholder = { Text("Describe what you updated or corrected...") },
                                    minLines = 1,
                                    maxLines = 3,
                                    colors = fieldColors,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("submitter_note_input")
                                )
                            }
                        }
                    }

                    if (selectedTab == 1) {
                        // CREATOR SUBMISSION PORTAL
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(JournalLeatherDark.copy(alpha = 0.05f), RoundedCornerShape(8.dp))
                                .border(1.dp, ArkAmber.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                                .padding(12.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Verified,
                                        contentDescription = null,
                                        tint = ArkAmber,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "MOD CREATOR AUTHENTICATION",
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 11.sp,
                                        color = InkBrown
                                    )
                                }

                                Text(
                                    text = "As the author or studio behind ${creature.modName.ifBlank { "this creature mod" }}, upload your authentic Helena Walker dossier version to layer directly onto the Ark blank parchment.",
                                    fontSize = 11.sp,
                                    color = InkBrown.copy(alpha = 0.85f),
                                    lineHeight = 15.sp
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = creatorHandle,
                                        onValueChange = { creatorHandle = it },
                                        label = { Text("Author / Mod Team") },
                                        placeholder = { Text("e.g. EliteDodo / GUISHANMOON") },
                                        singleLine = true,
                                        colors = fieldColors,
                                        modifier = Modifier
                                            .weight(1.2f)
                                            .testTag("creator_author_input")
                                    )

                                    OutlinedTextField(
                                        value = creatorVersionTag,
                                        onValueChange = { creatorVersionTag = it },
                                        label = { Text("Release Version") },
                                        placeholder = { Text("v1.0.0 Ascended Release") },
                                        singleLine = true,
                                        colors = fieldColors,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("creator_version_input")
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { isCreatorVerified = !isCreatorVerified }
                                ) {
                                    Checkbox(
                                        checked = isCreatorVerified,
                                        onCheckedChange = { isCreatorVerified = it },
                                        colors = CheckboxDefaults.colors(
                                            checkedColor = ArkAmber,
                                            checkmarkColor = JournalLeatherDark
                                        ),
                                        modifier = Modifier.testTag("creator_verified_checkbox")
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Stamp as Verified Creator Dossier in Dex",
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = InkBlack
                                    )
                                }
                            }
                        }

                        // Creator Artwork Upload Action Bar
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ArkAmber,
                                    contentColor = JournalLeatherDark
                                ),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("upload_creator_dossier_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CloudUpload,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (selectedLocalImageUri != null) "REPLACE ARTWORK" else "UPLOAD DOSSIER ARTWORK",
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 11.sp
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    val blueprintJson = """
                                        {
                                          "modId": "${creature.modId}",
                                          "modName": "${creatorHandle.trim()}",
                                          "version": "${creatorVersionTag.trim()}",
                                          "creature": "${creature.name}",
                                          "species": "${speciesName.trim()}",
                                          "diet": "${diet.trim()}",
                                          "temperament": "${temperament.trim()}",
                                          "tamingMethod": "${tamingMethod.trim()}",
                                          "baseStats": {
                                            "health": ${baseHealthText.toIntOrNull() ?: creature.baseHealth},
                                            "stamina": ${baseStaminaText.toIntOrNull() ?: creature.baseStamina},
                                            "weight": ${baseWeightText.toIntOrNull() ?: creature.baseWeight},
                                            "melee": ${baseMeleeText.toIntOrNull() ?: creature.baseMelee},
                                            "torpor": ${baseTorporText.toIntOrNull() ?: creature.baseTorpor}
                                          },
                                          "spawnCommand": "${spawnCommand.trim()}"
                                        }
                                    """.trimIndent()
                                    clipboardManager.setText(AnnotatedString(blueprintJson))
                                    Toast.makeText(context, "Creator blueprint JSON copied to clipboard!", Toast.LENGTH_SHORT).show()
                                },
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("copy_creator_blueprint_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = null,
                                    tint = InkBrown,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "COPY BLUEPRINT",
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    color = InkBrown
                                )
                            }
                        }

                        // Direct submission button inside creator portal
                        Button(
                            onClick = performSaveOrSubmit,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ArkAmber,
                                contentColor = JournalLeatherDark
                            ),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("creator_submit_inline_button")
                        ) {
                            Icon(
                                imageVector = if (requiresCreatorApproval) Icons.Default.CloudUpload else Icons.Default.Save,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (requiresCreatorApproval) "SUBMIT FOR CREATOR APPROVAL" else "PUBLISH CREATOR DOSSIER",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Black,
                                fontSize = 11.sp
                            )
                        }
                    }

                    // Field Classification
                    Text(
                        text = "CLASSIFICATION & ECOLOGY",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = InkBrown
                    )

                    OutlinedTextField(
                        value = speciesName,
                        onValueChange = { speciesName = it },
                        label = { Text("Scientific / Species Name") },
                        placeholder = { Text("e.g. Segnosaurus galbinensis") },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("edit_dossier_species_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = timePeriod,
                            onValueChange = { timePeriod = it },
                            label = { Text("Time Period") },
                            placeholder = { Text("Late Cretaceous") },
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = temperament,
                            onValueChange = { temperament = it },
                            label = { Text("Temperament") },
                            placeholder = { Text("Territorial") },
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Diet Chips
                    Text(
                        text = "DIET",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        color = InkBrown
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Carnivore", "Herbivore", "Omnivore", "Piscivore").forEach { option ->
                            FilterChip(
                                selected = diet.equals(option, ignoreCase = true),
                                onClick = { diet = option },
                                label = {
                                    Text(
                                        text = option,
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ArkAmber,
                                    selectedLabelColor = JournalLeatherDark,
                                    containerColor = ParchmentTan.copy(alpha = 0.6f),
                                    labelColor = InkBlack
                                )
                            )
                        }
                    }

                    // Taming Method
                    Text(
                        text = "TAMING METHOD",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        color = InkBrown
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Knockout", "Passive", "Special Mechanic", "Untameable").forEach { option ->
                            FilterChip(
                                selected = tamingMethod.equals(option, ignoreCase = true),
                                onClick = { tamingMethod = option },
                                label = {
                                    Text(
                                        text = option,
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ArkAmber,
                                    selectedLabelColor = JournalLeatherDark,
                                    containerColor = ParchmentTan.copy(alpha = 0.6f),
                                    labelColor = InkBlack
                                )
                            )
                        }
                    }

                    OutlinedTextField(
                        value = preferredFood,
                        onValueChange = { preferredFood = it },
                        label = { Text("Preferred Food / Kibble") },
                        placeholder = { Text("e.g. Extraordinary Kibble / Raw Mutton") },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )

                    HorizontalDivider(color = InkBrown.copy(alpha = 0.2f))

                    Text(
                        text = "BASE STATS & SADDLE (LVL 1)",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = InkBrown
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = baseHealthText,
                            onValueChange = { baseHealthText = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Health") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = fieldColors,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("edit_dossier_health_input")
                        )
                        OutlinedTextField(
                            value = baseStaminaText,
                            onValueChange = { baseStaminaText = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Stamina") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = fieldColors,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = baseWeightText,
                            onValueChange = { baseWeightText = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Weight") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = fieldColors,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = baseMeleeText,
                            onValueChange = { baseMeleeText = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Melee") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = fieldColors,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = baseTorporText,
                            onValueChange = { baseTorporText = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Torpor") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = fieldColors,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = saddleLevelText,
                            onValueChange = { saddleLevelText = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Saddle Lvl") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = fieldColors,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    HorizontalDivider(color = InkBrown.copy(alpha = 0.2f))

                    Text(
                        text = "FIELD NOTES, ABILITIES & BLUEPRINT",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = InkBrown
                    )

                    OutlinedTextField(
                        value = wildNotes,
                        onValueChange = { wildNotes = it },
                        label = { Text("Wild Field Notes") },
                        placeholder = { Text("Behavior in the wild, habitats, and dangers...") },
                        minLines = 2,
                        maxLines = 4,
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("edit_dossier_wild_notes_input")
                    )

                    OutlinedTextField(
                        value = domesticatedNotes,
                        onValueChange = { domesticatedNotes = it },
                        label = { Text("Domesticated Notes") },
                        placeholder = { Text("Utility, combat role, harvesting uses...") },
                        minLines = 2,
                        maxLines = 4,
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = tamingStrategy,
                        onValueChange = { tamingStrategy = it },
                        label = { Text("Taming Strategy & Traps") },
                        placeholder = { Text("Recommended traps, knockout tips, passive method...") },
                        minLines = 2,
                        maxLines = 3,
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = specialAbilities,
                        onValueChange = { specialAbilities = it },
                        label = { Text("Special Abilities") },
                        placeholder = { Text("Unique attacks, buffs, or passives...") },
                        minLines = 1,
                        maxLines = 3,
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = spawnCommand,
                        onValueChange = { spawnCommand = it },
                        label = { Text("Admin Spawn Command") },
                        placeholder = { Text("cheat sdf ...") },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = dossierUrlInput,
                        onValueChange = { dossierUrlInput = it },
                        label = { Text("Hosted Artwork URL (Optional / Steam UGC / Discord CDN)") },
                        placeholder = { Text("https://...") },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Bottom Action Bar (elevated above bottom phone navigation buttons)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ParchmentTan.copy(alpha = 0.95f))
                        .border(1.dp, InkBrown.copy(alpha = 0.25f))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("cancel_create_dossier_button")
                    ) {
                        Text(
                            text = "CANCEL",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = InkBrown
                        )
                    }

                    Button(
                        onClick = performSaveOrSubmit,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ArkAmber,
                            contentColor = JournalLeatherDark
                        ),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier
                            .weight(1.6f)
                            .heightIn(min = 48.dp)
                            .testTag("save_dossier_button")
                    ) {
                        Icon(
                            imageVector = if (requiresCreatorApproval) Icons.Default.CloudUpload else Icons.Default.Save,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = when {
                                requiresCreatorApproval -> "SUBMIT FOR CREATOR APPROVAL"
                                isCreatorVerified -> "PUBLISH CREATOR DOSSIER"
                                else -> "SAVE DOSSIER"
                            },
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Black,
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }
    }
}
}

/**
 * Live Helena Walker parchment studio preview showing the creator's artwork layered directly
 * on top of the authentic Ark blank dossier parchment background.
 */
@Composable
fun ArkDossierParchmentStudioPreview(
    creature: CreatureEntity,
    speciesName: String,
    selectedImageUri: String?,
    dossierUrl: String,
    isCreatorVerified: Boolean,
    creatorHandle: String,
    onSelectPhoto: () -> Unit,
    onClearPhoto: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val resolvedDisplayImage = when {
        !selectedImageUri.isNullOrBlank() -> selectedImageUri
        dossierUrl.isNotBlank() && dossierUrl != CreatureEntity.BLANK_DOSSIER_URL -> dossierUrl
        !creature.localImageUri.isNullOrBlank() -> creature.localImageUri
        !creature.dossierUrl.isNullOrBlank() && creature.dossierUrl != CreatureEntity.BLANK_DOSSIER_URL -> creature.dossierUrl
        else -> null
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(ParchmentLight)
            .border(1.5.dp, InkBrown.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
            .testTag("studio_parchment_preview_canvas"),
        contentAlignment = Alignment.Center
    ) {
        // Base Layer: Authentic Ark Blank Dossier Parchment
        Image(
            painter = painterResource(id = R.drawable.bg_dossier_parchment),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
            alpha = 0.95f
        )

        // Helena Walker Masking Tape Corner Accents (layering effect)
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 12.dp, top = 6.dp)
                .rotate(-14f)
                .size(width = 36.dp, height = 12.dp)
                .background(androidx.compose.ui.graphics.Color(0xFFD7C29E).copy(alpha = 0.85f))
                .border(0.5.dp, InkBrown.copy(alpha = 0.3f))
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 12.dp, top = 6.dp)
                .rotate(14f)
                .size(width = 36.dp, height = 12.dp)
                .background(androidx.compose.ui.graphics.Color(0xFFD7C29E).copy(alpha = 0.85f))
                .border(0.5.dp, InkBrown.copy(alpha = 0.3f))
        )

        if (resolvedDisplayImage != null) {
            // Overlaid Creator Artwork (full color on top of blank parchment)
            SubcomposeAsyncImage(
                model = ImageRequest.Builder(context)
                    .data(resolvedDisplayImage)
                    .crossfade(true)
                    .build(),
                contentDescription = "Layered Creator Artwork",
                contentScale = ContentScale.Fit,
                loading = {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(
                            color = ArkAmber,
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.dp
                        )
                    }
                },
                error = {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = "Error rendering artwork. Verify path or URL.",
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            color = InkBrown
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp)
            )

            // Overlaid Studio Stamps & Badges
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                DossierStamp(
                    label = if (isCreatorVerified) "OFFICIAL CREATOR DOSSIER" else "LAYERED ON ARK TEMPLATE",
                    color = if (isCreatorVerified) ArkAmber else StampModded,
                    angle = -1.2f
                )
            }

            // Human Scale Silhouette Badge (Helena Walker Field Style)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(8.dp)
                    .background(ParchmentTan.copy(alpha = 0.85f), RoundedCornerShape(3.dp))
                    .border(1.dp, InkBrown.copy(alpha = 0.35f), RoundedCornerShape(3.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "HUMAN SCALE: 1:1 FIELD RATIO",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkBrown
                )
            }

            // Specimen Plate Caption
            Text(
                text = "- ${speciesName.ifBlank { creature.name }} Specimen Plate",
                fontFamily = FontFamily.Monospace,
                fontStyle = FontStyle.Italic,
                fontSize = 9.sp,
                color = InkBrown.copy(alpha = 0.85f),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp)
            )

            // Clear Button overlay
            IconButton(
                onClick = onClearPhoto,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .size(36.dp)
                    .testTag("clear_creator_artwork_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Remove Artwork",
                    tint = InkBrown.copy(alpha = 0.75f),
                    modifier = Modifier.size(16.dp)
                )
            }
        } else {
            // Unpopulated Blank Dossier Parchment Studio CTA
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .background(ParchmentTan.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                        .border(1.dp, InkBrown.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.CloudUpload,
                            contentDescription = null,
                            tint = InkBrown,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "ARK BLANK DOSSIER CANVAS",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Black,
                            fontSize = 12.sp,
                            color = InkBlack
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Tap below to select creator artwork to layer on this template",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            color = InkBrown.copy(alpha = 0.8f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = onSelectPhoto,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ArkAmber,
                                contentColor = JournalLeatherDark
                            ),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("studio_pick_artwork_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.AddPhotoAlternate,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "CHOOSE CREATOR ARTWORK",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Black,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
