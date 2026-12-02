package com.example.ui.components

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Lan
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Sync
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
import com.example.data.ArkCluster
import com.example.data.ArkServerNode
import com.example.data.CommunityPreferences
import com.example.data.CommunityPreferencesRepository
import com.example.data.CreatureEntity
import com.example.data.DiscordIntegrationManager
import com.example.data.DiscordWebhookChannel
import com.example.ui.theme.ArkAmber
import com.example.ui.theme.InkBrown
import com.example.ui.theme.InkFaded
import com.example.ui.theme.JournalLeatherCard
import com.example.ui.theme.JournalLeatherDark
import com.example.ui.theme.ParchmentDark
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.ParchmentTan
import com.example.ui.theme.TekCyan
import kotlinx.coroutines.launch
import java.util.UUID

// Discord signature brand colors
val DiscordBlurple = Color(0xFF5865F2)
val DiscordGreen = Color(0xFF57F287)
val DiscordDark = Color(0xFF23272A)

@Composable
fun DiscordManagerDialog(
    currentCreature: CreatureEntity?,
    communityPreferences: CommunityPreferences,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var selectedTab by remember { mutableIntStateOf(1) } // Default to Channels tab (1)

    // Account Tab State
    val discordProfile = communityPreferences.discordProfile
    var loginUsername by remember { mutableStateOf(if (discordProfile.username.isNotBlank()) discordProfile.username else "ChiefJDUB") }
    var loginDiscriminator by remember { mutableStateOf(discordProfile.discriminator) }
    var loginTribeName by remember { mutableStateOf(discordProfile.tribeName) }
    var loginServerName by remember { mutableStateOf(discordProfile.serverName) }

    // Webhook Channels State
    val channels = communityPreferences.discordChannels
    var isAddingChannel by remember { mutableStateOf(false) }
    var newChannelName by remember { mutableStateOf("") }
    var newChannelUrl by remember { mutableStateOf("") }

    // Cluster & Multi-Server State
    val clusters = communityPreferences.clusters
    var isAddingClusterTogether by remember { mutableStateOf(false) }
    var newClusterName by remember { mutableStateOf("Official CrossArk Cluster") }
    var newClusterTag by remember { mutableStateOf("CROSS-ARK") }
    var newClusterWebhook by remember { mutableStateOf("") }
    val allArkMaps = listOf("The Island", "Scorched Earth", "Aberration", "Extinction", "Aquaria", "Lost Colony", "Thaloria")
    var selectedMapsForCluster by remember { mutableStateOf(setOf("The Island", "Aquaria", "Lost Colony", "Thaloria")) }

    var isAddingMultipleServers by remember { mutableStateOf(false) }
    var multiServerClusterId by remember { mutableStateOf(clusters.firstOrNull()?.id ?: "") }
    var multiServerText by remember { mutableStateOf("") }

    // Broadcast & Interaction State
    var selectedChannelId by remember { mutableStateOf("ALL") } // "ALL" or specific channel ID
    var isTestingConnection by remember { mutableStateOf(false) }
    var isTransmittingDossier by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf(communityPreferences.lastDiscordStatus) }

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = modifier
                .fillMaxWidth(0.95f)
                .clip(RoundedCornerShape(12.dp))
                .border(1.5.dp, DiscordBlurple, RoundedCornerShape(12.dp))
                .testTag("discord_manager_dialog"),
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
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(DiscordBlurple.copy(alpha = 0.2f))
                                .border(1.5.dp, DiscordBlurple, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Forum,
                                contentDescription = "Discord",
                                tint = DiscordBlurple,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "DISCORD TRIBE HUB",
                                    fontSize = 15.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Black,
                                    color = ParchmentLight,
                                    letterSpacing = 0.5.sp
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .background(if (discordProfile.isLoggedIn) DiscordGreen else DiscordBlurple, RoundedCornerShape(4.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = if (discordProfile.isLoggedIn) "ONLINE" else "WEBHOOKS",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace,
                                        color = Color.Black
                                    )
                                }
                            }
                            Text(
                                text = if (discordProfile.isLoggedIn) "${discordProfile.displayTag} • ${discordProfile.tribeName}" else "Clusters & Multi-Server Discord Webhooks",
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                color = ArkAmber
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismissRequest,
                        modifier = Modifier
                            .size(32.dp)
                            .testTag("close_discord_dialog_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = ParchmentTan
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Navigation Tabs (Account, Channels, Clusters, Broadcast)
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = JournalLeatherCard,
                    contentColor = ParchmentLight,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = DiscordBlurple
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
                                text = if (discordProfile.isLoggedIn) "👤 ACCOUNT" else "🔑 LOGIN",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = if (selectedTab == 0) DiscordBlurple else ParchmentTan
                            )
                        },
                        modifier = Modifier.testTag("discord_account_tab")
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = {
                            Text(
                                text = "📢 CHANNELS (${channels.size})",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = if (selectedTab == 1) DiscordBlurple else ParchmentTan
                            )
                        },
                        modifier = Modifier.testTag("discord_webhooks_tab")
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        text = {
                            Text(
                                text = "🌐 CLUSTERS (${clusters.size})",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = if (selectedTab == 2) DiscordBlurple else ParchmentTan
                            )
                        },
                        modifier = Modifier.testTag("discord_clusters_tab")
                    )
                    Tab(
                        selected = selectedTab == 3,
                        onClick = { selectedTab = 3 },
                        text = {
                            Text(
                                text = "🚀 BROADCAST",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = if (selectedTab == 3) DiscordBlurple else ParchmentTan
                            )
                        },
                        modifier = Modifier.testTag("discord_transmit_tab")
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Tab Content Body
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    when (selectedTab) {
                        // ==========================================
                        // TAB 0: DISCORD LOGIN / PROFILE
                        // ==========================================
                        0 -> {
                            if (discordProfile.isLoggedIn) {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = JournalLeatherCard),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(46.dp)
                                                    .clip(CircleShape)
                                                    .background(DiscordBlurple)
                                                    .border(2.dp, DiscordGreen, CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Person,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(28.dp)
                                                )
                                            }

                                            Spacer(modifier = Modifier.width(12.dp))

                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = discordProfile.displayTag,
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White
                                                )
                                                Text(
                                                    text = "Tribe: ${discordProfile.tribeName} • Server: ${discordProfile.serverName}",
                                                    fontSize = 11.sp,
                                                    fontFamily = FontFamily.Monospace,
                                                    color = ArkAmber
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(12.dp))

                                        OutlinedButton(
                                            onClick = {
                                                CommunityPreferencesRepository.logoutDiscord()
                                                Toast.makeText(context, "Logged out of Discord", Toast.LENGTH_SHORT).show()
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("discord_logout_button")
                                        ) {
                                            Text("Log Out", color = Color(0xFFFF6B6B), fontSize = 11.sp)
                                        }
                                    }
                                }
                            } else {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = JournalLeatherCard),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp)
                                    ) {
                                        Text(
                                            text = "SIGN IN WITH DISCORD",
                                            fontSize = 12.sp,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold,
                                            color = DiscordBlurple
                                        )

                                        Spacer(modifier = Modifier.height(10.dp))

                                        OutlinedTextField(
                                            value = loginUsername,
                                            onValueChange = { loginUsername = it },
                                            label = { Text("Discord Username", fontSize = 10.sp, color = ArkAmber) },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth(),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedTextColor = Color.White,
                                                unfocusedTextColor = Color.White,
                                                focusedBorderColor = DiscordBlurple,
                                                unfocusedBorderColor = InkBrown
                                            )
                                        )

                                        Spacer(modifier = Modifier.height(8.dp))

                                        OutlinedTextField(
                                            value = loginTribeName,
                                            onValueChange = { loginTribeName = it },
                                            label = { Text("Tribe Name", fontSize = 10.sp, color = ArkAmber) },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth(),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedTextColor = Color.White,
                                                unfocusedTextColor = Color.White,
                                                focusedBorderColor = DiscordBlurple,
                                                unfocusedBorderColor = InkBrown
                                            )
                                        )

                                        Spacer(modifier = Modifier.height(12.dp))

                                        Button(
                                            onClick = {
                                                if (loginUsername.isBlank()) {
                                                    Toast.makeText(context, "Please enter your Discord username", Toast.LENGTH_SHORT).show()
                                                    return@Button
                                                }
                                                CommunityPreferencesRepository.loginDiscord(
                                                    username = loginUsername,
                                                    discriminator = loginDiscriminator,
                                                    tribeName = loginTribeName,
                                                    serverName = loginServerName
                                                )
                                                Toast.makeText(context, "Signed in as @$loginUsername", Toast.LENGTH_SHORT).show()
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(40.dp)
                                                .testTag("discord_login_submit_button"),
                                            colors = ButtonDefaults.buttonColors(containerColor = DiscordBlurple)
                                        ) {
                                            Icon(imageVector = Icons.Default.Forum, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Connect with Discord", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }

                        // ==========================================
                        // TAB 1: CHANNELS & INDIVIDUAL WEBHOOKS
                        // ==========================================
                        1 -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "TRIBE CHANNELS (${channels.size})",
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = ParchmentLight
                                )

                                Button(
                                    onClick = { isAddingChannel = !isAddingChannel },
                                    modifier = Modifier
                                        .height(30.dp)
                                        .testTag("add_channel_button"),
                                    colors = ButtonDefaults.buttonColors(containerColor = if (isAddingChannel) DiscordBlurple else TekCyan),
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Icon(imageVector = if (isAddingChannel) Icons.Default.Close else Icons.Default.Add, contentDescription = null, modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(text = if (isAddingChannel) "Cancel" else "Add Webhook", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // New Channel Input Card
                            AnimatedVisibility(visible = isAddingChannel) {
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 12.dp),
                                    colors = CardDefaults.cardColors(containerColor = JournalLeatherCard),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text("NEW DISCORD CHANNEL WEBHOOK", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ArkAmber)
                                        Spacer(modifier = Modifier.height(8.dp))
                                        OutlinedTextField(
                                            value = newChannelName,
                                            onValueChange = { newChannelName = it },
                                            label = { Text("Channel Name", fontSize = 10.sp, color = ArkAmber) },
                                            placeholder = { Text("#taming-ops", fontSize = 10.sp, color = InkFaded) },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        OutlinedTextField(
                                            value = newChannelUrl,
                                            onValueChange = { newChannelUrl = it },
                                            label = { Text("Discord Webhook URL", fontSize = 10.sp, color = ArkAmber) },
                                            placeholder = { Text("https://discord.com/api/webhooks/...", fontSize = 10.sp, color = InkFaded) },
                                            singleLine = true,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("channel_webhook_input")
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Button(
                                            onClick = {
                                                if (newChannelUrl.isBlank()) {
                                                    Toast.makeText(context, "Please enter a Discord Webhook URL", Toast.LENGTH_SHORT).show()
                                                    return@Button
                                                }
                                                val channel = CommunityPreferencesRepository.addDiscordWebhookChannel(
                                                    name = newChannelName.ifBlank { "#channel-${channels.size + 1}" },
                                                    webhookUrl = newChannelUrl
                                                )
                                                newChannelName = ""
                                                newChannelUrl = ""
                                                isAddingChannel = false
                                                Toast.makeText(context, "Saved ${channel.name} webhook!", Toast.LENGTH_SHORT).show()
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(34.dp)
                                                .testTag("save_channel_button"),
                                            colors = ButtonDefaults.buttonColors(containerColor = TekCyan)
                                        ) {
                                            Text("Save Channel Webhook", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }

                            // Channel List
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                channels.forEach { channel ->
                                    ChannelItemCard(
                                        channel = channel,
                                        onTest = {
                                            scope.launch {
                                                isTestingConnection = true
                                                val authorTag = if (discordProfile.isLoggedIn) discordProfile.displayTag else null
                                                val res = DiscordIntegrationManager.testDiscordConnection(
                                                    webhookUrl = channel.webhookUrl,
                                                    channelName = channel.name,
                                                    senderUsername = authorTag
                                                )
                                                isTestingConnection = false
                                                statusMessage = res.getOrElse { it.message ?: "Ping failed" }
                                                CommunityPreferencesRepository.updateLastDiscordStatus(statusMessage)
                                            }
                                        },
                                        onSetDefault = {
                                            CommunityPreferencesRepository.setDefaultDiscordWebhookChannel(channel.id)
                                            Toast.makeText(context, "${channel.name} set as primary channel", Toast.LENGTH_SHORT).show()
                                        },
                                        onDelete = {
                                            CommunityPreferencesRepository.removeDiscordWebhookChannel(channel.id)
                                            Toast.makeText(context, "Deleted ${channel.name}", Toast.LENGTH_SHORT).show()
                                        }
                                    )
                                }
                            }
                        }

                        // ==========================================
                        // TAB 2: CLUSTERS & MULTI-SERVER MANAGEMENT
                        // ==========================================
                        2 -> {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                // Information card
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(DiscordBlurple.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                                        .border(1.dp, DiscordBlurple.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                                        .padding(10.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Hub, contentDescription = null, tint = DiscordBlurple, modifier = Modifier.size(20.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Add an entire Ark cluster all together or batch-add multiple servers to broadcast dossiers, spawns, and taming operations cross-map simultaneously.",
                                            fontSize = 11.sp,
                                            fontFamily = FontFamily.Monospace,
                                            color = ParchmentLight
                                        )
                                    }
                                }

                                // Action Buttons (Add Cluster All Together, Add Multiple Servers)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            isAddingClusterTogether = !isAddingClusterTogether
                                            if (isAddingClusterTogether) isAddingMultipleServers = false
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(36.dp)
                                            .testTag("add_cluster_together_button"),
                                        colors = ButtonDefaults.buttonColors(containerColor = ArkAmber),
                                        shape = RoundedCornerShape(4.dp)
                                    ) {
                                        Icon(Icons.Default.Lan, contentDescription = null, tint = JournalLeatherDark, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("+ ADD CLUSTER", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = JournalLeatherDark)
                                    }

                                    Button(
                                        onClick = {
                                            isAddingMultipleServers = !isAddingMultipleServers
                                            if (isAddingMultipleServers) isAddingClusterTogether = false
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(36.dp)
                                            .testTag("add_multiple_servers_button"),
                                        colors = ButtonDefaults.buttonColors(containerColor = TekCyan),
                                        shape = RoundedCornerShape(4.dp)
                                    ) {
                                        Icon(Icons.Default.Dns, contentDescription = null, tint = JournalLeatherDark, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("+ MULTI SERVERS", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = JournalLeatherDark)
                                    }
                                }

                                // 1. ADD CLUSTER ALL TOGETHER FORM
                                AnimatedVisibility(visible = isAddingClusterTogether) {
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(containerColor = JournalLeatherCard),
                                        shape = RoundedCornerShape(8.dp),
                                        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(ArkAmber.copy(alpha = 0.5f)))
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text(
                                                text = "🌐 ADD YOUR CLUSTER ALL TOGETHER",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                fontFamily = FontFamily.Monospace,
                                                color = ArkAmber
                                            )
                                            Text(
                                                text = "Select all maps included in your cluster to generate and link all servers in a single click.",
                                                fontSize = 10.sp,
                                                color = ParchmentTan
                                            )

                                            Spacer(modifier = Modifier.height(8.dp))

                                            OutlinedTextField(
                                                value = newClusterName,
                                                onValueChange = { newClusterName = it },
                                                label = { Text("Cluster Name", fontSize = 10.sp, color = ArkAmber) },
                                                singleLine = true,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .testTag("cluster_name_input"),
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedTextColor = Color.White,
                                                    unfocusedTextColor = Color.White,
                                                    focusedBorderColor = ArkAmber,
                                                    unfocusedBorderColor = InkBrown
                                                )
                                            )

                                            Spacer(modifier = Modifier.height(6.dp))

                                            OutlinedTextField(
                                                value = newClusterWebhook,
                                                onValueChange = { newClusterWebhook = it },
                                                label = { Text("Cluster Discord Webhook URL", fontSize = 10.sp, color = ArkAmber) },
                                                placeholder = { Text("https://discord.com/api/webhooks/...", fontSize = 10.sp, color = InkFaded) },
                                                singleLine = true,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .testTag("cluster_webhook_input"),
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedTextColor = Color.White,
                                                    unfocusedTextColor = Color.White,
                                                    focusedBorderColor = ArkAmber,
                                                    unfocusedBorderColor = InkBrown
                                                )
                                            )

                                            Spacer(modifier = Modifier.height(8.dp))

                                            Text(
                                                text = "SELECT CLUSTER MAPS (${selectedMapsForCluster.size}/${allArkMaps.size}):",
                                                fontSize = 10.sp,
                                                fontFamily = FontFamily.Monospace,
                                                fontWeight = FontWeight.Bold,
                                                color = ParchmentLight
                                            )

                                            Spacer(modifier = Modifier.height(4.dp))

                                            // Map Selection Chips
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                allArkMaps.take(4).forEach { map ->
                                                    val isSelected = selectedMapsForCluster.contains(map)
                                                    Box(
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .clip(RoundedCornerShape(4.dp))
                                                            .background(if (isSelected) ArkAmber else JournalLeatherDark)
                                                            .border(1.dp, if (isSelected) ArkAmber else InkBrown, RoundedCornerShape(4.dp))
                                                            .clickable {
                                                                selectedMapsForCluster = if (isSelected) {
                                                                    selectedMapsForCluster - map
                                                                } else {
                                                                    selectedMapsForCluster + map
                                                                }
                                                            }
                                                            .padding(vertical = 4.dp),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            text = map.split(" ").last(),
                                                            fontSize = 9.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = if (isSelected) JournalLeatherDark else ParchmentLight
                                                        )
                                                    }
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(4.dp))

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                allArkMaps.drop(4).forEach { map ->
                                                    val isSelected = selectedMapsForCluster.contains(map)
                                                    Box(
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .clip(RoundedCornerShape(4.dp))
                                                            .background(if (isSelected) ArkAmber else JournalLeatherDark)
                                                            .border(1.dp, if (isSelected) ArkAmber else InkBrown, RoundedCornerShape(4.dp))
                                                            .clickable {
                                                                selectedMapsForCluster = if (isSelected) {
                                                                    selectedMapsForCluster - map
                                                                } else {
                                                                    selectedMapsForCluster + map
                                                                }
                                                            }
                                                            .padding(vertical = 4.dp),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            text = map,
                                                            fontSize = 9.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = if (isSelected) JournalLeatherDark else ParchmentLight
                                                        )
                                                    }
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(10.dp))

                                            Button(
                                                onClick = {
                                                    if (selectedMapsForCluster.isEmpty()) {
                                                        Toast.makeText(context, "Please select at least one map", Toast.LENGTH_SHORT).show()
                                                        return@Button
                                                    }
                                                    val created = CommunityPreferencesRepository.addClusterAllTogether(
                                                        clusterName = newClusterName,
                                                        mapNames = selectedMapsForCluster.toList(),
                                                        clusterWebhookUrl = newClusterWebhook,
                                                        clusterTag = newClusterTag
                                                    )
                                                    isAddingClusterTogether = false
                                                    Toast.makeText(context, "Cluster '${created.name}' created with ${created.servers.size} servers!", Toast.LENGTH_LONG).show()
                                                },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(36.dp)
                                                    .testTag("create_cluster_button"),
                                                colors = ButtonDefaults.buttonColors(containerColor = ArkAmber)
                                            ) {
                                                Text("CREATE CLUSTER ALL TOGETHER", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = JournalLeatherDark)
                                            }
                                        }
                                    }
                                }

                                // 2. ADD MULTIPLE SERVERS BATCH FORM
                                AnimatedVisibility(visible = isAddingMultipleServers) {
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(containerColor = JournalLeatherCard),
                                        shape = RoundedCornerShape(8.dp),
                                        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(TekCyan.copy(alpha = 0.5f)))
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text(
                                                text = "📋 BATCH ADD MULTIPLE SERVERS",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                fontFamily = FontFamily.Monospace,
                                                color = TekCyan
                                            )
                                            Text(
                                                text = "Enter or paste multiple servers (one per line, format: ServerName | MapName | WebhookUrl optional):",
                                                fontSize = 10.sp,
                                                color = ParchmentTan
                                            )

                                            Spacer(modifier = Modifier.height(6.dp))

                                            OutlinedTextField(
                                                value = multiServerText,
                                                onValueChange = { multiServerText = it },
                                                label = { Text("Servers List (one per line)", fontSize = 10.sp, color = TekCyan) },
                                                placeholder = {
                                                    Text(
                                                        text = "NA-Island-01 | The Island | https://discord.com/api/webhooks/...\nNA-Aquaria-Deep | Aquaria\nNA-LostColony-Glacier | Lost Colony",
                                                        fontSize = 10.sp,
                                                        fontFamily = FontFamily.Monospace,
                                                        color = InkFaded
                                                    )
                                                },
                                                minLines = 4,
                                                maxLines = 8,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .testTag("multiple_servers_input"),
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedTextColor = Color.White,
                                                    unfocusedTextColor = Color.White,
                                                    focusedBorderColor = TekCyan,
                                                    unfocusedBorderColor = InkBrown
                                                )
                                            )

                                            Spacer(modifier = Modifier.height(10.dp))

                                            Button(
                                                onClick = {
                                                    val lines = multiServerText.lines().map { it.trim() }.filter { it.isNotBlank() }
                                                    if (lines.isEmpty()) {
                                                        Toast.makeText(context, "Please enter at least one server entry", Toast.LENGTH_SHORT).show()
                                                        return@Button
                                                    }
                                                    val newNodes = lines.map { line ->
                                                        val parts = line.split("|").map { it.trim() }
                                                        val name = parts.getOrNull(0) ?: "Server"
                                                        val map = parts.getOrNull(1) ?: "The Island"
                                                        val hook = parts.getOrNull(2) ?: ""
                                                        ArkServerNode(serverName = name, mapName = map, webhookUrl = hook)
                                                    }

                                                    val targetClusterId = multiServerClusterId.ifEmpty {
                                                        clusters.firstOrNull()?.id ?: UUID.randomUUID().toString()
                                                    }

                                                    CommunityPreferencesRepository.addMultipleServersToCluster(targetClusterId, newNodes)
                                                    multiServerText = ""
                                                    isAddingMultipleServers = false
                                                    Toast.makeText(context, "Added ${newNodes.size} servers to cluster!", Toast.LENGTH_SHORT).show()
                                                },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(36.dp)
                                                    .testTag("batch_add_servers_button"),
                                                colors = ButtonDefaults.buttonColors(containerColor = TekCyan)
                                            ) {
                                                Text("ADD SERVERS IN BATCH", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = JournalLeatherDark)
                                            }
                                        }
                                    }
                                }

                                // Cluster List
                                clusters.forEach { cluster ->
                                    ClusterItemCard(
                                        cluster = cluster,
                                        onTestCluster = {
                                            scope.launch {
                                                isTestingConnection = true
                                                val authorTag = if (discordProfile.isLoggedIn) discordProfile.displayTag else null
                                                val res = DiscordIntegrationManager.testClusterConnections(cluster, authorTag)
                                                isTestingConnection = false
                                                statusMessage = res.getOrElse { it.message ?: "Cluster ping failed." }
                                                CommunityPreferencesRepository.updateLastDiscordStatus(statusMessage)
                                            }
                                        },
                                        onBroadcastDossier = {
                                            if (currentCreature != null) {
                                                scope.launch {
                                                    isTransmittingDossier = true
                                                    val authorTag = if (discordProfile.isLoggedIn) discordProfile.displayTag else null
                                                    val res = DiscordIntegrationManager.transmitDossierToCluster(cluster, currentCreature, authorTag)
                                                    isTransmittingDossier = false
                                                    statusMessage = res.getOrElse { it.message ?: "Failed to broadcast to cluster." }
                                                    CommunityPreferencesRepository.updateLastDiscordStatus(statusMessage)
                                                }
                                            } else {
                                                Toast.makeText(context, "Select a dinosaur to broadcast to cluster", Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        onDeleteCluster = {
                                            CommunityPreferencesRepository.removeCluster(cluster.id)
                                            Toast.makeText(context, "Removed cluster '${cluster.name}'", Toast.LENGTH_SHORT).show()
                                        }
                                    )
                                }
                            }
                        }

                        // ==========================================
                        // TAB 3: BROADCAST & TRANSMIT
                        // ==========================================
                        3 -> {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = JournalLeatherCard),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = "TRANSMIT TO DISCORD",
                                        fontSize = 12.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        color = ArkAmber
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "Broadcast Helena's field notes, taming plans, and spawn data to your tribe channels or cluster.",
                                        fontSize = 10.sp,
                                        color = ParchmentTan
                                    )

                                    Spacer(modifier = Modifier.height(10.dp))

                                    // Target Channel Selection
                                    Text(
                                        text = "SELECT TARGET CHANNEL / CLUSTER:",
                                        fontSize = 10.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        color = ParchmentLight
                                    )

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        val isAllSelected = selectedChannelId == "ALL"
                                        Button(
                                            onClick = { selectedChannelId = "ALL" },
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(34.dp)
                                                .testTag("broadcast_all_channels_toggle"),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (isAllSelected) DiscordBlurple else ParchmentDark.copy(alpha = 0.5f)
                                            ),
                                            shape = RoundedCornerShape(4.dp)
                                        ) {
                                            Text(
                                                text = "📢 All (${channels.size})",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isAllSelected) Color.White else ParchmentTan
                                            )
                                        }

                                        channels.take(2).forEach { ch ->
                                            val isSel = selectedChannelId == ch.id
                                            OutlinedButton(
                                                onClick = { selectedChannelId = ch.id },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(34.dp),
                                                colors = ButtonDefaults.outlinedButtonColors(
                                                    contentColor = if (isSel) TekCyan else ParchmentTan
                                                ),
                                                border = ButtonDefaults.outlinedButtonBorder().copy(
                                                    brush = androidx.compose.ui.graphics.SolidColor(if (isSel) TekCyan else InkBrown)
                                                ),
                                                shape = RoundedCornerShape(4.dp)
                                            ) {
                                                Text(
                                                    text = ch.name,
                                                    fontSize = 10.sp,
                                                    maxLines = 1,
                                                    color = if (isSel) TekCyan else ParchmentTan
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))

                                    // Send Current Creature Dossier
                                    if (currentCreature != null) {
                                        Button(
                                            onClick = {
                                                scope.launch {
                                                    isTransmittingDossier = true
                                                    val authorTag = if (discordProfile.isLoggedIn) discordProfile.displayTag else null
                                                    val targetChannels = if (selectedChannelId == "ALL") {
                                                        channels
                                                    } else {
                                                        channels.filter { it.id == selectedChannelId }
                                                    }

                                                    val res = DiscordIntegrationManager.transmitDossierToChannels(
                                                        channels = targetChannels,
                                                        creature = currentCreature,
                                                        senderUsername = authorTag
                                                    )
                                                    isTransmittingDossier = false
                                                    statusMessage = res.getOrElse { it.message ?: "Failed to transmit dossier." }
                                                    CommunityPreferencesRepository.updateLastDiscordStatus(statusMessage)
                                                }
                                            },
                                            enabled = channels.any { it.webhookUrl.isNotBlank() } && !isTransmittingDossier,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(44.dp)
                                                .testTag("transmit_dossier_button"),
                                            colors = ButtonDefaults.buttonColors(containerColor = TekCyan),
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            if (isTransmittingDossier) {
                                                CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White)
                                            } else {
                                                Icon(Icons.Default.Share, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = "Broadcast ${currentCreature.name} Dossier",
                                                    color = Color.White,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    fontFamily = FontFamily.Monospace
                                                )
                                            }
                                        }
                                    } else {
                                        Text(
                                            text = "Select any dinosaur from the dex to broadcast its complete dossier artwork and field lore.",
                                            fontSize = 10.sp,
                                            color = ParchmentTan
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    // Test Connection Ping
                                    OutlinedButton(
                                        onClick = {
                                            scope.launch {
                                                isTestingConnection = true
                                                val authorTag = if (discordProfile.isLoggedIn) discordProfile.displayTag else null
                                                val target = channels.firstOrNull { it.id == selectedChannelId } ?: channels.firstOrNull { it.isDefault } ?: channels.firstOrNull()
                                                if (target != null) {
                                                    val res = DiscordIntegrationManager.testDiscordConnection(
                                                        webhookUrl = target.webhookUrl,
                                                        channelName = target.name,
                                                        senderUsername = authorTag
                                                    )
                                                    statusMessage = res.getOrElse { it.message ?: "Test failed" }
                                                } else {
                                                    statusMessage = "Please add at least one webhook URL first."
                                                }
                                                isTestingConnection = false
                                                CommunityPreferencesRepository.updateLastDiscordStatus(statusMessage)
                                            }
                                        },
                                        enabled = channels.any { it.webhookUrl.isNotBlank() } && !isTestingConnection,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(40.dp)
                                            .testTag("test_discord_button"),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ArkAmber),
                                        border = ButtonDefaults.outlinedButtonBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(ArkAmber)),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        if (isTestingConnection) {
                                            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = ArkAmber)
                                        } else {
                                            Icon(Icons.Default.Send, contentDescription = null, tint = ArkAmber, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Send Test Ping", fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Live Status Output Card
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(ParchmentDark.copy(alpha = 0.6f))
                            .border(1.dp, InkBrown.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                            .padding(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (statusMessage.startsWith("✅")) Icons.Default.CheckCircle else Icons.Default.Sync,
                                contentDescription = null,
                                tint = if (statusMessage.startsWith("✅")) DiscordGreen else ArkAmber,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = statusMessage,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                color = ParchmentLight
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ClusterItemCard(
    cluster: ArkCluster,
    onTestCluster: () -> Unit,
    onBroadcastDossier: () -> Unit,
    onDeleteCluster: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = JournalLeatherCard),
        shape = RoundedCornerShape(8.dp),
        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(ArkAmber.copy(alpha = 0.35f)))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Hub, contentDescription = null, tint = ArkAmber, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = cluster.name,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Box(
                    modifier = Modifier
                        .background(DiscordBlurple.copy(alpha = 0.2f), RoundedCornerShape(3.dp))
                        .border(1.dp, DiscordBlurple, RoundedCornerShape(3.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "${cluster.serverCount} SERVERS",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = DiscordBlurple
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Map Badges
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                cluster.activeMaps.forEach { mapName ->
                    Box(
                        modifier = Modifier
                            .background(JournalLeatherDark, RoundedCornerShape(3.dp))
                            .border(0.6.dp, InkBrown, RoundedCornerShape(3.dp))
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = mapName,
                            fontSize = 8.sp,
                            fontFamily = FontFamily.Monospace,
                            color = ParchmentTan
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedButton(
                    onClick = onTestCluster,
                    modifier = Modifier
                        .weight(1f)
                        .height(32.dp)
                        .testTag("test_cluster_button"),
                    shape = RoundedCornerShape(4.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ArkAmber)
                ) {
                    Text("📡 Ping Cluster", fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                }

                Button(
                    onClick = onBroadcastDossier,
                    modifier = Modifier
                        .weight(1f)
                        .height(32.dp)
                        .testTag("broadcast_cluster_button"),
                    shape = RoundedCornerShape(4.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = TekCyan)
                ) {
                    Text("📢 Broadcast", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = JournalLeatherDark)
                }

                IconButton(
                    onClick = onDeleteCluster,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFFF6B6B), modifier = Modifier.size(14.dp))
                }
            }
        }
    }
}

@Composable
fun ChannelItemCard(
    channel: DiscordWebhookChannel,
    onTest: () -> Unit,
    onSetDefault: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = JournalLeatherCard),
        shape = RoundedCornerShape(6.dp),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = androidx.compose.ui.graphics.SolidColor(
                if (channel.isDefault) TekCyan else InkBrown.copy(alpha = 0.5f)
            )
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = channel.name,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    if (channel.isDefault) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .background(TekCyan, RoundedCornerShape(2.dp))
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        ) {
                            Text(text = "PRIMARY", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = JournalLeatherDark)
                        }
                    }
                }
                Text(
                    text = if (channel.webhookUrl.isNotBlank()) "Webhook connected" else "No URL set",
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    color = if (channel.webhookUrl.isNotBlank()) DiscordGreen else InkFaded
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (!channel.isDefault) {
                    OutlinedButton(
                        onClick = onSetDefault,
                        modifier = Modifier.height(28.dp),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text("Set Primary", fontSize = 9.sp, color = ParchmentTan)
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                }

                IconButton(
                    onClick = onTest,
                    modifier = Modifier.size(28.dp),
                    enabled = channel.webhookUrl.isNotBlank()
                ) {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = "Test Ping",
                        tint = if (channel.webhookUrl.isNotBlank()) ArkAmber else InkFaded,
                        modifier = Modifier.size(14.dp)
                    )
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = Color(0xFFFF6B6B),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}
