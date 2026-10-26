package com.littlebridge.samplecodebase.core.data.source

import com.littlebridge.samplecodebase.core.common.AppDispatchers
import com.littlebridge.samplecodebase.core.data.mapper.toDomain
import com.littlebridge.samplecodebase.core.domain.model.Post
import com.littlebridge.samplecodebase.core.network.api.PostApi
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
