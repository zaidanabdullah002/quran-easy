package com.zaidan.quraneasy.feature.rijalalfajr

import android.media.AudioAttributes
import android.media.SoundPool

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import com.zaidan.quraneasy.feature_rijal_al_fajr.R
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.*

private val Cyan = Color(0xFF38BDF8)
private val Teal = Color(0xFF2DD4BF)
private val Emerald = Color(0xFF10B981)
private val Gold = Color(0xFFF2BE71)
private val Ink = Color(0xFF050807)

// Only advances while visible. Reads happen in draw/layout layers, not the composition tree.
@Composable
private fun ambientTime(enabled: Boolean = true): State<Float> {
    val time = remember { mutableFloatStateOf(0f) }
    val lifecycle by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    LaunchedEffect(enabled, lifecycle) {
        val scale = currentCoroutineContext()[MotionDurationScale]?.scaleFactor ?: 1f
        if (enabled && scale > 0f && lifecycle.isAtLeast(Lifecycle.State.RESUMED)) {
            var previous = 0L
            while (true) withFrameNanos { now ->
                if (previous != 0L) time.floatValue += (now - previous) / 1_000_000_000f / scale
                previous = now
            }
        }
    }
    return time
}

@Composable
fun RijalAlFajrTeaser(onClick: () -> Unit, modifier: Modifier = Modifier, tourActive: Boolean = false) {
    val time = ambientTime(!tourActive)
    val shape = RoundedCornerShape(24.dp)
    Surface(onClick = onClick, enabled = !tourActive, shape = shape,
        color = Color(0xFF080E0C), contentColor = Color.White,
        border = BorderStroke(1.dp, Emerald.copy(alpha = .4f)),
        modifier = modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Row(Modifier.drawBehind { cardWaves(time.value) }.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.size(48.dp).background(Color(0xFF162620), RoundedCornerShape(16.dp))
                .border(1.dp, Cyan.copy(alpha = .4f), RoundedCornerShape(16.dp)), Alignment.Center) {
                Icon(Icons.Outlined.WbTwilight, null, Modifier.size(26.dp), tint = Teal)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        stringResource(R.string.rijal_al_fajr_title),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    Text("رجال الفجر", fontSize = 11.sp, color = Teal)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Canvas(Modifier.size(10.dp)) {
                        val p = (time.value % 1.5f) / 1.5f
                        drawCircle(Emerald.copy(alpha = (1-p)*.6f), radius = size.minDimension*(.3f+p*.6f))
                        drawCircle(Emerald, radius = 3.dp.toPx())
                    }
                    Text(stringResource(R.string.rijal_al_fajr_badge), color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            Text(stringResource(R.string.rijal_al_fajr_soon), color = Color.White, fontSize = 10.sp,
                modifier = Modifier.background(Cyan.copy(alpha = .16f), CircleShape)
                    .border(1.dp, Cyan.copy(alpha = .5f), CircleShape).padding(horizontal = 10.dp, vertical = 5.dp))
            Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null, tint = Cyan,
                modifier = Modifier.size(30.dp).background(Color(0xFF16201B), CircleShape)
                    .border(1.dp, Cyan.copy(alpha = .4f), CircleShape).padding(6.dp))
        }
    }
}

private fun DrawScope.cardWaves(t: Float) {
    val w = size.width
    val h = size.height
    drawRect(Brush.linearGradient(listOf(Color(0xFF080E0C), Color(0xFF0F1714))))
    val drift = (sin(t * 2 * PI / 5.5).toFloat() + 1f) / 2f
    drawRect(Brush.radialGradient(listOf(Cyan.copy(alpha = .21f), Color.Transparent),
        Offset(w * drift, h * .3f), w * .65f))
    drawRect(Brush.radialGradient(listOf(Emerald.copy(alpha = .22f), Color.Transparent),
        Offset(w * (1-drift), h), w * .6f))
    val pulse = (sin(t * 2 * PI / 5).toFloat() + 1f) / 2f
    drawRoundRect(lerp(Emerald.copy(alpha=.32f), Cyan.copy(alpha=.55f), pulse),
        cornerRadius=androidx.compose.ui.geometry.CornerRadius(24.dp.toPx()),
        style=Stroke((1f + pulse).dp.toPx()))
    val beam = (t % 4.8f / 4.8f * 3.4f - 1.2f) * w
    drawRect(Brush.horizontalGradient(listOf(Color.Transparent, Teal.copy(alpha = .15f), Color.Transparent), beam, beam+w*.75f))
    repeat(2) { layer ->
        val path = Path()
        for (i in 0..100) {
            val x = w*i/100f
            val y = h*.76f + sin(x/w*PI*2 + t*2*PI/(if(layer==0) 5.2 else -7.0)).toFloat()*h*.12f
            if(i==0) path.moveTo(x,y) else path.lineTo(x,y)
        }
        val brush = Brush.horizontalGradient(listOf(Cyan.copy(alpha=.1f), Teal.copy(alpha=.5f), Emerald.copy(alpha=.3f)))
        drawPath(path, brush, style=Stroke(if(layer==0) 1.5.dp.toPx() else 1.dp.toPx(),
            pathEffect=if(layer==1) PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(),3.dp.toPx())) else null))
        if(layer==0) {
            path.lineTo(w,h); path.lineTo(0f,h); path.close()
            drawPath(path, brush, alpha=.25f)
        }
    }
}

@Composable
fun RijalAlFajrScreen(onBack: () -> Unit) {
    val time = ambientTime()
    val context = LocalContext.current
    val soundPool = remember {
        SoundPool.Builder().setMaxStreams(1).setAudioAttributes(AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()).build()
    }
    var soundId by remember { mutableIntStateOf(0) }
    val lifecycle by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    DisposableEffect(soundPool) {
        soundPool.setOnLoadCompleteListener { _, id, status -> if (status == 0) soundId = id }
        soundPool.load(context, R.raw.rijal_celebration, 1)
        onDispose { soundPool.release() }
    }
    LaunchedEffect(lifecycle) {
        if (!lifecycle.isAtLeast(Lifecycle.State.RESUMED)) soundPool.autoPause()
    }
    var entered by rememberSaveable { mutableStateOf(false) }
    val entrance = remember { Animatable(if (entered) 1f else 0f) }
    val burst = remember { Animatable(if (entered) 1f else 0f) }
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    var feedback by rememberSaveable { mutableStateOf(true) }
    var celebrating by remember { mutableStateOf(false) }
    var dismissing by remember { mutableStateOf(false) }
    val snackbar = remember { SnackbarHostState() }
    val previewMessage = stringResource(R.string.rijal_al_fajr_preview)
    val feedbackLabel = stringResource(if (feedback) R.string.rijal_al_fajr_feedback_off else R.string.rijal_al_fajr_feedback_on)
    LaunchedEffect(Unit) {
        if (!entered) {
            entered = true
            launch { entrance.animateTo(1f, tween(2000, easing = LinearEasing)) }
            burst.animateTo(1f, tween(2000, easing = LinearEasing))
        }
    }
    fun celebrate() {
        if (celebrating) return
        celebrating = true
        if (feedback) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            if (soundId != 0) soundPool.play(soundId, .5f, .5f, 1, 0, 1f)
        }
        scope.launch {
            try { burst.snapTo(0f); burst.animateTo(1f, tween(2000, easing = LinearEasing)) }
            finally { celebrating = false }
        }
    }
    fun dismissWithCelebration() {
        if (dismissing) return
        dismissing = true
        if (feedback) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            if (soundId != 0) soundPool.play(soundId, .5f, .5f, 1, 0, 1f)
        }
        scope.launch {
            burst.snapTo(0f)
            // Keep the screen visible long enough for the confirmation burst to register.
            burst.animateTo(.55f, tween(650, easing = LinearEasing))
            delay(80)
            onBack()
        }
    }
    Box(Modifier.fillMaxSize().background(Ink).drawBehind { sanctuaryGrid() }) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Outlined.ArrowBack, stringResource(R.string.rijal_al_fajr_back), tint = Color.White)
                }
                Column(Modifier.weight(1f).padding(start = 4.dp)) {
                    Text(stringResource(R.string.rijal_al_fajr_title), color=Color.White, fontSize=19.sp)
                    Text(stringResource(R.string.rijal_al_fajr_locator), color=Teal, fontSize=10.sp, letterSpacing=1.sp)
                }
                IconButton(onClick={ feedback = !feedback; if (!feedback) soundPool.autoPause() }, modifier=Modifier.size(48.dp)) {
                    Text(if(feedback) "SFX" else "MUTE", color=Teal, fontSize=10.sp,
                        modifier=Modifier.semantics {
                            contentDescription = feedbackLabel
                        })
                }
                IconButton(onClick={ celebrate() }, modifier=Modifier.size(48.dp)) {
                    Icon(Icons.Outlined.Replay, stringResource(R.string.rijal_al_fajr_replay), tint=Teal, modifier=Modifier.size(22.dp))
                }
                IconButton(onClick={ scope.launch { snackbar.showSnackbar(previewMessage) } }, modifier=Modifier.size(48.dp)) {
                    Icon(Icons.Outlined.Info, stringResource(R.string.rijal_al_fajr_info), tint=Color.White.copy(alpha=.7f), modifier=Modifier.size(20.dp))
                }
            }
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                val availableHeight = maxHeight
                Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
                    .heightIn(min=availableHeight).padding(horizontal=24.dp, vertical=28.dp),
                    horizontalAlignment=Alignment.CenterHorizontally, verticalArrangement=Arrangement.Center) {
                    Surface(color=Color(0xFF121C17), shape=CircleShape, border=BorderStroke(1.dp,Teal.copy(alpha=.25f)),
                        modifier=Modifier.cascade(entrance,450)) {
                        Row(Modifier.padding(horizontal=14.dp,vertical=7.dp), verticalAlignment=Alignment.CenterVertically,
                            horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                            Box(Modifier.size(8.dp).background(Color(0xFF00F2FE),CircleShape))
                            Text(stringResource(R.string.rijal_al_fajr_sanctuary), fontSize=10.sp, letterSpacing=1.2.sp,
                                color=Color(0xFFDFE4DE), fontWeight=FontWeight.SemiBold)
                        }
                    }
                    Spacer(Modifier.height(28.dp))
                    Canvas(Modifier.size(238.dp)) { reactor(time.value, burst.value) }
                    Spacer(Modifier.height(28.dp))
                    Text(stringResource(R.string.rijal_al_fajr_headline), color=Color.White, fontFamily=FontFamily.Serif,
                        fontSize=28.sp,lineHeight=34.sp, fontWeight=FontWeight.Medium, textAlign=TextAlign.Center,
                        modifier=Modifier.cascade(entrance,620))
                    Spacer(Modifier.height(16.dp))
                    Text(stringResource(R.string.rijal_al_fajr_body),color=Color(0xFFBCCAC0),fontSize=14.5.sp,
                        lineHeight=23.sp,textAlign=TextAlign.Center,modifier=Modifier.widthIn(max=310.dp).cascade(entrance,780))
                    Spacer(Modifier.height(32.dp))
                    Surface(onClick={ dismissWithCelebration() }, enabled = !dismissing,
                        shape=CircleShape, color=Color.Transparent,
                        modifier=Modifier.widthIn(max=280.dp).fillMaxWidth().cascade(entrance,950)) {
                        Row(Modifier.background(Brush.horizontalGradient(listOf(Cyan,Teal,Cyan))).drawBehind {
                            val x=(time.value%3.4f/3.4f*4f-1.5f)*size.width
                            drawRect(Brush.horizontalGradient(listOf(Color.Transparent,Color.White.copy(alpha=.4f),Color.Transparent),x,x+size.width*.5f))
                        }.padding(horizontal=24.dp,vertical=15.dp), horizontalArrangement=Arrangement.Center,
                            verticalAlignment=Alignment.CenterVertically) {
                            Text(stringResource(R.string.rijal_al_fajr_dismiss),color=Color(0xFF041219),fontSize=15.sp)
                            Spacer(Modifier.width(12.dp))
                            Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight,null,tint=Color(0xFF041219),modifier=Modifier.size(18.dp))
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    TextButton(onClick={ scope.launch { snackbar.showSnackbar(previewMessage) } }, modifier=Modifier.cascade(entrance,1120)) {
                        Icon(Icons.Outlined.Notifications,null,tint=Cyan,modifier=Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.rijal_al_fajr_notify),color=Teal,fontSize=12.sp,textAlign=TextAlign.Center)
                    }
                }
            }
        }
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter).safeDrawingPadding())
    }
}

private fun Modifier.cascade(progress: Animatable<Float, AnimationVector1D>, delay: Int) = graphicsLayer {
    val p = ((progress.value*2000-delay)/850f).coerceIn(0f,1f)
    val eased = 1f-(1f-p).pow(3)
    alpha=eased
    translationY=(1f-eased)*22.dp.toPx()
}

private fun DrawScope.sanctuaryGrid() {
    drawRect(Brush.radialGradient(listOf(Teal.copy(alpha=.1f),Color.Transparent),Offset(size.width*.5f,0f),size.width*.85f))
    drawRect(Brush.radialGradient(listOf(Gold.copy(alpha=.045f),Color.Transparent),Offset(size.width*.5f,size.height*.45f),size.width*.8f))
    val step=44.dp.toPx()
    for (x in 0..(size.width/step).toInt()) for(y in 0..(size.height/step).toInt()) {
        val left=x*step; val top=y*step
        val path=Path().apply { moveTo(left+step/2,top);lineTo(left+step,top+step/2);lineTo(left+step/2,top+step);lineTo(left,top+step/2);close() }
        drawPath(path,Color.White.copy(alpha=.045f),style=Stroke(.75.dp.toPx()))
        drawCircle(Color.White.copy(alpha=.035f),7.dp.toPx(),Offset(left+step/2,top+step/2),style=Stroke(.6.dp.toPx(),pathEffect=PathEffect.dashPathEffect(floatArrayOf(1.5.dp.toPx(),2.dp.toPx()))))
    }
}

private fun DrawScope.reactor(t: Float, burst: Float) {
    val unit=size.minDimension/238f
    val c=center
    val elapsed=burst*2000f
    fun ring(color: Color, radius: Float, width: Float=1f) = drawCircle(color,radius*unit,c,style=Stroke(width*unit))
    drawCircle(Brush.radialGradient(listOf(Teal.copy(alpha=.12f+(sin(t*2*PI/5).toFloat()+1)*.025f),Color.Transparent),c,119*unit),119*unit,c)
    repeat(2) { i ->
        val p=((t+i*2.1f)%4.2f)/4.2f
        ring((if(i==0) Teal else Gold).copy(alpha=(1-p)*.2f),95*(.78f+.58f*p))
    }
    if(elapsed<1570) {
        repeat(2) { i ->
            val p=((elapsed-i*120)/(if(i==0)1250f else 1450f)).coerceIn(0f,1f)
            val eased=1f-(1f-p).pow(3)
            val color=if(i==0) Cyan else Gold
            val radius=90*(.1f+(if(i==0)2.7f else 3.3f)*eased)
            ring(color.copy(alpha=(1-p)*.45f),radius,4-3*p)
            ring(color.copy(alpha=(1-p)*.09f),radius,14-10*p)
        }
        val flash=(1f-abs(elapsed/550f-1f)).coerceIn(0f,1f)
        drawCircle(Brush.radialGradient(listOf(Color.White.copy(alpha=flash*.35f),Cyan.copy(alpha=flash*.15f),Color.Transparent),c,180*unit),180*unit,c)
    }
    val scale=when {
        elapsed<517 -> .35f+.8f*FastOutSlowInEasing.transform(elapsed/517)
        elapsed<805 -> 1.15f-.19f*((elapsed-517)/288)
        elapsed<977 -> .96f+.07f*((elapsed-805)/172)
        elapsed<1150 -> 1.03f-.03f*((elapsed-977)/173)
        else -> 1f
    }
    scale(scale,scale,c) {
        drawCircle(Color(0xFF0D1411).copy(alpha=.6f),119*unit,c)
        ring(Gold.copy(alpha=.08f),119f)
        drawCircle(Color(0xFF121C18),107*unit,c)
        ring(Cyan.copy(alpha=.12f),107f)
        drawCircle(Color(0xFF0B120F),98*unit,c)
        ring(Color.White.copy(alpha=.08f),98f)
        rotate(t/14f*360f,c) {
            drawCircle(Brush.sweepGradient(listOf(Color.Transparent,Color.Transparent,Color.Transparent,Cyan.copy(alpha=.02f),Teal.copy(alpha=.4f)),c),97*unit,c)
        }
        drawCircle(Color.White.copy(alpha=.15f),90*unit,c,style=Stroke(unit,pathEffect=PathEffect.dashPathEffect(floatArrayOf(3*unit,2*unit))))
        listOf(Offset(0f,-90f) to Cyan,Offset(0f,90f) to Gold,Offset(-90f,0f) to Color.Gray,Offset(90f,0f) to Color.Gray).forEach { (p,col) ->
            drawCircle(col,2*unit,c+p*unit)
        }
        drawCircle(Brush.verticalGradient(listOf(Color(0xFF1C2722),Color(0xFF101915),Color(0xFF0B110E)),c.y-69*unit,c.y+69*unit),69*unit,c)
        drawCircle(Brush.radialGradient(listOf(Cyan.copy(alpha=.18f),Color.Transparent),c+Offset(0f,-45*unit),90*unit),69*unit,c)
        drawCircle(Brush.radialGradient(listOf(Color(0xFFE59787).copy(alpha=.16f),Color.Transparent),c+Offset(0f,65*unit),80*unit),69*unit,c)
        ring(Color.White.copy(alpha=.2f),69f)
        translate(c.x-39*unit,c.y-39*unit) { scale(78*unit/80,78*unit/80,Offset.Zero) { dawnEmblem() } }
    }
}

private val starPath=PathParser().parsePathString("M40 12 L42.4 18.6 L49 21 L42.4 23.4 L40 30 L37.6 23.4 L31 21 L37.6 18.6 Z").toPath()
private val horizonPath=PathParser().parsePathString("M17 52 C24 50 32 49 40 49 C48 49 56 50 63 52").toPath()
private fun DrawScope.dawnEmblem() {
    val gradient=Brush.linearGradient(listOf(Cyan,Teal,Gold,Color(0xFFE59787)),Offset(12f,12f),Offset(68f,70f))
    drawPath(starPath,gradient)
    listOf(Triple(Offset(22f,32f),-40f,7.5f),Triple(Offset(30f,27f),-20f,6.5f),Triple(Offset(47.5f,26f),20f,6.5f),Triple(Offset(55.5f,30f),40f,7.5f)).forEach { (p,a,h) ->
        rotate(a,p) { drawRoundRect(gradient,p,Size(3f,h),androidx.compose.ui.geometry.CornerRadius(1.5f)) }
    }
    drawArc(gradient,180f,180f,true,Offset(28f,35f),Size(24f,24f))
    drawPath(horizonPath,Brush.horizontalGradient(listOf(Cyan.copy(alpha=.1f),Gold.copy(alpha=.9f),Color(0xFFE59787).copy(alpha=.1f)),16f,64f),style=Stroke(2f,cap=StrokeCap.Round))
    drawLine(Color.White.copy(alpha=.25f),Offset(19f,55.5f),Offset(61f,55.5f),1.2f,StrokeCap.Round)
    drawCircle(Gold,1.8f,Offset(40f,55.5f))
}
