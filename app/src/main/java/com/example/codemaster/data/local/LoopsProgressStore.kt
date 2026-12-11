package com.example.codemaster.data.local

import android.content.Context
import android.content.SharedPreferences

/**
 * Snapshot of persisted Loops progress, earned rewards, and stage unlocks.
 */
data class LoopsProgressSnapshot(
    val coins: Int = 0,
    val stage1Completed: Boolean = false,
    val stage1Stars: Int = 0,
    val stage2Completed: Boolean = false,
    val stage2Stars: Int = 0,
    val stage3Completed: Boolean = false,
    val stage3Stars: Int = 0,
    val stage4Completed: Boolean = false,
    val stage4Stars: Int = 0,
    val stage5Completed: Boolean = false,
    val stage5Stars: Int = 0,
    val highestUnlockedStage: Int = 1,
    val unlockedBadges: Set<String> = emptySet(),
    val stage1RewardClaimed: Boolean = false,
    val stage2RewardClaimed: Boolean = false,
    val stage3RewardClaimed: Boolean = false,
    val stage4RewardClaimed: Boolean = false,
    val stage5RewardClaimed: Boolean = false
)

/**
 * Result returned when recording a stage completion, indicating whether
 * first-time rewards were newly granted or already claimed on a previous run.
 */
data class StageCompletionRewardResult(
    val newlyAwardedCoins: Int,
    val newlyUnlockedBadge: String?,
    val starsEarned: Int,
    val totalCoins: Int,
    val isFirstCompletion: Boolean,
    val unlockedStage: Int
)

/**
 * Persistence contract for Loops module progress, coins, stars, badges, and stage unlocks.
 */
interface LoopsProgressStore {
    fun loadProgress(): LoopsProgressSnapshot
    fun recordStageCompletion(
        stageNumber: Int,
        stars: Int,
        coinsReward: Int,
        badgeName: String
    ): StageCompletionRewardResult
}

/**
 * SharedPreferences-backed [LoopsProgressStore] using the same local persistence pattern
 * as [AuthSessionStore], ensuring progress and rewards survive app restarts and prevent
 * duplicate coin/badge grants on replay.
 */
class SharedPrefsLoopsProgressStore(
    context: Context,
    private val userScopeKey: String = DEFAULT_USER_SCOPE
) : LoopsProgressStore {

    private val prefs: SharedPreferences = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    override fun loadProgress(): LoopsProgressSnapshot {
        val badges = prefs.getStringSet(scopedKey(KEY_BADGES), emptySet()).orEmpty().toSet()
        return LoopsProgressSnapshot(
            coins = prefs.getInt(scopedKey(KEY_COINS), 0),
            stage1Completed = prefs.getBoolean(stageCompletedKey(1), false),
            stage1Stars = prefs.getInt(stageStarsKey(1), 0),
            stage2Completed = prefs.getBoolean(stageCompletedKey(2), false),
            stage2Stars = prefs.getInt(stageStarsKey(2), 0),
            stage3Completed = prefs.getBoolean(stageCompletedKey(3), false),
            stage3Stars = prefs.getInt(stageStarsKey(3), 0),
            stage4Completed = prefs.getBoolean(stageCompletedKey(4), false),
            stage4Stars = prefs.getInt(stageStarsKey(4), 0),
            stage5Completed = prefs.getBoolean(stageCompletedKey(5), false),
            stage5Stars = prefs.getInt(stageStarsKey(5), 0),
            highestUnlockedStage = prefs.getInt(scopedKey(KEY_HIGHEST_UNLOCKED_STAGE), 1).coerceAtLeast(1),
            unlockedBadges = badges,
            stage1RewardClaimed = prefs.getBoolean(stageRewardClaimedKey(1), false),
            stage2RewardClaimed = prefs.getBoolean(stageRewardClaimedKey(2), false),
            stage3RewardClaimed = prefs.getBoolean(stageRewardClaimedKey(3), false),
            stage4RewardClaimed = prefs.getBoolean(stageRewardClaimedKey(4), false),
            stage5RewardClaimed = prefs.getBoolean(stageRewardClaimedKey(5), false)
        )
    }

    override fun recordStageCompletion(
        stageNumber: Int,
        stars: Int,
        coinsReward: Int,
        badgeName: String
    ): StageCompletionRewardResult {
        val alreadyClaimed = prefs.getBoolean(stageRewardClaimedKey(stageNumber), false)
        val currentCoins = prefs.getInt(scopedKey(KEY_COINS), 0)
        val currentBadges = prefs.getStringSet(scopedKey(KEY_BADGES), emptySet()).orEmpty().toMutableSet()
        val currentStars = prefs.getInt(stageStarsKey(stageNumber), 0)
        val currentHighest = prefs.getInt(scopedKey(KEY_HIGHEST_UNLOCKED_STAGE), 1)

        val awardedCoins = if (!alreadyClaimed) coinsReward else 0
        val newTotalCoins = currentCoins + awardedCoins
        val unlockedNewBadge = if (!alreadyClaimed && badgeName.isNotBlank() && badgeName !in currentBadges) {
            currentBadges.add(badgeName)
            badgeName
        } else {
            if (badgeName.isNotBlank()) currentBadges.add(badgeName)
            null
        }
        val nextUnlockedStage = maxOf(currentHighest, stageNumber + 1)
        val bestStars = maxOf(currentStars, stars)

        prefs.edit()
            .putInt(scopedKey(KEY_COINS), newTotalCoins)
            .putStringSet(scopedKey(KEY_BADGES), currentBadges)
            .putBoolean(stageCompletedKey(stageNumber), true)
            .putInt(stageStarsKey(stageNumber), bestStars)
            .putBoolean(stageRewardClaimedKey(stageNumber), true)
            .putInt(scopedKey(KEY_HIGHEST_UNLOCKED_STAGE), nextUnlockedStage)
            .commit()

        return StageCompletionRewardResult(
            newlyAwardedCoins = awardedCoins,
            newlyUnlockedBadge = unlockedNewBadge,
            starsEarned = stars,
            totalCoins = newTotalCoins,
            isFirstCompletion = !alreadyClaimed,
            unlockedStage = nextUnlockedStage
        )
    }

    private fun scopedKey(base: String): String = "${userScopeKey}_$base"
    private fun stageCompletedKey(stageNumber: Int): String = scopedKey("stage_${stageNumber}_completed")
    private fun stageStarsKey(stageNumber: Int): String = scopedKey("stage_${stageNumber}_stars")
    private fun stageRewardClaimedKey(stageNumber: Int): String = scopedKey("stage_${stageNumber}_reward_claimed")

    private companion object {
        const val PREFS_NAME = "codemaster_loops_progress"
        const val DEFAULT_USER_SCOPE = "default"
        const val KEY_COINS = "coins"
        const val KEY_BADGES = "unlocked_badges"
        const val KEY_HIGHEST_UNLOCKED_STAGE = "highest_unlocked_stage"
    }
}
