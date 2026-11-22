import com.nudgey.forest.*
fun main() {
    var count=0
    fun test(name:String, f:()->Unit) { f();count++;println("PASS: $name") }
    fun e(i:Int,secs:Long=1500,done:Boolean=true)=FocusEvent("session-$i",secs,done,i.toLong()*1000)
    fun series(n:Int,sec:Long=1500)=ForestEngine.replay((1..n).map{e(it,sec)})
    test("empty state") { val s=ForestState();check(s.active.stage==GrowthStage.SEED);check(s.active.species==Species.OAK) }
    test("all six thresholds and dual gate") { for((i,n) in listOf(0,2,5,10,15).withIndex()) check(series(n).active.stage.ordinal==i);check(series(20,300).completed.isEmpty());check(series(19,3600).completed.isEmpty()) }
    test("20 sessions completes oak and immediately plants pine") { val s=series(20);check(s.completed.single().species==Species.OAK);check(s.active.species==Species.PINE && s.active.stage==GrowthStage.SEED) }
    test("permanent collection and species rotation") {val s=series(105);check(s.completed.map{it.species}==Species.entries);check(s.active.species==Species.OAK && s.active.sessions==5L) }
    test("short completed session only credits time") {val s=series(1,299);check(s.totalSessions==0L && s.totalSeconds==299L)}
    test("abandoned session retains actual time only") {val s=ForestEngine.apply(ForestState(),e(1,2400,false)).state;check(s.totalSessions==0L && s.totalSeconds==2400L)}
    test("duplicate event idempotence") {val s=series(1);val result=ForestEngine.apply(s,e(1));check(result.duplicate && result.state===s)}
    test("conflicting duplicate rejects") {check(runCatching{ForestEngine.apply(series(1),e(1,1550))}.exceptionOrNull() is SessionConflictException)}
    test("seconds surplus carried, not double-counted") {val s=series(20,1800);check(s.bankSeconds==6000L && s.bankSessions==0L);check(s.completed.single().seconds==30000L);check(s.totalSeconds==36000L)}
    test("session surplus carried, not double-counted") {val s=series(100,300);check(s.completed.size==1 && s.bankSessions==80L && s.bankSeconds==0L)}
    test("one event can finish multiple pending trees") {val s=series(60,300);val a=ForestEngine.apply(s,e(61,75000,false));check(a.newTrees.size==3 && a.state.bankSeconds==3000L && a.state.bankSessions==0L)}
    test("random sequence conservation") {val rnd=kotlin.random.Random(12);val events=(1..2000).map{e(it,rnd.nextInt(0,3600).toLong(),rnd.nextBoolean())};val s=ForestEngine.replay(events);check(s.bankSeconds+s.completed.sumOf{it.seconds}==s.totalSeconds);check(s.bankSessions+s.completed.sumOf{it.sessions}==s.totalSessions);check(s.totalSeconds==events.sumOf{it.focusedSeconds});check(s.active.progress in 0f..1f)}
    test("ledger round trip") {val s=series(45);check(ForestEngine.replay(ForestCodec.decode(ForestCodec.encode(s.processed.values)))==s)}
    test("reject corrupt ledger and invalid event") {check(runCatching{ForestCodec.decode("invalid")}.isFailure);check(runCatching{e(1,-1)}.isFailure);check(runCatching{FocusEvent("bad\tid",10,true,1)}.isFailure)}
    test("stable placements and no slot collisions") {val places=(0..9999).map{ForestLayout.position(it)};check(places.toSet().size==places.size);check(places.take(5)==(0..4).map{ForestLayout.position(it)})}
    test("spatial index matches brute force") {val p=ForestLayout.placements(series(2000));val index=SpatialIndex(p,{it.position});check(index.query(-500f,-400f,500f,400f).toSet()==p.filter{it.position.x in -500f..500f && it.position.y in -400f..400f}.toSet())}
    test("ledger duplicate rejection") {check(runCatching{ForestCodec.decode(ForestCodec.encode(listOf(e(1),e(1))))}.isFailure)}
    test("late timestamp cannot make negative tree age") {val s=series(19);val a=ForestEngine.apply(s,FocusEvent("late",1500,true,0)).state;check(a.completed.first().completedAtEpochMs>=a.completed.first().plantedAtEpochMs!!)}
    test("invalid growth rules rejected") {check(runCatching{GrowthRules(1,List(6){Threshold(0,0)},300)}.isFailure)}
    test("read-only iOS bridge") {val s=ForestBridge().emptySummary();check(s.treeCount==0 && s.growingSpecies=="Oak")}
    println("$count checks passed")
}
