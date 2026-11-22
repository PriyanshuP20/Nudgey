package com.nudgey.forest

import kotlin.math.ceil
import kotlin.math.sqrt

data class WorldPoint(val x: Float, val y: Float)
data class TreePlacement(val id: String, val index: Int, val species: Species, val stage: GrowthStage,
                         val position: WorldPoint, val active: Boolean)
/** Stable expanding square spiral. IDs, slots and species do not change on restart. */
object ForestLayout {
    const val STEP_X = 224f
    const val STEP_Y = 174f
    fun position(index: Int): WorldPoint {
        require(index >= 0)
        if(index==0) return WorldPoint(0f,0f)
        val ring=ceil((sqrt(index.toDouble()+1)-1)/2).toInt()
        val side=2L*ring
        val max=(side+1)*(side+1)-1
        val offset=max-index
        val (x,y)=when {
            offset<side -> (ring-offset.toInt()) to ring
            offset<side*2 -> -ring to (ring-(offset-side).toInt())
            offset<side*3 -> (-ring+(offset-side*2).toInt()) to -ring
            else -> ring to (-ring+(offset-side*3).toInt())
        }
        // Alternating stagger adds depth; jitter is deterministic and never changes old slots.
        val jitterX=((index.toLong()*73%23)-11).toFloat()
        val jitterY=((index.toLong()*53%17)-8).toFloat()
        return WorldPoint(x*STEP_X+(if(y%2!=0) 24f else 0f)+jitterX,y*STEP_Y+jitterY)
    }
    fun placements(state: ForestState): List<TreePlacement> = state.completed.map {
        TreePlacement(it.id,it.index,it.species,GrowthStage.COMPLETE,position(it.index),false)
    }+state.active.let { TreePlacement(it.id,it.index,it.species,it.stage,position(it.index),true) }
}
/** An efficient world-grid query; query bounds refer to tree roots. */
class SpatialIndex<T>(items: List<T>, private val point: (T)->WorldPoint, private val chunk: Float=512f) {
    init { require(chunk>0) }
    private fun cell(v: Float)=kotlin.math.floor(v/chunk).toInt()
    private val buckets=items.groupBy { val p=point(it); cell(p.x) to cell(p.y) }
    fun query(left: Float,top: Float,right: Float,bottom: Float): List<T> = buildList {
        require(left<=right && top<=bottom)
        for(y in cell(top)..cell(bottom)) for(x in cell(left)..cell(right)) {
            buckets[x to y]?.forEach { val p=point(it); if(p.x in left..right && p.y in top..bottom) add(it) }
        }
    }
}
