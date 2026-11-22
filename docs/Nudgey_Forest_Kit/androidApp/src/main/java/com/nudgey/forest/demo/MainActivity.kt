package com.nudgey.forest.demo

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nudgey.forest.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

private val ForestGreen=Color(0xFFB0F76C)
private val Ink=Color(0xFF071C14)
private val Glass=Color(0xFF123327)
private val Muted=Color(0xFFB5CABB)
private val Shape=RoundedCornerShape(22.dp)
class MainActivity:ComponentActivity() {
    override fun onCreate(savedInstanceState:Bundle?) { super.onCreate(savedInstanceState);enableEdgeToEdge();setContent {
        MaterialTheme(colorScheme=darkColorScheme(primary=ForestGreen,onPrimary=Ink,background=Ink,surface=Glass,onSurface=Color(0xFFF0F9EE),onSurfaceVariant=Muted)) {
            ForestDemo()
        }
    } }
}
data class DemoStatus(val loading:Boolean=true,val assets:ForestAssets?=null,val error:String?=null,val busy:Boolean=false,val recent:List<CompletedTree> = emptyList())
class ForestDemoViewModel(application:Application):AndroidViewModel(application) {
    private val repository=LocalForestRepository(application,"demo")
    val state=repository.state
    private val internal=MutableStateFlow(DemoStatus())
    val status=internal.asStateFlow()
    init { reload() }
    fun reload() { if(internal.value.busy) return;internal.value=internal.value.copy(loading=true,error=null)
        viewModelScope.launch { try {repository.load();val assets=ForestAssets.load(getApplication());internal.value=DemoStatus(false,assets)} catch(e:CancellationException){throw e}catch(e:Exception){internal.value=DemoStatus(false,error=e.message ?: "Forest could not be loaded")} }
    }
    /** DEMO ONLY. Never ship manual session award actions in production. */
    fun demoSession(count:Int=1) {
        if(internal.value.loading||internal.value.busy||internal.value.assets==null)return
        internal.value=internal.value.copy(busy=true,error=null)
        viewModelScope.launch {
            try {val completed=mutableListOf<CompletedTree>();repeat(count.coerceIn(1,100)) {
                val event=FocusEvent(UUID.randomUUID().toString(),1500,true,System.currentTimeMillis())
                completed+=repository.record(event).newTrees
            };internal.value=internal.value.copy(busy=false,recent=completed)} catch(e:CancellationException){throw e}catch(e:Exception){internal.value=internal.value.copy(busy=false,error=e.message ?: "Could not save session")}
        }
    }
    fun dismissCelebration(){internal.value=internal.value.copy(recent=emptyList())}
}
private fun time(seconds:Long):String {val m=seconds/60;return if(m>=60) "${m/60}h ${m%60}m" else "${m}m"}
@Composable private fun ForestDemo(vm:ForestDemoViewModel=viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle();val status by vm.status.collectAsStateWithLifecycle()
    var tab by remember {mutableIntStateOf(0)};var reduceMotion by remember {mutableStateOf(false)}
    var selectedId by remember {mutableStateOf<String?>(null)};var details by remember {mutableStateOf(false)};var recenter by remember {mutableIntStateOf(0)}
    val assets=status.assets
    Surface(Modifier.fillMaxSize(),color=Ink){Column(Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal=16.dp)){
        Spacer(Modifier.height(12.dp));Text("Nudgey",style=MaterialTheme.typography.headlineSmall,fontWeight=FontWeight.Bold,color=ForestGreen)
        Text("A little more you.",color=Muted,style=MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(14.dp));Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)){
            listOf("Growing","My Forest","Collection").forEachIndexed { i,t -> FilterChip(selected=tab==i,onClick={tab=i},label={Text(t)},modifier=Modifier.weight(1f)) }
        }
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){Text("Reduce motion",Modifier.weight(1f),color=Muted);Switch(checked=reduceMotion,onCheckedChange={reduceMotion=it})}
        if(status.loading){Box(Modifier.weight(1f).fillMaxWidth(),contentAlignment=Alignment.Center){CircularProgressIndicator()}}
        else if(assets==null){Column(Modifier.weight(1f).fillMaxWidth(),verticalArrangement=Arrangement.Center){Text(status.error?:"Assets unavailable");Button(onClick=vm::reload){Text("Retry")}}}
        else {
            when(tab){
                0 -> GrowingScreen(state,assets,reduceMotion,Modifier.weight(1f)){tab=1;recenter++}
                1 -> Column(Modifier.weight(1f)){
                    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text("My Forest",style=MaterialTheme.typography.headlineMedium,fontWeight=FontWeight.SemiBold);Text("${state.completed.size} grown • ${time(state.totalSeconds)} focused",color=Muted)};TextButton(onClick={recenter++}){Text("Find seed")}}
                    Spacer(Modifier.height(12.dp))
                    LivingForestCanvas(state,assets,selectedId,reduceMotion,Modifier.weight(1f).fillMaxWidth().clip(Shape).border(1.dp,Color(0xFF4A7253),Shape),recenter){id->selectedId=id;details=true}
                    Text("Drag to explore · Pinch to zoom · Tap a tree",color=Muted,style=MaterialTheme.typography.bodySmall,modifier=Modifier.padding(vertical=10.dp))
                    // Accessible equivalent for screen-reader users; no gesture-only route.
                    OutlinedButton(onClick={tab=2},modifier=Modifier.fillMaxWidth()){Text("Browse trees as a list")}
                }
                else -> CollectionScreen(state,assets,Modifier.weight(1f)){id->selectedId=id;details=true}
            }
            status.error?.let{Text(it,color=MaterialTheme.colorScheme.error,style=MaterialTheme.typography.bodySmall)}
            Spacer(Modifier.height(8.dp));HorizontalDivider(color=Color(0xFF345646));Text("DEMO ONLY · simulated focus events",color=Muted,style=MaterialTheme.typography.labelSmall)
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)){Button(onClick={vm.demoSession()},enabled=!status.busy,modifier=Modifier.weight(1f)){Text("+25 min")};OutlinedButton(onClick={vm.demoSession(20)},enabled=!status.busy,modifier=Modifier.weight(1f)){Text("+20 sessions")}}
        }
    }}
    if(assets!=null&&details&&selectedId!=null){val active=state.active;val old=state.completed.firstOrNull{it.id==selectedId};val species=old?.species ?:active.species
        AlertDialog(onDismissRequest={details=false},title={Text(species.title)},text={Column {Image(assets.tree(species,if(old!=null)5 else active.stage.ordinal).asImageBitmap(),contentDescription=species.title,modifier=Modifier.fillMaxWidth().height(180.dp));Text(if(old!=null)"Fully grown · Tree #${old.index+1}" else "${active.stage.title} · Growing");Text(if(old!=null)"${old.sessions} sessions · ${time(old.seconds)}" else "${active.sessions} sessions · ${time(active.seconds)}");if(old!=null) Text("Permanent member of your forest.",color=Muted)}},confirmButton={TextButton(onClick={details=false}){Text("Done")}})
    }
    if(assets!=null&&status.recent.isNotEmpty()) {val tree=status.recent.last();AlertDialog(onDismissRequest=vm::dismissCelebration,title={Text(if(status.recent.size==1)"Your tree is fully grown!" else "${status.recent.size} trees joined your forest!")},text={Column {Image(assets.tree(tree.species,5).asImageBitmap(),contentDescription="Fully grown ${tree.species.title}",modifier=Modifier.fillMaxWidth().height(190.dp));Text("Your ${tree.species.title} is now part of your forest. A new ${state.active.species.title} seed has been planted automatically.")}},confirmButton={Button(onClick={vm.dismissCelebration();tab=1;recenter++}){Text("View my forest")}},dismissButton={TextButton(onClick=vm::dismissCelebration){Text("Continue")}})}
}
@Composable private fun GrowingScreen(state:ForestState,assets:ForestAssets,reduceMotion:Boolean,modifier:Modifier=Modifier,onForest:()->Unit){
    val a=state.active;Column(modifier.fillMaxWidth().verticalScroll(rememberScrollState())){
        Text("Your Focus Tree",style=MaterialTheme.typography.headlineMedium,fontWeight=FontWeight.Bold);Text("Small steps. Stronger roots.",color=Muted);Spacer(Modifier.height(12.dp))
        // Render artwork and controls independently. Single tree preview is a separate detail viewport.
        Box(Modifier.fillMaxWidth().height(265.dp).clip(Shape).background(Brush.radialGradient(listOf(Color(0xFF2A5730),Ink))).border(1.dp,Color(0xFF3F6C4C),Shape),contentAlignment=Alignment.Center){
            TreePortrait(a,assets,reduceMotion,Modifier.fillMaxSize())
        }
        Spacer(Modifier.height(12.dp))
        Text(a.species.title,style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.SemiBold);Text("${a.stage.title} · Stage ${a.stage.ordinal+1} of 6",color=Muted)
        Text("${(a.progress*100).toInt()}% grown",style=MaterialTheme.typography.titleMedium,color=ForestGreen,modifier=Modifier.padding(top=12.dp,bottom=5.dp))
        LinearProgressIndicator(progress={a.progress},modifier=Modifier.fillMaxWidth().height(9.dp).clip(RoundedCornerShape(8.dp)),color=ForestGreen,trackColor=Color(0xFF335446))
        Spacer(Modifier.height(12.dp));Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)){
            Metric("Sessions","${minOf(a.sessions,a.rules.target.sessions)} / ${a.rules.target.sessions}",Modifier.weight(1f))
            Metric("Focus time","${time(minOf(a.seconds,a.rules.target.seconds))} / ${time(a.rules.target.seconds)}",Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp));if(a.sessions>a.rules.target.sessions||a.seconds>a.rules.target.seconds)Text("Surplus credits are saved for your next tree.",color=Muted,style=MaterialTheme.typography.bodySmall)
        a.nextThreshold?.let { t -> Text("Next stage: ${GrowthStage.entries[a.stage.ordinal+1].title}",fontWeight=FontWeight.SemiBold);Text("${(t.sessions-a.sessions).coerceAtLeast(0)} sessions and ${time((t.seconds-a.seconds).coerceAtLeast(0))} more focus time",color=Muted) }
        Spacer(Modifier.height(16.dp));Button(onClick=onForest,modifier=Modifier.fillMaxWidth()){Text("Explore my forest · ${state.completed.size} grown")};Text("Trees never wither when you take a day off.",color=Muted,style=MaterialTheme.typography.bodySmall,modifier=Modifier.padding(vertical=10.dp))
    }
}
@Composable private fun Metric(label:String,value:String,modifier:Modifier=Modifier){Column(modifier.clip(Shape).background(Glass).padding(14.dp)){Text(value,fontWeight=FontWeight.Bold);Text(label,color=Muted,style=MaterialTheme.typography.bodySmall)}}
@Composable private fun CollectionScreen(state:ForestState,assets:ForestAssets,modifier:Modifier=Modifier,onTree:(String)->Unit){
    LazyColumn(modifier=modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(10.dp)){
        item{Text("Tree collection",style=MaterialTheme.typography.headlineMedium,fontWeight=FontWeight.Bold);Text("Five species · ${state.completed.size} collected",color=Muted);Spacer(Modifier.height(8.dp))}
        items(Species.entries.toList(),key={it.assetId}){s->val n=state.completed.count{it.species==s};Row(Modifier.fillMaxWidth().clip(Shape).background(Glass).padding(8.dp),verticalAlignment=Alignment.CenterVertically){Image(assets.tree(s,5).asImageBitmap(),contentDescription=s.title,modifier=Modifier.size(76.dp));Column(Modifier.weight(1f)){Text(s.title,fontWeight=FontWeight.Medium);Text(if(n>0)"$n fully grown" else if(state.active.species==s)"Currently growing" else "Not grown yet",color=Muted)}}}
        item{Text("Every tree",style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.Bold)}
        item{val a=state.active;OutlinedButton(onClick={onTree(a.id)},modifier=Modifier.fillMaxWidth()){Text("Growing: ${a.species.title} · ${a.stage.title}")}}
        items(state.completed.asReversed(),key={it.id}){tree->Row(Modifier.fillMaxWidth().clip(Shape).background(Glass).clickable{onTree(tree.id)}.padding(10.dp),verticalAlignment=Alignment.CenterVertically){Image(assets.tree(tree.species,5,true).asImageBitmap(),contentDescription=null,modifier=Modifier.size(68.dp));Column{Text("#${tree.index+1} ${tree.species.title}",fontWeight=FontWeight.SemiBold);Text("${tree.sessions} sessions · ${time(tree.seconds)}",color=Muted)}}}
    }
}
