package com.example.data

import androidx.annotation.Keep
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.BerryContainer
import com.example.ui.theme.BerryCoral
import com.example.ui.theme.BerryOnContainer
import com.example.ui.theme.LeafContainer
import com.example.ui.theme.LeafGreen
import com.example.ui.theme.LeafOnContainer
import com.example.ui.theme.PlumContainer
import com.example.ui.theme.PlumLavender
import com.example.ui.theme.PlumOnContainer
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyContainer
import com.example.ui.theme.SkyOnContainer
import com.example.ui.theme.SproutMintContainer
import com.example.ui.theme.SproutOnMint
import com.example.ui.theme.SproutTeal
import com.example.ui.theme.SunnyCreamContainer
import com.example.ui.theme.SunnyMarigold
import com.example.ui.theme.SunnyOnCream
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Keep
@IgnoreExtraProperties
data class KidProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val ageGroup: String = AgeGroup.AGE_7_9.name,
    val avatarKey: String = "fox",
    val colorKey: String = "teal",
    val totalStars: Long = 0L,
    val dailyStarsEarned: Long = 0L,
    val dailyGoalStars: Long = 15L,
    val dailyGoalDate: String = "",
    val currentStreak: Long = 0L,
    val bestStreak: Long = 0L,
    val totalSolved: Long = 0L,
    val totalCorrect: Long = 0L,
    val gamesPlayed: Long = 0L,
    val bestBubbleScore: Long = 0L,
    val lastPlayedDate: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedAgeGroup: AgeGroup
        get() = AgeGroup.fromKey(ageGroup)

    val accuracyPercent: Int
        get() = if (totalSolved <= 0L) 0 else ((totalCorrect * 100L) / totalSolved).toInt().coerceIn(0, 100)

    fun effectiveDailyStars(today: String = DateUtils.todayIso()): Int {
        return if (dailyGoalDate == today) dailyStarsEarned.toInt() else 0
    }
}

@Keep
@IgnoreExtraProperties
data class GameSession(
    @DocumentId val id: String = "",
    val userId: String = "",
    val kidId: String = "",
    val gameType: String = GameType.MATH_QUEST.name,
    val topic: String = MathTopic.ADDITION.name,
    val correctCount: Long = 0L,
    val totalCount: Long = 1L,
    val starsEarned: Long = 0L,
    val score: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    val parsedGameType: GameType
        get() = GameType.fromKey(gameType)

    val parsedTopic: MathTopic
        get() = MathTopic.fromKey(topic)
}

enum class AgeGroup(
    val title: String,
    val rangeLabel: String,
    val description: String
) {
    AGE_4_6("Sprout", "Ages 4–6", "Counting, gentle sums & fun shapes"),
    AGE_7_9("Explorer", "Ages 7–9", "Add, subtract, early times & patterns"),
    AGE_10_12("Trailblazer", "Ages 10–12", "Times tables, division & fractions");

    companion object {
        fun fromKey(raw: String): AgeGroup =
            entries.firstOrNull { it.name == raw } ?: AGE_7_9
    }
}

enum class GameType(
    val title: String,
    val shortTitle: String,
    val subtitle: String,
    val defaultTopic: MathTopic,
    val accentKey: String
) {
    MATH_QUEST(
        title = "Quick Math Quest",
        shortTitle = "Math Quest",
        subtitle = "Solve playful equations with visual dot helpers",
        defaultTopic = MathTopic.MIXED,
        accentKey = "teal"
    ),
    BUBBLE_POP(
        title = "Number Bubble Pop",
        shortTitle = "Bubble Pop",
        subtitle = "Pop floating bubbles matching the target rule",
        defaultTopic = MathTopic.LOGIC,
        accentKey = "sky"
    ),
    MEMORY_MATCH(
        title = "Equation Match",
        shortTitle = "Memory Match",
        subtitle = "Flip cards to pair math problems with answers",
        defaultTopic = MathTopic.MIXED,
        accentKey = "plum"
    ),
    COMPARE_SCALE(
        title = "Balance Scale",
        shortTitle = "Compare Scale",
        subtitle = "Pick <, =, or > to tip the wooden scale level",
        defaultTopic = MathTopic.LOGIC,
        accentKey = "amber"
    ),
    PATTERN_TRAIN(
        title = "Pattern Train",
        shortTitle = "Pattern Train",
        subtitle = "Find the missing car to keep the train rolling",
        defaultTopic = MathTopic.LOGIC,
        accentKey = "coral"
    ),
    COUNT_FRACTION(
        title = "Garden Lab Quiz",
        shortTitle = "Garden Quiz",
        subtitle = "Count blooming flowers or slice sweet fraction pies",
        defaultTopic = MathTopic.COUNTING,
        accentKey = "green"
    );

    companion object {
        fun fromKey(raw: String): GameType =
            entries.firstOrNull { it.name == raw } ?: MATH_QUEST
    }
}

enum class MathTopic(val label: String, val symbol: String) {
    ADDITION("Addition", "+"),
    SUBTRACTION("Subtraction", "−"),
    MULTIPLICATION("Multiply", "×"),
    DIVISION("Divide", "÷"),
    MIXED("Mixed Math", "★"),
    LOGIC("Logic", "◆"),
    COUNTING("Counting", "●"),
    FRACTIONS("Fractions", "½");

    companion object {
        fun fromKey(raw: String): MathTopic =
            entries.firstOrNull { it.name == raw } ?: MIXED
    }
}

data class KidAvatarOption(
    val key: String,
    val label: String,
    val badgeSymbol: String
)

data class KidColorOption(
    val key: String,
    val label: String,
    val main: Color,
    val container: Color,
    val onContainer: Color
)

object KidCatalog {
    val avatars = listOf(
        KidAvatarOption("fox", "Fox", "FX"),
        KidAvatarOption("owl", "Owl", "OW"),
        KidAvatarOption("panda", "Panda", "PD"),
        KidAvatarOption("bunny", "Bunny", "BN"),
        KidAvatarOption("turtle", "Turtle", "TT"),
        KidAvatarOption("frog", "Frog", "FG"),
        KidAvatarOption("cat", "Cat", "CT"),
        KidAvatarOption("rocket", "Rocket", "RK"),
    )

    val colors = listOf(
        KidColorOption("teal", "Teal", SproutTeal, SproutMintContainer, SproutOnMint),
        KidColorOption("amber", "Amber", SunnyMarigold, SunnyCreamContainer, SunnyOnCream),
        KidColorOption("coral", "Coral", BerryCoral, BerryContainer, BerryOnContainer),
        KidColorOption("sky", "Sky", SkyBlue, SkyContainer, SkyOnContainer),
        KidColorOption("plum", "Plum", PlumLavender, PlumContainer, PlumOnContainer),
        KidColorOption("green", "Green", LeafGreen, LeafContainer, LeafOnContainer),
    )

    fun colorFor(key: String): KidColorOption =
        colors.firstOrNull { it.key == key } ?: colors.first()

    fun avatarLabel(key: String): String =
        avatars.firstOrNull { it.key == key }?.label ?: "Fox"
}

data class StickerBadge(
    val id: String,
    val title: String,
    val description: String,
    val colorKey: String,
    val unlocked: Boolean,
    val progressText: String
)

object StickerEvaluator {
    fun evaluate(kid: KidProfile, sessions: List<GameSession>): List<StickerBadge> {
        val kidSessions = sessions.filter { it.kidId == kid.id }
        val distinctGames = kidSessions.map { it.parsedGameType }.toSet().size
        val bubblePlayed = kid.bestBubbleScore >= 100L || kidSessions.any { it.parsedGameType == GameType.BUBBLE_POP && it.score >= 100L }
        val patternWins = kidSessions.count { it.parsedGameType == GameType.PATTERN_TRAIN && it.correctCount >= 4L }

        return listOf(
            StickerBadge(
                id = "first_spark",
                title = "First Spark",
                description = "Finish your very first game",
                colorKey = "amber",
                unlocked = kid.gamesPlayed >= 1L,
                progressText = "${kid.gamesPlayed.coerceAtMost(1L)}/1 game"
            ),
            StickerBadge(
                id = "star_collector",
                title = "Star Collector",
                description = "Earn 50 glowing stars",
                colorKey = "teal",
                unlocked = kid.totalStars >= 50L,
                progressText = "${kid.totalStars.coerceAtMost(50L)}/50 stars"
            ),
            StickerBadge(
                id = "hot_streak",
                title = "Sunny Streak",
                description = "Play 3 days in a row",
                colorKey = "coral",
                unlocked = kid.bestStreak >= 3L,
                progressText = "${kid.bestStreak.coerceAtMost(3L)}/3 days"
            ),
            StickerBadge(
                id = "bubble_master",
                title = "Bubble Ace",
                description = "Score 100+ in Bubble Pop",
                colorKey = "sky",
                unlocked = bubblePlayed,
                progressText = "${kid.bestBubbleScore.coerceAtMost(100L)}/100 pts"
            ),
            StickerBadge(
                id = "pattern_pro",
                title = "Pattern Pro",
                description = "Win a Pattern Train round",
                colorKey = "plum",
                unlocked = patternWins >= 1,
                progressText = "${patternWins.coerceAtMost(1)}/1 win"
            ),
            StickerBadge(
                id = "sharp_mind",
                title = "Sharp Mind",
                description = "Answer 25 questions right",
                colorKey = "green",
                unlocked = kid.totalCorrect >= 25L,
                progressText = "${kid.totalCorrect.coerceAtMost(25L)}/25 right"
            ),
            StickerBadge(
                id = "century_club",
                title = "Century Hero",
                description = "Earn 100 total stars",
                colorKey = "amber",
                unlocked = kid.totalStars >= 100L,
                progressText = "${kid.totalStars.coerceAtMost(100L)}/100 stars"
            ),
            StickerBadge(
                id = "all_star",
                title = "All-Star Explorer",
                description = "Try 4 different games",
                colorKey = "coral",
                unlocked = distinctGames >= 4,
                progressText = "${distinctGames.coerceAtMost(4)}/4 games"
            )
        )
    }
}

object DateUtils {
    private fun formatter() = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    fun todayIso(): String = formatter().format(Date())

    fun yesterdayIso(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -1)
        return formatter().format(cal.time)
    }
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
