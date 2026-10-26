package com.littlebridge.samplecodebase.core.data.source

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.littlebridge.samplecodebase.core.common.AppDispatchers
import com.littlebridge.samplecodebase.core.database.PostDatabase
import com.littlebridge.samplecodebase.core.data.mapper.toDomain
import com.littlebridge.samplecodebase.core.domain.model.Post
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

interface PostLocalDataSource {
    fun observePosts(): Flow<List<Post>>
    suspend fun savePosts(posts: List<Post>)
    suspend fun clear()
}

class PostLocalDataSourceImpl(
    private val database: PostDatabase,
    private val dispatchers: AppDispatchers,
) : PostLocalDataSource {

    override fun observePosts(): Flow<List<Post>> =
        database.postQueries.selectAll()
            .asFlow()
            .mapToList(dispatchers.io)
            .map { list -> list.map { it.toDomain() } }

    override suspend fun savePosts(posts: List<Post>) = withContext(dispatchers.io) {
        database.postQueries.transaction {
            posts.forEach { post ->
                database.postQueries.insertPost(post.id, post.userId, post.title, post.body)
            }
        }
    }

    override suspend fun clear() {
        withContext(dispatchers.io) {
            database.postQueries.deleteAll()
        }
    }
}
