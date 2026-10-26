package com.littlebridge.nudgey.core.data.source

import com.littlebridge.nudgey.core.common.AppDispatchers
import com.littlebridge.nudgey.core.data.mapper.toDomain
import com.littlebridge.nudgey.core.domain.model.Post
import com.littlebridge.nudgey.core.network.api.PostApi
import kotlinx.coroutines.withContext

interface PostRemoteDataSource {
    suspend fun getPosts(): List<Post>
}

class PostRemoteDataSourceImpl(
    private val api: PostApi,
    private val dispatchers: AppDispatchers,
) : PostRemoteDataSource {

    override suspend fun getPosts(): List<Post> = withContext(dispatchers.io) {
        api.getPosts().map { it.toDomain() }
    }
}
