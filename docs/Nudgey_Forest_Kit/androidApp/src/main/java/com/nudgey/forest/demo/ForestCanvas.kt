package com.nudgey.forest.demo

import android.graphics.Bitmap
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Canvas as NativeCanvas
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.nudgey.forest.*
import kotlin.math.*

@Stable private class Camera(start:WorldPoint) {
    var center by mutableStateOf(Offset(start.x,start.y));var zoom by mutableFloatStateOf(1f)
    var viewport by mutableStateOf(IntSize.Zero)
    fun scale():Float=viewport.width.coerceAtLeast(1)/720f*zoom
    fun middle()=Offset(viewport.width/2f,viewport.height/2f)
    fun screen(p:WorldPoint)=middle()+(Offset(p.x,p.y)-center)*scale()
    fun world(p:Offset)=center+(p-middle())/scale()
}
private const val SPRITE=222f
private const val ANCHOR=0.91927f // 353 / 384
private class SpritePainter {
    val paint=Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val rect=RectF();private val mesh=FloatArray(9*9*2)
    fun bitmap(c:NativeCanvas,b:Bitmap,left:Float,top:Float,w:Float,h:Float,alpha:Int=255) {
        paint.alpha=alpha;rect.set(left,top,left+w,top+h);c.drawBitmap(b,null,rect,paint);paint.alpha=255
    }
    /** Deform upper silhouette, pin roots. No separate canopy rig required. */
    fun tree(c:NativeCanvas,b:Bitmap,x:Float,y:Float,s:Float,wind:Float,alpha:Int=255) {
        val left=x-s/2;val top=y-s*ANCHOR
        if(abs(wind)<.05f) { bitmap(c,b,left,top,s,s,alpha);return }
        var i=0
        for(row in 0..8) for(col in 0..8) {
            val v=row/8f;val d=(1f-v/ANCHOR).coerceIn(0f,1f)
            mesh[i++]=left+col/8f*s+wind*d*d;mesh[i++]=top+v*s
        }
        paint.alpha=alpha;c.drawBitmapMesh(b,8,8,mesh,0,null,0,paint);paint.alpha=255
    }
}
@Composable private fun resumed():Boolean {
    val owner=LocalLifecycleOwner.current
    var active by remember(owner){mutableStateOf(owner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED))}
    DisposableEffect(owner) { val watcher=LifecycleEventObserver { _,_->active=owner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED) };owner.lifecycle.addObserver(watcher);onDispose{owner.lifecycle.removeObserver(watcher)} }
    return active
}
/** Draw-phase frame state; stop when not visible, reduced motion, or backgrounded. */
@Composable private fun sceneClock(enabled:Boolean):State<Float> = produceState(0f,enabled) {
    if(enabled) { var start=0L;while(true) withFrameNanos { now -> if(start==0L)start=now;value=((now-start)/1e9).toFloat()%3600f } } else value=0f
}
private data class Prop(val key:String,val pos:WorldPoint,val size:Float)
private fun propsFor(p:TreePlacement):List<Prop> {
    val a=p.position
    val choice=listOf("fern","rock_cluster","flower_bush","daisies","fallen_log","mushrooms","grass","lantern")
    return listOf(Prop(choice[p.index%choice.size],WorldPoint(a.x+72,a.y+38),92f),Prop("grass",WorldPoint(a.x-64,a.y+30),58f))
}
private data class DrawItem(val y:Float,val tree:TreePlacement?=null,val prop:Prop?=null)
@Composable fun LivingForestCanvas(
    state:ForestState, assets:ForestAssets, selectedId:String?, reduceMotion:Boolean,
    modifier:Modifier=Modifier, recenterToken:Int=0, onSelect:(String)->Unit
) {
    val placements=remember(state.completed,state.active.stage,state.active.index){ForestLayout.placements(state)}
    val index=remember(placements){SpatialIndex(placements,{it.position})}
    val props=remember(placements){placements.flatMap(::propsFor)}
    val propIndex=remember(props){SpatialIndex(props,{it.pos})}
    val camera=remember{Camera(placements.last().position)}
    val minX=remember(placements){placements.minOf{it.position.x}-340};val maxX=remember(placements){placements.maxOf{it.position.x}+340}
    val minY=remember(placements){placements.minOf{it.position.y}-340};val maxY=remember(placements){placements.maxOf{it.position.y}+340}
    LaunchedEffect(recenterToken){ val p=placements.last().position;camera.center=Offset(p.x,p.y);camera.zoom=1f }
    val painter=remember{SpritePainter()};val clock=sceneClock(!reduceMotion && resumed())
    val selectLatest by rememberUpdatedState(onSelect)
    val selectedLatest by rememberUpdatedState(selectedId)
    val newest by rememberUpdatedState(placements)
    val treeIndex by rememberUpdatedState(index)
    Canvas(modifier.clipToBounds().onSizeChanged{camera.viewport=it}
        .pointerInput(minX,maxX,minY,maxY){detectTransformGestures { centroid,pan,gestureZoom,_ ->
            val fixed=camera.world(centroid);camera.zoom=(camera.zoom*gestureZoom).coerceIn(.45f,3.2f)
            val moved=fixed-(centroid+pan-camera.middle())/camera.scale()
            camera.center=Offset(moved.x.coerceIn(minX,maxX),moved.y.coerceIn(minY,maxY))
        }}.pointerInput(Unit){detectTapGestures { tap ->
            val p=camera.world(tap)
            val hits=treeIndex.query(p.x-SPRITE*.55f,p.y-30,p.x+SPRITE*.55f,p.y+SPRITE)
            val hit=hits.sortedByDescending{it.position.y}.firstOrNull { t ->
                val fraction=listOf(.18f,.32f,.48f,.63f,.77f,.87f)[t.stage.ordinal]
                val h=SPRITE*fraction;val width=if(t.stage.ordinal<=1) SPRITE*.22f else SPRITE*.48f
                abs(t.position.x-p.x)<=width && p.y in (t.position.y-h)..(t.position.y+19)
            };hit?.let{selectLatest(it.id)}
        }}) {
        val time=clock.value;val k=camera.scale();val tl=camera.world(Offset.Zero);val br=camera.world(Offset(size.width,size.height))
        drawRect(Color(0xFF173827))
        val visible=index.query(tl.x-180,tl.y-80,br.x+180,br.y+SPRITE)
        val decor=propIndex.query(tl.x-120,tl.y-60,br.x+120,br.y+120)
        drawIntoCanvas { cc ->
            val c=cc.nativeCanvas;c.save();c.clipRect(0f,0f,size.width,size.height)
            c.translate(camera.middle().x,camera.middle().y);c.scale(k,k);c.translate(-camera.center.x,-camera.center.y)
            // tile only visible chunks; world-coordinate anchored texture
            val tileSize=512f
            for(y in floor(tl.y/tileSize).toInt()..floor(br.y/tileSize).toInt()) for(x in floor(tl.x/tileSize).toInt()..floor(br.x/tileSize).toInt())
                painter.bitmap(c,assets["environment/ground"],x*tileSize,y*tileSize,tileSize,tileSize)
            c.restore()
        }
        // Small landscaped pond in a fixed corner, not in any tree slot. Water ripples move independently.
        val pond=camera.screen(WorldPoint(-112f,-94f));val rad=61f*k
        drawOval(Color(0xFF605F39),Offset(pond.x-rad-5*k,pond.y-rad*.52f-4*k),androidx.compose.ui.geometry.Size((rad+5*k)*2,rad*1.04f+8*k))
        drawOval(Brush.radialGradient(listOf(Color(0xFF477A64),Color(0xFF143F3B)),pond,rad.coerceAtLeast(1f)),Offset(pond.x-rad,pond.y-rad*.52f),androidx.compose.ui.geometry.Size(rad*2,rad*1.04f))
        for(i in 0..2){ val wave=(i/3f+time*.18f)%1f;val rr=rad*(.2f+.7f*wave);drawOval(Color(0xFFC1E9B7).copy(alpha=.28f*(1-wave)),Offset(pond.x-rr,pond.y-rr*.38f),androidx.compose.ui.geometry.Size(rr*2,rr*.76f),style=Stroke((1.4f*k).coerceAtLeast(.8f))) }
        // Roots are shadowed before sprites, then props/trees depth sort together.
        drawIntoCanvas { cc ->
            val c=cc.nativeCanvas;c.save();c.clipRect(0f,0f,size.width,size.height);c.translate(camera.middle().x,camera.middle().y);c.scale(k,k);c.translate(-camera.center.x,-camera.center.y)
            visible.forEach { t -> val p=t.position;val s=if(t.stage.ordinal<2)45f else 145f;painter.bitmap(c,assets["environment/shadow"],p.x-s/2,p.y-20,s,s*.5f) }
            val items=(visible.map{DrawItem(it.position.y,tree=it)}+decor.map{DrawItem(it.pos.y,prop=it)}).sortedBy{it.y}
            items.forEach { item ->
                item.tree?.let { t ->
                    val p=t.position;val low=k<.65f;val wind=if(reduceMotion||low||t.stage==GrowthStage.SEED)0f else sin(time*1.12f+t.index*.71f)*4.6f
                    if(t.active || t.id==selectedLatest){painter.paint.color=if(t.active)0xFFA9F56A.toInt() else 0xFFEED591.toInt();painter.paint.style=Paint.Style.STROKE;painter.paint.strokeWidth=2f;painter.paint.alpha=190;c.drawOval(p.x-36,p.y-11,p.x+36,p.y+15,painter.paint);painter.paint.style=Paint.Style.FILL;painter.paint.alpha=255}
                    painter.tree(c,assets.tree(t.species,t.stage.ordinal,low),p.x,p.y,SPRITE,wind)
                }
                item.prop?.let{p->painter.bitmap(c,assets["environment/${p.key}"],p.pos.x-p.size/2,p.pos.y-p.size*ANCHOR,p.size,p.size)}
            }
            // Fauna illustrations are rigid cutouts moving on flight paths, not skeletal rigs.
            if(camera.zoom>.65f){
                val p=newest.last().position;val x=p.x-65+cos(time*.47f)*58;val y=p.y-122+sin(time*.71f)*23
                painter.bitmap(c,assets["environment/butterfly"],x-22,y-22,44f,44f,220)
                val bx=p.x+100+sin(time*.31f)*110;val by=p.y-205+cos(time*.40f)*15
                painter.bitmap(c,assets["environment/bird"],bx-27,by-27,54f,54f,210)
                if(state.completed.size>=3) {
                    val dx=p.x+75+sin(time*.22f)*24; val dy=p.y+70
                    painter.bitmap(c,assets["environment/deer"],dx-39,dy-72,78f,78f)
                }
                if(state.completed.size>=5) {
                    val sx=p.x-90+sin(time*.8f)*16; val sy=p.y+55
                    painter.bitmap(c,assets["environment/squirrel"],sx-23,sy-42,46f,46f)
                }
            }
            c.restore()
        }
        // Fireflies float on deterministic paths. Particle counts bounded independent of forest size.
        if(!reduceMotion) for(i in 0 until 24){
            val p=Offset(size.width*((i*71%101)/101f)+sin(time*.52f+i)*11,size.height*((i*43%97)/97f)+cos(time*.63f+i)*14)
            val a=(.25f+.65f*(.5f+.5f*sin(time*1.7f+i))).coerceIn(0f,1f)
            drawCircle(Brush.radialGradient(listOf(Color(0xFFF9EAA0).copy(alpha=a*.32f),Color.Transparent),p,9f),9f,p);drawCircle(Color(0xFFFFE69F).copy(alpha=a),1.8f,p)
        }
        drawIntoCanvas{ cc -> val c=cc.nativeCanvas
            if(!reduceMotion) for(i in 0 until 8) {
                val phase=(time*.035f+i*.137f)%1f
                val x=size.width*((i*37%97)/97f)+sin(time*.47f+i)*16
                val y=phase*size.height
                c.save();c.rotate((sin(time+i)*25),x,y);painter.bitmap(c,assets["environment/leaf"],x-11,y-11,22f,22f,145);c.restore()
            }
            painter.bitmap(c,assets["environment/sunlight"],0f,0f,size.width,size.height,if(reduceMotion)155 else (145+sin(time*.21f)*18).toInt());painter.bitmap(c,assets["environment/vignette"],0f,0f,size.width,size.height,160) }
    }
}

/** Single-tree detail: crossfade between real stage assets, with roots held at the same location. */
@Composable fun TreePortrait(tree:ActiveTree,assets:ForestAssets,reduceMotion:Boolean,modifier:Modifier=Modifier) {
    val clock=sceneClock(!reduceMotion && resumed());val painter=remember{SpritePainter()}
    val key=tree.species to tree.stage.ordinal
    // Only the glow is animated here; Crossfade preserves old and new stage artwork.
    androidx.compose.animation.Crossfade(targetState=key,animationSpec=androidx.compose.animation.core.tween(if(reduceMotion) 0 else 550),label="treeStage",modifier=modifier) { (species,stage) ->
        Canvas(Modifier.fillMaxSize()) {
            val t=clock.value;val s=min(size.width,size.height)*.93f;val x=size.width*.5f;val y=size.height*.84f
            drawIntoCanvas{cc->val c=cc.nativeCanvas
                painter.bitmap(c,assets["environment/shadow"],x-s*.35f,y-s*.08f,s*.7f,s*.21f)
                painter.bitmap(c,assets["environment/rock_cluster"],x-s*.50f,y-s*.16f,s*.38f,s*.30f)
                painter.bitmap(c,assets["environment/fern"],x+s*.24f,y-s*.22f,s*.23f,s*.25f)
                painter.tree(c,assets.tree(species,stage),x,y,s,if(reduceMotion||stage==0)0f else sin(t*1.13f)*s*.018f)
                painter.bitmap(c,assets["environment/sunlight"],0f,0f,size.width,size.height,140)
            }
            if(!reduceMotion) for(i in 0..9){val p=Offset(x+cos(t*.32f+i*2f)*s*.38f,y-s*(.15f+(i%4)*.14f)+sin(t+i)*8);drawCircle(Color(0xFFFFE7A0).copy(alpha=.3f+.25f*sin(t*1.6f+i)),2f,p)}
        }
    }
}
