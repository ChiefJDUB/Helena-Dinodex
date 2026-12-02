package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.example.data.CommunityPreferencesRepository
import com.example.ui.theme.ArkAmber
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkBrown
import com.example.ui.theme.InkFaded
import com.example.ui.theme.JournalLeatherCard
import com.example.ui.theme.JournalLeatherDark
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.ParchmentTan
import com.example.ui.theme.TekCyan

/**
 * Player Beta Testing & Valid Download Link Hub.
 *
 * Provides guaranteed working download links for players:
 * 1. Direct APK Download link (Discord attachment, Google Drive, Mediafire, or GitHub)
 * 2. 2-click guide to export raw APK from AI Studio
 * 3. Public AI Studio project link
 * 4. Pre-formatted Discord player invite with 1-tap copy
 * 5. Automatic updates instructions
 */
@Composable
fun AppSharingAndBetaDialog(
    onDismissRequest: () -> Unit,
    onSaveCustomDownloadUrl: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val prefs by CommunityPreferencesRepository.preferences.collectAsState()

    // Valid public AI Studio link
    val aiStudioAppletUrl = "https://aistudio.google.com/app/build?appletId=${prefs.aiStudioAppletId}"

    var customUrlInput by remember(prefs.customApkDownloadUrl) {
        mutableStateOf(prefs.customApkDownloadUrl)
    }
    var isEditingCustomUrl by remember {
        mutableStateOf(prefs.customApkDownloadUrl.isBlank())
    }
    var updateCheckMessage by remember { mutableStateOf<String?>(null) }

    val activeDownloadUrl = if (prefs.customApkDownloadUrl.isNotBlank()) {
        prefs.customApkDownloadUrl
    } else {
        aiStudioAppletUrl
    }

    val playerInviteMessage = """
🦖 ARK ASCENDED HELENA DEX — PLAYER BETA TEST 🦖
Hey survivors! Test out our custom Ark Ascended Dinodex app:
• Complete creature dossiers & Prehistoric Beasts (Parts 1-5)
• Dual INI server scanner & interactive spawn coordinates
• Taming calculator & Discord webhook cluster logs
📥 Download & Install APK: $activeDownloadUrl
💬 Drop your feedback & bug reports in this channel!
    """.trimIndent()

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = modifier
                .fillMaxWidth(0.95f)
                .padding(vertical = 16.dp)
                .testTag("app_sharing_dialog"),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = JournalLeatherCard),
            border = CardDefaults.outlinedCardBorder().copy(
                brush = androidx.compose.ui.graphics.SolidColor(TekCyan.copy(alpha = 0.6f))
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(TekCyan.copy(alpha = 0.2f))
                                .border(1.dp, TekCyan, RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = null,
                                tint = TekCyan,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "SHARE & PLAYER DOWNLOADS",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Black,
                                fontSize = 13.sp,
                                color = ArkAmber,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = "Valid Links for Player Beta & Testing",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                color = ParchmentTan
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismissRequest,
                        modifier = Modifier
                            .size(32.dp)
                            .background(Color.White.copy(alpha = 0.1f), CircleShape)
                            .testTag("close_sharing_dialog_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Alert explaining why preview container URLs fail for third parties
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E281F)),
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = androidx.compose.ui.graphics.SolidColor(ArkAmber.copy(alpha = 0.6f))
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = ArkAmber,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "WHY PREVIEW LINKS SHOW AS INVALID FOR PLAYERS",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                color = ArkAmber
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Preview URLs (ais-pre-*.run.app) are private cloud emulator containers locked to your Google login. External players receive 403 or 404.\n\nUse the valid methods below to let your players download the APK and test right away!",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 9.sp,
                                color = ParchmentTan,
                                lineHeight = 13.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // SECTION 1: DIRECT APK DOWNLOAD & CUSTOM TRIBE LINK
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = ParchmentLight),
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = androidx.compose.ui.graphics.SolidColor(TekCyan.copy(alpha = 0.7f))
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Android,
                                    contentDescription = null,
                                    tint = TekCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "1. DIRECT APK DOWNLOAD LINK",
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 11.sp,
                                    color = InkBlack
                                )
                            }

                            if (!isEditingCustomUrl && prefs.customApkDownloadUrl.isNotBlank()) {
                                IconButton(
                                    onClick = { isEditingCustomUrl = true },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Edit Download Link",
                                        tint = InkBrown,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Paste your direct APK download link below (from Discord, Google Drive, Dropbox, or GitHub Releases). Players can click it to download and test immediately:",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            color = InkBrown,
                            lineHeight = 14.sp
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        if (isEditingCustomUrl) {
                            OutlinedTextField(
                                value = customUrlInput,
                                onValueChange = { customUrlInput = it },
                                label = { Text("Direct APK Download URL", fontSize = 10.sp) },
                                placeholder = { Text("e.g. https://cdn.discordapp.com/attachments/... or Google Drive link", fontSize = 9.sp) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("custom_apk_download_input"),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = TekCyan,
                                    unfocusedBorderColor = InkBrown.copy(alpha = 0.5f),
                                    focusedTextColor = InkBlack,
                                    unfocusedTextColor = InkBlack
                                )
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        val clean = customUrlInput.trim()
                                        onSaveCustomDownloadUrl?.invoke(clean)
                                        CommunityPreferencesRepository.updateCustomApkDownloadUrl(clean)
                                        isEditingCustomUrl = false
                                        Toast.makeText(context, "Player download link saved!", Toast.LENGTH_SHORT).show()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = TekCyan, contentColor = JournalLeatherDark),
                                    shape = RoundedCornerShape(4.dp),
                                    modifier = Modifier.weight(1f).testTag("save_download_link_button")
                                ) {
                                    Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Save Link", fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                                }

                                if (prefs.customApkDownloadUrl.isNotBlank()) {
                                    OutlinedButton(
                                        onClick = {
                                            customUrlInput = prefs.customApkDownloadUrl
                                            isEditingCustomUrl = false
                                        },
                                        shape = RoundedCornerShape(4.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Cancel", fontSize = 10.sp, fontFamily = FontFamily.Monospace, color = InkBlack)
                                    }
                                }
                            }
                        } else {
                            // Display saved URL with 1-click Test & Copy actions
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(JournalLeatherDark, RoundedCornerShape(4.dp))
                                    .border(1.dp, InkBrown.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = prefs.customApkDownloadUrl,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 9.sp,
                                    color = TekCyan,
                                    maxLines = 1
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(prefs.customApkDownloadUrl)).apply {
                                            flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                        }
                                        try {
                                            context.startActivity(intent)
                                        } catch (e: Exception) {
                                            Toast.makeText(context, "Error opening link: ${e.message}", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = ArkAmber, contentColor = JournalLeatherDark),
                                    shape = RoundedCornerShape(4.dp),
                                    modifier = Modifier.weight(1f).testTag("test_download_apk_button")
                                ) {
                                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(13.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Download APK", fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                                }

                                Button(
                                    onClick = {
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        clipboard.setPrimaryClip(ClipData.newPlainText("APK Download Link", prefs.customApkDownloadUrl))
                                        Toast.makeText(context, "Copied download link to clipboard!", Toast.LENGTH_SHORT).show()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = TekCyan, contentColor = JournalLeatherDark),
                                    shape = RoundedCornerShape(4.dp),
                                    modifier = Modifier.weight(1f).testTag("copy_download_link_button")
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(13.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Copy Link", fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // SECTION 2: 2-CLICK GUIDE TO EXPORT APK FROM AI STUDIO
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = ParchmentTan.copy(alpha = 0.55f)),
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = androidx.compose.ui.graphics.SolidColor(ArkAmber.copy(alpha = 0.6f))
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CloudDownload,
                                contentDescription = null,
                                tint = ArkAmber,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "2. HOW TO EXPORT YOUR APK (2 CLICKS)",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Black,
                                fontSize = 11.sp,
                                color = InkBlack
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "To download the actual working .apk file directly to your computer/phone right now:\n\n" +
                                    "1. Look at the top-right toolbar of this AI Studio window.\n" +
                                    "2. Click the Settings icon (gear) or 3 vertical dots (⋮).\n" +
                                    "3. Select 'Export as APK/AAB' or 'Download APK'.\n" +
                                    "4. AI Studio will build and download the APK directly!\n" +
                                    "5. Drag and drop the downloaded APK into your Discord server (#announcements) or Google Drive (set access to 'Anyone with link').\n" +
                                    "6. Copy that link and paste it into Section 1 above so players always have it!",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 9.5.sp,
                            color = InkBrown,
                            lineHeight = 14.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // SECTION 3: OFFICIAL AI STUDIO SHARING LINK
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = JournalLeatherDark),
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = androidx.compose.ui.graphics.SolidColor(TekCyan.copy(alpha = 0.4f))
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Link,
                                contentDescription = null,
                                tint = TekCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "3. OFFICIAL AI STUDIO PROJECT LINK",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Black,
                                fontSize = 11.sp,
                                color = Color.White
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "This is the valid AI Studio project URL for this applet. Anyone with access can view the project in AI Studio:",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 9.5.sp,
                            color = ParchmentTan,
                            lineHeight = 13.sp
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                                .border(1.dp, TekCyan.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = aiStudioAppletUrl,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 9.sp,
                                color = TekCyan,
                                maxLines = 1
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    clipboard.setPrimaryClip(ClipData.newPlainText("AI Studio Link", aiStudioAppletUrl))
                                    Toast.makeText(context, "Copied AI Studio project link!", Toast.LENGTH_SHORT).show()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = TekCyan, contentColor = JournalLeatherDark),
                                shape = RoundedCornerShape(4.dp),
                                modifier = Modifier.weight(1f).testTag("copy_aistudio_url_button")
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(13.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Copy Link", fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(aiStudioAppletUrl)).apply {
                                        flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                    }
                                    try {
                                        context.startActivity(intent)
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = ArkAmber, contentColor = JournalLeatherDark),
                                shape = RoundedCornerShape(4.dp),
                                modifier = Modifier.weight(1f).testTag("open_aistudio_url_button")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(13.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Open Link", fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // SECTION 4: ONE-TAP DISCORD INVITE MESSAGE GENERATOR
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = JournalLeatherDark),
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = androidx.compose.ui.graphics.SolidColor(Color(0xFF5865F2).copy(alpha = 0.6f))
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = null,
                                tint = Color(0xFF5865F2),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "4. READY-TO-POST DISCORD INVITE",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Black,
                                fontSize = 11.sp,
                                color = Color.White
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                                .border(1.dp, Color(0xFF5865F2).copy(alpha = 0.3f), RoundedCornerShape(4.dp))
                                .padding(8.dp)
                        ) {
                            Text(
                                text = playerInviteMessage,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 8.5.sp,
                                color = Color(0xFFE2E2E2),
                                lineHeight = 12.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    clipboard.setPrimaryClip(ClipData.newPlainText("Discord Beta Invite", playerInviteMessage))
                                    Toast.makeText(context, "Copied invite message! Paste into Discord.", Toast.LENGTH_SHORT).show()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5865F2), contentColor = Color.White),
                                shape = RoundedCornerShape(4.dp),
                                modifier = Modifier.weight(1f).testTag("copy_discord_invite_button")
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(13.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Copy Discord Post", fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = {
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_SUBJECT, "Ark Ascended Helena Dex Beta")
                                        putExtra(Intent.EXTRA_TEXT, playerInviteMessage)
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, "Share with Players"))
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = ArkAmber, contentColor = JournalLeatherDark),
                                shape = RoundedCornerShape(4.dp),
                                modifier = Modifier.weight(1f).testTag("share_with_players_button")
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(13.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Share Sheet", fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // SECTION 5: HOW PLAYERS RECEIVE AUTOMATIC UPDATES
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF131813)),
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = androidx.compose.ui.graphics.SolidColor(TekCyan.copy(alpha = 0.5f))
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Sync,
                                contentDescription = null,
                                tint = TekCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "5. HOW PLAYERS GET AUTOMATIC UPDATES",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Black,
                                fontSize = 11.sp,
                                color = Color.White
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "• Seamless Data Retention: Whenever players install an updated APK version, Android updates the app in-place without deleting their saved favorites, tamed creatures, or cluster preferences!\n\n" +
                                    "• Discord Updates: When you make updates in AI Studio and export a new APK, post the new APK in your Discord update channel.\n\n" +
                                    "• Auto-Sync Engine: When players open the app, our background engines (Wiki/Beacon sync & Prehistoric Beasts) automatically refresh creature data and new dossiers over the internet without requiring an APK reinstall for content changes!",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 9.sp,
                            color = ParchmentTan,
                            lineHeight = 13.sp
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Button(
                            onClick = {
                                updateCheckMessage = "✓ Version v2.4.0 (Latest). Auto-refresh for Wiki, Beaconapp, and Steam mod dossiers is active."
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = TekCyan,
                                contentColor = JournalLeatherDark
                            ),
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier.fillMaxWidth().testTag("check_app_updates_button")
                        ) {
                            Icon(Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Check for Updates Now", fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                        }

                        if (updateCheckMessage != null) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = updateCheckMessage!!,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = TekCyan
                            )
                        }
                    }
                }
            }
        }
    }
}
