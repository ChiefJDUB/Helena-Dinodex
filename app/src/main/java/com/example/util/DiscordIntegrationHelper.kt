package com.example.util

import android.content.Context
import android.content.Intent
import com.example.data.CreatureEntity

/**
 * Utility for exporting and formatting Ark dossier entries and taming data
 * for Discord servers and Discord webhooks.
 *
 * This provides:
 * 1. Rich Discord Markdown generator for instant sharing via Android Intent.
 * 2. Discord Webhook Embed JSON builder (embeds title, color, fields, and author).
 * 3. Discord Bot Slash Command specification (/dossier, /tame, /spawn).
 */
object DiscordIntegrationHelper {

    /**
     * Formats an Ark Creature dossier into Discord-compliant Markdown
     * with headers, bold labels, bullet points, and codeblocks for admin commands.
     */
    fun formatDossierForDiscord(creature: CreatureEntity): String {
        val dietEmoji = when (creature.diet.lowercase()) {
            "carnivore" -> "🥩"
            "herbivore" -> "🌿"
            "piscivore" -> "🐟"
            else -> "🍖"
        }

        val temperamentEmoji = when (creature.temperament.lowercase()) {
            "aggressive" -> "⚔️"
            "docile" -> "🕊️"
            "territorial" -> "🛡️"
            "opportunistic" -> "👀"
            else -> "⚠️"
        }

        return buildString {
            appendLine("📜 **ARK DOSSIER: ${creature.name.uppercase()}**")
            appendLine("*(${creature.speciesName})*")
            appendLine()
            appendLine("> **Diet:** $dietEmoji ${creature.diet}")
            appendLine("> **Temperament:** $temperamentEmoji ${creature.temperament}")
            appendLine("> **Taming Method:** 🎯 ${creature.tamingMethod}")
            appendLine("> **Preferred Food:** 🍲 ${creature.preferredFood}")
            appendLine("> **Torpor Depletion:** ⚡ ${creature.torporDepletionRate}")
            appendLine("> **Saddle:** 🎒 Level ${creature.saddleLevel} (${creature.saddleCrafting})")
            if (creature.isModded) {
                appendLine("> **Mod Origin:** 🧩 ${creature.modName} (CurseForge ID: ${creature.modId})")
            }
            appendLine()
            appendLine("**📖 Wild Dossier Note:**")
            appendLine("_${creature.wildNotes.take(400)}${if (creature.wildNotes.length > 400) "..." else ""}_")
            appendLine()
            appendLine("**🏹 Taming Strategy & Tips:**")
            appendLine("${creature.tamingStrategy.take(300)}${if (creature.tamingStrategy.length > 300) "..." else ""}")
            appendLine()
            appendLine("**💻 Admin Spawn Command:**")
            appendLine("```sh")
            appendLine(creature.spawnCommand)
            appendLine("```")
            appendLine("*Exported from Ark Survival Ascended Explorer Journal*")
        }
    }

    /**
     * Formats a taming calculator estimate for Discord.
     */
    fun formatTamingCalcForDiscord(
        creature: CreatureEntity,
        level: Int,
        tamingRate: Float,
        foodAmount: Int,
        torporTimeSec: Int,
        tranqDarts: Int
    ): String {
        val minutes = torporTimeSec / 60
        val seconds = torporTimeSec % 60
        val timeFormatted = String.format("%02d:%02d", minutes, seconds)

        return buildString {
            appendLine("🎯 **ARK TAMING ESTIMATE: ${creature.name.uppercase()} (Lv $level)**")
            appendLine("⚙️ Multiplier: **${tamingRate}x** | Method: **${creature.tamingMethod}**")
            appendLine()
            appendLine("• **Required Food:** ~$foodAmount x ${creature.preferredFood}")
            appendLine("• **Tranq Darts Needed:** ~$tranqDarts shots (Base Torpor: ${creature.baseTorpor + (level * 25)})")
            appendLine("• **Torpor Buffer:** ~$timeFormatted before waking")
            appendLine("• **Depletion Rate:** ${creature.torporDepletionRate}")
            appendLine()
            appendLine("💡 *Taming Tip:* ${creature.tamingStrategy.take(200)}...")
        }
    }

    /**
     * Share formatted text directly to Discord (or any chat app) using Android's share sheet.
     */
    fun shareToDiscord(context: Context, formattedText: String) {
        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, formattedText)
            type = "text/plain"
        }
        val shareIntent = Intent.createChooser(sendIntent, "Share Ark Dossier to Discord / Tribe")
        context.startActivity(shareIntent)
    }

    /**
     * Builds a Discord Webhook JSON Embed payload ready to POST to a Discord channel webhook URL.
     * Uses color matching the creature's diet:
     * - Carnivore: 0xBA1B1B (Crimson)
     * - Herbivore: 0x2E7D32 (Forest Green)
     * - Piscivore / Tek: 0x00BCD4 (Cyan)
     * - Omnivore: 0xE67E22 (Amber Orange)
     */
    fun buildDiscordWebhookJson(creature: CreatureEntity): String {
        val colorInt = when (creature.diet.lowercase()) {
            "carnivore" -> 0xBA1B1B
            "herbivore" -> 0x2E7D32
            "piscivore" -> 0x00BCD4
            else -> 0xE67E22
        }

        // Escape JSON string helper
        fun escape(s: String): String = s.replace("\"", "\\\"").replace("\n", "\\n")

        return """
        {
          "username": "Ark Dossier Bot",
          "embeds": [
            {
              "title": "${escape(creature.name)} (${escape(creature.speciesName)})",
              "description": "${escape(creature.wildNotes.take(300))}...",
              "color": $colorInt,
              "fields": [
                {
                  "name": "🥩 Diet",
                  "value": "${escape(creature.diet)}",
                  "inline": true
                },
                {
                  "name": "⚔️ Temperament",
                  "value": "${escape(creature.temperament)}",
                  "inline": true
                },
                {
                  "name": "🎯 Taming Method",
                  "value": "${escape(creature.tamingMethod)}",
                  "inline": true
                },
                {
                  "name": "🍲 Preferred Food",
                  "value": "${escape(creature.preferredFood)}",
                  "inline": false
                },
                {
                  "name": "🎒 Saddle Level",
                  "value": "Lv ${creature.saddleLevel} (${escape(creature.saddleCrafting)})",
                  "inline": true
                },
                {
                  "name": "⚡ Torpor Depletion",
                  "value": "${escape(creature.torporDepletionRate)}",
                  "inline": true
                },
                {
                  "name": "💻 Spawn Command",
                  "value": "```sh\n${escape(creature.spawnCommand)}\n```",
                  "inline": false
                }
              ],
              "footer": {
                "text": "Ark Survival Ascended Dossier • ${if (creature.isModded) escape(creature.modName) else "Official Island/Scorched"}"
              }
            }
          ]
        }
        """.trimIndent()
    }
}
