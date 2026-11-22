package com.nudgey.forest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
class ForestEngineTest {
    @Test fun growsThenPlants() {
        val s=ForestEngine.replay((1..20).map { FocusEvent("id-$it",1500,true,it.toLong()) })
        assertEquals(1,s.completed.size);assertEquals(Species.OAK,s.completed.single().species)
        assertEquals(Species.PINE,s.active.species);assertEquals(GrowthStage.SEED,s.active.stage)
    }
    @Test fun duplicateDoesNotAwardAgain() { val e=FocusEvent("a",1500,true,0);val s=ForestEngine.apply(ForestState(),e).state;assertTrue(ForestEngine.apply(s,e).duplicate);assertEquals(1500L,s.totalSeconds) }
}
