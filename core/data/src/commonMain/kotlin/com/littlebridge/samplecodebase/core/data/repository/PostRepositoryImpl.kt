package com.littlebridge.samplecodebase.core.data.repository

import com.littlebridge.samplecodebase.core.common.ApiState
import com.littlebridge.samplecodebase.core.common.AppError
import com.littlebridge.samplecodebase.core.common.asError
import com.littlebridge.samplecodebase.core.common.asSuccess
import com.littlebridge.samplecodebase.core.data.source.PostLocalDataSource
import com.littlebridge.samplecodebase.core.data.source.PostRemoteDataSource
import com.littlebridge.samplecodebase.core.domain.model.Post
import com.littlebridge.samplecodebase.core.domain.repository.PostRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

class PostRepositoryImpl(
    private val remote: PostRemoteDataSource,
    private val local: PostLocalDataSource,
) : PostRepository {

    override fun observePosts(): Flow<ApiState<List<Post>>> =
        local.observePosts()
            .map<List<Post>, ApiState<List<Post>>> { it.asSuccess() }
            .catch { emit(AppError.Storage(it).asError()) }

    override suspend fun refresh(): ApiState<Unit> = try {
        local.savePosts(remote.getPosts())
        Unit.asSuccess()
    } catch (t: Throwable) {
        AppError.Network(t).asError()
    }
}
