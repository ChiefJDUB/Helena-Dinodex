package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.CommunityPreferences
import com.example.data.CommunityPreferencesRepository
import com.example.data.CreatureEntity
import com.example.data.DiscordIntegrationManager
import com.example.ui.theme.ArkAmber
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkBrown
import com.example.ui.theme.InkFaded
import com.example.ui.theme.JournalLeatherCard
import com.example.ui.theme.JournalLeatherDark
import com.example.ui.theme.ParchmentDark
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.ParchmentTan
import com.example.ui.theme.TekCyan
import kotlinx.coroutines.launch

@Composable
fun CommunitySupportDialog(
    currentCreature: CreatureEntity?,
    communityPreferences: CommunityPreferences,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var selectedTab by remember { mutableIntStateOf(0) }

    // Cash App State
    var isEditingCashtag by remember { mutableStateOf(false) }
    var editedCashtag by remember { mutableStateOf(communityPreferences.cashtag) }

    // Discord State
    var webhookInput by remember { mutableStateOf(communityPreferences.discordWebhookUrl) }
    var tribeInput by remember { mutableStateOf(communityPreferences.discordTribeName) }
    var isTestingDiscord by remember { mutableStateOf(false) }
    var isTransmittingDossier by remember { mutableStateOf(false) }
    var discordFeedbackMessage by remember { mutableStateOf(communityPreferences.lastDiscordStatus) }

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = modifier
                .fillMaxWidth(0.95f)
                .clip(RoundedCornerShape(12.dp))
                .border(1.5.dp, ArkAmber, RoundedCornerShape(12.dp))
                .testTag("community_support_dialog"),
            colors = CardDefaults.cardColors(containerColor = JournalLeatherDark),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(if (selectedTab == 0) CashAppGreen.copy(alpha = 0.2f) else TekCyan.copy(alpha = 0.2f))
                                .border(1.dp, if (selectedTab == 0) CashAppGreen else TekCyan, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (selectedTab == 0) Icons.Default.VolunteerActivism else Icons.Default.Sync,
                                contentDescription = null,
                                tint = if (selectedTab == 0) CashAppGreen else TekCyan,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column {
                            Text(
                                text = if (selectedTab == 0) "DONATE VIA CASH APP" else "DISCORD TRIBE HUB",
                                fontSize = 13.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Black,
                                color = ArkAmber,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = if (selectedTab == 0) "Support Helena Dex Development" else "Live Tribe Webhooks & Sync",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.SansSerif,
                                color = ParchmentTan
                            )
                        }
                    }

                    IconButton(onClick = onDismissRequest) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = ParchmentTan
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Navigation Tabs
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = JournalLeatherCard,
                    contentColor = ParchmentLight,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = if (selectedTab == 0) CashAppGreen else TekCyan
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = {
                            Text(
                                text = "💵 CASH APP",
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = if (selectedTab == 0) CashAppGreen else ParchmentTan
                            )
                        }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = {
                            Text(
                                text = "💬 DISCORD",
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = if (selectedTab == 1) TekCyan else ParchmentTan
                            )
                        }
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Tab Content
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (selectedTab == 0) {
                        // ==========================================
                        // TAB 1: CASH APP DONATION & QR CODE
                        // ==========================================
                        val currentCashtag = communityPreferences.cashtag
                        val fullUrl = "https://cash.app/\$$currentCashtag"

                        // QR Code Container Card
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            colors = CardDefaults.cardColors(containerColor = ParchmentLight),
                            shape = RoundedCornerShape(10.dp),
                            border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(InkBrown.copy(alpha = 0.4f)))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "SCAN TO SUPPORT CREATOR",
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = InkBrown
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                // Real Vector QR Code Canvas
                                QrCodeCanvas(
                                    payload = fullUrl,
                                    size = 190.dp,
                                    qrColor = Color(0xFF1B1B1B),
                                    backgroundColor = Color.White
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                // Cashtag Badge
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(CashAppGreen.copy(alpha = 0.15f))
                                        .border(1.5.dp, CashAppGreen, RoundedCornerShape(6.dp))
                                        .padding(horizontal = 14.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = "\$$currentCashtag",
                                        fontSize = 17.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Black,
                                        color = Color(0xFF007A1C)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Action Buttons: Open Cash App & Copy Cashtag
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    try {
                                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(fullUrl))
                                        context.startActivity(intent)
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "Opening browser for $fullUrl", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .testTag("open_cashapp_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = CashAppGreen),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.OpenInNew,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Open Cash App",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    clipboard.setPrimaryClip(ClipData.newPlainText("Cashtag", "\$$currentCashtag"))
                                    Toast.makeText(context, "Copied \$$currentCashtag to clipboard!", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .testTag("copy_cashtag_button"),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = ArkAmber),
                                border = ButtonDefaults.outlinedButtonBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(ArkAmber)),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = null,
                                    tint = ArkAmber,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Copy $",
                                    color = ArkAmber,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Edit Cashtag Field
                        if (isEditingCashtag) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = JournalLeatherCard)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = "EDIT CASH APP CASHTAG",
                                        fontSize = 10.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        color = ArkAmber
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    OutlinedTextField(
                                        value = editedCashtag,
                                        onValueChange = { editedCashtag = it },
                                        placeholder = { Text("ChiefJDUB", color = InkFaded) },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedTextColor = ParchmentLight,
                                            unfocusedTextColor = ParchmentLight,
                                            focusedBorderColor = CashAppGreen,
                                            unfocusedBorderColor = InkBrown
                                        )
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        Button(
                                            onClick = {
                                                CommunityPreferencesRepository.updateCashtag(editedCashtag)
                                                isEditingCashtag = false
                                                Toast.makeText(context, "Cashtag updated and saved!", Toast.LENGTH_SHORT).show()
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = CashAppGreen)
                                        ) {
                                            Text("Save Cashtag", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center
                            ) {
                                OutlinedButton(
                                    onClick = { isEditingCashtag = true },
                                    modifier = Modifier.height(34.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = null,
                                        tint = ParchmentTan,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Change Cashtag", fontSize = 10.sp, color = ParchmentTan)
                                }
                            }
                        }
                    } else {
                        // ==========================================
                        // TAB 2: DISCORD INTERACTION & TRIBE WEBHOOKS
                        // ==========================================
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = JournalLeatherCard),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "DISCORD WEBHOOK INTEGRATION",
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = TekCyan
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Paste your Discord server channel Webhook URL to broadcast dossiers, taming orders, and spawn coordinates directly to your tribe.",
                                    fontSize = 10.sp,
                                    color = ParchmentTan
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                OutlinedTextField(
                                    value = webhookInput,
                                    onValueChange = { webhookInput = it },
                                    placeholder = { Text("https://discord.com/api/webhooks/...", fontSize = 10.sp, color = InkFaded) },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("discord_webhook_input"),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = ParchmentLight,
                                        unfocusedTextColor = ParchmentLight,
                                        focusedBorderColor = TekCyan,
                                        unfocusedBorderColor = InkBrown
                                    )
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                OutlinedTextField(
                                    value = tribeInput,
                                    onValueChange = { tribeInput = it },
                                    label = { Text("Tribe Name", fontSize = 10.sp, color = ArkAmber) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = ParchmentLight,
                                        unfocusedTextColor = ParchmentLight,
                                        focusedBorderColor = ArkAmber,
                                        unfocusedBorderColor = InkBrown
                                    )
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                // Save Webhook button
                                Button(
                                    onClick = {
                                        CommunityPreferencesRepository.updateDiscordWebhook(webhookInput)
                                        CommunityPreferencesRepository.updateDiscordTribeName(tribeInput)
                                        Toast.makeText(context, "Discord settings saved for next test!", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(containerColor = TekCyan)
                                ) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Save Discord Settings", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Test Connection & Transmit Dossier
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    scope.launch {
                                        isTestingDiscord = true
                                        val res = DiscordIntegrationManager.testDiscordConnection(webhookInput)
                                        isTestingDiscord = false
                                        discordFeedbackMessage = res.getOrElse { it.message ?: "Connection test failed." }
                                        CommunityPreferencesRepository.updateLastDiscordStatus(discordFeedbackMessage)
                                    }
                                },
                                enabled = webhookInput.isNotBlank() && !isTestingDiscord,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .testTag("test_discord_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = ArkAmber),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                if (isTestingDiscord) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White)
                                } else {
                                    Icon(Icons.Default.Send, contentDescription = null, tint = Color.Black, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Test Ping", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            if (currentCreature != null) {
                                Button(
                                    onClick = {
                                        scope.launch {
                                            isTransmittingDossier = true
                                            val res = DiscordIntegrationManager.transmitDossierToDiscord(webhookInput, currentCreature)
                                            isTransmittingDossier = false
                                            discordFeedbackMessage = res.getOrElse { it.message ?: "Failed to transmit dossier." }
                                            CommunityPreferencesRepository.updateLastDiscordStatus(discordFeedbackMessage)
                                        }
                                    },
                                    enabled = webhookInput.isNotBlank() && !isTransmittingDossier,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                        .testTag("transmit_dossier_button"),
                                    colors = ButtonDefaults.buttonColors(containerColor = TekCyan),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    if (isTransmittingDossier) {
                                        CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White)
                                    } else {
                                        Icon(Icons.Default.Share, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Send Dossier", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Status Output Card
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .background(ParchmentDark.copy(alpha = 0.6f))
                                .border(1.dp, InkBrown.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                                .padding(10.dp)
                        ) {
                            Text(
                                text = "STATUS: $discordFeedbackMessage",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                color = if (discordFeedbackMessage.startsWith("✅")) CashAppGreen else ArkAmber
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Join Discord Server Button
                        OutlinedButton(
                            onClick = {
                                try {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(communityPreferences.discordInviteUrl))
                                    context.startActivity(intent)
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Could not open Discord invite link.", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = TekCyan),
                            border = ButtonDefaults.outlinedButtonBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(TekCyan)),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text("Join Ark Community Discord", fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                        }
                    }
                }
            }
        }
    }
}
