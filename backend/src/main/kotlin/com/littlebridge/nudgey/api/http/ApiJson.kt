package com.littlebridge.nudgey.api.http

import kotlinx.serialization.json.Json

val apiJson: Json = Json {
    encodeDefaults = true
    ignoreUnknownKeys = true
    explicitNulls = false
}
