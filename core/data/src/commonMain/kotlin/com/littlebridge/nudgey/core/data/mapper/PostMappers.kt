package com.littlebridge.nudgey.core.data.mapper

import com.littlebridge.nudgey.core.database.Post as PostEntity
import com.littlebridge.nudgey.core.domain.model.Post
import com.littlebridge.nudgey.core.network.dto.PostDto

fun PostDto.toDomain(): Post = Post(id = id, userId = userId, title = title, body = body)

fun PostEntity.toDomain(): Post = Post(id = id, userId = userId, title = title, body = body)
