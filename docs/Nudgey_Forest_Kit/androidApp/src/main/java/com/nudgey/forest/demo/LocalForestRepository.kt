package com.nudgey.forest.demo

import android.content.Context
import android.util.AtomicFile
import com.nudgey.forest.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileNotFoundException

/** Demo, single process, single writer per profile. Do not use one instance per screen. */
class LocalForestRepository(context: Context, profileKey: String) {
    init { require(profileKey.matches(Regex("[A-Za-z0-9_-]{1,100}"))) }
    private val dir = File(context.filesDir,"forest").apply { mkdirs() }
    private val file = AtomicFile(File(dir,"$profileKey.tsv"))
    private val mutex=Mutex()
    private var initialized=false
    private val mutableState=MutableStateFlow(ForestState())
    val state: StateFlow<ForestState> = mutableState.asStateFlow()
    suspend fun load(): ForestState = withContext(Dispatchers.IO) { mutex.withLock { loadLocked() } }
    private fun loadLocked(): ForestState {
        if (!initialized) {
            val bytes = try { file.readFully() } catch (e: FileNotFoundException) { if (file.baseFile.exists() || File(file.baseFile.path+".bak").exists()) throw e else null }
            val loaded = if(bytes==null) ForestState() else ForestEngine.replay(ForestCodec.decode(bytes.toString(Charsets.UTF_8)))
            mutableState.value=loaded;initialized=true
        }
        return mutableState.value
    }
    suspend fun record(event: FocusEvent): GrowthResult = withContext(Dispatchers.IO) { mutex.withLock {
        val current=loadLocked();val result=ForestEngine.apply(current,event)
        if (!result.duplicate) {
            val stream=file.startWrite()
            try { stream.write(ForestCodec.encode(result.state.processed.values).toByteArray(Charsets.UTF_8));file.finishWrite(stream) }
            catch(t:Throwable) { file.failWrite(stream);throw t }
            mutableState.value=result.state
        }
        result
    } }
}
