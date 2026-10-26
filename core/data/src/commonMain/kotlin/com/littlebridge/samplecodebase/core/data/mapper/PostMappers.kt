package com.littlebridge.samplecodebase.core.data.mapper

import com.littlebridge.samplecodebase.core.database.Post as PostEntity
import com.littlebridge.samplecodebase.core.domain.model.Post
import com.littlebridge.samplecodebase.core.network.dto.PostDto

fun PostDto.toDomain(): Post = Post(id = id, userId = userId, title = title, body = body)

fun PostEntity.toDomain(): Post = Post(id = id, userId = userId, title = title, body = body)
