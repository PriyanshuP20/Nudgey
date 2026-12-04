package com.littlebridge.nudgey.locale

import com.littlebridge.nudgey.core.common.locale.LocaleTagProvider
import com.littlebridge.nudgey.core.localization.LocaleController

/** Adapts the Compose-facing locale controller for non-UI layers. */
class AndroidLocaleTagProvider(
    private val controller: LocaleController,
) : LocaleTagProvider {
    override fun currentTag(): String? =
        controller.current.value.tag?.substringBefore('-')?.lowercase()
}
