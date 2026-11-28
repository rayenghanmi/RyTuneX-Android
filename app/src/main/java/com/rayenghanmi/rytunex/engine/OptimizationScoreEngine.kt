package com.rayenghanmi.rytunex.engine

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import com.rayenghanmi.rytunex.model.*
import com.rayenghanmi.rytunex.theme.SemanticAmber
import com.rayenghanmi.rytunex.theme.SemanticBlue
import com.rayenghanmi.rytunex.theme.SemanticGreen
import com.rayenghanmi.rytunex.theme.SemanticPurple

object OptimizationScoreEngine {

    fun calculateScore(
        deviceInfo: DeviceInfo,
        systemState: SystemTuningState?,
        debloatApps: List<DebloatApp>?,
        isShizukuReady: Boolean
    ): OptimizationScoreReport {
        val recommendations = mutableListOf<ScoreRecommendation>()

        // -------------------------------------------------------------
        // Pillar 1: System Tuning & Hygiene (Max 25 pts)
        // -------------------------------------------------------------
        var tuningPts = 0
        val tuningHighlights = mutableListOf<String>()

        if (systemState?.isAggressiveDozeEnabled == true || systemState?.isAppStandbyEnabled == true) {
            tuningPts += 5
            tuningHighlights.add("Deep Sleep & App Standby active (+5)")
        } else {
            recommendations.add(
                ScoreRecommendation(
                    id = "rec_doze",
                    title = "Enable Aggressive Doze",
                    description = "Cut overnight battery drain by putting CPU clusters into deep sleep within 30s of screen-off.",
                    pointsGain = 5,
                    actionLabel = "Tune Doze",
                    actionType = RecommendationActionType.NAVIGATE_OPTIMIZATIONS
                )
            )
        }

        if (systemState?.isAppFreezerEnabled != false) {
            tuningPts += 4
            tuningHighlights.add("Cached Apps Freezer active (+4)")
        } else {
            recommendations.add(
                ScoreRecommendation(
                    id = "rec_freezer",
                    title = "Enable Cached Apps Freezer",
                    description = "Freeze CPU execution of background apps using Linux cgroups v2 to conserve power.",
                    pointsGain = 4,
                    actionLabel = "Enable Freezer",
                    actionType = RecommendationActionType.NAVIGATE_OPTIMIZATIONS
                )
            )
        }

        if ((systemState?.animationScale ?: 1.0f) <= 0.5f) {
            tuningPts += 4
            tuningHighlights.add("Animation scale optimized to 0.5x (+4)")
        } else {
            recommendations.add(
                ScoreRecommendation(
                    id = "rec_anim",
                    title = "Speed Up Window Animations",
                    description = "Switch animation duration scale to 0.5x for snappy, immediate navigation transitions.",
                    pointsGain = 4,
                    actionLabel = "Speed Up",
                    actionType = RecommendationActionType.NAVIGATE_OPTIMIZATIONS
                )
            )
        }

        if (systemState?.dnsProvider != null && systemState.dnsProvider != DnsProvider.STOCK_OFF) {
            tuningPts += 4
            tuningHighlights.add("Private Encrypted DNS configured (+4)")
        } else {
            recommendations.add(
                ScoreRecommendation(
                    id = "rec_dns",
                    title = "Enable Private Encrypted DNS",
                    description = "Block intrusive ads and trackers system-wide via AdGuard or Cloudflare DNS-over-TLS.",
                    pointsGain = 4,
                    actionLabel = "Configure DNS",
                    actionType = RecommendationActionType.NAVIGATE_OPTIMIZATIONS
                )
            )
        }

        if (systemState?.isTouchBoostEnabled == true) {
            tuningPts += 4
            tuningHighlights.add("Touchscreen Latency Boost enabled (+4)")
        } else {
            recommendations.add(
                ScoreRecommendation(
                    id = "rec_touch",
                    title = "Enable Touch Latency Boost",
                    description = "Maximize pointer tracking speed and lower gesture delay thresholds for near-instant touch response.",
                    pointsGain = 4,
                    actionLabel = "Boost Touch",
                    actionType = RecommendationActionType.NAVIGATE_OPTIMIZATIONS
                )
            )
        }

        if (systemState?.isLoggingSuppressed == true) {
            tuningPts += 4
            tuningHighlights.add("Crash dumps & error telemetry blocked (+4)")
        } else {
            recommendations.add(
                ScoreRecommendation(
                    id = "rec_logs",
                    title = "Block Error Logging & Telemetry",
                    description = "Suppress continuous crash dump writes to NAND flash to reduce storage wear and I/O latency.",
                    pointsGain = 4,
                    actionLabel = "Block Logs",
                    actionType = RecommendationActionType.NAVIGATE_OPTIMIZATIONS
                )
            )
        }

        val tuningPillar = PillarScore(
            name = "System Tuning",
            score = tuningPts.coerceIn(0, 25),
            maxScore = 25,
            icon = Icons.Rounded.Tune,
            color = SemanticGreen,
            summary = "$tuningPts / 25 points from active deep system tweaks",
            highlights = tuningHighlights
        )

        // -------------------------------------------------------------
        // Pillar 2: Bloatware Defense & Privilege (Max 25 pts)
        // -------------------------------------------------------------
        var debloatPts = 0
        val debloatHighlights = mutableListOf<String>()

        if (isShizukuReady) {
            debloatPts += 10
            debloatHighlights.add("Privileged ADB service authorized (+10)")
        } else {
            recommendations.add(
                ScoreRecommendation(
                    id = "rec_shizuku",
                    title = "Authorize Shizuku Privileges",
                    description = "Connect via Wireless Debugging to unlock privileged package debloating and kernel adjustments.",
                    pointsGain = 10,
                    actionLabel = "Authorize",
                    actionType = RecommendationActionType.REQUEST_SHIZUKU
                )
            )
        }

        if (debloatApps != null) {
            val pendingRecommended = debloatApps.count {
                it.isInstalled && it.isEnabled && it.recommendation == UadRecommendation.RECOMMENDED && it.isSystem
            }
            val debloatedCount = debloatApps.count { !it.isInstalled || !it.isEnabled }

            if (pendingRecommended == 0) {
                debloatPts += 15
                debloatHighlights.add("Zero recommended bloatware remaining on device (+15)")
            } else if (pendingRecommended in 1..3) {
                debloatPts += 10
                debloatHighlights.add("$pendingRecommended bloatware apps detected ($debloatedCount removed) (+10)")
                recommendations.add(
                    ScoreRecommendation(
                        id = "rec_debloat",
                        title = "Remove $pendingRecommended Bloatware Apps",
                        description = "Uninstall or freeze pre-installed OEM tracker packages to reclaim background memory.",
                        pointsGain = 5,
                        actionLabel = "Debloat Apps",
                        actionType = RecommendationActionType.NAVIGATE_DEBLOAT
                    )
                )
            } else {
                debloatPts += 5
                debloatHighlights.add("$pendingRecommended bloatware apps still installed (+5)")
                recommendations.add(
                    ScoreRecommendation(
                        id = "rec_debloat",
                        title = "Debloat $pendingRecommended Recommended Apps",
                        description = "Clean pre-installed carrier and OEM bloatware to free background CPU and battery.",
                        pointsGain = 10,
                        actionLabel = "Debloat Apps",
                        actionType = RecommendationActionType.NAVIGATE_DEBLOAT
                    )
                )
            }
        } else {
            debloatPts += 12
            debloatHighlights.add("App defense baseline active (+12)")
        }

        val debloatPillar = PillarScore(
            name = "Bloatware Defense",
            score = debloatPts.coerceIn(0, 25),
            maxScore = 25,
            icon = Icons.Rounded.Shield,
            color = SemanticBlue,
            summary = "$debloatPts / 25 points from package hygiene & privileges",
            highlights = debloatHighlights
        )

        // -------------------------------------------------------------
        // Pillar 3: Battery & Standby Health (Max 25 pts)
        // -------------------------------------------------------------
        var batteryPts = 0
        val batteryHighlights = mutableListOf<String>()

        val healthPct = deviceInfo.battery.healthPercent ?: 95f
        if (healthPct >= 80f) {
            batteryPts += 12
            batteryHighlights.add("Battery health condition ${healthPct.toInt()}% (+12)")
        } else if (healthPct >= 70f) {
            batteryPts += 8
            batteryHighlights.add("Battery health moderate at ${healthPct.toInt()}% (+8)")
        } else {
            batteryPts += 5
            batteryHighlights.add("Battery degraded at ${healthPct.toInt()}% (+5)")
        }

        val temp = deviceInfo.battery.tempCelsius
        if (temp > 42f) {
            batteryPts += 4
            batteryHighlights.add("Elevated thermal load (${String.format(java.util.Locale.US, "%.1f", temp)}°C) (+4)")
            recommendations.add(
                ScoreRecommendation(
                    id = "rec_warm",
                    title = "Device Running Warm (${String.format(java.util.Locale.US, "%.1f", temp)}°C)",
                    description = "Audit rogue CPU wake locks and background processes holding partial power locks.",
                    pointsGain = 4,
                    actionLabel = "Spot Wakelocks",
                    actionType = RecommendationActionType.OPEN_WAKELOCKS
                )
            )
        } else {
            batteryPts += 8
            batteryHighlights.add("Optimal battery temperature & thermal headroom (+8)")
        }

        if (systemState?.isRadioSaverEnabled == true) {
            batteryPts += 5
            batteryHighlights.add("Wi-Fi & Bluetooth radio saver active (+5)")
        } else {
            batteryPts += 2
            batteryHighlights.add("Background radio scanning unconstrained (+2)")
            recommendations.add(
                ScoreRecommendation(
                    id = "rec_radio",
                    title = "Enable Radio Power Saver",
                    description = "Disable continuous background Wi-Fi and Bluetooth beacon scans to extend standby endurance.",
                    pointsGain = 3,
                    actionLabel = "Save Radio",
                    actionType = RecommendationActionType.NAVIGATE_OPTIMIZATIONS
                )
            )
        }

        val batteryPillar = PillarScore(
            name = "Battery & Standby",
            score = batteryPts.coerceIn(0, 25),
            maxScore = 25,
            icon = Icons.Rounded.BatteryChargingFull,
            color = SemanticAmber,
            summary = "$batteryPts / 25 points from cell condition & thermal health",
            highlights = batteryHighlights
        )

        // -------------------------------------------------------------
        // Pillar 4: Memory & Performance Headroom (Max 25 pts)
        // -------------------------------------------------------------
        var memoryPts = 0
        val memoryHighlights = mutableListOf<String>()

        val totalRamGb = deviceInfo.memory.totalRamBytes / (1024f * 1024f * 1024f)
        if (totalRamGb >= 5.5f) {
            memoryPts += 8
            memoryHighlights.add("Generous physical RAM capacity (${String.format(java.util.Locale.US, "%.0f", totalRamGb)}GB) (+8)")
        } else if (totalRamGb >= 3.5f) {
            memoryPts += 6
            memoryHighlights.add("Balanced physical RAM capacity (${String.format(java.util.Locale.US, "%.0f", totalRamGb)}GB) (+6)")
        } else if (totalRamGb > 0f) {
            memoryPts += 4
            memoryHighlights.add("Constrained physical RAM capacity (${String.format(java.util.Locale.US, "%.0f", totalRamGb)}GB) (+4)")
        } else {
            memoryPts += 6
        }

        val ramUsed = deviceInfo.memory.usedPercent
        if (ramUsed > 85f) {
            memoryPts += 4
            memoryHighlights.add("High memory pressure (${ramUsed.toInt()}% used) (+4)")
            recommendations.add(
                ScoreRecommendation(
                    id = "rec_trim_ram",
                    title = "Trim Runtime RAM (${ramUsed.toInt()}% Used)",
                    description = "Purge cached background processes to recover active physical memory headroom.",
                    pointsGain = 4,
                    actionLabel = "Trim RAM",
                    actionType = RecommendationActionType.RUN_RAM_TRIM
                )
            )
        } else {
            memoryPts += 8
            memoryHighlights.add("Stable memory headroom & low pressure (+8)")
        }

        if (systemState?.isPhantomBypassed == true) {
            memoryPts += 5
            memoryHighlights.add("Phantom Process Killer bypassed (+5)")
        } else {
            memoryPts += 2
            recommendations.add(
                ScoreRecommendation(
                    id = "rec_phantom",
                    title = "Bypass Phantom Process Killer",
                    description = "Prevent Android 12+ from silently terminating multi-process apps and background services.",
                    pointsGain = 3,
                    actionLabel = "Bypass",
                    actionType = RecommendationActionType.NAVIGATE_OPTIMIZATIONS
                )
            )
        }

        if (systemState?.isVulkanRendererEnabled == true) {
            memoryPts += 4
            memoryHighlights.add("Vulkan graphics UI acceleration active (+4)")
        } else {
            memoryPts += 1
            recommendations.add(
                ScoreRecommendation(
                    id = "rec_vulkan",
                    title = "Enable Vulkan UI Rendering",
                    description = "Force the system UI pipeline to render via Vulkan for reduced GPU driver overhead.",
                    pointsGain = 3,
                    actionLabel = "Enable Vulkan",
                    actionType = RecommendationActionType.NAVIGATE_OPTIMIZATIONS
                )
            )
        }

        val memoryPillar = PillarScore(
            name = "Memory & Headroom",
            score = memoryPts.coerceIn(0, 25),
            maxScore = 25,
            icon = Icons.Rounded.Memory,
            color = SemanticPurple,
            summary = "$memoryPts / 25 points from RAM headroom & runtime execution",
            highlights = memoryHighlights
        )

        // -------------------------------------------------------------
        // Overall Score & Grade
        // -------------------------------------------------------------
        val total = (tuningPillar.score + debloatPillar.score + batteryPillar.score + memoryPillar.score).coerceIn(0, 100)

        val grade = when {
            total >= 88 -> HealthGrade.OPTIMAL
            total >= 72 -> HealthGrade.GREAT
            total >= 52 -> HealthGrade.MODERATE
            else -> HealthGrade.NEEDS_TUNING
        }

        // Sort recommendations by points gain descending (highest impact first)
        val sortedRecs = recommendations.sortedByDescending { it.pointsGain }

        return OptimizationScoreReport(
            totalScore = total,
            grade = grade,
            tuningPillar = tuningPillar,
            debloatPillar = debloatPillar,
            batteryPillar = batteryPillar,
            memoryPillar = memoryPillar,
            recommendations = sortedRecs
        )
    }
}
