package com.littlebridge.nudgey.core.common.locale

/** Provides the active language tag without depending on Compose resources. */
interface LocaleTagProvider {
    fun currentTag(): String?
}
