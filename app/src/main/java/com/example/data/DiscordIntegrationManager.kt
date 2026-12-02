package com.example.data

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

object DiscordIntegrationManager {

    private const val TAG = "DiscordIntegration"

    /**
     * Validates whether a given URL is a valid Discord webhook endpoint.
     */
    fun isValidWebhookUrl(webhookUrl: String): Boolean {
        val clean = webhookUrl.trim()
        return clean.startsWith("https://discord.com/api/webhooks/") ||
               clean.startsWith("https://discordapp.com/api/webhooks/")
    }

    /**
     * Sends a connection test message to verify the Discord Webhook URL.
     */
    suspend fun testDiscordConnection(
        webhookUrl: String,
        channelName: String = "Tribe Channel",
        senderUsername: String? = null
    ): Result<String> = withContext(Dispatchers.IO) {
        val cleanUrl = webhookUrl.trim()
        if (cleanUrl.isEmpty()) {
            return@withContext Result.failure(IllegalArgumentException("Please enter a valid Discord Webhook URL."))
        }
        if (!isValidWebhookUrl(cleanUrl)) {
            return@withContext Result.failure(IllegalArgumentException("Invalid Discord Webhook URL format."))
        }

        try {
            val author = if (!senderUsername.isNullOrBlank()) senderUsername else "Helena Walker Journal"
            val jsonPayload = JSONObject().apply {
                put("username", author)
                put("avatar_url", "https://ark.wiki.gg/images/Dossier_Rex.png")
                put(
                    "content",
                    "🦖 **Helena Dex Connected to $channelName!**\nDiscord integration test successful from Ark Ascended Helena Dex. Ready to broadcast dinosaur dossiers and taming orders!"
                )
            }

            val responseCode = executePost(cleanUrl, jsonPayload.toString())
            if (responseCode in 200..299) {
                Result.success("✅ Connected successfully to $channelName! Test ping delivered.")
            } else {
                Result.failure(Exception("Discord Webhook responded with HTTP $responseCode."))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Discord webhook test failed", e)
            Result.failure(e)
        }
    }

    /**
     * Transmits a complete Helena Walker dossier with species stats, abilities, and official high-res artwork to Discord.
     */
    suspend fun transmitDossierToDiscord(
        webhookUrl: String,
        creature: CreatureEntity,
        senderUsername: String? = null
    ): Result<String> = withContext(Dispatchers.IO) {
        val cleanUrl = webhookUrl.trim()
        if (cleanUrl.isEmpty()) {
            return@withContext Result.failure(IllegalArgumentException("Discord Webhook URL is not configured."))
        }

        try {
            val embed = JSONObject().apply {
                put("title", "📖 HELENA DOSSIER: ${creature.name.uppercase()}")
                put(
                    "description",
                    "**Scientific Name:** *${creature.speciesName}*\n" +
                    "**Epoch:** ${creature.timePeriod}  •  **Temperament:** ${creature.temperament}\n\n" +
                    creature.wildNotes.take(300) + if (creature.wildNotes.length > 300) "..." else ""
                )
                put("color", 0xC4A45A) // Ark Amber color

                val fields = JSONArray().apply {
                    put(JSONObject().apply {
                        put("name", "🍖 Diet")
                        put("value", creature.diet)
                        put("inline", true)
                    })
                    put(JSONObject().apply {
                        put("name", "🎯 Taming Method")
                        put("value", creature.tamingMethod)
                        put("inline", true)
                    })
                    put(JSONObject().apply {
                        put("name", "🫐 Preferred Food")
                        put("value", creature.preferredFood.take(60))
                        put("inline", true)
                    })
                    put(JSONObject().apply {
                        put("name", "🪑 Saddle")
                        put("value", "Level ${creature.saddleLevel} (${creature.saddleCrafting.take(45)})")
                        put("inline", false)
                    })
                    put(JSONObject().apply {
                        put("name", "⚡ Special Abilities")
                        put("value", creature.specialAbilities.take(180))
                        put("inline", false)
                    })
                    put(JSONObject().apply {
                        put("name", "💻 Spawn Command")
                        put("value", "`${creature.spawnCommand}`")
                        put("inline", false)
                    })
                }
                put("fields", fields)

                // High-resolution dossier artwork or Steam UGC image
                val imageUrl = creature.dossierUrl
                    ?: com.example.ui.components.getOfficialDossierUrl(creature)
                    ?: "https://ark.wiki.gg/images/Dossier_Rex.png"

                put("image", JSONObject().apply {
                    put("url", imageUrl)
                })

                val footerText = if (!senderUsername.isNullOrBlank()) {
                    "Ark Ascended Helena Dex • Shared by $senderUsername"
                } else {
                    "Ark Ascended Helena Dex • Transmitted to Tribe Channel"
                }
                put("footer", JSONObject().apply {
                    put("text", footerText)
                })
            }

            val author = if (!senderUsername.isNullOrBlank()) senderUsername else "Helena Walker Explorer"
            val payload = JSONObject().apply {
                put("username", author)
                put("avatar_url", "https://ark.wiki.gg/images/Dossier_Rex.png")
                put("embeds", JSONArray().apply { put(embed) })
            }

            val responseCode = executePost(cleanUrl, payload.toString())
            if (responseCode in 200..299) {
                Result.success("✅ Successfully transmitted ${creature.name} dossier to Discord!")
            } else {
                Result.failure(Exception("Discord Webhook returned HTTP $responseCode."))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to transmit dossier to Discord", e)
            Result.failure(e)
        }
    }

    /**
     * Transmits a complete dossier to multiple Discord webhook channels simultaneously.
     */
    suspend fun transmitDossierToChannels(
        channels: List<DiscordWebhookChannel>,
        creature: CreatureEntity,
        senderUsername: String? = null
    ): Result<String> = withContext(Dispatchers.IO) {
        val validChannels = channels.filter { isValidWebhookUrl(it.webhookUrl) }
        if (validChannels.isEmpty()) {
            return@withContext Result.failure(IllegalArgumentException("No valid Discord Webhook URLs configured."))
        }

        var successCount = 0
        val successfulChannelNames = mutableListOf<String>()
        val failureMessages = mutableListOf<String>()

        for (channel in validChannels) {
            val res = transmitDossierToDiscord(channel.webhookUrl, creature, senderUsername)
            if (res.isSuccess) {
                successCount++
                successfulChannelNames.add(channel.name)
            } else {
                failureMessages.add("${channel.name}: ${res.exceptionOrNull()?.message}")
            }
        }

        if (successCount > 0) {
            val msg = "✅ Transmitted ${creature.name} to $successCount channel(s): ${successfulChannelNames.joinToString(", ")}"
            Result.success(msg)
        } else {
            Result.failure(Exception("Failed to transmit to channels: ${failureMessages.joinToString("; ")}"))
        }
    }

    /**
     * Transmits a calculated taming plan (kibble, darts, torpor timing) to the Discord channel.
     */
    suspend fun transmitTamingPlanToDiscord(
        webhookUrl: String,
        creature: CreatureEntity,
        targetLevel: Int,
        foodName: String,
        foodCount: Int,
        tranqDarts: Int,
        narcotics: Int,
        tameTimeMinutes: Int,
        senderUsername: String? = null
    ): Result<String> = withContext(Dispatchers.IO) {
        val cleanUrl = webhookUrl.trim()
        if (cleanUrl.isEmpty()) {
            return@withContext Result.failure(IllegalArgumentException("Discord Webhook URL is not configured."))
        }

        try {
            val embed = JSONObject().apply {
                put("title", "🎯 TAMING OPERATION: ${creature.name.uppercase()} (LVL $targetLevel)")
                put("description", "Tribe taming checklist calculated via **Helena Dex Taming Overseer**.")
                put("color", 0x0099CC) // Tek Cyan

                val fields = JSONArray().apply {
                    put(JSONObject().apply {
                        put("name", "Primary Food")
                        put("value", "$foodCount x $foodName")
                        put("inline", true)
                    })
                    put(JSONObject().apply {
                        put("name", "Tranq Darts")
                        put("value", "$tranqDarts x Darts")
                        put("inline", true)
                    })
                    put(JSONObject().apply {
                        put("name", "Narcotics")
                        put("value", "$narcotics x Narcotics")
                        put("inline", true)
                    })
                    put(JSONObject().apply {
                        put("name", "Estimated Duration")
                        put("value", "~$tameTimeMinutes minutes")
                        put("inline", true)
                    })
                    put(JSONObject().apply {
                        put("name", "Base Torpor")
                        put("value", "${creature.baseTorpor} (${creature.torporDepletionRate} depletion)")
                        put("inline", true)
                    })
                }
                put("fields", fields)

                val footerText = if (!senderUsername.isNullOrBlank()) {
                    "Ark Ascended Helena Dex • Taming plan by $senderUsername"
                } else {
                    "Ark Ascended Helena Dex • Taming Overseer"
                }
                put("footer", JSONObject().apply {
                    put("text", footerText)
                })
            }

            val author = if (!senderUsername.isNullOrBlank()) senderUsername else "Helena Dex Taming Overseer"
            val payload = JSONObject().apply {
                put("username", author)
                put("embeds", JSONArray().apply { put(embed) })
            }

            val responseCode = executePost(cleanUrl, payload.toString())
            if (responseCode in 200..299) {
                Result.success("✅ Taming plan posted to Discord tribe channel!")
            } else {
                Result.failure(Exception("Discord Webhook returned HTTP $responseCode."))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to send taming plan to Discord", e)
            Result.failure(e)
        }
    }

    /**
     * Transmits a taming plan to multiple Discord webhook channels simultaneously.
     */
    suspend fun transmitTamingPlanToChannels(
        channels: List<DiscordWebhookChannel>,
        creature: CreatureEntity,
        targetLevel: Int,
        foodName: String,
        foodCount: Int,
        tranqDarts: Int,
        narcotics: Int,
        tameTimeMinutes: Int,
        senderUsername: String? = null
    ): Result<String> = withContext(Dispatchers.IO) {
        val validChannels = channels.filter { isValidWebhookUrl(it.webhookUrl) }
        if (validChannels.isEmpty()) {
            return@withContext Result.failure(IllegalArgumentException("No valid Discord Webhook URLs configured."))
        }

        var successCount = 0
        val successfulChannelNames = mutableListOf<String>()

        for (channel in validChannels) {
            val res = transmitTamingPlanToDiscord(
                webhookUrl = channel.webhookUrl,
                creature = creature,
                targetLevel = targetLevel,
                foodName = foodName,
                foodCount = foodCount,
                tranqDarts = tranqDarts,
                narcotics = narcotics,
                tameTimeMinutes = tameTimeMinutes,
                senderUsername = senderUsername
            )
            if (res.isSuccess) {
                successCount++
                successfulChannelNames.add(channel.name)
            }
        }

        if (successCount > 0) {
            Result.success("✅ Taming plan posted to $successCount channel(s): ${successfulChannelNames.joinToString(", ")}")
        } else {
            Result.failure(Exception("Failed to post taming plan to channels."))
        }
    }

    /**
     * Transmits a dinosaur dossier across an entire Ark Cluster to all its server webhooks simultaneously.
     */
    suspend fun transmitDossierToCluster(
        cluster: ArkCluster,
        creature: CreatureEntity,
        senderUsername: String? = null
    ): Result<String> = withContext(Dispatchers.IO) {
        val targetUrls = mutableListOf<Pair<String, String>>()
        if (isValidWebhookUrl(cluster.defaultWebhookUrl)) {
            targetUrls.add(cluster.name to cluster.defaultWebhookUrl)
        }
        for (server in cluster.servers) {
            if (isValidWebhookUrl(server.webhookUrl) && server.webhookUrl != cluster.defaultWebhookUrl) {
                targetUrls.add("${server.serverName} (${server.mapName})" to server.webhookUrl)
            }
        }

        if (targetUrls.isEmpty()) {
            return@withContext Result.failure(IllegalArgumentException("No valid webhooks configured for cluster '${cluster.name}'."))
        }

        var successCount = 0
        val delivered = mutableListOf<String>()

        for ((label, url) in targetUrls) {
            val res = transmitDossierToDiscord(url, creature, senderUsername)
            if (res.isSuccess) {
                successCount++
                delivered.add(label)
            }
        }

        if (successCount > 0) {
            Result.success("✅ Dossier broadcast to $successCount cluster node(s): ${delivered.joinToString(", ")}")
        } else {
            Result.failure(Exception("Failed to transmit dossier to cluster nodes."))
        }
    }

    /**
     * Tests connectivity to all webhooks in an Ark Cluster.
     */
    suspend fun testClusterConnections(
        cluster: ArkCluster,
        senderUsername: String? = null
    ): Result<String> = withContext(Dispatchers.IO) {
        val targetUrls = mutableListOf<Pair<String, String>>()
        if (isValidWebhookUrl(cluster.defaultWebhookUrl)) {
            targetUrls.add("${cluster.name} (Cluster Webhook)" to cluster.defaultWebhookUrl)
        }
        for (server in cluster.servers) {
            if (isValidWebhookUrl(server.webhookUrl) && server.webhookUrl != cluster.defaultWebhookUrl) {
                targetUrls.add("${server.serverName} [${server.mapName}]" to server.webhookUrl)
            }
        }

        if (targetUrls.isEmpty()) {
            return@withContext Result.failure(IllegalArgumentException("Please set a valid webhook URL for '${cluster.name}' or its servers."))
        }

        var successCount = 0
        val pinged = mutableListOf<String>()

        for ((label, url) in targetUrls) {
            val res = testDiscordConnection(url, label, senderUsername)
            if (res.isSuccess) {
                successCount++
                pinged.add(label)
            }
        }

        if (successCount > 0) {
            Result.success("✅ Cluster verified: Ping delivered to $successCount node(s) (${pinged.joinToString(", ")})")
        } else {
            Result.failure(Exception("Cluster ping failed for all nodes."))
        }
    }

    private fun executePost(urlString: String, jsonBody: String): Int {
        val url = URL(urlString)
        val conn = url.openConnection() as HttpURLConnection
        return try {
            conn.connectTimeout = 8000
            conn.readTimeout = 8000
            conn.requestMethod = "POST"
            conn.setRequestProperty("Content-Type", "application/json")
            conn.setRequestProperty("User-Agent", "ArkAscended-HelenaDex-Android/2.0")
            conn.doOutput = true

            OutputStreamWriter(conn.outputStream).use { writer ->
                writer.write(jsonBody)
                writer.flush()
            }

            conn.responseCode
        } finally {
            conn.disconnect()
        }
    }
}
