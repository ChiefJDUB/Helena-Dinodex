package com.example.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.util.UUID

/**
 * Represents a single Discord Webhook Channel configuration (e.g. #taming-ops, #tribe-logs).
 */
data class DiscordWebhookChannel(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val webhookUrl: String,
    val isDefault: Boolean = false
)

/**
 * Represents an Ark server within a multi-server Cluster.
 */
data class ArkServerNode(
    val id: String = UUID.randomUUID().toString(),
    val serverName: String,
    val mapName: String,
    val webhookUrl: String = "",
    val isOnline: Boolean = true
)

/**
 * Represents an entire Ark Cluster (e.g. "Main CrossArk Cluster") grouping multiple maps/servers.
 */
data class ArkCluster(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val clusterTag: String = "CROSS-ARK",
    val servers: List<ArkServerNode> = emptyList(),
    val defaultWebhookUrl: String = ""
) {
    val serverCount: Int get() = servers.size
    val activeMaps: List<String> get() = servers.map { it.mapName }.distinct()
}

/**
 * Represents an authenticated or connected Discord user profile.
 */
data class DiscordUserProfile(
    val isLoggedIn: Boolean = false,
    val username: String = "",
    val discriminator: String = "0000",
    val tribeName: String = "Alpha Tribe",
    val avatarUrl: String = "",
    val serverName: String = "Ark Ascended Official"
) {
    val displayTag: String
        get() = if (username.isNotBlank()) {
            if (discriminator.isNotBlank() && discriminator != "0000") "$username#$discriminator" else "@$username"
        } else "Not Logged In"
}

/**
 * Combined community & creator support preferences.
 */
data class CommunityPreferences(
    val cashtag: String = "ChiefJDUB",
    val donationNote: String = "Support Helena Dex Development & Server Hosting",
    val discordChannels: List<DiscordWebhookChannel> = emptyList(),
    val clusters: List<ArkCluster> = emptyList(),
    val discordProfile: DiscordUserProfile = DiscordUserProfile(),
    val discordInviteUrl: String = "https://discord.gg/arkascended",
    val autoShareTamedToDiscord: Boolean = false,
    val lastDiscordStatus: String = "Ready to connect",
    val customApkDownloadUrl: String = "",
    val aiStudioAppletId: String = "c77d7b8a-2393-449e-a219-3adcf5c3521a",
    val creatorPinHash: String = "",
    val creatorDisplayName: String = "ChiefJDUB"
) {
    // Backward-compatible properties for single-webhook code paths
    val discordWebhookUrl: String
        get() = discordChannels.firstOrNull { it.isDefault }?.webhookUrl
            ?: discordChannels.firstOrNull()?.webhookUrl
            ?: ""

    val discordTribeName: String
        get() = if (discordProfile.tribeName.isNotBlank()) {
            discordProfile.tribeName
        } else "Alpha Tribe"

    val totalClusterServers: Int
        get() = clusters.sumOf { it.servers.size }
}

object CommunityPreferencesRepository {

    private const val PREFS_NAME = "ark_helena_community_prefs"
    private const val KEY_CASHTAG = "key_cashtag"
    private const val KEY_DONATION_NOTE = "key_donation_note"
    private const val KEY_DISCORD_WEBHOOK = "key_discord_webhook"
    private const val KEY_DISCORD_CHANNELS = "key_discord_channels"
    private const val KEY_DISCORD_CLUSTERS = "key_discord_clusters"
    private const val KEY_DISCORD_TRIBE = "key_discord_tribe"
    private const val KEY_DISCORD_INVITE = "key_discord_invite"
    private const val KEY_AUTO_SHARE = "key_auto_share"
    private const val KEY_LAST_STATUS = "key_last_status"
    private const val KEY_CUSTOM_APK_DOWNLOAD_URL = "key_custom_apk_download_url"
    private const val KEY_CREATOR_PIN_HASH = "key_creator_pin_hash"
    private const val KEY_CREATOR_DISPLAY_NAME = "key_creator_display_name"

    // Discord Login Keys
    private const val KEY_DISCORD_LOGGED_IN = "key_discord_logged_in"
    private const val KEY_DISCORD_USERNAME = "key_discord_username"
    private const val KEY_DISCORD_DISCRIMINATOR = "key_discord_discriminator"
    private const val KEY_DISCORD_AVATAR = "key_discord_avatar"
    private const val KEY_DISCORD_SERVER = "key_discord_server"

    private var sharedPrefs: SharedPreferences? = null

    private val _preferences = MutableStateFlow(CommunityPreferences())
    val preferences: StateFlow<CommunityPreferences> = _preferences
    val preferencesFlow: StateFlow<CommunityPreferences> get() = _preferences

    operator fun invoke(context: Context): CommunityPreferencesRepository {
        init(context)
        return this
    }

    fun init(context: Context) {
        if (sharedPrefs == null) {
            sharedPrefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            loadPreferences()
        }
    }

    fun resetForTesting(context: Context) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().clear().apply()
        sharedPrefs = prefs
        _preferences.value = CommunityPreferences()
        loadPreferences()
    }

    private fun loadPreferences() {
        val prefs = sharedPrefs ?: return
        val cashtag = prefs.getString(KEY_CASHTAG, "ChiefJDUB") ?: "ChiefJDUB"
        val note = prefs.getString(KEY_DONATION_NOTE, "Support Helena Dex Development & Server Hosting") ?: ""
        val legacyWebhook = prefs.getString(KEY_DISCORD_WEBHOOK, "") ?: ""
        val tribe = prefs.getString(KEY_DISCORD_TRIBE, "Alpha Tribe") ?: "Alpha Tribe"
        val invite = prefs.getString(KEY_DISCORD_INVITE, "https://discord.gg/arkascended") ?: "https://discord.gg/arkascended"
        val autoShare = prefs.getBoolean(KEY_AUTO_SHARE, false)
        val status = prefs.getString(KEY_LAST_STATUS, "Ready to connect") ?: "Ready to connect"

        // Load Multiple Channels from JSON
        val channelsJson = prefs.getString(KEY_DISCORD_CHANNELS, null)
        val loadedChannels = mutableListOf<DiscordWebhookChannel>()
        if (!channelsJson.isNullOrBlank()) {
            try {
                val arr = JSONArray(channelsJson)
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    loadedChannels.add(
                        DiscordWebhookChannel(
                            id = obj.optString("id", UUID.randomUUID().toString()),
                            name = obj.optString("name", "Channel ${i + 1}"),
                            webhookUrl = obj.optString("webhookUrl", ""),
                            isDefault = obj.optBoolean("isDefault", i == 0)
                        )
                    )
                }
            } catch (e: Exception) {
                android.util.Log.e("CommunityPrefs", "Error parsing channels json", e)
            }
        }

        // Migrate legacy single webhook if channels list is empty
        if (loadedChannels.isEmpty()) {
            if (legacyWebhook.isNotBlank()) {
                loadedChannels.add(
                    DiscordWebhookChannel(
                        id = UUID.randomUUID().toString(),
                        name = "#taming-ops",
                        webhookUrl = legacyWebhook,
                        isDefault = true
                    )
                )
            } else {
                loadedChannels.add(
                    DiscordWebhookChannel(
                        id = UUID.randomUUID().toString(),
                        name = "#taming-ops",
                        webhookUrl = "",
                        isDefault = true
                    )
                )
            }
        }

        // Load Clusters from JSON
        val clustersJson = prefs.getString(KEY_DISCORD_CLUSTERS, null)
        val loadedClusters = mutableListOf<ArkCluster>()
        if (!clustersJson.isNullOrBlank()) {
            try {
                val arr = JSONArray(clustersJson)
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val serversArr = obj.optJSONArray("servers") ?: JSONArray()
                    val serverList = mutableListOf<ArkServerNode>()
                    for (j in 0 until serversArr.length()) {
                        val sObj = serversArr.getJSONObject(j)
                        serverList.add(
                            ArkServerNode(
                                id = sObj.optString("id", UUID.randomUUID().toString()),
                                serverName = sObj.optString("serverName", "Server ${j + 1}"),
                                mapName = sObj.optString("mapName", "The Island"),
                                webhookUrl = sObj.optString("webhookUrl", ""),
                                isOnline = sObj.optBoolean("isOnline", true)
                            )
                        )
                    }
                    loadedClusters.add(
                        ArkCluster(
                            id = obj.optString("id", UUID.randomUUID().toString()),
                            name = obj.optString("name", "Ark Cluster"),
                            clusterTag = obj.optString("clusterTag", "CROSS-ARK"),
                            servers = serverList,
                            defaultWebhookUrl = obj.optString("defaultWebhookUrl", "")
                        )
                    )
                }
            } catch (e: Exception) {
                android.util.Log.e("CommunityPrefs", "Error parsing clusters json", e)
            }
        }

        // If clusters are empty, seed default realistic cluster with requested maps
        if (loadedClusters.isEmpty()) {
            loadedClusters.add(
                ArkCluster(
                    id = UUID.randomUUID().toString(),
                    name = "Official CrossArk Cluster",
                    clusterTag = "CROSS-ARK",
                    defaultWebhookUrl = loadedChannels.firstOrNull()?.webhookUrl ?: "",
                    servers = listOf(
                        ArkServerNode(serverName = "NA-Island-101", mapName = "The Island", webhookUrl = loadedChannels.firstOrNull()?.webhookUrl ?: ""),
                        ArkServerNode(serverName = "NA-Aquaria-Abyss", mapName = "Aquaria", webhookUrl = ""),
                        ArkServerNode(serverName = "NA-LostColony-Ice", mapName = "Lost Colony", webhookUrl = ""),
                        ArkServerNode(serverName = "NA-Thaloria-Sky", mapName = "Thaloria", webhookUrl = "")
                    )
                )
            )
        }

        // Load Discord Login Profile
        val isLoggedIn = prefs.getBoolean(KEY_DISCORD_LOGGED_IN, false)
        val username = prefs.getString(KEY_DISCORD_USERNAME, "") ?: ""
        val discriminator = prefs.getString(KEY_DISCORD_DISCRIMINATOR, "0000") ?: "0000"
        val avatar = prefs.getString(KEY_DISCORD_AVATAR, "") ?: ""
        val server = prefs.getString(KEY_DISCORD_SERVER, "Ark Ascended Official") ?: "Ark Ascended Official"

        val profile = DiscordUserProfile(
            isLoggedIn = isLoggedIn,
            username = username,
            discriminator = discriminator,
            tribeName = tribe,
            avatarUrl = avatar,
            serverName = server
        )

        val customApk = prefs.getString(KEY_CUSTOM_APK_DOWNLOAD_URL, "") ?: ""
        val creatorPinHash = prefs.getString(KEY_CREATOR_PIN_HASH, "") ?: ""
        val creatorDisplayName = prefs.getString(KEY_CREATOR_DISPLAY_NAME, "ChiefJDUB") ?: "ChiefJDUB"

        _preferences.value = CommunityPreferences(
            cashtag = cashtag.removePrefix("$").trim(),
            donationNote = note,
            discordChannels = loadedChannels,
            clusters = loadedClusters,
            discordProfile = profile,
            discordInviteUrl = invite,
            autoShareTamedToDiscord = autoShare,
            lastDiscordStatus = status,
            customApkDownloadUrl = customApk,
            creatorPinHash = creatorPinHash,
            creatorDisplayName = creatorDisplayName
        )
    }

    private fun persistChannels(channels: List<DiscordWebhookChannel>) {
        val prefs = sharedPrefs ?: return
        val arr = JSONArray()
        channels.forEach { ch ->
            val obj = JSONObject().apply {
                put("id", ch.id)
                put("name", ch.name)
                put("webhookUrl", ch.webhookUrl)
                put("isDefault", ch.isDefault)
            }
            arr.put(obj)
        }
        prefs.edit().putString(KEY_DISCORD_CHANNELS, arr.toString()).apply()
        val defaultUrl = channels.firstOrNull { it.isDefault }?.webhookUrl ?: channels.firstOrNull()?.webhookUrl ?: ""
        prefs.edit().putString(KEY_DISCORD_WEBHOOK, defaultUrl).apply()
    }

    private fun persistClusters(clusters: List<ArkCluster>) {
        val prefs = sharedPrefs ?: return
        val arr = JSONArray()
        clusters.forEach { cluster ->
            val sArr = JSONArray()
            cluster.servers.forEach { s ->
                sArr.put(JSONObject().apply {
                    put("id", s.id)
                    put("serverName", s.serverName)
                    put("mapName", s.mapName)
                    put("webhookUrl", s.webhookUrl)
                    put("isOnline", s.isOnline)
                })
            }
            val obj = JSONObject().apply {
                put("id", cluster.id)
                put("name", cluster.name)
                put("clusterTag", cluster.clusterTag)
                put("defaultWebhookUrl", cluster.defaultWebhookUrl)
                put("servers", sArr)
            }
            arr.put(obj)
        }
        prefs.edit().putString(KEY_DISCORD_CLUSTERS, arr.toString()).apply()
    }

    // --- Cluster & Multi-Server API ---

    /**
     * Adds an entire Ark cluster all together with the specified maps in one operation.
     */
    fun addClusterAllTogether(
        clusterName: String,
        mapNames: List<String>,
        clusterWebhookUrl: String = "",
        clusterTag: String = "CROSS-ARK"
    ): ArkCluster {
        val cleanName = clusterName.trim().ifEmpty { "Ark Cluster" }
        val cleanWebhook = clusterWebhookUrl.trim()
        val cleanTag = clusterTag.trim().ifEmpty { "CROSS-ARK" }

        val serverNodes = mapNames.map { map ->
            val cleanMap = map.trim()
            ArkServerNode(
                id = UUID.randomUUID().toString(),
                serverName = "${cleanName.replace(" ", "")}-$cleanMap",
                mapName = cleanMap,
                webhookUrl = cleanWebhook,
                isOnline = true
            )
        }

        val newCluster = ArkCluster(
            id = UUID.randomUUID().toString(),
            name = cleanName,
            clusterTag = cleanTag,
            servers = serverNodes,
            defaultWebhookUrl = cleanWebhook
        )

        val current = _preferences.value.clusters.toMutableList()
        current.add(newCluster)
        persistClusters(current)

        // Also add the cluster channel into discordChannels if webhook provided
        if (cleanWebhook.isNotBlank()) {
            addDiscordWebhookChannel("#cluster-${cleanName.lowercase().replace(" ", "-")}", cleanWebhook)
        }

        _preferences.value = _preferences.value.copy(clusters = current)
        return newCluster
    }

    /**
     * Adds multiple servers at once to an existing cluster or creates a new cluster.
     */
    fun addMultipleServersToCluster(
        clusterId: String,
        servers: List<ArkServerNode>
    ) {
        val currentClusters = _preferences.value.clusters.toMutableList()
        val index = currentClusters.indexOfFirst { it.id == clusterId }

        if (index >= 0) {
            val existing = currentClusters[index]
            val updatedServers = existing.servers.toMutableList().apply { addAll(servers) }
            currentClusters[index] = existing.copy(servers = updatedServers)
        } else {
            // Create new cluster if ID not found
            val newCluster = ArkCluster(
                id = clusterId,
                name = "New Cluster",
                servers = servers
            )
            currentClusters.add(newCluster)
        }

        persistClusters(currentClusters)
        _preferences.value = _preferences.value.copy(clusters = currentClusters)
    }

    fun removeCluster(clusterId: String) {
        val updated = _preferences.value.clusters.filter { it.id != clusterId }
        persistClusters(updated)
        _preferences.value = _preferences.value.copy(clusters = updated)
    }

    fun removeServerFromCluster(clusterId: String, serverId: String) {
        val current = _preferences.value.clusters.map { cluster ->
            if (cluster.id == clusterId) {
                cluster.copy(servers = cluster.servers.filter { it.id != serverId })
            } else cluster
        }
        persistClusters(current)
        _preferences.value = _preferences.value.copy(clusters = current)
    }

    fun updateServerWebhook(clusterId: String, serverId: String, webhookUrl: String) {
        val current = _preferences.value.clusters.map { cluster ->
            if (cluster.id == clusterId) {
                val updatedServers = cluster.servers.map { s ->
                    if (s.id == serverId) s.copy(webhookUrl = webhookUrl.trim()) else s
                }
                cluster.copy(servers = updatedServers)
            } else cluster
        }
        persistClusters(current)
        _preferences.value = _preferences.value.copy(clusters = current)
    }

    // --- Channel Management API ---

    fun addDiscordWebhookChannel(name: String, webhookUrl: String): DiscordWebhookChannel {
        val cleanName = if (name.startsWith("#")) name.trim() else "#${name.trim()}"
        val cleanUrl = webhookUrl.trim()
        val current = _preferences.value.discordChannels.toMutableList()
        val isFirst = current.isEmpty()
        val newChannel = DiscordWebhookChannel(
            id = UUID.randomUUID().toString(),
            name = if (cleanName.length > 1) cleanName else "#channel-${current.size + 1}",
            webhookUrl = cleanUrl,
            isDefault = isFirst
        )
        current.add(newChannel)
        persistChannels(current)
        _preferences.value = _preferences.value.copy(discordChannels = current)
        return newChannel
    }

    fun removeDiscordWebhookChannel(channelId: String) {
        val current = _preferences.value.discordChannels.filter { it.id != channelId }
        val updated = if (current.isNotEmpty() && current.none { it.isDefault }) {
            current.mapIndexed { idx, ch -> if (idx == 0) ch.copy(isDefault = true) else ch }
        } else current
        persistChannels(updated)
        _preferences.value = _preferences.value.copy(discordChannels = updated)
    }

    fun updateDiscordWebhookChannel(channelId: String, name: String, webhookUrl: String) {
        val cleanName = if (name.startsWith("#")) name.trim() else "#${name.trim()}"
        val cleanUrl = webhookUrl.trim()
        val updated = _preferences.value.discordChannels.map { ch ->
            if (ch.id == channelId) {
                ch.copy(name = cleanName, webhookUrl = cleanUrl)
            } else ch
        }
        persistChannels(updated)
        _preferences.value = _preferences.value.copy(discordChannels = updated)
    }

    fun setDefaultDiscordWebhookChannel(channelId: String) {
        val updated = _preferences.value.discordChannels.map { ch ->
            ch.copy(isDefault = ch.id == channelId)
        }
        persistChannels(updated)
        _preferences.value = _preferences.value.copy(discordChannels = updated)
    }

    // --- Discord User Login / Profile API ---

    fun loginDiscord(
        username: String,
        discriminator: String = "0000",
        tribeName: String = "Alpha Tribe",
        serverName: String = "Ark Ascended Official",
        avatarUrl: String = ""
    ) {
        val cleanUser = username.removePrefix("@").trim()
        val cleanDisc = discriminator.trim().ifEmpty { "0000" }
        val cleanTribe = tribeName.trim().ifEmpty { "Alpha Tribe" }
        val cleanServer = serverName.trim().ifEmpty { "Ark Ascended Official" }

        val profile = DiscordUserProfile(
            isLoggedIn = true,
            username = cleanUser,
            discriminator = cleanDisc,
            tribeName = cleanTribe,
            avatarUrl = avatarUrl,
            serverName = cleanServer
        )

        sharedPrefs?.edit()?.apply {
            putBoolean(KEY_DISCORD_LOGGED_IN, true)
            putString(KEY_DISCORD_USERNAME, cleanUser)
            putString(KEY_DISCORD_DISCRIMINATOR, cleanDisc)
            putString(KEY_DISCORD_TRIBE, cleanTribe)
            putString(KEY_DISCORD_SERVER, cleanServer)
            putString(KEY_DISCORD_AVATAR, avatarUrl)
            apply()
        }

        _preferences.value = _preferences.value.copy(discordProfile = profile)
    }

    fun logoutDiscord() {
        val emptyProfile = DiscordUserProfile(isLoggedIn = false)
        sharedPrefs?.edit()?.apply {
            putBoolean(KEY_DISCORD_LOGGED_IN, false)
            putString(KEY_DISCORD_USERNAME, "")
            putString(KEY_DISCORD_DISCRIMINATOR, "0000")
            putString(KEY_DISCORD_AVATAR, "")
            apply()
        }
        _preferences.value = _preferences.value.copy(discordProfile = emptyProfile)
    }

    // --- Cash App & Legacy Community API ---

    fun updateCashtag(newCashtag: String) {
        val clean = newCashtag.removePrefix("$").trim()
        sharedPrefs?.edit()?.putString(KEY_CASHTAG, clean)?.apply()
        _preferences.value = _preferences.value.copy(cashtag = clean)
    }

    fun updateDonationNote(note: String) {
        sharedPrefs?.edit()?.putString(KEY_DONATION_NOTE, note)?.apply()
        _preferences.value = _preferences.value.copy(donationNote = note)
    }

    fun updateDiscordWebhook(url: String) {
        val clean = url.trim()
        val channels = _preferences.value.discordChannels
        if (channels.isEmpty()) {
            addDiscordWebhookChannel("#general", clean)
        } else {
            val defaultId = channels.firstOrNull { it.isDefault }?.id ?: channels.first().id
            updateDiscordWebhookChannel(defaultId, channels.first { it.id == defaultId }.name, clean)
        }
    }

    fun updateDiscordTribeName(name: String) {
        val clean = name.trim()
        sharedPrefs?.edit()?.putString(KEY_DISCORD_TRIBE, clean)?.apply()
        val currentProfile = _preferences.value.discordProfile
        _preferences.value = _preferences.value.copy(
            discordProfile = currentProfile.copy(tribeName = clean)
        )
    }

    fun updateDiscordInviteUrl(url: String) {
        val clean = url.trim()
        sharedPrefs?.edit()?.putString(KEY_DISCORD_INVITE, clean)?.apply()
        _preferences.value = _preferences.value.copy(discordInviteUrl = clean)
    }

    fun updateDiscordSettings(webhookUrl: String, tribeName: String, inviteUrl: String) {
        updateDiscordWebhook(webhookUrl)
        updateDiscordTribeName(tribeName)
        updateDiscordInviteUrl(inviteUrl)
    }

    fun toShareText(): String {
        val p = _preferences.value
        return "🦖 Ark Ascended Helena Dex Community Hub\n" +
               "💸 Cash App: https://cash.app/\$${p.cashtag}\n" +
               "💬 Discord Tribe: ${p.discordInviteUrl}\n" +
               "Note: ${p.donationNote}"
    }

    fun updateLastDiscordStatus(status: String) {
        sharedPrefs?.edit()?.putString(KEY_LAST_STATUS, status)?.apply()
        _preferences.value = _preferences.value.copy(lastDiscordStatus = status)
    }

    fun updateCustomApkDownloadUrl(url: String) {
        val clean = url.trim()
        sharedPrefs?.edit()?.putString(KEY_CUSTOM_APK_DOWNLOAD_URL, clean)?.apply()
        _preferences.value = _preferences.value.copy(customApkDownloadUrl = clean)
    }

    fun hashCreatorPin(pin: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(pin.trim().toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    fun setCreatorPin(pin: String, creatorName: String = "ChiefJDUB") {
        val cleanPin = pin.trim()
        if (cleanPin.length < 4) return
        val hashed = hashCreatorPin(cleanPin)
        val cleanName = creatorName.trim().ifBlank { "ChiefJDUB" }
        sharedPrefs?.edit()
            ?.putString(KEY_CREATOR_PIN_HASH, hashed)
            ?.putString(KEY_CREATOR_DISPLAY_NAME, cleanName)
            ?.apply()
        _preferences.value = _preferences.value.copy(
            creatorPinHash = hashed,
            creatorDisplayName = cleanName
        )
    }

    fun verifyCreatorPin(pin: String): Boolean {
        val storedHash = _preferences.value.creatorPinHash
        if (storedHash.isBlank()) return false
        return hashCreatorPin(pin) == storedHash
    }
}
