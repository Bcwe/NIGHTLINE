package com.nightline.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF090D12)
private val Panel = Color(0xFF111923)
private val Raised = Color(0xFF1B2936)
private val Gold = Color(0xFFC6A36A)
private val Muted = Color(0xFF8995A3)
private val Paper = Color(0xFFE9E5DC)
private val Teal = Color(0xFF78A9A5)
private enum class Screen { HOME, CASE, PHONE, EVIDENCE, PEOPLE, SCENE, CHAPTER }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(9, 13, 18)
        window.navigationBarColor = android.graphics.Color.rgb(9, 13, 18)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(background = Ink, surface = Panel, primary = Gold, secondary = Teal, onBackground = Paper, onSurface = Paper)) {
                NightlineApp()
            }
        }
    }
}

@Composable
private fun NightlineApp() {
    val context = LocalContext.current
    val save = remember(context) { context.getSharedPreferences("nightline_case_save", android.content.Context.MODE_PRIVATE) }
    var screen by remember { mutableStateOf(Screen.HOME) }
    var phoneTab by remember { mutableStateOf(save.getString("phoneTab", "MESSAGES") ?: "MESSAGES") }
    var deletedRecovered by remember { mutableStateOf(save.getBoolean("deletedRecovered", false)) }
    var voiceMemoReviewed by remember { mutableStateOf(save.getBoolean("voiceMemoReviewed", false)) }
    var photoFound by remember { mutableStateOf(save.getBoolean("photoFound", false)) }
    var callFound by remember { mutableStateOf(save.getBoolean("callFound", false)) }
    var connected by remember { mutableStateOf(save.getBoolean("connected", false)) }
    var suspect by remember { mutableStateOf(save.getString("suspect", "AVA REED") ?: "AVA REED") }
    var interviewStep by remember { mutableIntStateOf(save.getInt("interviewStep", 0)) }
    var nextLead by remember { mutableStateOf(save.getBoolean("nextLead", false)) }
    var sceneStep by remember { mutableIntStateOf(save.getInt("sceneStep", 0)) }
    var sceneClue by remember { mutableStateOf(save.getBoolean("sceneClue", false)) }
    var chapterStage by remember { mutableIntStateOf(save.getInt("chapterStage", 0)) }
    var chapterBranch by remember { mutableStateOf(save.getString("chapterBranch", "") ?: "") }
    var archiveEvidence by remember { mutableStateOf(save.getBoolean("archiveEvidence", false)) }
    var dockEvidence by remember { mutableStateOf(save.getBoolean("dockEvidence", false)) }
    var witnessEvidence by remember { mutableStateOf(save.getBoolean("witnessEvidence", false)) }
    var finalDeduction by remember { mutableStateOf(save.getBoolean("finalDeduction", false)) }
    LaunchedEffect(phoneTab, deletedRecovered, voiceMemoReviewed, photoFound, callFound, connected, suspect, interviewStep, nextLead, sceneStep, sceneClue, chapterStage, chapterBranch, archiveEvidence, dockEvidence, witnessEvidence, finalDeduction) {
        save.edit()
            .putString("phoneTab", phoneTab)
            .putBoolean("deletedRecovered", deletedRecovered)
            .putBoolean("voiceMemoReviewed", voiceMemoReviewed)
            .putBoolean("photoFound", photoFound)
            .putBoolean("callFound", callFound)
            .putBoolean("connected", connected)
            .putString("suspect", suspect)
            .putInt("interviewStep", interviewStep)
            .putBoolean("nextLead", nextLead)
            .putInt("sceneStep", sceneStep)
            .putBoolean("sceneClue", sceneClue)
            .putInt("chapterStage", chapterStage).putString("chapterBranch", chapterBranch)
            .putBoolean("archiveEvidence", archiveEvidence).putBoolean("dockEvidence", dockEvidence)
            .putBoolean("witnessEvidence", witnessEvidence).putBoolean("finalDeduction", finalDeduction)
            .apply()
    }
    val count = 1 + (if (photoFound) 1 else 0) + (if (callFound) 1 else 0)
    Surface(Modifier.fillMaxSize(), color = Ink) {
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.weight(1f)) {
                when (screen) {
                    Screen.HOME -> HomeScreen({ screen = Screen.CHAPTER }, { screen = Screen.PHONE }, { screen = Screen.EVIDENCE })
                    Screen.CASE -> CaseScreen(count, nextLead, { screen = Screen.PHONE }, { screen = Screen.EVIDENCE }, { screen = Screen.PEOPLE })
                    Screen.PHONE -> PhoneScreen(phoneTab, { phoneTab = it }, photoFound, callFound, deletedRecovered, voiceMemoReviewed, { photoFound = true }, { callFound = true }, { deletedRecovered = true }, { voiceMemoReviewed = true })
                    Screen.EVIDENCE -> EvidenceScreen(photoFound, callFound, connected, { connected = true }, { screen = Screen.PEOPLE })
                    Screen.PEOPLE -> PeopleScreen(suspect, { suspect = it; interviewStep = 0 }, interviewStep, connected, {
                        interviewStep = it
                        if (it == 3 && connected) nextLead = true
                    })
                    Screen.SCENE -> CrimeSceneScreen(sceneStep, sceneClue, { sceneStep = it }, { sceneClue = true }, { screen = Screen.EVIDENCE })
                    Screen.CHAPTER -> Chapter001Screen(chapterStage, chapterBranch, archiveEvidence, dockEvidence, witnessEvidence, finalDeduction, { chapterStage = it }, { chapterBranch = it }, { archiveEvidence = true }, { dockEvidence = true }, { witnessEvidence = true }, { finalDeduction = true }, { chapterStage = 0; screen = Screen.HOME })
                }
            }
            if (screen != Screen.HOME) BottomBar(screen) { screen = it }
        }
    }
}

@Composable
private fun Page(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF111B25), Ink, Color(0xFF070A0F))))) {
        Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 11.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(30.dp).border(1.dp, Gold.copy(alpha = .75f), RoundedCornerShape(9.dp)), Alignment.Center) {
                Text("N", color = Gold, fontSize = 15.sp, fontWeight = FontWeight.Light)
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text("NIGHTLINE", color = Paper, fontSize = 11.sp, letterSpacing = 2.4.sp, fontWeight = FontWeight.Bold)
                Text("BLACKWATER CITY  /  INVESTIGATION UNIT", color = Muted, fontSize = 7.sp, letterSpacing = .9.sp)
            }
            Column(horizontalAlignment = Alignment.End) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(5.dp).background(Teal, CircleShape))
                    Spacer(Modifier.width(5.dp))
                    Text("SECURE", color = Teal, fontSize = 8.sp, letterSpacing = 1.sp)
                }
                Text("CASE 001  •  ACTIVE", color = Muted, fontSize = 7.sp)
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(Brush.horizontalGradient(listOf(Color.Transparent, Color(0xFF53616A), Color.Transparent))))
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 19.dp), content = content)
    }
}

@Composable
private fun HomeScreen(start: () -> Unit, phone: () -> Unit, evidence: () -> Unit) {
    Page {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Label("BLACKWATER CITY  /  PRIVATE CASEWORK", Teal)
                Spacer(Modifier.height(5.dp))
                Text("NIGHTLINE", color = Paper, fontSize = 27.sp, letterSpacing = 5.sp, fontWeight = FontWeight.Light)
            }
            Box(Modifier.size(38.dp).border(1.dp, Color(0xFF394955), CircleShape), Alignment.Center) {
                Text("NV", color = Gold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(22.dp))
        Row(Modifier.fillMaxWidth().background(Color(0xFF101A22), RoundedCornerShape(12.dp)).border(1.dp, Color(0xFF273743), RoundedCornerShape(12.dp)).padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(7.dp).background(Teal, CircleShape))
            Spacer(Modifier.width(9.dp))
            Label("SECURE SESSION  •  DEVICE ENCRYPTED", Teal)
            Spacer(Modifier.weight(1f))
            Label("ONLINE", Muted)
        }
        Spacer(Modifier.height(20.dp))
        Box(Modifier.fillMaxWidth().height(285.dp).clip(RoundedCornerShape(20.dp)).background(Brush.verticalGradient(listOf(Color(0xFF293B47), Color(0xFF111B25), Color(0xFF080D13))))) {
            Canvas(Modifier.fillMaxSize()) {
                val w=size.width; val h=size.height
                drawRect(Brush.verticalGradient(listOf(Color(0xFF40515A).copy(alpha=.15f), Color(0xFF05090D))))
                for(i in 0..12) {
                    val x=w*i/12f
                    val bh=h*(.18f + ((i*37)%7)*.045f)
                    drawRect(Color(0xFF080F16), Offset(x,h-bh), Size(w/13f+2f,bh))
                    for(j in 0..3) drawRect(Gold.copy(alpha=.13f), Offset(x+8f+j*12f,h-bh+12f), Size(3f,4f))
                }
                drawRect(Color(0xFF070B10).copy(alpha=.8f), Offset(0f,h*.83f), Size(w,h*.17f))
                for(i in 0..24) drawLine(Color(0xFF8AA2A8).copy(alpha=.12f), Offset(w*i/24f,h*.84f), Offset(w*i/24f-35f,h), 1f)
            }
            Column(Modifier.align(Alignment.BottomStart).padding(20.dp)) {
                Label("CASE 001  /  MISSING PERSON", Gold)
                Spacer(Modifier.height(9.dp))
                Text("THE GIRL WHO\nCALLED AT 2:13", color=Paper, fontSize=29.sp, lineHeight=34.sp, fontWeight=FontWeight.Medium)
                Spacer(Modifier.height(8.dp))
                Text("MARA VOSS  •  LAST SIGNAL 02:13 AM", color=Color(0xFFC4D0D2), fontSize=10.sp, letterSpacing=1.sp)
            }
            Box(Modifier.align(Alignment.TopEnd).padding(15.dp).background(Color(0xAA080D12), RoundedCornerShape(8.dp)).padding(horizontal=10.dp, vertical=7.dp)) {
                Label("NEW EVIDENCE", Teal)
            }
        }
        Spacer(Modifier.height(18.dp))
        Text("Three nights ago, Mara vanished.", color=Paper, fontSize=18.sp, fontWeight=FontWeight.Medium)
        Spacer(Modifier.height(6.dp))
        Text("Tonight, her phone came back online. The message contains a photograph of a room that does not appear on any city plan.", color=Muted, fontSize=13.sp, lineHeight=20.sp)
        Spacer(Modifier.height(20.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.spacedBy(9.dp)) {
            Column(Modifier.weight(1f).background(Panel, RoundedCornerShape(12.dp)).padding(13.dp)) {
                Label("LAST KNOWN", Muted); Spacer(Modifier.height(7.dp))
                Text("EAST QUAY", color=Paper, fontSize=13.sp, fontWeight=FontWeight.Bold)
                Text("23:08 • ARCHIVE", color=Gold, fontSize=9.sp)
            }
            Column(Modifier.weight(1f).background(Panel, RoundedCornerShape(12.dp)).padding(13.dp)) {
                Label("OPEN LEADS", Muted); Spacer(Modifier.height(7.dp))
                Text("03 ACTIVE", color=Paper, fontSize=13.sp, fontWeight=FontWeight.Bold)
                Text("1 UNVERIFIED", color=Teal, fontSize=9.sp)
            }
        }
        Spacer(Modifier.height(20.dp))
        PrimaryAction("RESUME INVESTIGATION", "Enter Case 001 • progress saved", start)
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.spacedBy(9.dp)) {
            Box(Modifier.weight(1f).background(Raised, RoundedCornerShape(11.dp)).clickable { phone() }.padding(15.dp)) {
                Column { Text("▣", color=Gold, fontSize=19.sp); Spacer(Modifier.height(7.dp)); Text("MARA'S PHONE", color=Paper, fontSize=10.sp, fontWeight=FontWeight.Bold) }
            }
            Box(Modifier.weight(1f).background(Raised, RoundedCornerShape(11.dp)).clickable { evidence() }.padding(15.dp)) {
                Column { Text("⌕", color=Gold, fontSize=22.sp); Spacer(Modifier.height(4.dp)); Text("EVIDENCE FILE", color=Paper, fontSize=10.sp, fontWeight=FontWeight.Bold) }
            }
        }
        Spacer(Modifier.height(18.dp))
        Label("EVERY DISAPPEARANCE LEAVES A SHADOW.", Muted)
    }
}

@Composable
private fun CaseScreen(count: Int, unlocked: Boolean, phone: () -> Unit, evidence: () -> Unit, people: () -> Unit) {
    Page {
        Label("ACTIVE CASE  /  001  /  BLACKWATER CITY", Gold)
        Spacer(Modifier.height(8.dp))
        Text("The Girl Who\nCalled at 2:13", color = Paper, fontSize = 31.sp, lineHeight = 37.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(7.dp))
        Label("MISSING PERSON • MARA VOSS • DAY 03", Muted)
        Spacer(Modifier.height(17.dp))
        Box(Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(16.dp)).background(Brush.verticalGradient(listOf(Color(0xFF40535E), Color(0xFF17232D), Color(0xFF080D13))))) {
            Canvas(Modifier.fillMaxSize()) {
                val w=size.width; val h=size.height
                drawRect(Brush.verticalGradient(listOf(Color(0xFF6B8088).copy(alpha=.16f), Color(0xFF070B10))))
                for(i in 0..15) {
                    val x=w*i/15f
                    val bh=h*(.25f+((i*19)%8)*.045f)
                    drawRect(Color(0xFF080E14), Offset(x,h-bh), Size(w/15f+2f,bh))
                    for(j in 0..2) drawRect(Gold.copy(alpha=.16f), Offset(x+7f+j*13f,h-bh+12f), Size(3f,5f))
                }
                drawRect(Color(0xFF080C11).copy(alpha=.85f), Offset(0f,h*.85f), Size(w,h*.15f))
                for(i in 0..30) drawLine(Color(0xFF9BAFB5).copy(alpha=.12f), Offset(w*i/30f,h*.85f), Offset(w*i/30f-25f,h), 1f)
                drawCircle(Color(0xFFB8C8C5).copy(alpha=.09f), w*.18f, Offset(w*.79f,h*.27f))
            }
            Column(Modifier.align(Alignment.BottomStart).padding(17.dp)) {
                Label("LAST KNOWN SIGNAL  /  02:13 AM", Gold)
                Spacer(Modifier.height(6.dp))
                Text("EAST QUAY", color=Paper, fontSize=23.sp, letterSpacing=2.sp, fontWeight=FontWeight.Light)
                Text("RAIN • LOW VISIBILITY • NO WITNESSES", color=Color(0xFFCAD2D0), fontSize=8.sp, letterSpacing=.8.sp)
            }
            Box(Modifier.align(Alignment.TopEnd).padding(12.dp).background(Color(0xCC080D12), RoundedCornerShape(6.dp)).padding(horizontal=9.dp, vertical=6.dp)) { Label("OPEN CASE", Teal) }
        }
        Spacer(Modifier.height(17.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            Column(Modifier.weight(1f).background(Color(0xFF131F28), RoundedCornerShape(11.dp)).border(1.dp, Color(0xFF2B3B45), RoundedCornerShape(11.dp)).padding(12.dp)) {
                Label("EVIDENCE", Muted); Spacer(Modifier.height(6.dp)); Text("$count / 3", color=Paper, fontSize=20.sp, fontWeight=FontWeight.Medium); Text("verified items", color=Teal, fontSize=9.sp)
            }
            Column(Modifier.weight(1f).background(Color(0xFF131F28), RoundedCornerShape(11.dp)).border(1.dp, Color(0xFF2B3B45), RoundedCornerShape(11.dp)).padding(12.dp)) {
                Label("LEADS", Muted); Spacer(Modifier.height(6.dp)); Text(if(unlocked) "04" else "03", color=Paper, fontSize=20.sp, fontWeight=FontWeight.Medium); Text(if(unlocked) "new lead found" else "awaiting review", color=Gold, fontSize=9.sp)
            }
            Column(Modifier.weight(1f).background(Color(0xFF131F28), RoundedCornerShape(11.dp)).border(1.dp, Color(0xFF2B3B45), RoundedCornerShape(11.dp)).padding(12.dp)) {
                Label("STATUS", Muted); Spacer(Modifier.height(6.dp)); Text("ACTIVE", color=Teal, fontSize=13.sp, fontWeight=FontWeight.Bold); Text("case file 001", color=Muted, fontSize=9.sp)
            }
        }
        Spacer(Modifier.height(17.dp))
        Label("CASE BRIEF  /  CONFIDENTIAL", Gold)
        Spacer(Modifier.height(8.dp))
        Text("Mara Voss, 22, disappeared after leaving the East Quay library. Three nights later, her phone reconnected and delivered a message: “You were never supposed to find me.” The attached image shows a room missing from every public city plan.", color=Paper, fontSize=13.sp, lineHeight=20.sp)
        Spacer(Modifier.height(18.dp))
        Label("INVESTIGATION ROUTE", Gold)
        Spacer(Modifier.height(9.dp))
        LeadRow("01", "Mara's phone", "Recover messages, calls and the damaged room photograph", phone)
        Spacer(Modifier.height(8.dp))
        LeadRow("02", "Evidence board", "Compare timestamps and connect the East Quay marking", evidence)
        Spacer(Modifier.height(8.dp))
        LeadRow("03", "Suspect interviews", "Test the roommate's account against the recovered evidence", people)
        if (unlocked) {
            Spacer(Modifier.height(12.dp))
            EvidencePanel("NEW LEAD / UNLOCKED", "The service corridor", "Recovered call metadata points to a restricted access corridor beneath the East Quay exchange.")
        }
    }
}

@Composable
private fun PhoneScreen(tab: String, setTab: (String) -> Unit, photoFound: Boolean, callFound: Boolean, deletedRecovered: Boolean, voiceMemoReviewed: Boolean, findPhoto: () -> Unit, findCall: () -> Unit, recoverDeleted: () -> Unit, reviewMemo: () -> Unit) {
    Page {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Label("DEVICE FORENSICS  /  MV-01", Teal)
                Spacer(Modifier.height(5.dp))
                Text("Mara's iPhone", color=Paper, fontSize=27.sp, fontWeight=FontWeight.Medium)
                Text("Recovered device • last active 3 days ago", color=Muted, fontSize=11.sp)
            }
            Box(Modifier.size(42.dp).background(Raised, CircleShape), Alignment.Center) { Text("MV", color=Gold, fontSize=12.sp, fontWeight=FontWeight.Bold) }
        }
        Spacer(Modifier.height(18.dp))
        Row(Modifier.fillMaxWidth().background(Color(0xFF101A22), RoundedCornerShape(11.dp)).padding(12.dp), verticalAlignment=Alignment.CenterVertically) {
            Box(Modifier.size(7.dp).background(Teal, CircleShape))
            Spacer(Modifier.width(8.dp))
            Label("LOCAL BACKUP MOUNTED", Teal)
            Spacer(Modifier.weight(1f))
            Label("23:08 SYNC", Muted)
        }
        Spacer(Modifier.height(18.dp))
        Row(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(13.dp)).padding(5.dp), horizontalArrangement=Arrangement.spacedBy(4.dp)) {
            listOf("MESSAGES", "DELETED", "CALLS", "MEDIA").forEach { name ->
                Box(Modifier.weight(1f).background(if(tab==name) Color(0xFF31434A) else Color.Transparent, RoundedCornerShape(9.dp)).clickable { setTab(name) }.padding(vertical=12.dp), Alignment.Center) {
                    Text(name, color=if(tab==name) Paper else Muted, fontSize=9.sp, fontWeight=FontWeight.Bold, letterSpacing=.35.sp)
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        when(tab) {
            "MESSAGES" -> {
                Row(Modifier.fillMaxWidth().padding(bottom=13.dp), verticalAlignment=Alignment.CenterVertically) {
                    Box(Modifier.size(42.dp).background(Color(0xFF34434B), CircleShape), Alignment.Center) { Text("?", color=Gold, fontSize=20.sp) }
                    Spacer(Modifier.width(11.dp))
                    Column(Modifier.weight(1f)) { Text("Unknown Number", color=Paper, fontSize=14.sp, fontWeight=FontWeight.SemiBold); Text("+00 ••• ••• 0913", color=Muted, fontSize=10.sp) }
                    Label("ENCRYPTED", Teal)
                }
                Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF26343D)))
                Spacer(Modifier.height(12.dp))
                Label("TUESDAY  /  22:41", Muted)
                Spacer(Modifier.height(14.dp))
                MessageBubble("You said you deleted it. Tell me you deleted it.", "22:41", false)
                MessageBubble("I did. I swear. Please stop calling me.", "22:44", true)
                MessageBubble("Then why is it still happening?", "22:46", false)
                MessageBubble("I can hear them in the hallway.", "22:48", true)
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.Center) { Label("—  3 DAYS LATER  —", Gold) }
                Spacer(Modifier.height(12.dp))
                MessageBubble("You were never supposed to find me.", "02:13", false)
                Spacer(Modifier.height(14.dp))
                EvidencePanel("FORENSIC FLAG  /  E-001", "Message delivered after disappearance", "The sender is masked. The device was offline when the message arrived, then briefly reconnected through an unknown local network.")
            }
            "DELETED" -> {
                Label("RECOVERED FRAGMENTS  /  3 ITEMS", Teal)
                Spacer(Modifier.height(12.dp))
                EvidencePanel("THREAD  /  MARA ↔ UNKNOWN", "Conversation fragment", "Deleted locally. Three fragments remain in the device database.")
                Spacer(Modifier.height(10.dp))
                MessageBubble("If they ask, you never saw the lower level.", "22:51", false)
                MessageBubble("I don't even know where the entrance is.", "22:53", true)
                MessageBubble("You do. You showed me the mark.", "22:54", false)
                Spacer(Modifier.height(12.dp))
                if(!deletedRecovered) PrimaryAction("RESTORE THREAD", "Recover surviving message fragments", recoverDeleted)
                else EvidencePanel("E-004 / RESTORED", "The lower-level entrance", "Mara knew an entrance below the East Quay archive.")
                Spacer(Modifier.height(12.dp))
                EvidencePanel("VOICE NOTE 07  /  00:09", "Damaged audio recording", "“Don't use the front stairs...” The recording was made inside a moving lift.")
                if(!voiceMemoReviewed) PrimaryAction("ANALYSE AUDIO TRACE", "Preserve recording metadata", reviewMemo) else Label("AUDIO METADATA PRESERVED", Teal)
            }
            "CALLS" -> {
                Label("RECENT CALLS  /  DEVICE LOG", Teal)
                Spacer(Modifier.height(12.dp))
                EvidencePanel("23:08  •  OUTGOING  •  00:04", "East Quay Service Exchange", "Unknown contact. Four-second connection. Cell handoff recorded near the archive.")
                EvidencePanel("02:13  •  INCOMING  •  00:00", "Unknown / routed locally", "Call metadata shows a private exchange and no public carrier route.")
                if(!callFound) PrimaryAction("PRESERVE CALL RECORD", "Add route metadata to evidence", findCall) else Label("CALL ROUTE ADDED TO EVIDENCE", Teal)
            }
            else -> {
                Label("MEDIA VAULT  /  DAMAGED FILES", Teal)
                Spacer(Modifier.height(12.dp))
                Box(Modifier.fillMaxWidth().height(190.dp).background(Brush.linearGradient(listOf(Color(0xFF263A45), Color(0xFF090E14))), RoundedCornerShape(15.dp)), Alignment.Center) {
                    Canvas(Modifier.fillMaxSize()) {
                        val w=size.width; val h=size.height
                        drawRect(Color(0xFF111A21).copy(alpha=.5f), Offset(w*.12f,h*.12f), Size(w*.76f,h*.76f))
                        drawRect(Color(0xFF05080C), Offset(w*.39f,h*.22f), Size(w*.22f,h*.58f))
                        drawLine(Gold.copy(alpha=.55f), Offset(w*.16f,h*.75f), Offset(w*.84f,h*.75f), 2f)
                        drawCircle(Color(0xFFB7C4C1).copy(alpha=.16f), 45f, Offset(w*.5f,h*.48f))
                    }
                    Column(horizontalAlignment=Alignment.CenterHorizontally) { Text("IMAGE_0213.JPG", color=Paper, fontSize=12.sp, fontWeight=FontWeight.Bold); Spacer(Modifier.height(5.dp)); Label("PREVIEW DAMAGED  /  42% RECOVERED", Teal) }
                }
                Spacer(Modifier.height(12.dp))
                EvidencePanel("IMAGE METADATA", "A narrow concrete room", "One chair. No windows. A painted mark near the floor reads E.Q. / S-4.")
                if(!photoFound) PrimaryAction("EXTRACT IMAGE DETAILS", "Preserve the location marking", findPhoto) else Label("IMAGE DETAILS SAVED TO EVIDENCE", Teal)
            }
        }
    }
}

@Composable
private fun EvidenceScreen(photoFound: Boolean, callFound: Boolean, connected: Boolean, connect: () -> Unit, interview: () -> Unit) {
    Page {
        Label("FORENSIC ARCHIVE  /  CASE 001", Gold)
        Spacer(Modifier.height(7.dp))
        Text("Evidence board", color=Paper, fontSize=29.sp, fontWeight=FontWeight.Medium)
        Text("Every detail matters. Build a timeline that survives scrutiny.", color=Muted, fontSize=12.sp, lineHeight=18.sp)
        Spacer(Modifier.height(15.dp))
        Row(Modifier.fillMaxWidth().background(Color(0xFF131F28), RoundedCornerShape(11.dp)).border(1.dp, Color(0xFF2C3B45), RoundedCornerShape(11.dp)).padding(13.dp), verticalAlignment=Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) { Label("CASE EVIDENCE", Muted); Spacer(Modifier.height(5.dp)); Text("${1+(if(photoFound)1 else 0)+(if(callFound)1 else 0)} / 3 VERIFIED", color=Paper, fontSize=17.sp, fontWeight=FontWeight.SemiBold) }
            Box(Modifier.size(43.dp).border(2.dp, Teal, CircleShape), Alignment.Center) { Text("${(1+(if(photoFound)1 else 0)+(if(callFound)1 else 0))*33}%", color=Teal, fontSize=10.sp, fontWeight=FontWeight.Bold) }
        }
        Spacer(Modifier.height(16.dp))
        Label("TIMELINE / RECOVERED MATERIAL", Gold)
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment=Alignment.Top) {
            Column(horizontalAlignment=Alignment.CenterHorizontally) {
                Box(Modifier.size(10.dp).background(Teal, CircleShape))
                Box(Modifier.width(1.dp).height(69.dp).background(Color(0xFF53636C)))
                Box(Modifier.size(10.dp).background(if(photoFound) Teal else Muted, CircleShape))
                Box(Modifier.width(1.dp).height(69.dp).background(Color(0xFF53636C)))
                Box(Modifier.size(10.dp).background(if(callFound) Teal else Muted, CircleShape))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                EvidencePanel("02:13 / E-001 • VERIFIED", "The message", "Recovered from Mara's device after the reported disappearance.")
                Spacer(Modifier.height(8.dp))
                EvidencePanel(if(photoFound) "MEDIA / E-002 • VERIFIED" else "MEDIA / E-002 • LOCKED", "Unknown room photograph", if(photoFound) "Painted marking: E.Q. / S-4. The image contains a location clue." else "Recover the damaged attachment from Mara's phone.")
                Spacer(Modifier.height(8.dp))
                EvidencePanel(if(callFound) "23:08 / E-003 • VERIFIED" else "23:08 / E-003 • LOCKED", "Private call route", if(callFound) "The call passed through East Quay Service Exchange." else "Preserve the call log from Mara's device.")
            }
        }
        Spacer(Modifier.height(17.dp))
        Label("DEDUCTION / CONNECTION TEST", Gold)
        Spacer(Modifier.height(8.dp))
        Text("What connects the strange room to the 02:13 call?", color=Paper, fontSize=16.sp, fontWeight=FontWeight.SemiBold)
        Text("Compare the painted mark in the photograph with the call route. A defensible link must explain both pieces of evidence.", color=Muted, fontSize=12.sp, lineHeight=18.sp)
        Spacer(Modifier.height(12.dp))
        if (!connected) PrimaryAction("CONNECT THE CLUES", if(photoFound&&callFound) "E.Q. / S-4 matches the East Quay exchange" else "Recover the photograph and call log first", if(photoFound&&callFound) connect else { {} })
        else {
            EvidencePanel("DEDUCTION CONFIRMED", "The room is connected to East Quay", "The 02:13 call was routed through the same restricted service exchange identified in the image.")
            Spacer(Modifier.height(12.dp))
            PrimaryAction("QUESTION AVA ABOUT E.Q.", "Present the verified location evidence", interview)
        }
    }
}

@Composable
private fun PeopleScreen(suspect: String, setSuspect: (String) -> Unit, step: Int, connected: Boolean, choose: (Int) -> Unit) {
    Page {
        Label("INTERVIEW ROOM  /  CASE 001", Gold)
        Spacer(Modifier.height(8.dp))
        Text("Suspect interviews", color = Paper, fontSize = 28.sp)
        Spacer(Modifier.height(12.dp))
        PortraitCard(suspect, if (suspect == "AVA REED") "MARA’S ROOMMATE • AGE 24" else "NIGHT SECURITY • AGE 51", if (suspect == "AVA REED") "AR" else "EW", if (suspect == "AVA REED") Color(0xFF634A48) else Color(0xFF42545D))
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("AVA REED", "ELIAS WARD").forEach { name ->
                Box(Modifier.weight(1f).background(if (suspect == name) Gold else Panel, RoundedCornerShape(8.dp)).clickable { setSuspect(name) }.padding(12.dp), Alignment.Center) {
                    Text(name, color = if (suspect == name) Ink else Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        Spacer(Modifier.height(18.dp))
        EvidencePanel(if (suspect == "AVA REED") "MARA'S ROOMMATE  •  AGE 24" else "NIGHT SECURITY  •  AGE 51", suspect, if (suspect == "AVA REED") "Ava keeps glancing at the recorder. She says she has already told the police everything." else "Elias worked the East Quay night shift. He claims the service exchange has been out of operation for months.")
        Spacer(Modifier.height(18.dp))
        Label("CHOOSE YOUR QUESTION", Gold)
        Spacer(Modifier.height(10.dp))
        ChoiceCard("01", if (suspect == "AVA REED") "Ask about Mara's last night at home" else "Ask about the 23:08 service call", "Start with an open question.") { choose(1) }
        Spacer(Modifier.height(8.dp))
        ChoiceCard("02", if (suspect == "AVA REED") "Challenge her timeline" else "Challenge the shutdown claim", "Press for a detail they may have omitted.") { choose(2) }
        Spacer(Modifier.height(8.dp))
        ChoiceCard("03", "Present the East Quay evidence", if (connected) "Use your verified deduction." else "Requires a confirmed evidence connection.") { if (connected) choose(3) }
        if (step > 0) {
            Spacer(Modifier.height(16.dp))
            EvidencePanel(
                if (step == 3 && connected) "CONFRONTATION / STATEMENT SHIFT" else "RECORDED RESPONSE / BRANCH " + step,
                when {
                    step == 1 && suspect == "AVA REED" -> "Ava chooses to talk"
                    step == 1 -> "Elias gives a careful answer"
                    step == 2 && connected -> "The timeline does not hold"
                    step == 2 -> "A detail is still missing"
                    else -> "A contradiction surfaced"
                },
                when {
                    suspect == "AVA REED" && step == 1 -> "You lower your voice and let the silence sit. Ava finally looks up: “Mara called me from the archive. She sounded terrified. I told her to come home, but she said someone was waiting outside.”"
                    suspect == "AVA REED" && step == 2 && connected -> "You place the E.Q. marking beside her timeline. Ava's expression changes. “E.Q. was never a public exchange. Mara found the access door behind the old archive. Someone was using it after closing.”"
                    suspect == "AVA REED" && step == 2 -> "Ava repeats the timeline, but leaves out the final call. The missing call record may be the only way to test her account."
                    suspect == "AVA REED" -> "You show her the recovered fragments. “I knew about the lower level,” she whispers. “I didn't know what they were doing down there.”"
                    suspect == "ELIAS WARD" && step == 1 -> "Elias folds his hands. “I was on the night shift. The archive alarm tripped twice, but central told me to log it as a sensor fault.”"
                    suspect == "ELIAS WARD" && step == 2 && connected -> "You point to S-4. Elias stops mid-sentence. “It was sealed, not decommissioned. The key was signed out under a name I don't recognise.”"
                    suspect == "ELIAS WARD" && step == 2 -> "He insists the exchange was shut down. His answer is rehearsed. You need a physical link to the room before pressing harder."
                    else -> "You lay out the restored message fragments. Elias looks away. “That entrance should have been bricked up years ago. Someone had the plans changed.”"
                }
            )
            if (step == 3) {
                Spacer(Modifier.height(10.dp))
                EvidencePanel("CASE CONSEQUENCE", if (suspect == "AVA REED") "Ava has given you a name to investigate" else "A key audit has surfaced", if (suspect == "AVA REED") "Ava's cooperation opens a lead toward the archive's after-hours access list. Her statement is now part of the case record." else "Elias's admission points to an unauthorised key checkout. The next step is to identify who signed for S-4.")
            }
        }
    }
}

@Composable
private fun BottomBar(screen: Screen, onSelect: (Screen) -> Unit) {
    Row(Modifier.fillMaxWidth().background(Color(0xFF080D13)).border(1.dp, Color(0xFF26343D)).padding(top = 9.dp, bottom = 8.dp), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
        NavItem("⌂", "CASE", Screen.CASE, screen, onSelect)
        NavItem("▣", "PHONE", Screen.PHONE, screen, onSelect)
        NavItem("⌕", "EVIDENCE", Screen.EVIDENCE, screen, onSelect)
        NavItem("♙", "PEOPLE", Screen.PEOPLE, screen, onSelect)
        NavItem("◎", "SCENE", Screen.SCENE, screen, onSelect)
    }
}

@Composable
private fun NavItem(glyph: String, label: String, target: Screen, current: Screen, onSelect: (Screen) -> Unit) {
    val selected = current == target
    Column(Modifier.widthIn(min = 56.dp).clip(RoundedCornerShape(10.dp)).clickable { onSelect(target) }.background(if (selected) Color(0xFF1A2932) else Color.Transparent).padding(horizontal = 8.dp, vertical = 5.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(glyph, color = if (selected) Gold else Muted, fontSize = 17.sp)
        Spacer(Modifier.height(2.dp))
        Text(label, color = if (selected) Paper else Muted, fontSize = 8.sp, letterSpacing = .55.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
        Spacer(Modifier.height(4.dp))
        Box(Modifier.width(17.dp).height(2.dp).background(if (selected) Gold else Color.Transparent, CircleShape))
    }
}

@Composable
private fun PrimaryAction(title: String, subtitle: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(13.dp)).background(Brush.horizontalGradient(listOf(Color(0xFFD9BC83), Gold, Color(0xFFB18C53)))).clickable { onClick() }.padding(horizontal = 16.dp, vertical = 15.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.width(3.dp).height(31.dp).background(Color(0xFF5E4930), CircleShape))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = Color(0xFF17140F), fontSize = 11.sp, letterSpacing = 1.05.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(4.dp))
            Text(subtitle, color = Color(0xFF493B2A), fontSize = 10.sp, lineHeight = 14.sp)
        }
        Box(Modifier.size(29.dp).border(1.dp, Color(0xFF705A3B), CircleShape), Alignment.Center) { Text("›", color = Color(0xFF302516), fontSize = 22.sp) }
    }
}

@Composable
private fun SecondaryAction(title: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0xFF111B24)).border(1.dp, Color(0xFF34434E), RoundedCornerShape(12.dp)).clickable { onClick() }.padding(horizontal = 15.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.width(3.dp).height(22.dp).background(Teal, CircleShape))
        Spacer(Modifier.width(11.dp))
        Text(title, color = Paper, fontSize = 10.sp, letterSpacing = .85.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.weight(1f))
        Text("↗", color = Gold, fontSize = 18.sp)
    }
}

@Composable
private fun LeadRow(number: String, title: String, detail: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0xFF121C25)).border(1.dp, Color(0xFF273641), RoundedCornerShape(12.dp)).clickable { onClick() }.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(34.dp).background(Color(0xFF27343D), RoundedCornerShape(9.dp)), Alignment.Center) {
            Text(number, color = Gold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = Paper, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            Text(detail, color = Muted, fontSize = 10.sp, lineHeight = 15.sp)
        }
        Text("›", color = Gold, fontSize = 23.sp)
    }
}

@Composable
private fun LeadRow(number: String, title: String, detail: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable { onClick() }.padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(number, color = Gold, fontSize = 12.sp)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = Paper, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(3.dp))
            Text(detail, color = Muted, fontSize = 11.sp)
        }
        Text("›", color = Gold, fontSize = 24.sp)
    }
}

@Composable
private fun MessageBubble(message: String, time: String, outgoing: Boolean) {
    Row(Modifier.fillMaxWidth().padding(bottom=9.dp), horizontalArrangement=if(outgoing) Arrangement.End else Arrangement.Start, verticalAlignment=Alignment.Bottom) {
        if(!outgoing) {
            Box(Modifier.size(23.dp).background(Color(0xFF35454D), CircleShape), Alignment.Center) { Text("?", color=Gold, fontSize=11.sp) }
            Spacer(Modifier.width(6.dp))
        }
        Column(Modifier.widthIn(max=290.dp).fillMaxWidth(.84f).background(if(outgoing) Color(0xFF284846) else Color(0xFF202B35), RoundedCornerShape(topStart=if(outgoing) 16.dp else 5.dp, topEnd=16.dp, bottomEnd=if(outgoing) 5.dp else 16.dp, bottomStart=16.dp)).border(1.dp, if(outgoing) Color(0xFF3D6660) else Color(0xFF34434E), RoundedCornerShape(16.dp)).padding(horizontal=14.dp, vertical=11.dp)) {
            Text(message, color=Paper, fontSize=14.sp, lineHeight=20.sp)
            Spacer(Modifier.height(6.dp))
            Text(time, color=Color(0xFFA8B4B7), fontSize=9.sp, modifier=Modifier.align(Alignment.End))
        }
    }
}

@Composable
private fun EvidencePanel(id: String, title: String, detail: String) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(13.dp)).background(Brush.horizontalGradient(listOf(Color(0xFF18242D), Color(0xFF101820)))).border(1.dp, Color(0xFF2A3944), RoundedCornerShape(13.dp)).padding(13.dp), verticalAlignment = Alignment.Top) {
        Box(Modifier.width(3.dp).height(58.dp).background(Gold.copy(alpha = .8f), RoundedCornerShape(3.dp)))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(id, color = Gold, fontSize = 8.sp, letterSpacing = .85.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                Text("CASE FILE", color = Muted.copy(alpha = .8f), fontSize = 7.sp, letterSpacing = .8.sp)
            }
            Spacer(Modifier.height(7.dp))
            Text(title, color = Paper, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, lineHeight = 19.sp)
            Spacer(Modifier.height(5.dp))
            Text(detail, color = Muted, fontSize = 11.sp, lineHeight = 17.sp)
        }
    }
}

@Composable
private fun ChoiceCard(number: String, title: String, detail: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0xFF18232D)).border(1.dp, Color(0xFF33434F), RoundedCornerShape(12.dp)).clickable { onClick() }.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(32.dp).background(Color(0xFF263640), RoundedCornerShape(9.dp)), Alignment.Center) { Text(number, color = Gold, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = Paper, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, lineHeight = 17.sp)
            Spacer(Modifier.height(4.dp))
            Text(detail, color = Muted, fontSize = 10.sp, lineHeight = 15.sp)
        }
        Text("›", color = Gold, fontSize = 22.sp)
    }
}

@Composable
private fun Label(value: String, color: Color) {
    Text(value, color = color, fontSize = 9.sp, letterSpacing = 1.05.sp, fontWeight = FontWeight.SemiBold)
}


@Composable
private fun CrimeSceneScreen(step: Int, clueFound: Boolean, setStep: (Int) -> Unit, preserve: () -> Unit, evidence: () -> Unit) {
    Page {
        Label("FIELD INVESTIGATION / EAST QUAY", Gold)
        Spacer(Modifier.height(8.dp))
        Text("The service room", color = Paper, fontSize = 29.sp)
        Label("SCENE 04 • 01:47 AM • RAIN / POWER FLUCTUATING", Muted)
        Spacer(Modifier.height(16.dp))
        Box(Modifier.fillMaxWidth().height(180.dp).background(Ink, RoundedCornerShape(14.dp))) {
            Canvas(Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                drawRect(brush = Brush.linearGradient(listOf(Color(0xFF415665), Color(0xFF111A22), Color(0xFF05080C))))
                drawRect(Color(0xFF0B1118), topLeft = Offset(0f, h * .68f), size = Size(w, h * .32f))
                drawLine(Color(0xFF78909B).copy(alpha = .5f), Offset(w * .08f, h * .08f), Offset(w * .08f, h * .68f), 3f)
                drawLine(Color(0xFF78909B).copy(alpha = .35f), Offset(w * .92f, h * .08f), Offset(w * .92f, h * .68f), 3f)
                drawLine(Color(0xFF8AA0A8).copy(alpha = .28f), Offset(w * .08f, h * .68f), Offset(w * .5f, h * .43f), 2f)
                drawLine(Color(0xFF8AA0A8).copy(alpha = .28f), Offset(w * .92f, h * .68f), Offset(w * .5f, h * .43f), 2f)
                drawRoundRect(Color(0xFF26343D), topLeft = Offset(w * .39f, h * .12f), size = Size(w * .22f, h * .42f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f))
                drawRoundRect(Color(0xFF0B1116), topLeft = Offset(w * .43f, h * .17f), size = Size(w * .14f, h * .36f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(2f, 2f))
                drawLine(Gold.copy(alpha = .65f), Offset(w * .5f, h * .52f), Offset(w * .5f, h * .98f), 1.5f)
                drawLine(Color(0xFF8CA3AD).copy(alpha = .24f), Offset(w * .2f, h * .98f), Offset(w * .5f, h * .52f), 1f)
                drawLine(Color(0xFF8CA3AD).copy(alpha = .24f), Offset(w * .8f, h * .98f), Offset(w * .5f, h * .52f), 1f)
                val markerX = listOf(.24f, .72f, .62f, .34f)[step.coerceIn(0,3)]
                drawCircle(Gold.copy(alpha = .9f), radius = 5f, center = Offset(w * markerX, h * .72f))
                drawCircle(Gold.copy(alpha = .24f), radius = 13f, center = Offset(w * markerX, h * .72f))
            }
            Column(Modifier.align(Alignment.Center).background(Color(0x99090D12), RoundedCornerShape(8.dp)).padding(horizontal = 18.dp, vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Label("BODY-CAM RECORDING / ACTIVE", Teal)
                Text(listOf("01 : 47", "01 : 52", "01 : 58", "02 : 03")[step.coerceIn(0,3)], color = Gold, fontSize = 35.sp, letterSpacing = 4.sp)
                Label("EAST QUAY / SUBLEVEL 4", Paper)
            }
            Label("REC ●", Color(0xFFE07C70))
        }
        Spacer(Modifier.height(16.dp))
        val descriptions = listOf(
            "The stairwell door hangs open. Rainwater has been tracked across the concrete, but the corridor beyond is dry. A chair faces the wall.",
            "A ceiling tube flickers. The chair is bolted to the floor. Scratches around one bolt suggest it was moved recently, then forced back.",
            "Fresh paint covers older lettering. The air smells faintly of ozone. Your recorder picks up a soft mechanical pulse.",
            "The room is empty. Someone cleaned around one rectangle of floor and missed the dust line beneath the door."
        )
        EvidencePanel("BODY-CAM / FRAME " + (step + 1), listOf("The open stairwell","The chair","The painted wall","The clean patch")[step.coerceIn(0,3)], descriptions[step.coerceIn(0,3)])
        Spacer(Modifier.height(14.dp))
        if (step < 3) PrimaryAction("CONTINUE SEARCH", "Advance the scene reconstruction") { setStep(step + 1) }
        else if (!clueFound) PrimaryAction("COLLECT FLOOR RESIDUE", "Bag the trace and log its position", preserve)
        else EvidencePanel("E-005 / PRESERVED", "Industrial floor residue", "A solvent trace suggests the room was cleaned in a hurry.")
        Spacer(Modifier.height(12.dp))
        SecondaryAction("RETURN TO EVIDENCE BOARD", evidence)
    }
}

@Composable
private fun PortraitCard(name: String, role: String, initials: String, tint: Color) {
    Box(Modifier.fillMaxWidth().height(150.dp).background(Brush.verticalGradient(listOf(tint, Panel, Ink)), RoundedCornerShape(14.dp)), Alignment.Center) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            IllustratedPortrait(initials == "AR", tint)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(name, color = Paper, fontSize = 16.sp, letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Label(role, Gold)
                Spacer(Modifier.height(8.dp))
                Text(if (initials == "AR") "A guarded expression. Eyes fixed just past the recorder." else "Tired eyes. A rigid jaw. He watches every movement in the room.", color = Muted, fontSize = 11.sp, lineHeight = 16.sp)
            }
        }
    }
}

@Composable
private fun IllustratedPortrait(isAva: Boolean, tint: Color) {
    Canvas(Modifier.size(width = 112.dp, height = 124.dp)) {
        val w = size.width
        val h = size.height
        val skin = Color(0xFFC99F83)
        val hair = if (isAva) Color(0xFF342329) else Color(0xFF343B40)
        val coat = if (isAva) Color(0xFF283D43) else Color(0xFF30343A)
        drawRoundRect(tint.copy(alpha = 0.32f), topLeft = Offset(w * .05f, h * .05f), size = Size(w * .9f, h * .9f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(18f, 18f))
        drawCircle(Color(0xFFB98B65).copy(alpha = .22f), radius = w * .46f, center = Offset(w * .5f, h * .45f))
        drawRoundRect(coat, topLeft = Offset(w * .12f, h * .68f), size = Size(w * .76f, h * .42f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(28f, 28f))
        drawRoundRect(skin, topLeft = Offset(w * .42f, h * .58f), size = Size(w * .16f, h * .2f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(8f, 8f))
        drawOval(hair, topLeft = Offset(w * .23f, h * .13f), size = Size(w * .54f, h * .58f))
        drawOval(skin, topLeft = Offset(w * .29f, h * .22f), size = Size(w * .42f, h * .46f))
        if (isAva) {
            drawOval(hair, topLeft = Offset(w * .22f, h * .15f), size = Size(w * .23f, h * .53f))
            drawOval(hair, topLeft = Offset(w * .55f, h * .14f), size = Size(w * .22f, h * .55f))
            drawOval(hair, topLeft = Offset(w * .28f, h * .12f), size = Size(w * .46f, h * .2f))
        } else {
            drawOval(hair, topLeft = Offset(w * .28f, h * .12f), size = Size(w * .44f, h * .2f))
            drawRoundRect(hair, topLeft = Offset(w * .28f, h * .2f), size = Size(w * .1f, h * .16f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(7f, 7f))
        }
        drawCircle(Color(0xFF292526), radius = w * .018f, center = Offset(w * .41f, h * .43f))
        drawCircle(Color(0xFF292526), radius = w * .018f, center = Offset(w * .59f, h * .43f))
        drawLine(Color(0xFF76564B), Offset(w * .5f, h * .45f), Offset(w * .48f, h * .54f), strokeWidth = 2f)
        drawLine(Color(0xFF80564F), Offset(w * .43f, h * .59f), Offset(w * .57f, h * .59f), strokeWidth = 2f)
        drawLine(Gold, Offset(w * .12f, h * .9f), Offset(w * .88f, h * .9f), strokeWidth = 2f)
    }
}

@Composable
private fun Chapter001Screen(stage:Int, branch:String, archive:Boolean, dock:Boolean, apartment:Boolean, solved:Boolean,
 setStage:(Int)->Unit, setBranch:(String)->Unit, getArchive:()->Unit, getDock:()->Unit, getApartment:()->Unit, solve:()->Unit, home:()->Unit) {
 Page {
  Label("NIGHTLINE ORIGINAL / CASE 001",Gold); Spacer(Modifier.height(8.dp))
  Text("The Girl Who Called at 2:13",color=Paper,fontSize=28.sp)
  Label("BLACKWATER CITY • THREE NIGHTS AFTER THE DISAPPEARANCE",Muted); Spacer(Modifier.height(16.dp))
  Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(5.dp)){ (0..3).forEach{n->Box(Modifier.weight(1f).height(4.dp).background(if(stage>=n)Gold else Raised,CircleShape))} }
  Spacer(Modifier.height(18.dp))
  when(stage){
   0 -> {
    Label("FIELD INVESTIGATION / THREE LOCATIONS",Teal)
    Text("Mara's last movements form a route. Search all three locations before deciding whose story holds.",color=Paper,fontSize=15.sp,lineHeight=22.sp)
    Spacer(Modifier.height(14.dp))
    EvidencePanel(if(archive)"E-01 / SECURED" else "LOCATION 01 / EAST QUAY ARCHIVE","The locked records room",if(archive)"A manual override was logged at 23:08 under a supervisor code. The exchange was active." else "Inspect the access ledger and torn shift roster.")
    if(!archive) PrimaryAction("SEARCH ARCHIVE","Recover the access ledger",getArchive)
    Spacer(Modifier.height(8.dp))
    EvidencePanel(if(dock)"E-02 / SECURED" else "LOCATION 02 / OLD FERRY TERMINAL","The rainline platform",if(dock)"A ticket stamped 00:26 contradicts the witness's claimed sighting time." else "Find the ticket stub and tyre grit near the platform gate.")
    if(!dock) PrimaryAction("SEARCH TERMINAL","Recover the platform trace",getDock)
    Spacer(Modifier.height(8.dp))
    EvidencePanel(if(apartment)"E-03 / SECURED" else "LOCATION 03 / MARA'S APARTMENT","The room locked from inside",if(apartment)"A second cup carries sedative residue; a wet footprint proves a visitor entered after Mara supposedly left." else "Re-examine the hall and kitchen for signs of a second visitor.")
    if(!apartment) PrimaryAction("RE-EXAMINE APARTMENT","Document the second visitor",getApartment)
    Spacer(Modifier.height(12.dp))
    PrimaryAction("MOVE TO INTERVIEWS","Choose a suspect and commit to a line of questioning",{setStage(1)})
   }
   1 -> {
    Label("INTERROGATION / BRANCHING STATEMENTS",Gold)
    Text("Who do you confront first?",color=Paper,fontSize=20.sp)
    Spacer(Modifier.height(10.dp))
    EvidencePanel("AVA REED / ROOMMATE","Protective, withholding","Ava says Mara left alone before midnight. The second cup and late message challenge her account.")
    ChoiceCard("A","Give Ava a chance to correct her timeline","Lower pressure; she may cooperate but conceal the visitor."){setBranch("AVA")}
    Spacer(Modifier.height(8.dp))
    EvidencePanel("ELIAS WARD / NIGHT SECURITY","Defensive, procedural","Elias says the archive exchange was dead for months. The access ledger contradicts him.")
    ChoiceCard("B","Confront Elias with the access record","High pressure; he admits lending an override key but withholds the supervisor's name."){setBranch("ELIAS")}
    if(branch.isNotBlank()){
     Spacer(Modifier.height(12.dp))
     EvidencePanel("BRANCH COMMITTED / "+branch,if(branch=="AVA") "Ava's cooperation" else "Elias under pressure",if(branch=="AVA")"Ava admits she let Mara enter through a side door. She insists a third person was already inside." else "Elias admits he lent his override key after an order to falsify the alarm log. He refuses to name the supervisor.")
     PrimaryAction("FOLLOW THIS LEAD","Your choice changes the official case record",{setStage(2)})
    }
   }
   2 -> {
    Label("FORENSIC DEDUCTION / THREE-WAY TEST",Gold)
    Text("Build a defensible timeline.",color=Paper,fontSize=20.sp)
    Spacer(Modifier.height(8.dp))
    Text("A valid deduction must explain evidence from every location—not simply identify a suspicious person.",color=Muted,fontSize=13.sp,lineHeight=20.sp)
    Spacer(Modifier.height(12.dp))
    EvidencePanel(if(archive)"VERIFIED" else "MISSING","Archive access log","The exchange was active at 23:08 under an override code.")
    EvidencePanel(if(dock)"VERIFIED" else "MISSING","Terminal ticket","The witness's 00:26 ticket makes their claimed sighting time impossible.")
    EvidencePanel(if(apartment)"VERIFIED" else "MISSING","Apartment trace","A second visitor entered after Mara was said to have left.")
    if(archive&&dock&&apartment&&!solved) PrimaryAction("SUBMIT DEDUCTION","The disappearance was a coordinated extraction; the witness timeline was staged.",solve)
    else if(solved){
     EvidencePanel("DEDUCTION ACCEPTED","One timeline, three corroborating locations","The active sublevel, falsified witness timing and second visitor establish a planned extraction.")
     PrimaryAction("CLOSE CASE 001","Read the final outcome",{setStage(3)})
    } else PrimaryAction("RETURN TO LOCATIONS","All three evidence sets are required",{setStage(0)})
   }
   else -> {
    Label("CASE FILE CLOSED / 001",Gold)
    Text("The room was never empty.",color=Paper,fontSize=27.sp,lineHeight=33.sp)
    Spacer(Modifier.height(12.dp))
    EvidencePanel("OFFICIAL FINDING","Mara was moved through the East Quay sublevel","The access log, terminal ticket and apartment residue establish a coordinated extraction. The 02:13 call was routed locally to make the disappearance look impossible.")
    EvidencePanel("YOUR CONSEQUENCE",if(branch=="AVA")"Ava becomes a protected witness" else "Elias's key trail remains open",if(branch=="AVA")"Ava's cooperation provides a witness who can identify the third person, but she withheld the side entrance until given a chance to correct her story." else "Elias exposes an override-key chain but refuses to name the supervisor. The person who authorised the falsified log remains free.")
    EvidencePanel("CHAPTER 002 UNLOCKED / THE BLACKWATER LIST","A list of six names","Mara's name is crossed out. The next line is dated tomorrow—and carries your own case number.")
    Label("CHAPTER COMPLETE",Teal)
    Text("Case 001 is closed. The investigation is not.",color=Paper,fontSize=15.sp)
    PrimaryAction("RETURN TO NIGHTLINE","Your choices and evidence are saved",home)
   }
  }
 }
}
