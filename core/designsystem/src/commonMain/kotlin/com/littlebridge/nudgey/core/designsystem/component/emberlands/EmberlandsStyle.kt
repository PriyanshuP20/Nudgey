package com.littlebridge.nudgey.core.designsystem.component.emberlands

// theme-allow: Emberlands creatures and crystals are material-shaded
// illustrations. These fixed magical accents are art primitives, not UI
// theme tokens; orange/gold still comes from the active palette.
import androidx.compose.ui.graphics.Color
import com.littlebridge.nudgey.core.designsystem.theme.NudgeyPalette

/** The five personalities that inhabit the Emberlands. */
enum class EmberSpiritVariant(
    val personality: EmberSpiritPersonality,
) {
    EMBERLING(EmberSpiritPersonality.CURIOUS),
    SOL(EmberSpiritPersonality.CHEERFUL),
    CINDER(EmberSpiritPersonality.SHY),
    FLARE(EmberSpiritPersonality.ENERGETIC),
    PYRA(EmberSpiritPersonality.MYSTIC),
}

enum class EmberSpiritPersonality {
    CURIOUS,
    CHEERFUL,
    SHY,
    ENERGETIC,
    MYSTIC,
}

/**
 * Phoenix growth mirrors the five existing ProgressTreeStage values. The
 * mapping is by stage index, so no new XP, level or threshold is introduced.
 */
enum class PhoenixStage {
    EGG,
    HATCHLING,
    YOUNG,
    GROWING,
    EVOLVED;

    val isHatched: Boolean get() = this != EGG

    companion object {
        fun fromStageIndex(index: Int): PhoenixStage =
            entries[index.coerceIn(0, entries.lastIndex)]
    }
}

enum class EmberlandsCreature {
    LAVA_SLUG,
    MAGMA_BEETLE,
    CRYSTAL_MOTH,
    VOLCANIC_BIRD,
}

enum class EmberlandsSceneVariant {
    HOME,
    FOCUS,
    ACTIVITIES,
    MISSIONS,
    PROGRESS,
    APP_LIMITS,
    SETTINGS,
    SPLASH,
    LOGIN,
}

/**
 * Per-variant material set. Body/fin colors are derived from the active Fire
 * palette; the crystal accents are Emberlands material colors so rare objects
 * can be violet/turquoise instead of more orange.
 */
data class EmberSpiritPaint(
    val deep: Color,
    val body: Color,
    val rim: Color,
    val core: Color,
    val crest: Color,
    val cheek: Color,
    val accent: Color,
)

internal val EmberCrystalViolet = Color(0xFF9B7BFF)
internal val EmberCrystalAqua = Color(0xFF5CE1D6)
internal val EmberMushroomMint = Color(0xFF8FE3C0)
internal val EmberObsidian = Color(0xFF17100E)
internal val EmberObsidianLight = Color(0xFF2A1A16)
internal val EmberMagmaDeep = Color(0xFF7E2518)

internal fun emberSpiritPaint(
    variant: EmberSpiritVariant,
    palette: NudgeyPalette,
): EmberSpiritPaint = when (variant) {
    EmberSpiritVariant.EMBERLING -> EmberSpiritPaint(
        deep = palette.accentTertiary.copy(alpha = 0.92f),
        body = palette.accent,
        rim = palette.accentSecondary,
        core = palette.accentTertiary,
        crest = palette.accentSecondary,
        cheek = palette.danger.copy(alpha = 0.60f),
        accent = palette.accentTertiary,
    )
    EmberSpiritVariant.SOL -> EmberSpiritPaint(
        deep = palette.accentSecondary.copy(alpha = 0.95f),
        body = palette.accentTertiary,
        rim = Color(0xFFFFE7B0),
        core = Color(0xFFFFF3D6),
        crest = palette.accentSecondary,
        cheek = palette.accent.copy(alpha = 0.55f),
        accent = palette.accent,
    )
    EmberSpiritVariant.CINDER -> EmberSpiritPaint(
        deep = EmberObsidian,
        body = EmberMagmaDeep,
        rim = palette.danger,
        core = palette.accent,
        crest = palette.danger,
        cheek = palette.accent.copy(alpha = 0.38f),
        accent = palette.accentSecondary,
    )
    EmberSpiritVariant.FLARE -> EmberSpiritPaint(
        deep = palette.accent.copy(alpha = 0.95f),
        body = palette.accentSecondary,
        rim = palette.accentTertiary,
        core = Color(0xFFFFF0CC),
        crest = palette.accent,
        cheek = palette.danger.copy(alpha = 0.52f),
        accent = palette.accentTertiary,
    )
    EmberSpiritVariant.PYRA -> EmberSpiritPaint(
        deep = EmberCrystalViolet.copy(alpha = 0.75f),
        body = palette.accent,
        rim = EmberCrystalViolet,
        core = Color(0xFFFFE9C9),
        crest = EmberCrystalAqua,
        cheek = EmberCrystalViolet.copy(alpha = 0.52f),
        accent = palette.accentTertiary,
    )
}

/** Stage material for the phoenix; the egg is obsidian, the adult is molten gold. */
data class PhoenixPaint(
    val shell: Color,
    val shellLight: Color,
    val body: Color,
    val wing: Color,
    val crest: Color,
    val aura: Color,
    val beak: Color,
)

internal fun phoenixPaint(
    stage: PhoenixStage,
    palette: NudgeyPalette,
): PhoenixPaint = when (stage) {
    PhoenixStage.EGG -> PhoenixPaint(
        shell = EmberObsidian,
        shellLight = palette.accentTertiary.copy(alpha = 0.42f),
        body = EmberObsidianLight,
        wing = EmberObsidian,
        crest = palette.accent,
        aura = palette.accent,
        beak = palette.accentSecondary,
    )
    PhoenixStage.HATCHLING -> PhoenixPaint(
        shell = palette.accent,
        shellLight = palette.accentTertiary,
        body = palette.accentSecondary,
        wing = palette.accent,
        crest = palette.accentTertiary,
        aura = palette.accent,
        beak = palette.accentTertiary,
    )
    PhoenixStage.YOUNG -> PhoenixPaint(
        shell = palette.accent,
        shellLight = palette.accentTertiary,
        body = palette.accentSecondary,
        wing = palette.accent,
        crest = palette.accentTertiary,
        aura = palette.accentSecondary,
        beak = palette.accentTertiary,
    )
    PhoenixStage.GROWING -> PhoenixPaint(
        shell = palette.accent,
        shellLight = palette.accentTertiary,
        body = palette.accent,
        wing = palette.accentSecondary,
        crest = palette.accentTertiary,
        aura = palette.accent,
        beak = palette.accentTertiary,
    )
    PhoenixStage.EVOLVED -> PhoenixPaint(
        shell = palette.accentSecondary,
        shellLight = palette.accentTertiary,
        body = palette.accentTertiary,
        wing = palette.accent,
        crest = Color(0xFFFFF3D6),
        aura = palette.accentTertiary,
        beak = palette.accentSecondary,
    )
}
