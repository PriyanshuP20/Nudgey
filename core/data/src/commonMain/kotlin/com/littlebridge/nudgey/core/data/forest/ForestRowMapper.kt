package com.littlebridge.nudgey.core.data.forest

import com.littlebridge.nudgey.core.database.focus.Forest_account
import com.littlebridge.nudgey.core.database.focus.Forest_tree
import com.littlebridge.nudgey.core.domain.forest.CompletedForestTree
import com.littlebridge.nudgey.core.domain.forest.ForestSpecies
import com.littlebridge.nudgey.core.domain.forest.ForestState
import com.littlebridge.nudgey.core.domain.forest.GrowthRules

internal fun forestState(
    account: Forest_account?,
    trees: List<Forest_tree>,
): ForestState {
    val rules = if (account?.rule_version == GrowthRules.V1.version.toLong()) {
        GrowthRules.V1
    } else {
        GrowthRules.V1
    }
    return ForestState(
        rules = rules,
        completed = trees.map { row ->
            CompletedForestTree(
                index = row.tree_index.toInt(),
                species = when (val id = row.species) {
                    // Pre-release rows used "willow" before the launch species
                    // set was aligned with the master art specification (birch).
                    "willow" -> ForestSpecies.BIRCH
                    else -> ForestSpecies.entries.firstOrNull { it.id == id } ?: ForestSpecies.OAK
                },
                plantedAtEpochMs = row.planted_at_epoch_ms ?: row.completed_at_epoch_ms,
                completedAtEpochMs = row.completed_at_epoch_ms,
                allocatedSessions = row.allocated_sessions,
                allocatedSeconds = row.allocated_seconds,
                rulesVersion = row.rule_version.toInt(),
            )
        },
        bankSessions = account?.session_bank ?: 0,
        bankSeconds = account?.seconds_bank ?: 0,
        totalSessions = account?.total_sessions ?: 0,
        totalSeconds = account?.total_seconds ?: 0,
        plantedAtEpochMs = account?.planted_at_epoch_ms,
        lastEffectiveTime = account?.last_applied_at_epoch_ms ?: 0,
    )
}
