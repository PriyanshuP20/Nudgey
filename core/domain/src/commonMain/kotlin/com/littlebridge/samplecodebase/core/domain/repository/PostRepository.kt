package com.littlebridge.samplecodebase.core.domain.repository

import com.littlebridge.samplecodebase.core.common.ApiState
import com.littlebridge.samplecodebase.core.domain.model.Post
import kotlinx.coroutines.flow.Flow

/**
 * Contract exposed by the domain layer. Implementations live in :core:data,
 * so domain never knows about network, database or other infra details.
 */
interface PostRepository {
    fun observePosts(): Flow<ApiState<List<Post>>>
    suspend fun refresh(): ApiState<Unit>
}
