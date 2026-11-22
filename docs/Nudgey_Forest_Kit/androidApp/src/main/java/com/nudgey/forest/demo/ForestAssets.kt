package com.nudgey.forest.demo

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.nudgey.forest.Species
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** One shared bitmap per stage/species, never one bitmap per tree. */
class ForestAssets private constructor(private val map:Map<String,Bitmap>) {
    operator fun get(key:String): Bitmap = map.getValue(key)
    fun tree(species:Species,stage:Int,lowDetail:Boolean=false):Bitmap = get("trees/${species.assetId}/${if(lowDetail && stage==5) "lod" else stage.toString()}")
    companion object {
        private val props=listOf("ground","shadow","rock_cluster","flower_bush","daisies","fallen_log","butterfly","bird","deer","squirrel","lantern","fern","mushrooms","grass","leaf","sunlight","vignette")
        suspend fun load(context:Context): ForestAssets = withContext(Dispatchers.IO) {
            val keys=Species.entries.flatMap { s -> (0..5).map { "trees/${s.assetId}/$it" }+"trees/${s.assetId}/lod" }+props.map{"environment/$it"}
            ForestAssets(keys.associateWith { key -> context.assets.open("forest/$key.webp").use { BitmapFactory.decodeStream(it) ?: error("Bad asset $key") } })
        }
    }
}
