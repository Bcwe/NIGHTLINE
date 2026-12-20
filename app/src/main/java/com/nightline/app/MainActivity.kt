package com.nightline.app

import android.os.Bundle
import android.speech.tts.TextToSpeech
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectDragGestures
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Handler
import android.os.Looper
import kotlin.random.Random
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

private fun playUiTone(context: android.content.Context, success: Boolean) {
    try {
        val tone = ToneGenerator(AudioManager.STREAM_MUSIC, 32)
        tone.startTone(if(success) ToneGenerator.TONE_PROP_ACK else ToneGenerator.TONE_PROP_NACK, 90)
        Handler(Looper.getMainLooper()).postDelayed({ tone.release() }, 140)
    } catch (_: Exception) { }
}

private val Ink = Color(0xFF090D12)
private val Panel = Color(0xFF111923)
private val Raised = Color(0xFF1B2936)
private val Gold = Color(0xFFC6A36A)
private val Muted = Color(0xFF8995A3)
private val Paper = Color(0xFFE9E5DC)
private val Teal = Color(0xFF78A9A5)
private enum class Screen { HOME, APP, INTRO, CASE, PHONE, EVIDENCE, PEOPLE, SCENE, CHAPTER, RECAP, CHAPTER_TWO, CHAPTER_THREE, CHAPTER_FOUR, CHAPTER_FIVE, CHAPTER_SIX, CHAPTER_SEVEN, CHAPTER_EIGHT, CHAPTER_NINE, CHAPTER_TEN, CHAPTER_ELEVEN, CHAPTER_TWELVE }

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
    var selectedApp by remember { mutableStateOf("Messages") }
    var phoneUnlocked by remember { mutableStateOf(save.getBoolean("phoneUnlocked", false)) }
    var phoneCodeFound by remember { mutableStateOf(save.getBoolean("phoneCodeFound", false)) }
    var sideTicket by remember { mutableStateOf(save.getBoolean("sideTicket", false)) }
    var sidePatch by remember { mutableStateOf(save.getBoolean("sidePatch", false)) }
    var boardSeed by remember { mutableIntStateOf(save.getInt("boardSeed", System.currentTimeMillis().toInt())) }
    var avaMessageChoice by remember { mutableIntStateOf(save.getInt("avaMessageChoice", 0)) }
    var lenaMessageChoice by remember { mutableIntStateOf(save.getInt("lenaMessageChoice", 0)) }
    var eliasMessageChoice by remember { mutableIntStateOf(save.getInt("eliasMessageChoice", 0)) }
    var phoneTab by remember { mutableStateOf(save.getString("phoneTab", "MESSAGES") ?: "MESSAGES") }
    var deletedRecovered by remember { mutableStateOf(save.getBoolean("deletedRecovered", false)) }
    var voiceMemoReviewed by remember { mutableStateOf(save.getBoolean("voiceMemoReviewed", false)) }
    var photoFound by remember { mutableStateOf(save.getBoolean("photoFound", false)) }
    var callFound by remember { mutableStateOf(save.getBoolean("callFound", false)) }
    var connected by remember { mutableStateOf(save.getBoolean("connected", false)) }
    var suspect by remember { mutableStateOf(save.getString("suspect", "AVA REED") ?: "AVA REED") }
    var interviewStep by remember { mutableIntStateOf(save.getInt("interviewStep", 0)) }
    var avaInterviewStyle by remember { mutableStateOf(save.getString("avaInterviewStyle", "") ?: "") }
    var eliasInterviewStyle by remember { mutableStateOf(save.getString("eliasInterviewStyle", "") ?: "") }
    var nextLead by remember { mutableStateOf(save.getBoolean("nextLead", false)) }
    var sceneStep by remember { mutableIntStateOf(save.getInt("sceneStep", 0)) }
    var sceneClue by remember { mutableStateOf(save.getBoolean("sceneClue", false)) }
    var sceneFindings by remember { mutableIntStateOf(save.getInt("sceneFindings", 0)) }
    var chapterStage by remember { mutableIntStateOf(save.getInt("chapterStage", 0)) }
    var chapterBranch by remember { mutableStateOf(save.getString("chapterBranch", "") ?: "") }
    var archiveEvidence by remember { mutableStateOf(save.getBoolean("archiveEvidence", false)) }
    var dockEvidence by remember { mutableStateOf(save.getBoolean("dockEvidence", false)) }
    var witnessEvidence by remember { mutableStateOf(save.getBoolean("witnessEvidence", false)) }
    var finalDeduction by remember { mutableStateOf(save.getBoolean("finalDeduction", false)) }
    var alternateDeduction by remember { mutableStateOf(save.getBoolean("alternateDeduction", false)) }
    var chapterThreeStage by remember { mutableIntStateOf(save.getInt("chapterThreeStage", 0)) }
    var juneChoice by remember { mutableStateOf(save.getString("juneChoice", "") ?: "") }
    var tomasChoice by remember { mutableStateOf(save.getString("tomasChoice", "") ?: "") }
    var reportPage by remember { mutableStateOf(save.getBoolean("reportPage", false)) }
    var terminalAudio by remember { mutableStateOf(save.getBoolean("terminalAudio", false)) }
    var visitorLog by remember { mutableStateOf(save.getBoolean("visitorLog", false)) }
    var lenaBranch by remember { mutableStateOf(save.getString("lenaBranch", "") ?: "") }
    var chapterThreeEnding by remember { mutableStateOf(save.getBoolean("chapterThreeEnding", false)) }
    var chapterFourStage by remember { mutableIntStateOf(save.getInt("chapterFourStage", 0)) }
    var courierChoice by remember { mutableStateOf(save.getString("courierChoice", "") ?: "") }
    var priyaChoice by remember { mutableStateOf(save.getString("priyaChoice", "") ?: "") }
    var storageEvidence by remember { mutableIntStateOf(save.getInt("storageEvidence", 0)) }
    var chapterFourEnding by remember { mutableStateOf(save.getBoolean("chapterFourEnding", false)) }
    var chapterFiveStage by remember { mutableIntStateOf(save.getInt("chapterFiveStage", 0)) }
    var civicEvidence by remember { mutableIntStateOf(save.getInt("civicEvidence", 0)) }
    var naomiChoice by remember { mutableStateOf(save.getString("naomiChoice", "") ?: "") }
    var seleneChoice by remember { mutableStateOf(save.getString("seleneChoice", "") ?: "") }
    var chapterSixStage by remember { mutableIntStateOf(save.getInt("chapterSixStage", 0)) }
    var homeEvidence by remember { mutableIntStateOf(save.getInt("homeEvidence", 0)) }
    var danielChoice by remember { mutableStateOf(save.getString("danielChoice", "") ?: "") }
    var maraTraceChoice by remember { mutableStateOf(save.getString("maraTraceChoice", "") ?: "") }
    var chapterSevenStage by remember { mutableIntStateOf(save.getInt("chapterSevenStage", 0)) }
    var riverEvidence by remember { mutableIntStateOf(save.getInt("riverEvidence", 0)) }
    var anikaChoice by remember { mutableStateOf(save.getString("anikaChoice", "") ?: "") }
    var omarChoice by remember { mutableStateOf(save.getString("omarChoice", "") ?: "") }
    var chapterEightStage by remember { mutableIntStateOf(save.getInt("chapterEightStage", 0)) }
    var clinicEvidence by remember { mutableIntStateOf(save.getInt("clinicEvidence", 0)) }
    var imaniChoice by remember { mutableStateOf(save.getString("imaniChoice", "") ?: "") }
    var patientChoice by remember { mutableStateOf(save.getString("patientChoice", "") ?: "") }
    var chapterNineStage by remember { mutableIntStateOf(save.getInt("chapterNineStage", 0)) }
    var stationEvidence by remember { mutableIntStateOf(save.getInt("stationEvidence", 0)) }
    var engineerChoice by remember { mutableStateOf(save.getString("engineerChoice", "") ?: "") }
    var singerChoice by remember { mutableStateOf(save.getString("singerChoice", "") ?: "") }
    var chapterTenStage by remember { mutableIntStateOf(save.getInt("chapterTenStage", 0)) }
    var hospitalEvidence by remember { mutableIntStateOf(save.getInt("hospitalEvidence", 0)) }
    var nurseChoice by remember { mutableStateOf(save.getString("nurseChoice", "") ?: "") }
    var patientTwoChoice by remember { mutableStateOf(save.getString("patientTwoChoice", "") ?: "") }
    var chapterElevenStage by remember { mutableIntStateOf(save.getInt("chapterElevenStage", 0)) }
    var handoverEvidence by remember { mutableIntStateOf(save.getInt("handoverEvidence", 0)) }
    var imaniHandoverChoice by remember { mutableStateOf(save.getString("imaniHandoverChoice", "") ?: "") }
    var guardChoice by remember { mutableStateOf(save.getString("guardChoice", "") ?: "") }
    var lowerLevelChoice by remember { mutableStateOf(save.getString("lowerLevelChoice", "") ?: "") }
    var chapterTwelveStage by remember { mutableIntStateOf(save.getInt("chapterTwelveStage", 0)) }
    var originEvidence by remember { mutableIntStateOf(save.getInt("originEvidence", 0)) }
    var archiveChoice by remember { mutableStateOf(save.getString("archiveChoice", "") ?: "") }
    var lenaOriginChoice by remember { mutableStateOf(save.getString("lenaOriginChoice", "") ?: "") }
    var protocolChoice by remember { mutableStateOf(save.getString("protocolChoice", "") ?: "") }
    var chapterTwoStage by remember { mutableIntStateOf(save.getInt("chapterTwoStage", 0)) }
    var dispatchBoard by remember { mutableStateOf(save.getBoolean("dispatchBoard", false)) }
    var lockerLedger by remember { mutableStateOf(save.getBoolean("lockerLedger", false)) }
    var yardCctv by remember { mutableStateOf(save.getBoolean("yardCctv", false)) }
    var nikoBranch by remember { mutableStateOf(save.getString("nikoBranch", "") ?: "") }
    var chapterTwoEnding by remember { mutableStateOf(save.getBoolean("chapterTwoEnding", false)) }
    LaunchedEffect(chapterTwelveStage, originEvidence, archiveChoice, lenaOriginChoice, protocolChoice, chapterElevenStage, handoverEvidence, imaniHandoverChoice, guardChoice, lowerLevelChoice, chapterTenStage, hospitalEvidence, nurseChoice, patientTwoChoice, chapterNineStage, stationEvidence, engineerChoice, singerChoice, chapterEightStage, clinicEvidence, imaniChoice, patientChoice, chapterSevenStage, riverEvidence, anikaChoice, omarChoice, chapterSixStage, homeEvidence, danielChoice, maraTraceChoice, chapterFiveStage, civicEvidence, naomiChoice, seleneChoice, chapterFourStage, courierChoice, priyaChoice, storageEvidence, chapterFourEnding, juneChoice, tomasChoice, chapterThreeStage, reportPage, terminalAudio, visitorLog, lenaBranch, chapterThreeEnding, chapterTwoStage, dispatchBoard, lockerLedger, yardCctv, nikoBranch, chapterTwoEnding, phoneUnlocked, phoneCodeFound, sideTicket, sidePatch, boardSeed, phoneTab, deletedRecovered, voiceMemoReviewed, photoFound, callFound, connected, suspect, interviewStep, avaInterviewStyle, eliasInterviewStyle, nextLead, sceneStep, sceneClue, sceneFindings, chapterStage, chapterBranch, archiveEvidence, dockEvidence, witnessEvidence, finalDeduction, alternateDeduction, avaMessageChoice, lenaMessageChoice, eliasMessageChoice) {
        save.edit()
            .putBoolean("phoneUnlocked", phoneUnlocked)
            .putBoolean("phoneCodeFound", phoneCodeFound)
            .putBoolean("sideTicket", sideTicket).putBoolean("sidePatch", sidePatch).putInt("boardSeed", boardSeed)
            .putString("phoneTab", phoneTab)
            .putBoolean("deletedRecovered", deletedRecovered)
            .putBoolean("voiceMemoReviewed", voiceMemoReviewed)
            .putBoolean("photoFound", photoFound)
            .putBoolean("callFound", callFound)
            .putBoolean("connected", connected)
            .putString("suspect", suspect)
            .putInt("interviewStep", interviewStep)
            .putString("avaInterviewStyle", avaInterviewStyle).putString("eliasInterviewStyle", eliasInterviewStyle)
            .putBoolean("nextLead", nextLead)
            .putInt("sceneStep", sceneStep)
            .putBoolean("sceneClue", sceneClue).putInt("sceneFindings", sceneFindings)
            .putInt("chapterStage", chapterStage).putString("chapterBranch", chapterBranch)
            .putBoolean("archiveEvidence", archiveEvidence).putBoolean("dockEvidence", dockEvidence)
            .putBoolean("witnessEvidence", witnessEvidence).putBoolean("finalDeduction", finalDeduction).putBoolean("alternateDeduction", alternateDeduction)
            .putInt("chapterSevenStage", chapterSevenStage).putInt("riverEvidence", riverEvidence).putString("anikaChoice", anikaChoice).putString("omarChoice", omarChoice)
            .putInt("chapterTenStage", chapterTenStage).putInt("hospitalEvidence", hospitalEvidence).putString("nurseChoice", nurseChoice).putString("patientTwoChoice", patientTwoChoice)
            .putInt("chapterElevenStage", chapterElevenStage).putInt("handoverEvidence", handoverEvidence).putString("imaniHandoverChoice", imaniHandoverChoice).putString("guardChoice", guardChoice).putString("lowerLevelChoice", lowerLevelChoice)
            .putInt("chapterTwelveStage", chapterTwelveStage).putInt("originEvidence", originEvidence).putString("archiveChoice", archiveChoice).putString("lenaOriginChoice", lenaOriginChoice).putString("protocolChoice", protocolChoice)
            .putInt("chapterNineStage", chapterNineStage).putInt("stationEvidence", stationEvidence).putString("engineerChoice", engineerChoice).putString("singerChoice", singerChoice)
            .putInt("chapterEightStage", chapterEightStage).putInt("clinicEvidence", clinicEvidence).putString("imaniChoice", imaniChoice).putString("patientChoice", patientChoice)
            .putInt("chapterSixStage", chapterSixStage).putInt("homeEvidence", homeEvidence).putString("danielChoice", danielChoice).putString("maraTraceChoice", maraTraceChoice)
            .putInt("chapterFiveStage", chapterFiveStage).putInt("civicEvidence", civicEvidence).putString("naomiChoice", naomiChoice).putString("seleneChoice", seleneChoice)
            .putInt("chapterFourStage", chapterFourStage).putString("courierChoice", courierChoice).putString("priyaChoice", priyaChoice).putInt("storageEvidence", storageEvidence).putBoolean("chapterFourEnding", chapterFourEnding)
            .putString("juneChoice", juneChoice).putString("tomasChoice", tomasChoice).putInt("chapterThreeStage", chapterThreeStage).putBoolean("reportPage", reportPage).putBoolean("terminalAudio", terminalAudio).putBoolean("visitorLog", visitorLog).putString("lenaBranch", lenaBranch).putBoolean("chapterThreeEnding", chapterThreeEnding)
            .putInt("chapterTwoStage", chapterTwoStage).putBoolean("dispatchBoard", dispatchBoard).putBoolean("lockerLedger", lockerLedger).putBoolean("yardCctv", yardCctv).putString("nikoBranch", nikoBranch).putBoolean("chapterTwoEnding", chapterTwoEnding)
            .putInt("avaMessageChoice", avaMessageChoice)
            .putInt("lenaMessageChoice", lenaMessageChoice)
            .putInt("eliasMessageChoice", eliasMessageChoice)
            .apply()
    }
    val count = 1 + (if (photoFound) 1 else 0) + (if (callFound) 1 else 0)
    Surface(Modifier.fillMaxSize(), color = Ink) {
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.weight(1f)) {
                when (screen) {
                    Screen.HOME -> if (phoneUnlocked) HomeScreen({ screen = Screen.INTRO }, { screen = Screen.PHONE }, { screen = Screen.EVIDENCE }) { selectedApp = it; screen = Screen.APP } else PhoneLockScreen(phoneCodeFound, { screen = Screen.SCENE }) { phoneUnlocked = true; screen = Screen.HOME }
                    Screen.INTRO -> StoryIntroductionScreen({ screen = Screen.HOME }, { screen = Screen.SCENE })
                    Screen.APP -> PhoneAppScreen(selectedApp, sceneFindings, { screen = Screen.HOME }, { screen = Screen.PHONE }, { screen = Screen.EVIDENCE }, { screen = Screen.CHAPTER }, { screen = Screen.SCENE }, avaMessageChoice, { avaMessageChoice = it }, { selectedApp = it }, lenaMessageChoice, { lenaMessageChoice = it }, eliasMessageChoice, { eliasMessageChoice = it })
                    Screen.CASE -> CaseScreen(count, nextLead, { screen = Screen.PHONE }, { screen = Screen.EVIDENCE }, { screen = Screen.PEOPLE })
                    Screen.PHONE -> PhoneScreen(phoneTab, { phoneTab = it }, photoFound, callFound, deletedRecovered, voiceMemoReviewed, { photoFound = true }, { callFound = true }, { deletedRecovered = true }, { voiceMemoReviewed = true })
                    Screen.EVIDENCE -> EvidenceScreen(photoFound, callFound, connected, sideTicket, sidePatch, boardSeed, { connected = true }, { screen = Screen.PEOPLE }, { boardSeed = Random.nextInt() })
                    Screen.PEOPLE -> PeopleScreen(suspect, { suspect = it; interviewStep = 0 }, interviewStep, connected, sideTicket, sidePatch, avaInterviewStyle, eliasInterviewStyle, {
                        if (it == 6) { avaInterviewStyle = "PROTECT"; interviewStep = 6 }
                        else if (it == 7) { eliasInterviewStyle = "PRESS"; interviewStep = 7 }
                        else if (it == 8) { avaInterviewStyle = "FOLLOWUP"; interviewStep = 8 }
                        else if (it == 9) { eliasInterviewStyle = "FOLLOWUP"; interviewStep = 9 }
                        else if (it == 10) { avaInterviewStyle = "PRESERVE"; interviewStep = 10 }
                        else if (it == 11) { eliasInterviewStyle = "PRESERVE"; interviewStep = 11 }
                        else interviewStep = it
                        if ((it == 3 && connected) || (it == 6 && suspect == "AVA REED") || (it == 7 && suspect == "ELIAS WARD") || (it == 8 && suspect == "AVA REED") || (it == 9 && suspect == "ELIAS WARD")) nextLead = true
                    })
                    Screen.SCENE -> CrimeSceneScreen(sceneStep, sceneClue, sceneFindings, sideTicket, sidePatch, { sceneStep = it }, { sceneClue = true }, { sceneFindings = sceneFindings or (1 shl sceneStep); if (sceneStep == 0) phoneCodeFound = true }, { sideTicket = true }, { sidePatch = true }, { screen = Screen.EVIDENCE })
                    Screen.CHAPTER -> Chapter001Screen(chapterStage, chapterBranch, archiveEvidence, dockEvidence, witnessEvidence, finalDeduction, sideTicket, sidePatch, alternateDeduction, { chapterStage = it }, { chapterBranch = it }, { archiveEvidence = true }, { dockEvidence = true }, { witnessEvidence = true }, { finalDeduction = true }, { alternateDeduction = true; finalDeduction = true }, { chapterStage = 0; screen = Screen.RECAP })
                    Screen.RECAP -> ChapterOneRecapScreen(chapterBranch, archiveEvidence, dockEvidence, witnessEvidence, sideTicket, sidePatch, alternateDeduction, photoFound, callFound, deletedRecovered, voiceMemoReviewed) { screen = Screen.CHAPTER_TWO }
                    Screen.CHAPTER_TWO -> ChapterTwoScreen(chapterTwoStage, dispatchBoard, lockerLedger, yardCctv, nikoBranch, chapterTwoEnding, alternateDeduction, sideTicket, sidePatch, chapterBranch, avaInterviewStyle, eliasInterviewStyle, { chapterTwoStage = it }, { dispatchBoard = true }, { lockerLedger = true }, { yardCctv = true }, { nikoBranch = it }, { chapterTwoEnding = true; chapterTwoStage = 3 }, { screen = Screen.HOME }, { screen = Screen.CHAPTER_THREE })
                    Screen.CHAPTER_THREE -> ChapterThreeScreen(chapterThreeStage, reportPage, terminalAudio, visitorLog, lenaBranch, chapterThreeEnding, alternateDeduction, dispatchBoard, lockerLedger, yardCctv, nikoBranch, juneChoice, tomasChoice, { chapterThreeStage = it }, { reportPage = true }, { terminalAudio = true }, { visitorLog = true }, { lenaBranch = it }, { juneChoice = it }, { tomasChoice = it }, { chapterThreeEnding = true; chapterThreeStage = 5 }, { screen = Screen.HOME }, { screen = Screen.CHAPTER_FOUR })
                    Screen.CHAPTER_FOUR -> ChapterFourScreen(chapterFourStage, storageEvidence, courierChoice, priyaChoice, alternateDeduction, juneChoice, tomasChoice, { chapterFourStage = it }, { storageEvidence = storageEvidence or (1 shl it) }, { courierChoice = it }, { priyaChoice = it }, { chapterFourEnding = true; chapterFourStage = 4 }, { screen = Screen.HOME }, { screen = Screen.CHAPTER_FIVE })
                    Screen.CHAPTER_FIVE -> ChapterFiveScreen(chapterFiveStage, civicEvidence, naomiChoice, seleneChoice, courierChoice, priyaChoice, { chapterFiveStage = it }, { civicEvidence = civicEvidence or (1 shl it) }, { naomiChoice = it }, { seleneChoice = it }, { chapterFiveStage = 4 }, { screen = Screen.HOME }, { screen = Screen.CHAPTER_SIX })
                    Screen.CHAPTER_SIX -> ChapterSixScreen(chapterSixStage, homeEvidence, danielChoice, maraTraceChoice, naomiChoice, seleneChoice, courierChoice, priyaChoice, alternateDeduction, { chapterSixStage = it }, { homeEvidence = homeEvidence or (1 shl it) }, { danielChoice = it }, { maraTraceChoice = it }, { screen = Screen.HOME }, { screen = Screen.CHAPTER_SEVEN })
                    Screen.CHAPTER_SEVEN -> ChapterSevenScreen(chapterSevenStage, riverEvidence, anikaChoice, omarChoice, danielChoice, maraTraceChoice, naomiChoice, seleneChoice, alternateDeduction, { chapterSevenStage = it }, { riverEvidence = riverEvidence or (1 shl it) }, { anikaChoice = it }, { omarChoice = it }, { screen = Screen.HOME }, { screen = Screen.CHAPTER_EIGHT })
                    Screen.CHAPTER_EIGHT -> ChapterEightScreen(chapterEightStage, clinicEvidence, imaniChoice, patientChoice, anikaChoice, omarChoice, { chapterEightStage = it }, { clinicEvidence = clinicEvidence or (1 shl it) }, { imaniChoice = it }, { patientChoice = it }, { screen = Screen.HOME }, { screen = Screen.CHAPTER_NINE })
                    Screen.CHAPTER_NINE -> ChapterNineScreen(chapterNineStage, stationEvidence, engineerChoice, singerChoice, patientChoice, imaniChoice, { chapterNineStage = it }, { stationEvidence = stationEvidence or (1 shl it) }, { engineerChoice = it }, { singerChoice = it }, { screen = Screen.HOME }, { screen = Screen.CHAPTER_TEN })
                    Screen.CHAPTER_TEN -> ChapterTenScreen(chapterTenStage, hospitalEvidence, nurseChoice, patientTwoChoice, singerChoice, patientChoice, { chapterTenStage = it }, { hospitalEvidence = hospitalEvidence or (1 shl it) }, { nurseChoice = it }, { patientTwoChoice = it }, { screen = Screen.HOME }, { screen = Screen.CHAPTER_ELEVEN })
                    Screen.CHAPTER_ELEVEN -> ChapterElevenScreen(chapterElevenStage, handoverEvidence, imaniHandoverChoice, guardChoice, lowerLevelChoice, nurseChoice, patientTwoChoice, { chapterElevenStage = it }, { handoverEvidence = handoverEvidence or (1 shl it) }, { imaniHandoverChoice = it }, { guardChoice = it }, { lowerLevelChoice = it }, { screen = Screen.HOME }, { screen = Screen.CHAPTER_TWELVE })
                    Screen.CHAPTER_TWELVE -> ChapterTwelveScreen(chapterTwelveStage, originEvidence, archiveChoice, lenaOriginChoice, protocolChoice, imaniHandoverChoice, guardChoice, lowerLevelChoice, { chapterTwelveStage = it }, { originEvidence = originEvidence or (1 shl it) }, { archiveChoice = it }, { lenaOriginChoice = it }, { protocolChoice = it }, { screen = Screen.HOME })
                }
            }
            if (screen != Screen.HOME && screen != Screen.APP && screen != Screen.INTRO) BottomBar(screen) { screen = it }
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
private fun PhoneLockScreen(codeFound: Boolean, openScene: () -> Unit, unlock: () -> Unit) {
    var digits by remember { mutableStateOf("") }
    var rejected by remember { mutableStateOf(false) }
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF101C29), Color(0xFF05090F))))) {
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal=25.dp, vertical=24.dp), horizontalAlignment=Alignment.CenterHorizontally) {
            Spacer(Modifier.height(18.dp))
            Label("DEVICE RECOVERY / MV-01", Gold)
            Spacer(Modifier.height(18.dp))
            Box(Modifier.size(72.dp).clip(RoundedCornerShape(22.dp)).background(Color(0xFF1B2B37)).border(1.dp, Color(0xFF536A76), RoundedCornerShape(22.dp)), Alignment.Center) {
                Text("▣", color=Gold, fontSize=32.sp)
            }
            Spacer(Modifier.height(14.dp))
            Text("MARA'S PHONE", color=Paper, fontSize=23.sp, letterSpacing=2.sp, fontWeight=FontWeight.Light)
            Text("DEVICE ENCRYPTED  •  ACCESS DENIED", color=Color(0xFFE18A7D), fontSize=9.sp, letterSpacing=1.1.sp)
            Spacer(Modifier.height(20.dp))
            Text(if(codeFound) "The door-frame transfer has been documented. Enter the four digits scratched beneath the latch." else "The phone is locked. A four-digit service code is referenced in the recovery prompt. Search the East Quay scene to find it.", color=Color(0xFFC1C7C9), fontSize=13.sp, lineHeight=20.sp)
            Spacer(Modifier.height(14.dp))
            Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Panel).border(1.dp, Color(0xFF34434E), RoundedCornerShape(14.dp)).padding(13.dp)) {
                Column(horizontalAlignment=Alignment.CenterHorizontally) {
                    Label("ENTER DEVICE KEY", Teal)
                    Spacer(Modifier.height(8.dp))
                    Text(if(codeFound) "“The door remembers the time the call was made.”" else "RECOVERY HINT LOCKED", color=Paper, fontSize=13.sp)
                    Spacer(Modifier.height(9.dp))
                    Text(if(digits.isEmpty()) "—  —  —  —" else digits.map { "●" }.joinToString("  "), color=Gold, fontSize=22.sp, letterSpacing=2.sp)
                    if(rejected) Text("ACCESS DENIED  /  TRY AGAIN", color=Color(0xFFE18A7D), fontSize=9.sp)
                }
            }
            Spacer(Modifier.height(14.dp))
            if(codeFound) {
                (0..2).forEach { row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                        (1..3).forEach { col ->
                            val number = row * 3 + col
                            Box(Modifier.weight(1f).height(43.dp).clip(RoundedCornerShape(10.dp)).background(Raised).border(1.dp, Color(0xFF354653), RoundedCornerShape(10.dp)).clickable {
                                if(digits.length < 4) {
                                    val next = digits + number.toString()
                                    digits = next
                                    rejected = false
                                    if(next.length == 4) {
                                        if(next == "0213") unlock() else { rejected = true; digits = "" }
                                    }
                                }
                            }, Alignment.Center) { Text(number.toString(), color=Paper, fontSize=17.sp) }
                        }
                    }
                    Spacer(Modifier.height(7.dp))
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                    Box(Modifier.weight(1f).height(43.dp).clip(RoundedCornerShape(10.dp)).background(Raised).clickable { digits = ""; rejected = false }, Alignment.Center) { Text("CLEAR", color=Muted, fontSize=10.sp) }
                    Box(Modifier.weight(1f).height(43.dp).clip(RoundedCornerShape(10.dp)).background(Raised).clickable {
                        if(digits.isNotEmpty()) digits = digits.dropLast(1)
                    }, Alignment.Center) { Text("⌫", color=Paper, fontSize=18.sp) }
                    Box(Modifier.weight(1f).height(43.dp).clip(RoundedCornerShape(10.dp)).background(Raised).clickable {
                        if(digits.length == 3) { digits += "0"; if(digits == "0213") unlock() else { rejected = true; digits = "" } }
                    }, Alignment.Center) { Text("0", color=Paper, fontSize=17.sp) }
                }
            } else {
                Spacer(Modifier.height(6.dp))
                PrimaryAction("SEARCH EAST QUAY SCENE", "Inspect the service-room door frame for the code", openScene)
                Text("The clue is on the door frame at investigation point 01.", color=Muted, fontSize=10.sp, lineHeight=15.sp)
            }
            Spacer(Modifier.weight(1f))
            Text("LOCAL ENCRYPTION  /  NETWORK DISABLED", color=Muted, fontSize=8.sp, letterSpacing=.8.sp)
        }
    }
}

@Composable
private fun HomeScreen(start: () -> Unit, phone: () -> Unit, evidence: () -> Unit, openApp: (String) -> Unit) {
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF07182A), Color(0xFF06111F), Color(0xFF02070E))))) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawCircle(Color(0xFF27465B).copy(alpha = .18f), w * .42f, Offset(w * .52f, h * .73f))
            drawCircle(Color(0xFF4B778A).copy(alpha=.10f), w*.34f, Offset(w*.72f,h*.43f))
            // layered waterfront skyline
            for (i in 0..18) {
                val x = w * i / 18f
                val bh = h * (.10f + ((i * 29) % 9) * .024f)
                val bw = w/18f + 3f
                drawRect(Color(0xFF050B13), Offset(x,h-bh), Size(bw,bh))
                drawRect(Color(0xFF1A2A36).copy(alpha=.45f), Offset(x+2f,h-bh+2f), Size(bw*.18f,bh*.82f))
                for (j in 0..4) for (k in 0..2) {
                    val wx=x+5f+j*9f
                    val wy=h-bh+10f+k*13f
                    drawRect(if((i+j+k)%4==0) Gold.copy(alpha=.22f) else Color(0xFF9BC0C8).copy(alpha=.10f), Offset(wx,wy), Size(2.5f,4f))
                }
            }
            // distant bridge lights and wet road reflections
            drawLine(Color(0xFF91AEB6).copy(alpha=.28f), Offset(w*.04f,h*.77f), Offset(w*.96f,h*.77f), 1.2f)
            for(i in 0..11) {
                val x=w*(.08f+i*.075f)
                drawLine(Gold.copy(alpha=.10f), Offset(x,h*.79f), Offset(x+(i-5)*4f,h), 2f)
            }
            drawRect(Color(0xFF02070D).copy(alpha=.78f), Offset(0f,h*.86f), Size(w,h*.14f))
            for (i in 0..26) {
                val x=w*i/26f
                drawLine(Color(0xFF9CB6C0).copy(alpha=.09f), Offset(x,h*.08f), Offset(x-18f,h*.62f), .7f)
            }
        }
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 22.dp, vertical = 12.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("◈", color = Color(0xFFB7C5CE), fontSize = 13.sp)
                Spacer(Modifier.weight(1f))
                Text("MARA'S PHONE", color = Color(0xFFD8E0E5), fontSize = 10.sp, letterSpacing = 1.4.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.weight(1f))
                Text("◉  ▰", color = Color(0xFFB7C5CE), fontSize = 11.sp)
            }
            Spacer(Modifier.height(22.dp))
            Text("WEDNESDAY  /  BLACKWATER CITY", color = Color(0xFF9EAFBC), fontSize = 9.sp, letterSpacing = 1.7.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(1.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text("11:48", color = Paper, fontSize = 43.sp, lineHeight = 47.sp, fontWeight = FontWeight.ExtraLight, letterSpacing = (-1.8).sp)
                Spacer(Modifier.width(8.dp))
                Column(Modifier.padding(bottom = 7.dp)) {
                    Text("PM", color = Gold, fontSize = 11.sp, letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold)
                    Text("MV-01", color = Muted, fontSize = 8.sp, letterSpacing = 1.sp)
                }
                Spacer(Modifier.weight(1f))
                Column(horizontalAlignment = Alignment.End, modifier = Modifier.padding(bottom = 7.dp)) {
                    Text("RAIN  •  8°", color = Color(0xFFB8C8D0), fontSize = 9.sp, letterSpacing = .8.sp)
                    Text("WATERFRONT", color = Muted, fontSize = 7.sp, letterSpacing = 1.sp)
                }
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(Brush.horizontalGradient(listOf(Color.Transparent, Color(0xFF8BA1AB).copy(alpha=.38f), Color.Transparent))))
            Spacer(Modifier.height(14.dp))
            Text("MARA VOSS", color = Paper, fontSize = 12.sp, letterSpacing = 2.2.sp, fontWeight = FontWeight.SemiBold)
            Text("PERSONAL DEVICE  /  LAST SYNC 23:41", color = Color(0xFF8497A3), fontSize = 8.sp, letterSpacing = .8.sp)
            Spacer(Modifier.height(17.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(17.dp)) {
                PhoneAppIcon("▤", "Messages", Color(0xFF159BD1)) { openApp("Messages") }
                PhoneAppIcon("☎", "Phone", Color(0xFF159C70)) { openApp("Phone") }
                PhoneAppIcon("▦", "Calculator", Color(0xFF68413A)) { openApp("Calculator") }
                PhoneAppIcon("◉", "Browser", Color(0xFF303B45)) { openApp("Browser") }
            }
            Spacer(Modifier.height(22.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(17.dp)) {
                PhoneAppIcon("▰", "Notes", Color(0xFFC79E37)) { openApp("Notes") }
                PhoneAppIcon("▣", "Archive", Color(0xFF45616C)) { openApp("Archive") }
                PhoneAppIcon("✣", "Sidetrails", Color(0xFF5C626A)) { openApp("Sidetrails") }
                PhoneAppIcon("⚙", "Settings", Color(0xFF35404A)) { openApp("Settings") }
            }
            Spacer(Modifier.height(24.dp))
            Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp)).background(Color(0xB90A1724)).border(1.dp, Color(0xFF53616D).copy(alpha = .35f), RoundedCornerShape(17.dp)).clickable { phone() }.padding(15.dp)) {
                Column {
                    Label("LOCK-SCREEN ALERT  /  11:42 PM", Gold)
                    Spacer(Modifier.height(6.dp))
                    Text("Unknown number", color = Paper, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Text("You were never supposed to find me.", color = Color(0xFFD4DDE1), fontSize = 12.sp, lineHeight = 17.sp)
                }
            }
            Spacer(Modifier.weight(1f))
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(Color(0xB90D1C29)).padding(horizontal = 14.dp, vertical = 12.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                PhoneDockIcon("▤", "Messages") { openApp("Messages") }
                PhoneDockIcon("☎", "Calls") { openApp("Phone") }
                PhoneDockIcon("▧", "Gallery") { openApp("Gallery") }
                PhoneDockIcon("▣", "Case") { openApp("Case") }
            }
            Spacer(Modifier.height(10.dp))
            Text("DEVICE ID  MV-01     •     NETWORK  OFFLINE", color = Color(0xFF718491), fontSize = 8.sp, letterSpacing = .8.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
        }
    }
}


@Composable
private fun PhoneAppScreen(app: String, sceneFindings: Int, back: () -> Unit, phone: () -> Unit, evidence: () -> Unit, chapter: () -> Unit, scene: () -> Unit, avaChoice: Int, setAvaChoice: (Int) -> Unit, openThread: (String) -> Unit, lenaChoice: Int, setLenaChoice: (Int) -> Unit, eliasChoice: Int, setEliasChoice: (Int) -> Unit) {
    Page {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(36.dp).clip(RoundedCornerShape(11.dp)).background(Raised).clickable { back() }, Alignment.Center) {
                Text("‹", color = Gold, fontSize = 25.sp)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Label("MARA VOSS  /  DEVICE MV-01", Teal)
                Text(app, color = Paper, fontSize = 25.sp, fontWeight = FontWeight.Medium)
            }
            Label("OFFLINE", Muted)
        }
        Spacer(Modifier.height(16.dp))
        when (app) {
            "Ava Reed" -> {
                Label("ENCRYPTED THREAD  /  LAST ACTIVE 11:36 PM", Gold)
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(42.dp).clip(CircleShape).background(Color(0xFF344B50)), Alignment.Center) {
                        Text("AR", color = Paper, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("Ava Reed", color = Paper, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        Text("Roommate  •  contact saved", color = Teal, fontSize = 10.sp)
                    }
                }
                Spacer(Modifier.height(18.dp))
                MessageBubble("You told the police Mara left before midnight.", "11:31 PM", true)
                MessageBubble("I told them what I remembered.", "11:32 PM", false)
                MessageBubble("The apartment trace says someone came back. There were two cups.", "11:33 PM", true)
                MessageBubble("You don't understand what was happening in that flat.", "11:34 PM", false)
                if (avaChoice == 0) {
                    MessageBubble("Please. Don't make me say it here.", "11:36 PM", false)
                    Spacer(Modifier.height(14.dp))
                    Label("CHOOSE YOUR RESPONSE", Gold)
                    Spacer(Modifier.height(8.dp))
                    ChoiceCard("A", "I can protect you. Tell me about the second entrance.", "Offer safety before asking for the truth.") { setAvaChoice(1) }
                    Spacer(Modifier.height(8.dp))
                    ChoiceCard("B", "I have the evidence. Your timeline is over.", "Apply pressure and risk shutting the conversation down.") { setAvaChoice(2) }
                } else if (avaChoice == 1) {
                    MessageBubble("I can protect you. Tell me about the second entrance.", "11:37 PM", true)
                    MessageBubble("The side door. I let Mara in that night. But someone was already downstairs. I heard the generator before I saw him.", "11:38 PM", false)
                    EvidencePanel("NEW LEAD / AVA'S MESSAGE", "The generator was already running", "Ava confirms the side entrance and places an unknown person inside the building before Mara arrived. Her account can be used to protect her as a witness.")
                    PrimaryAction("ADD AVA'S STATEMENT TO CASE", "Preserve the cooperative account", chapter)
                } else {
                    MessageBubble("I have the evidence. Your timeline is over.", "11:37 PM", true)
                    MessageBubble("Then you already decided what happened. I have nothing else to say.", "11:38 PM", false)
                    EvidencePanel("THREAD LOCKED / PRESSURE APPLIED", "Ava stopped responding", "The message history is preserved, but the identity of the person already inside remains unconfirmed. You will need another route to identify them.")
                    PrimaryAction("REVIEW THE CASE", "Continue with the evidence already recovered", chapter)
                }
            }
            "Lena Ortiz" -> {
                Label("SECURE POLICE LINE / ENCRYPTED", Gold)
                PortraitCard("DETECTIVE LENA ORTIZ", "36 / MAJOR CRIMES / POLICE LIAISON", "LO", Color(0xFF46545D))
                MessageBubble("You said the transfer order carried your signature. Who had access to your terminal?", "01:11 AM", true)
                MessageBubble("Three people. Me, the duty sergeant, and someone with an administrator token. The token should have been retired.", "01:12 AM", false)
                if (lenaChoice == 0) {
                    Label("HOW DO YOU APPROACH ORTIZ?", Gold)
                    ChoiceCard("A", "Ask her to preserve the terminal logs before they disappear.", "Build trust and secure a verifiable record.") { setLenaChoice(1) }
                    Spacer(Modifier.height(8.dp))
                    ChoiceCard("B", "Tell her you suspect she signed the transfer herself.", "Apply pressure; she may end the call.") { setLenaChoice(2) }
                } else if (lenaChoice == 1) {
                    MessageBubble("I'll make a forensic copy. There's a second login at 01:03 from a terminal in Records. I'll send you the terminal number—but not over this line.", "01:13 AM", false)
                    EvidencePanel("NEW LEAD / ORTIZ COOPERATES", "Records terminal R-09", "Ortiz agrees to preserve the audit trail. The next lead is a terminal inside the police Records annex.")
                    PrimaryAction("ADD TERMINAL R-09 TO CASE", "Preserve Ortiz's lead", evidence)
                } else {
                    MessageBubble("Then this conversation is over. If you want to accuse me, do it with something stronger than a forged signature.", "01:13 AM", false)
                    EvidencePanel("TRUST DAMAGED / ORTIZ WITHDRAWS", "The police line goes quiet", "Ortiz stops sharing information. Her terminal access remains unverified; you will need independent proof.")
                    PrimaryAction("REVIEW THE CASE", "Continue without Ortiz's help", chapter)
                }
            }
            "Elias Ward" -> {
                Label("CONTACT / LAST MESSAGE 00:52 AM", Gold)
                PortraitCard("ELIAS WARD", "41 / FORMER PORT AUTHORITY / NIGHT SECURITY", "EW", Color(0xFF46515B))
                MessageBubble("The archive exchange was active at 23:08. You said it was dead.", "00:52 AM", true)
                MessageBubble("I said the public system was down. That isn't the same thing.", "00:53 AM", false)
                if (eliasChoice == 0) {
                    Label("CHOOSE WHAT TO SEND", Gold)
                    ChoiceCard("A", "Who gave you the override key?", "Ask for the chain of command.") { setEliasChoice(1) }
                    Spacer(Modifier.height(8.dp))
                    ChoiceCard("B", "I know you falsified the alarm log.", "Confront him with the contradiction.") { setEliasChoice(2) }
                } else if (eliasChoice == 1) {
                    MessageBubble("A woman from central dispatch. No name, just a grey access card. I kept the card. It has a serial number.", "00:54 AM", false)
                    EvidencePanel("NEW LEAD / ELIAS'S COOPERATION", "Grey access card / serial 7C", "Elias offers a physical object that can be traced to the central dispatch inventory.")
                    PrimaryAction("LOG ACCESS CARD SERIAL", "Add serial 7C to the case", evidence)
                } else {
                    MessageBubble("You don't know what they threatened me with. Stop sending messages. This number is monitored.", "00:54 AM", false)
                    EvidencePanel("THREAD RESTRICTED / ELIAS SHUTS DOWN", "A warning, not an answer", "Elias ends the exchange. The falsified log remains evidence, but the key's origin is still unknown.")
                    PrimaryAction("OPEN FIELD INVESTIGATION", "Search the service room for a physical trace", scene)
                }
            }
            "Messages" -> {
                Label("INBOX  /  14 CONVERSATIONS", Gold)
                Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(13.dp)).background(Color(0xFF1A2731)).border(1.dp, Color(0xFF33434E), RoundedCornerShape(13.dp)).padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("⌕", color = Muted, fontSize = 19.sp)
                        Spacer(Modifier.width(9.dp))
                        Text("Search messages and attachments", color = Muted, fontSize = 11.sp)
                    }
                }
                Spacer(Modifier.height(13.dp))
                DeviceRecordRow("?", "UNKNOWN NUMBER", "You were never supposed to find me.", "11:42", true, Gold) { phone() }
                DeviceRecordRow("AR", "AVA REED", if(avaChoice == 1) "Side door. Someone was already downstairs." else if(avaChoice == 2) "Then you already decided what happened." else "Please. Don't make me say it here.", "11:36", true, Teal) { openThread("Ava Reed") }
                DeviceRecordRow("EW", "ELIAS WARD", if(eliasChoice == 1) "Grey access card. Serial number 7C." else if(eliasChoice == 2) "This number is monitored. Stop messaging." else "A deleted attachment is referenced.", "00:54", false, Color(0xFF8C9BA6)) { openThread("Elias Ward") }
                DeviceRecordRow("LO", "DET. LENA ORTIZ", if(lenaChoice == 1) "Second login at 01:03. Records terminal R-09." else if(lenaChoice == 2) "Conversation ended. Trust withdrawn." else "The signature is mine. The handwriting isn't.", "01:08", false, Color(0xFF9A8C7D)) { openThread("Lena Ortiz") }
                Spacer(Modifier.height(12.dp))
                Label("END-TO-END ENCRYPTION  /  DEVICE ONLY", Muted)
            }
            "Phone" -> {
                Label("RECENTS  /  ALL CALLS", Gold)
                DeviceRecordRow("↙", "UNKNOWN / BLOCKED", "Incoming • local exchange • 19 sec", "02:13", true, Color(0xFFE18A7D)) { phone() }
                DeviceRecordRow("↗", "AVA REED", "Outgoing • unanswered", "23:52", false, Teal) { openThread("Ava Reed") }
                DeviceRecordRow("↙", "PRIVATE NUMBER", "Incoming • duration unavailable", "01:06", false, Gold) { openThread("Lena Ortiz") }
                Spacer(Modifier.height(12.dp))
                Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Color(0xFF14242A)).border(1.dp, Color(0xFF35504F), RoundedCornerShape(14.dp)).padding(14.dp)) {
                    Column {
                        Label("VOICEMAIL  /  CORRUPTED FILE", Teal)
                        Text("Unknown caller", color=Paper, fontSize=17.sp, fontWeight=FontWeight.SemiBold)
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment=Alignment.CenterVertically) {
                            Text("▶", color=Gold, fontSize=17.sp)
                            Spacer(Modifier.width(10.dp))
                            Box(Modifier.weight(1f).height(24.dp), contentAlignment=Alignment.Center) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.spacedBy(3.dp), verticalAlignment=Alignment.CenterVertically) {
                                    repeat(28) { i -> Box(Modifier.weight(1f).height((5+(i*13%17)).dp).clip(CircleShape).background(if(i%4==0) Gold else Teal.copy(alpha=.65f))) }
                                }
                            }
                            Text("00:19", color=Muted, fontSize=9.sp)
                        }
                        Text("A mechanical pulse repeats beneath the static. It resembles the East Quay sublevel ventilation.", color=Muted, fontSize=11.sp, lineHeight=16.sp)
                    }
                }
            }
            "Gallery" -> {
                EvidencePanel("RECENTLY DELETED / 1 ITEM", "IMG_2048 — unknown room", "The image shows a concrete wall, a numbered service door and a reflection that does not match the room.")
                Spacer(Modifier.height(10.dp))
                Box(Modifier.fillMaxWidth().height(170.dp).clip(RoundedCornerShape(14.dp)).background(Brush.linearGradient(listOf(Color(0xFF53636B), Color(0xFF18232B), Color(0xFF080D12))))) {
                    Canvas(Modifier.fillMaxSize()) {
                        val w=size.width; val h=size.height
                        drawRect(Color(0xFF0B1218), Offset(0f,h*.72f), Size(w,h*.28f))
                        drawRect(Color(0xFF25343D), Offset(w*.35f,h*.12f), Size(w*.3f,h*.62f))
                        drawRect(Color(0xFF070B10), Offset(w*.39f,h*.17f), Size(w*.22f,h*.53f))
                        drawLine(Gold.copy(alpha=.7f), Offset(w*.5f,h*.18f), Offset(w*.5f,h*.68f), 2f)
                        drawCircle(Color(0xFF9CB4B7).copy(alpha=.25f), w*.12f, Offset(w*.76f,h*.32f))
                    }
                    Label("RECOVERED IMAGE  /  LOW LIGHT", Gold)
                }
                Spacer(Modifier.height(10.dp))
                PrimaryAction("COMPARE IMAGE WITH SCENE", "Open the East Quay service-room reconstruction", scene)
            }
            "Browser" -> {
                Label("BROWSER  /  PRIVATE MODE OFF", Gold)
                Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(13.dp)).background(Color(0xFF202D36)).border(1.dp, Color(0xFF43515A), RoundedCornerShape(13.dp)).padding(11.dp)) {
                    Row(verticalAlignment=Alignment.CenterVertically) {
                        Text("⌕", color=Teal, fontSize=20.sp)
                        Spacer(Modifier.width(8.dp))
                        Text("east quay sublevel access map", color=Paper, fontSize=11.sp)
                    }
                }
                Spacer(Modifier.height(13.dp))
                Label("RECENT SEARCHES", Muted)
                DeviceRecordRow("⌕", "EAST QUAY ACCESS MAP", "No public sublevel appears on the plan.", "3D", false, Teal) { scene() }
                DeviceRecordRow("⌕", "BLACKWATER NIGHT FERRY", "Suspended service • cached route found.", "2D", false, Teal) { chapter() }
                Spacer(Modifier.height(12.dp))
                Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0xFF171E25)).border(1.dp, Color(0xFF3B3330), RoundedCornerShape(12.dp)).padding(13.dp)) {
                    Column {
                        Label("BOOKMARK  /  CONNECTION UNAVAILABLE", Color(0xFFE18A7D))
                        Text("THE BLACKWATER LIST", color=Paper, fontSize=17.sp, fontWeight=FontWeight.SemiBold)
                        Text("Six names cached. One entry crossed out. Last modified tomorrow.", color=Muted, fontSize=11.sp, lineHeight=16.sp)
                    }
                }
            }
            "Notes" -> {
                Label("NOTES  /  LAST EDITED 11:39 PM", Gold)
                Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0xFFE6DFCB)).padding(16.dp)) {
                    Column {
                        Text("FIELD NOTES", color=Color(0xFF665B49), fontSize=9.sp, letterSpacing=2.sp, fontWeight=FontWeight.Bold)
                        Spacer(Modifier.height(12.dp))
                        Text("Don't trust the clock in the room.", color=Color(0xFF282923), fontSize=19.sp, lineHeight=24.sp, fontWeight=FontWeight.SemiBold)
                        Text("The wall clock is always 17 minutes slow. If they ask what time I arrived, check the station clock.", color=Color(0xFF4B493F), fontSize=12.sp, lineHeight=18.sp)
                        Spacer(Modifier.height(13.dp))
                        Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFFB8AD96)))
                        Spacer(Modifier.height(12.dp))
                        Text("AVA KNOWS ABOUT THE SECOND ENTRANCE.", color=Color(0xFF514B40), fontSize=12.sp, fontWeight=FontWeight.Bold)
                        Text("She promised she would never use it again. I heard the lock turn anyway.", color=Color(0xFF4B493F), fontSize=11.sp, lineHeight=17.sp)
                        Spacer(Modifier.height(12.dp))
                        Text("UNSAVED DRAFT", color=Color(0xFF8A5848), fontSize=8.sp, letterSpacing=1.3.sp)
                        Text("If I disappear… look beneath the ferry timetable. Not the one outside. The old one.", color=Color(0xFF4B493F), fontSize=12.sp, lineHeight=18.sp)
                    }
                }
                Spacer(Modifier.height(12.dp))
                PrimaryAction("CHECK THE FERRY TERMINAL", "Follow Mara's handwritten lead", chapter)
            }
            "Archive" -> {
                Label("FILES  /  LOCAL ENCRYPTED STORAGE", Gold)
                DeviceRecordRow("▤", "EAST_QUAY_SHIFT_ROSTER.pdf", "Damaged document • 3 pages recovered", "PDF", true, Gold) { chapter() }
                DeviceRecordRow("♫", "VOICE_MEMO_07.m4a", "00:51 • audio recovered from cache", "AUDIO", false, Teal) { phone() }
                DeviceRecordRow("▧", "ACCESS_LOG_FRAGMENT.bin", "Manual deletion • administrator token", "BIN", false, Color(0xFF9CA9B1)) { evidence() }
                Spacer(Modifier.height(8.dp))
                val documented = sceneFindings.countOneBits()
                DeviceRecordRow(if(documented == 4) "▣" else "⌑", "SUBLEVEL_R09_TRACE.idx", if(documented == 4) "Reconstruction complete • 4 corroborating traces" else "$documented of 4 field traces documented", "INDEX", documented == 4, if(documented == 4) Teal else Muted) { scene() }
                if (documented == 4) {
                    Spacer(Modifier.height(8.dp))
                    EvidencePanel("RECOVERED INDEX / R-09", "A room hidden in the maintenance plan", "The door shim, chair movement, painted-over room code and solvent residue match a decommissioned sublevel room. R-09 was not merely abandoned; its records were deliberately erased.")
                    Label("CROSS-REFERENCE UNLOCKED  /  EAST QUAY MAINTENANCE", Teal)
                } else {
                    Text("The R-09 index is incomplete. More physical traces are needed before the archive can reconstruct the room.", color=Muted, fontSize=11.sp, lineHeight=16.sp)
                }
                Spacer(Modifier.height(12.dp))
                Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Color(0xFF111C24)).border(1.dp, Color(0xFF35444F), RoundedCornerShape(10.dp)).padding(12.dp)) {
                    Column {
                        Label("RECOVERY STATUS", Teal)
                        Text("4 FILES INDEXED  •  1 DAMAGED  •  1 FLAGGED", color=Paper, fontSize=10.sp, letterSpacing=.5.sp)
                        Text("The access log's deletion signature matches an administrator terminal, not a local user.", color=Muted, fontSize=11.sp, lineHeight=16.sp)
                    }
                }
            }
            "Calculator" -> {
                Label("CALCULATOR  /  RECENT ENTRIES", Gold)
                EvidencePanel("HISTORY", "23:08  →  00:26  →  02:13", "The gaps are not random. The first marks the override, the second the ferry ticket, and the last the call.")
                Spacer(Modifier.height(8.dp))
                EvidencePanel("UNFINISHED EQUATION", "17-minute clock offset", "Mara's note suggests the room clock was deliberately set back. The reported sighting time may be false.")
                Spacer(Modifier.height(12.dp))
                PrimaryAction("TEST THE TIMELINE", "Review the three-location deduction", chapter)
            }
            "Sidetrails" -> {
                Label("NEARBY / COMMUNITY BOARD CACHE", Gold)
                EvidencePanel("USER: NIGHTFERRY", "Anyone else hear the sublevel generator?", "It runs after midnight, even when the exchange is supposed to be closed.")
                Spacer(Modifier.height(8.dp))
                EvidencePanel("USER: LOWTIDE", "The old timetable is still there.", "They painted over the lower platform number. You can still see it when it rains.")
                Spacer(Modifier.height(8.dp))
                EvidencePanel("DIRECT MESSAGE / DELETED", "Stop looking for Mara.", "The sender account was created today using a device registered to the municipal network.")
                Spacer(Modifier.height(12.dp))
                PrimaryAction("INVESTIGATE THE SERVICE ROOM", "Inspect the location mentioned in the posts", scene)
            }
            "Settings" -> {
                Label("DEVICE SETTINGS  /  MV-01", Gold)
                EvidencePanel("PRIVACY", "Location services disabled", "Mara disabled location sharing shortly before the final call.")
                Spacer(Modifier.height(8.dp))
                EvidencePanel("SECURITY", "Unknown administrator profile", "A management profile was installed remotely. Its certificate belongs to a municipal contractor.")
                Spacer(Modifier.height(8.dp))
                EvidencePanel("BATTERY", "Last charge: 11:31 PM", "The phone remained active for 42 minutes after the final outgoing message.")
            }
            "Case" -> {
                EvidencePanel("NIGHTLINE / CASE 001", "The Girl Who Called at 2:13", "Three nights after Mara Voss disappeared, her phone delivered a message from an unknown number.")
                Spacer(Modifier.height(12.dp))
                PrimaryAction("CONTINUE INVESTIGATION", "Review the case, choices and chapter ending", chapter)
            }
            else -> {
                EvidencePanel("DEVICE APP", app, "No additional records have been recovered.")
            }
        }
        Spacer(Modifier.height(18.dp))
        SecondaryAction("RETURN TO MARA'S HOME SCREEN", back)
    }
}

@Composable
private fun PhoneAppIcon(glyph: String, label: String, tint: Color, onClick: () -> Unit) {
    Column(Modifier.width(64.dp).clickable { onClick() }, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(17.dp))
            .background(Brush.linearGradient(listOf(tint.copy(alpha=.98f), tint.copy(alpha=.66f), Color(0xFF111923))))
            .border(1.dp, Color.White.copy(alpha = .19f), RoundedCornerShape(17.dp)), Alignment.Center) {
            Box(Modifier.fillMaxSize().padding(1.dp).clip(RoundedCornerShape(16.dp))
                .background(Brush.verticalGradient(listOf(Color.White.copy(alpha=.12f), Color.Transparent, Color.Black.copy(alpha=.16f))))) {}
            Box(Modifier.size(39.dp).clip(CircleShape).background(Color.Black.copy(alpha=.14f))
                .border(1.dp, Color.White.copy(alpha=.12f), CircleShape), Alignment.Center) {
                Text(glyph, color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Light)
            }
            if (label == "Messages" || label == "Archive") {
                Box(Modifier.align(Alignment.TopEnd).padding(5.dp).size(7.dp).background(if(label=="Messages") Color(0xFFE77F70) else Gold, CircleShape)
                    .border(1.dp, tint, CircleShape))
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(label, color = Color(0xFFE0E5E9), fontSize = 9.sp, maxLines = 1, letterSpacing = .1.sp)
    }
}

@Composable
private fun PhoneDockIcon(glyph: String, label: String, onClick: () -> Unit) {
    Column(Modifier.width(48.dp).clickable { onClick() }, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(40.dp).clip(RoundedCornerShape(13.dp))
            .background(Brush.verticalGradient(listOf(Color(0xFF344A5A), Color(0xFF1B2A37))))
            .border(1.dp, Color.White.copy(alpha=.12f), RoundedCornerShape(13.dp)), Alignment.Center) {
            Text(glyph, color = Color(0xFFE5D5B6), fontSize = 20.sp, fontWeight = FontWeight.Light)
        }
        Spacer(Modifier.height(4.dp))
        Text(label, color = Color(0xFFB9C5CC), fontSize = 8.sp, letterSpacing = .2.sp)
    }
}

@Composable
private fun CaseScreen(count: Int, unlocked: Boolean, phone: () -> Unit, evidence: () -> Unit, people: () -> Unit) {
    Page {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Label("NIGHTLINE INTELLIGENCE  /  ACTIVE FILE", Gold)
                Spacer(Modifier.height(5.dp))
                Text("CASE 001", color=Paper, fontSize=29.sp, fontWeight=FontWeight.Light, letterSpacing=1.4.sp)
                Text("THE GIRL WHO CALLED AT 2:13", color=Muted, fontSize=9.sp, letterSpacing=1.1.sp)
            }
            Box(Modifier.size(48.dp).clip(CircleShape).background(Color(0xFF172A32)).border(1.dp,Gold.copy(alpha=.55f),CircleShape),Alignment.Center) {
                Text("NL",color=Gold,fontSize=14.sp,fontWeight=FontWeight.Bold,letterSpacing=1.sp)
            }
        }
        Spacer(Modifier.height(15.dp))
        Box(Modifier.fillMaxWidth().height(194.dp).clip(RoundedCornerShape(16.dp)).background(Brush.verticalGradient(listOf(Color(0xFF50616A),Color(0xFF1C2B35),Color(0xFF080D13))))) {
            Canvas(Modifier.fillMaxSize()) {
                val w=size.width; val h=size.height
                drawRect(Brush.verticalGradient(listOf(Color(0xFF83959A).copy(alpha=.12f),Color(0xFF070B10))))
                for(i in 0..19) {
                    val x=w*i/19f; val bh=h*(.24f+((i*17)%9)*.045f)
                    drawRect(Color(0xFF070D14),Offset(x,h-bh),Size(w/19f+2f,bh))
                    for(j in 0..3) drawRect(Gold.copy(alpha=.14f),Offset(x+5f+j*10f,h-bh+12f),Size(2.5f,4f))
                }
                drawLine(Color(0xFF9AB1B8).copy(alpha=.25f),Offset(0f,h*.82f),Offset(w,h*.82f),1f)
                for(i in 0..24) drawLine(Color(0xFF9AB1B8).copy(alpha=.10f),Offset(w*i/24f,h*.82f),Offset(w*i/24f-22f,h),1.1f)
                drawCircle(Color(0xFFB8C8C5).copy(alpha=.08f),w*.19f,Offset(w*.78f,h*.28f))
            }
            Column(Modifier.align(Alignment.BottomStart).padding(16.dp)) {
                Label("LAST VERIFIED LOCATION  /  02:13 AM",Gold)
                Spacer(Modifier.height(4.dp))
                Text("EAST QUAY",color=Paper,fontSize=25.sp,letterSpacing=2.2.sp,fontWeight=FontWeight.Light)
                Text("BLACKWATER CITY  •  HEAVY RAIN  •  SIGNAL LOST",color=Color(0xFFD0D8D8),fontSize=8.sp,letterSpacing=.7.sp)
            }
            Box(Modifier.align(Alignment.TopEnd).padding(11.dp).background(Color(0xCC071018),RoundedCornerShape(6.dp)).padding(horizontal=9.dp,vertical=6.dp)) { Label("ACTIVE INVESTIGATION",Teal) }
        }
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0xFF121F29)).border(1.dp,Color(0xFF293A45),RoundedCornerShape(12.dp)).padding(13.dp),verticalAlignment=Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Label("CASE READINESS",Muted)
                Spacer(Modifier.height(5.dp))
                Text(if(unlocked) "A new lead is waiting" else "Initial evidence review",color=Paper,fontSize=14.sp,fontWeight=FontWeight.SemiBold)
                Text(if(unlocked) "The service corridor has been identified." else "Recover the phone records and verify the location.",color=Muted,fontSize=10.sp)
            }
            Text(if(unlocked) "LEAD 04" else "DAY 03",color=Gold,fontSize=10.sp,fontWeight=FontWeight.Bold)
        }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            listOf("EVIDENCE" to "$count / 3","LEADS" to if(unlocked) "04" else "03","STATUS" to "OPEN").forEach { item ->
                Column(Modifier.weight(1f).clip(RoundedCornerShape(10.dp)).background(Color(0xFF111B24)).border(1.dp,Color(0xFF283640),RoundedCornerShape(10.dp)).padding(10.dp)) {
                    Label(item.first,Muted)
                    Spacer(Modifier.height(5.dp))
                    Text(item.second,color=if(item.first=="STATUS") Teal else Paper,fontSize=17.sp,fontWeight=FontWeight.SemiBold)
                }
            }
        }
        Spacer(Modifier.height(18.dp))
        Label("CASE BRIEF  /  CONFIDENTIAL",Gold)
        Spacer(Modifier.height(7.dp))
        Text("Mara Voss, 22, vanished after leaving the East Quay library. Three nights later, her phone reconnected long enough to deliver one message: “You were never supposed to find me.” The attached photograph shows a room absent from every public city plan.",color=Paper,fontSize=12.sp,lineHeight=19.sp)
        Spacer(Modifier.height(18.dp))
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
            Label("INVESTIGATION WORKSPACE",Gold)
            Spacer(Modifier.weight(1f))
            Label("3 ACTIVE TASKS",Muted)
        }
        Spacer(Modifier.height(9.dp))
        LeadRow("01","DEVICE FORENSICS","Recover the deleted thread, the 02:13 call and the damaged image.",phone)
        Spacer(Modifier.height(8.dp))
        LeadRow("02","EVIDENCE RECONSTRUCTION","Match the wall marking to the private exchange route.",evidence)
        Spacer(Modifier.height(8.dp))
        LeadRow("03","WITNESS INTERVIEWS","Test Ava Reed’s account against the verified timeline.",people)
        if(unlocked) {
            Spacer(Modifier.height(13.dp))
            EvidencePanel("NEW FIELD LEAD / UNLOCKED","The service corridor","Call metadata places an unregistered device beneath the East Quay exchange. The next location is not on the public floor plan.")
        }
        Spacer(Modifier.height(10.dp))
        Label("NIGHTLINE PROTOCOL  •  PRESERVE ORIGINALS  •  VERIFY EVERY CLAIM",Muted)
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
private fun EvidenceScreen(photoFound: Boolean, callFound: Boolean, connected: Boolean, sideTicket: Boolean, sidePatch: Boolean, seed: Int, connect: () -> Unit, interview: () -> Unit, reshuffle: () -> Unit) {
    val context = LocalContext.current
    var selectedClue by remember { mutableIntStateOf(-1) }
    val order = remember(seed) { (0..3).shuffled(Random(seed)) }
    val links = remember(seed) { mutableStateListOf<Pair<Int,Int>>() }
    var dragSource by remember(seed) { mutableIntStateOf(-1) }
    var dragPoint by remember { mutableStateOf<Offset?>(null) }
    val labels = listOf("IMAGE MARK / E.Q. S-4", "CALL ROUTE / SERVICE EXCHANGE", "CLOCK FACE / 02:13", "PRIVATE LINE / 02:13")
    val details = listOf("Painted on the wall behind the unknown room.", "A restricted local switchboard, not a public exchange.", "The clock stopped at the moment in Mara's final message.", "The call was routed through a local number at East Quay.")
    val complete = links.contains(0 to 1) && links.contains(2 to 3)
    val centres = listOf(Offset(.25f,.21f), Offset(.75f,.21f), Offset(.25f,.72f), Offset(.75f,.72f))
    Page {
        Label("FORENSIC ARCHIVE / CASE 001", Gold)
        Spacer(Modifier.height(7.dp))
        Text("Evidence board", color=Paper, fontSize=29.sp, fontWeight=FontWeight.Medium)
        Text("Build the chain yourself. Drag a line from each clue to the detail that corroborates it.", color=Muted, fontSize=12.sp, lineHeight=18.sp)
        Spacer(Modifier.height(10.dp))
        EvidencePhotoArtwork()
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth().background(Color(0xFF131F28), RoundedCornerShape(11.dp)).border(1.dp, Color(0xFF2C3B45), RoundedCornerShape(11.dp)).padding(12.dp), verticalAlignment=Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Label("RECOVERED MATERIAL", Muted)
                Text("${1+(if(photoFound)1 else 0)+(if(callFound)1 else 0)} / 3 VERIFIED", color=Paper, fontSize=16.sp, fontWeight=FontWeight.SemiBold)
            }
            Label(if(connected) "CASE LINKED" else "2 LINKS REQUIRED", if(connected) Teal else Gold)
        }
        Spacer(Modifier.height(12.dp))
        Label("DRAG BETWEEN MATCHING CLUES", Gold)
        BoxWithConstraints(Modifier.fillMaxWidth().height(226.dp).clip(RoundedCornerShape(15.dp)).background(Color(0xFF0B131B)).border(1.dp, Color(0xFF35434C), RoundedCornerShape(15.dp))
            .pointerInput(seed, photoFound, callFound, connected) {
                detectDragGestures(
                    onDragStart = { point ->
                        val hit = centres.indices.firstOrNull { index ->
                            val c = Offset(size.width * centres[index].x, size.height * centres[index].y)
                            kotlin.math.abs(point.x-c.x) < size.width*.23f && kotlin.math.abs(point.y-c.y) < size.height*.22f
                        }
                        dragSource = hit?.let { order[it] } ?: -1
                        dragPoint = point
                        if(dragSource >= 0) playUiTone(context, true)
                    },
                    onDrag = { change, _ -> dragPoint = change.position; change.consume() },
                    onDragEnd = {
                        val point = dragPoint
                        if(dragSource >= 0 && point != null) {
                            val targetSlot = centres.indices.minByOrNull { i ->
                                val c = Offset(size.width*centres[i].x,size.height*centres[i].y)
                                (c-point).getDistance()
                            } ?: -1
                            val target = if(targetSlot >= 0) order[targetSlot] else -1
                            if(target >= 0 && target != dragSource && ((dragSource==0&&target==1)||(dragSource==1&&target==0)||(dragSource==2&&target==3)||(dragSource==3&&target==2))) {
                                val pair = if(dragSource<target) dragSource to target else target to dragSource
                                if(!links.contains(pair)) links.add(pair)
                                playUiTone(context, true)
                            } else playUiTone(context, false)
                        }
                        dragSource = -1
                        dragPoint = null
                    },
                    onDragCancel = { dragSource = -1; dragPoint = null }
                )
            }) {
            val cardWidth = (maxWidth - 22.dp) / 2
            Canvas(Modifier.fillMaxSize()) {
                links.forEach { pair ->
                    val firstSlot = order.indexOf(pair.first)
                    val secondSlot = order.indexOf(pair.second)
                    val p1 = Offset(size.width*centres[firstSlot].x,size.height*centres[firstSlot].y)
                    val p2 = Offset(size.width*centres[secondSlot].x,size.height*centres[secondSlot].y)
                    drawLine(Teal.copy(alpha=.9f),p1,p2,4f)
                    drawCircle(Teal,5f,p1); drawCircle(Teal,5f,p2)
                }
                if(dragSource>=0 && dragPoint!=null) {
                    val slot=order.indexOf(dragSource)
                    drawLine(Gold,Offset(size.width*centres[slot].x,size.height*centres[slot].y),dragPoint!!,3f)
                    drawCircle(Gold,5f,dragPoint!!)
                }
            }
            order.forEachIndexed { slot, clue ->
                val x = if(slot%2==0) 0.dp else cardWidth+22.dp
                val y = if(slot<2) 0.dp else 116.dp
                Box(Modifier.offset(x=x,y=y).width(cardWidth).height(92.dp).clip(RoundedCornerShape(11.dp))
                    .background(if(links.any { clue==it.first||clue==it.second }) Color(0xFF18302F) else Color(0xFF182430))
                    .border(1.dp,if(links.any { clue==it.first||clue==it.second }) Teal else Color(0xFF48545C),RoundedCornerShape(11.dp))
                    .padding(9.dp), Alignment.CenterStart) {
                    Column {
                        Label("CLUE 0${clue+1}",if(links.any { clue==it.first||clue==it.second }) Teal else Gold)
                        Spacer(Modifier.height(5.dp))
                        Text(labels[clue],color=Paper,fontSize=10.sp,fontWeight=FontWeight.Bold,lineHeight=14.sp)
                        Text(details[clue],color=Muted,fontSize=8.sp,lineHeight=11.sp,maxLines=2)
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Label("INSPECT THE ORIGINALS",Gold)
        Spacer(Modifier.height(7.dp))
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp)) {
            labels.forEachIndexed { index, clue ->
                Box(Modifier.weight(1f).clip(RoundedCornerShape(8.dp)).background(if(selectedClue==index) Color(0xFF31434A) else Color(0xFF17232D)).border(1.dp,if(selectedClue==index) Gold else Color(0xFF34434D),RoundedCornerShape(8.dp)).clickable { selectedClue=index }.padding(vertical=10.dp),Alignment.Center) {
                    Text("E-00${index+1}",color=if(selectedClue==index) Paper else Muted,fontSize=9.sp,fontWeight=FontWeight.Bold)
                }
            }
        }
        if(selectedClue>=0) {
            Spacer(Modifier.height(8.dp))
            EvidencePanel("ORIGINAL RECORD  /  E-00${selectedClue+1}",labels[selectedClue],details[selectedClue])
        }
        Spacer(Modifier.height(9.dp))
        Text("The card positions are shuffled when the board is reset. Inspect each original, then connect the two independent evidence pairs.", color=Muted, fontSize=10.sp, lineHeight=15.sp)
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            SecondaryAction("SHUFFLE BOARD", reshuffle)
            SecondaryAction("CLEAR LINES") { links.clear() }
        }
        if(sideTicket || sidePatch) {
            Spacer(Modifier.height(12.dp))
            Label("OPTIONAL FIELD REWARDS", Teal)
            if(sideTicket) EvidencePanel("SIDE LEAD / 00:26 TICKET", "A second passenger used the ramp", "The ticket stock belongs to a maintenance shuttle, not the public ferry. It places an unlogged passenger near the service entrance.")
            if(sidePatch) EvidencePanel("SIDE LEAD / CLEANED FLOOR", "The solvent was industrial", "The residue contains a trace marker used by East Quay maintenance crews. Someone cleaned the floor with equipment from inside the building.")
        }
        Spacer(Modifier.height(14.dp))
        if(complete && photoFound && callFound && !connected) {
            EvidencePanel("PATTERN RECOGNISED","Two independent links agree","The E.Q. / S-4 wall marking identifies the service exchange. The stopped clock and private call establish the 02:13 connection.")
            PrimaryAction("CONFIRM FORENSIC CHAIN","Record the two verified connections",connect)
        } else if(connected) {
            EvidencePanel("DEDUCTION CONFIRMED","The room is connected to East Quay","The location mark and call route point to the same restricted service exchange. The matching time evidence confirms the 02:13 link.")
            PrimaryAction("QUESTION AVA ABOUT E.Q.","Present the verified location evidence",interview)
        } else {
            EvidencePanel("BOARD STATUS",if(links.isEmpty()) "No connections made" else "${links.size} of 2 connections correct",if(!photoFound||!callFound) "Recover the photograph and call log on Mara's phone before completing this board." else "Connect E.Q. / S-4 to the service exchange, then connect the 02:13 clock to the private call.")
        }
    }
}

@Composable
private fun EvidencePhotoArtwork() {
    Box(Modifier.fillMaxWidth().height(116.dp).clip(RoundedCornerShape(13.dp)).background(Color(0xFF101820)).border(1.dp,Color(0xFF35444D),RoundedCornerShape(13.dp))) {
        Canvas(Modifier.fillMaxSize()) {
            val w=size.width; val h=size.height
            drawRect(Brush.linearGradient(listOf(Color(0xFF394A54),Color(0xFF111A22),Color(0xFF080C11))))
            drawRect(Color(0xFF151D23),Offset(w*.08f,h*.08f),Size(w*.84f,h*.78f))
            drawRect(Color(0xFF3C4A50),Offset(w*.18f,h*.16f),Size(w*.64f,h*.62f))
            drawRect(Color(0xFF080D12),Offset(w*.37f,h*.22f),Size(w*.28f,h*.56f))
            drawLine(Color(0xFF9CA8A4).copy(alpha=.65f),Offset(w*.50f,h*.20f),Offset(w*.50f,h*.80f),2f)
            drawCircle(Color(0xFFD27B66),w*.018f,Offset(w*.62f,h*.28f))
            drawLine(Gold.copy(alpha=.8f),Offset(w*.39f,h*.58f),Offset(w*.61f,h*.58f),2f)
            for(i in 0..6) drawLine(Color(0xFFB8C4C5).copy(alpha=.16f),Offset(w*(.08f+i*.13f),0f),Offset(w*(.02f+i*.13f),h),1f)
            drawRect(Color.Black.copy(alpha=.20f),Offset(0f,h*.78f),Size(w,h*.22f))
            drawLine(Color(0xFFB7C7CC).copy(alpha=.3f),Offset(w*.06f,h*.88f),Offset(w*.94f,h*.88f),1f)
        }
        Column(Modifier.align(Alignment.BottomStart).padding(11.dp)) {
            Label("IMAGE_0213.JPG / RECOVERED",Gold)
            Text("EAST QUAY • SUBLEVEL 4",color=Paper,fontSize=9.sp,letterSpacing=1.sp)
        }
        Label("FORENSIC STILL  01",Muted)
    }
}

@Composable
private fun PeopleScreen(suspect: String, setSuspect: (String) -> Unit, step: Int, connected: Boolean, sideTicket: Boolean, sidePatch: Boolean, avaStyle: String, eliasStyle: String, choose: (Int) -> Unit) {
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
        if (sideTicket) {
            Spacer(Modifier.height(8.dp))
            ChoiceCard("04", if (suspect == "AVA REED") "Show Ava the 00:26 maintenance ticket" else "Confront Elias with the 00:26 ticket", "OPTIONAL EVIDENCE • The service ramp was used during his shift.") { choose(4) }
        }
        if (sidePatch) {
            Spacer(Modifier.height(8.dp))
            ChoiceCard("05", if (suspect == "AVA REED") "Ask who cleaned the sublevel floor" else "Challenge Elias with the solvent trace", "OPTIONAL EVIDENCE • The residue matches East Quay maintenance stock.") { choose(5) }
        }
        if (suspect == "AVA REED" && (connected || sideTicket || sidePatch)) {
            Spacer(Modifier.height(8.dp))
            ChoiceCard("06", "Offer Ava a protected statement", "CHANGE APPROACH • Give her a reason to identify who was waiting outside.") { choose(6) }
        }
        if (suspect == "ELIAS WARD" && (connected || sideTicket || sidePatch)) {
            Spacer(Modifier.height(8.dp))
            ChoiceCard("07", "Put Elias's shift record under pressure", "CHANGE APPROACH • Ask him to choose between the official log and his own record.") { choose(7) }
        }
        if (step in listOf(1, 2, 3, 4, 5, 6) && suspect == "AVA REED" && avaStyle.isBlank()) {
            Spacer(Modifier.height(10.dp))
            ChoiceCard("08", "Follow up: who else knew about the archive door?", "A focused question based on Ava's earlier answer. Her response may protect or expose another witness.") { choose(8) }
        }
        if (step in listOf(1, 2, 3, 4, 5, 7) && suspect == "ELIAS WARD" && eliasStyle.isBlank()) {
            Spacer(Modifier.height(10.dp))
            ChoiceCard("09", "Follow up: who changed the night-shift record?", "Use the timing discrepancy to identify the person who altered the official log.") { choose(9) }
        }
        if (step == 8 && avaStyle == "FOLLOWUP") {
            Spacer(Modifier.height(10.dp))
            ChoiceCard("10", "Preserve Ava's original statement", "Seal the unedited account while withholding the source's identity.") { choose(10) }
        }
        if (step == 9 && eliasStyle == "FOLLOWUP") {
            Spacer(Modifier.height(10.dp))
            ChoiceCard("11", "Secure the paper log before confronting the contractor", "Keep the only unaltered shift record admissible and invite Elias back.") { choose(11) }
        }
        if (step > 0) {
            Spacer(Modifier.height(16.dp))
            EvidencePanel(
                if (step == 3 && connected) "CONFRONTATION / STATEMENT SHIFT" else "RECORDED RESPONSE / BRANCH " + step,
                when {
                    step == 1 && suspect == "AVA REED" -> "Ava chooses to talk"
                    step == 1 -> "Elias gives a careful answer"
                    step == 2 && connected -> "The timeline does not hold"
                    step == 2 -> "A detail is still missing"
                    step == 4 -> "The 00:26 ticket changes the timeline"
                    step == 5 -> "The cleaning record points inside the sublevel"
                    step == 6 -> "Ava agrees to a protected statement"
                    step == 7 -> "Elias's official account begins to fracture"
                    step == 8 -> "Ava identifies a second archive visitor"
                    step == 9 -> "Elias identifies the altered-log override"
                    step == 10 -> "Ava's statement is sealed with her source protected"
                    step == 11 -> "The original shift log is secured"
                    else -> "A contradiction surfaced"
                },
                when {
                    suspect == "AVA REED" && step == 1 -> "You lower your voice and let the silence sit. Ava finally looks up: “Mara called me from the archive. She sounded terrified. I told her to come home, but she said someone was waiting outside.”"
                    suspect == "AVA REED" && step == 2 && connected -> "You place the E.Q. marking beside her timeline. Ava's expression changes. “E.Q. was never a public exchange. Mara found the access door behind the old archive. Someone was using it after closing.”"
                    suspect == "AVA REED" && step == 4 -> "You slide the 00:26 ticket across the table. Ava stops denying the maintenance ramp was used. “I saw the shuttle lights from the apartment window. There were two people inside. Mara wasn't one of them.”"
                    suspect == "AVA REED" && step == 5 -> "You show her the solvent match. Ava exhales. “Mara said the floor smelled like citrus cleaner. She thought someone had scrubbed a room before she arrived. I didn't believe her.”"
                    suspect == "AVA REED" && step == 2 -> "Ava repeats the timeline, but leaves out the final call. The missing call record may be the only way to test her account."
                    suspect == "AVA REED" -> "You show her the recovered fragments. “I knew about the lower level,” she whispers. “I didn't know what they were doing down there.”"
                    suspect == "ELIAS WARD" && step == 1 -> "Elias folds his hands. “I was on the night shift. The archive alarm tripped twice, but central told me to log it as a sensor fault.”"
                    suspect == "ELIAS WARD" && step == 2 && connected -> "You point to S-4. Elias stops mid-sentence. “It was sealed, not decommissioned. The key was signed out under a name I don't recognise.”"
                    suspect == "ELIAS WARD" && step == 4 -> "The ticket time lands between his two radio checks. Elias rubs his jaw. “That shuttle was logged empty. If someone rode it, they were moved off the manifest. I was told not to check the passenger count.”"
                    suspect == "ELIAS WARD" && step == 5 -> "You place the lab note beside the maintenance inventory. Elias goes quiet. “That solvent was issued to R-09 only. The order came from a contractor, not port staff. The name is on the sealed supply ledger.”"
                    suspect == "ELIAS WARD" && step == 2 -> "He insists the exchange was shut down. His answer is rehearsed. You need a physical link to the room before pressing harder."
                    suspect == "AVA REED" && step == 6 -> "You stop treating Ava as a suspect and offer to keep her name out of the first public report. She studies the recorder. “The person outside Mara's building wore a city contractor badge. I saw the same badge on a man who visited the archive the next morning. I can identify him if you keep my brother out of this.”"
                    suspect == "ELIAS WARD" && step == 7 -> "You place his handwritten shift notes beside the official log. Elias sees the two times do not match. “I copied the real alarm time before they changed the system. The order came from a contractor called Northline. The paper copy is in locker fourteen. Don't put my name on the request.”"
                    suspect == "AVA REED" && step == 8 -> "You ask who else knew the archive door was still in use. Ava studies the table. “A woman from the Civic Office came twice. She never used the front entrance. Mara called her the person who could make a record disappear. I only saw her reflection in the shuttle glass.”"
                    suspect == "ELIAS WARD" && step == 9 -> "You ask who changed the record, not who ordered it. Elias finally answers: “A supervisor used a contractor override. The audit initials were N.V. I copied the real entry before the system synced. If that paper disappears, there is nothing left to prove it.”"
                    suspect == "AVA REED" && step == 10 -> "You stop the recorder and let Ava review the statement. She removes one identifying detail, then signs the rest. The Civic Office visitor remains an unnamed lead; Ava agrees to identify the woman privately in a later interview."
                    suspect == "ELIAS WARD" && step == 11 -> "You seal the paper log in an evidence sleeve before making another approach. Elias watches you sign the chain-of-custody label. “All right. I'll come back. But the person with the override knew my shift pattern.”"
                    else -> "You lay out the restored message fragments. Elias looks away. “That entrance should have been bricked up years ago. Someone had the plans changed.”"
                }
            )
            if (step == 3 || step == 4 || step == 5 || step == 6 || step == 7 || step == 8 || step == 9 || step == 10 || step == 11) {
                Spacer(Modifier.height(10.dp))
                EvidencePanel("CASE CONSEQUENCE",
                    if (step == 4) "The service-ramp passenger is now part of the timeline" else if (step == 5) "A contractor supply ledger is implicated" else if (step == 6) "A protected witness has offered an identification" else if (step == 7) "A paper record survives the official system" else if (step == 8) "A second archive visitor is identified" else if (step == 9) "Override initials N.V. are identified" else if (step == 10) "Ava's source identity is protected" else if (step == 11) "The original shift log is secured" else if (suspect == "AVA REED") "Ava has given you a name to investigate" else "A key audit has surfaced",
                    if (step == 4) "The 00:26 ticket and this interview establish an unlogged passenger. A new route to the person who moved Mara is now open." else if (step == 5) "The solvent trace narrows the cleanup operation to a contractor with authorised access to R-09. The sealed supply ledger can identify the order." else if (step == 6) "Ava will identify the contractor only if you honour the protection you offered. Her statement can unlock a witness-led route in a later chapter." else if (step == 7) "The locker fourteen paper log can be requested without using the altered digital system. This creates a separate evidence route into the freight terminal." else if (step == 8) "The Civic Office visitor becomes a new lead. Ava's account gives you a time window and a protected follow-up route." else if (step == 9) "The N.V. override initials can be checked against Northline contractor records. Elias remains exposed until the paper copy is secured." else if (step == 10) "Ava remains cooperative because her source is protected. Her statement survives, but the identity lead is delayed until a private follow-up." else if (step == 11) "The original log is preserved outside the altered system. Elias agrees to cooperate again, and the Northline override audit becomes a direct lead." else if (suspect == "AVA REED") "Ava's cooperation opens a lead toward the archive's after-hours access list. Her statement is now part of the case record." else "Elias's admission points to an unauthorised key checkout. The next step is to identify who signed for S-4.")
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
private fun DeviceRecordRow(glyph: String, title: String, detail: String, trailing: String, unread: Boolean, accent: Color, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { onClick() }
        .background(Color(0xFF141F28)).border(1.dp, Color(0xFF293944), RoundedCornerShape(12.dp))
        .padding(horizontal=11.dp, vertical=12.dp), verticalAlignment=Alignment.CenterVertically) {
        Box(Modifier.size(37.dp).clip(RoundedCornerShape(11.dp)).background(accent.copy(alpha=.16f))
            .border(1.dp, accent.copy(alpha=.28f), RoundedCornerShape(11.dp)), Alignment.Center) {
            Text(glyph, color=accent, fontSize=15.sp, fontWeight=FontWeight.SemiBold)
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color=Paper, fontSize=10.sp, letterSpacing=.5.sp, fontWeight=FontWeight.Bold)
            Spacer(Modifier.height(3.dp))
            Text(detail, color=Muted, fontSize=10.sp, lineHeight=14.sp, maxLines=2)
        }
        Spacer(Modifier.width(8.dp))
        Column(horizontalAlignment=Alignment.End) {
            Text(trailing, color=if(unread) Gold else Muted, fontSize=8.sp, fontWeight=FontWeight.Bold)
            if(unread) { Spacer(Modifier.height(5.dp)); Box(Modifier.size(6.dp).background(Teal, CircleShape)) }
        }
    }
    Spacer(Modifier.height(7.dp))
}

@Composable
private fun MessageBubble(message: String, time: String, outgoing: Boolean) {
    Row(Modifier.fillMaxWidth().padding(bottom=10.dp), horizontalArrangement=if(outgoing) Arrangement.End else Arrangement.Start, verticalAlignment=Alignment.Bottom) {
        if(!outgoing) {
            Box(Modifier.size(25.dp).clip(CircleShape).background(Brush.verticalGradient(listOf(Color(0xFF53636B), Color(0xFF26343D))))
                .border(1.dp, Color(0xFF70818A).copy(alpha=.5f), CircleShape), Alignment.Center) {
                Text("•", color=Gold, fontSize=15.sp, fontWeight=FontWeight.Bold)
            }
            Spacer(Modifier.width(7.dp))
        }
        Column(Modifier.widthIn(max=290.dp).fillMaxWidth(.84f)) {
            Text(if(outgoing) "YOU" else "CONTACT", color=if(outgoing) Teal else Gold,
                fontSize=7.sp, letterSpacing=1.15.sp, fontWeight=FontWeight.Bold,
                modifier=Modifier.padding(horizontal=5.dp, vertical=3.dp).align(if(outgoing) Alignment.End else Alignment.Start))
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(
                topStart=if(outgoing) 16.dp else 5.dp, topEnd=16.dp,
                bottomEnd=if(outgoing) 5.dp else 16.dp, bottomStart=16.dp))
                .background(if(outgoing) Brush.linearGradient(listOf(Color(0xFF315B55), Color(0xFF203E3C))) else Brush.linearGradient(listOf(Color(0xFF26343E), Color(0xFF1A252E))))
                .border(1.dp, if(outgoing) Color(0xFF47756B) else Color(0xFF3A4B56), RoundedCornerShape(16.dp))
                .padding(horizontal=14.dp, vertical=11.dp)) {
                Text(message, color=Paper, fontSize=14.sp, lineHeight=20.sp)
                Spacer(Modifier.height(7.dp))
                Row(Modifier.align(Alignment.End), verticalAlignment=Alignment.CenterVertically) {
                    Text(time, color=Color(0xFFA8B4B7), fontSize=9.sp)
                    if(outgoing) {
                        Spacer(Modifier.width(5.dp))
                        Text("✓✓", color=Teal, fontSize=9.sp)
                    }
                }
            }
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
private fun CrimeSceneScreen(step: Int, clueFound: Boolean, findings: Int, sideTicket: Boolean, sidePatch: Boolean, setStep: (Int) -> Unit, preserve: () -> Unit, recordFinding: () -> Unit, claimTicket: () -> Unit, claimPatch: () -> Unit, evidence: () -> Unit) {
    Page {
        Label("FIELD INVESTIGATION / EAST QUAY SUBLEVEL", Gold)
        Spacer(Modifier.height(5.dp))
        Text("The service room", color = Paper, fontSize = 29.sp, fontWeight=FontWeight.Light, letterSpacing=.3.sp)
        Label("SCENE 04  /  BODY-CAM  /  01:47 AM", Muted)
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(9.dp)).background(Color(0xFF141F28)).padding(10.dp), horizontalArrangement=Arrangement.SpaceBetween, verticalAlignment=Alignment.CenterVertically) {
            Column { Label("ENVIRONMENT", Teal); Text("RAIN OUTSIDE  •  POWER UNSTABLE", color=Paper, fontSize=8.sp, letterSpacing=.5.sp) }
            Column(horizontalAlignment=Alignment.End) { Label("REC", Color(0xFFE07C70)); Text("00:19:42", color=Gold, fontSize=10.sp, letterSpacing=1.sp) }
        }
        Spacer(Modifier.height(10.dp))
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
                drawLine(Color(0xFF71838A).copy(alpha=.7f), Offset(w*.16f,h*.12f), Offset(w*.16f,h*.62f), 4f)
                drawLine(Color(0xFF71838A).copy(alpha=.45f), Offset(w*.18f,h*.12f), Offset(w*.18f,h*.62f), 1.5f)
                drawLine(Color(0xFF71838A).copy(alpha=.55f), Offset(w*.82f,h*.12f), Offset(w*.82f,h*.56f), 3f)
                drawLine(Color(0xFF71838A).copy(alpha=.4f), Offset(w*.82f,h*.30f), Offset(w*.94f,h*.30f), 3f)
                drawCircle(Color(0xFF8BB9C1).copy(alpha=.5f), 4f, Offset(w*.82f,h*.56f))
                drawLine(Color(0xFFD1A36C).copy(alpha=.55f), Offset(w*.39f,h*.55f), Offset(w*.61f,h*.55f), 2f)
                for(i in 0..5) drawLine(Color(0xFFD1A36C).copy(alpha=.4f), Offset(w*(.40f+i*.035f),h*.55f), Offset(w*(.42f+i*.035f),h*.58f), 1.5f)
                drawOval(Color(0xFF52717A).copy(alpha=.18f), Offset(w*.20f,h*.82f), Size(w*.25f,h*.055f))
                drawOval(Color(0xFF52717A).copy(alpha=.15f), Offset(w*.57f,h*.87f), Size(w*.29f,h*.035f))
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
            "The stairwell door hangs open. Rainwater has been tracked across the concrete, but the corridor beyond is dry. A chair faces the wall. Beneath the latch, a transfer shim has exposed four scratched digits: 0213.",
            "A ceiling tube flickers. The chair is bolted to the floor. Scratches around one bolt suggest it was moved recently, then forced back.",
            "Fresh paint covers older lettering. The air smells faintly of ozone. Your recorder picks up a soft mechanical pulse.",
            "The room is empty. Someone cleaned around one rectangle of floor and missed the dust line beneath the door."
        )
        Label("INVESTIGATION PATH  /  SELECT A POINT OF INTEREST", Gold)
        Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.spacedBy(6.dp)) {
            listOf("01 DOOR","02 CHAIR","03 WALL","04 FLOOR").forEachIndexed { index, name ->
                Box(Modifier.weight(1f).clip(RoundedCornerShape(8.dp))
                    .background(if(step==index) Color(0xFF3B3428) else Color(0xFF17232D))
                    .border(1.dp, if(step==index) Gold.copy(alpha=.8f) else Color(0xFF33424B), RoundedCornerShape(8.dp))
                    .clickable { setStep(index) }.padding(vertical=10.dp), Alignment.Center) {
                    Text(name, color=if(step==index) Gold else Muted, fontSize=8.sp, fontWeight=FontWeight.Bold)
                }
            }
        }
        Spacer(Modifier.height(11.dp))
        EvidencePanel("BODY-CAM / FRAME " + (step + 1), listOf("The open stairwell","The chair","The painted wall","The clean patch")[step.coerceIn(0,3)], descriptions[step.coerceIn(0,3)])
        Spacer(Modifier.height(10.dp))
        Text("FIELD NOTE  /  TAP THE LOCATION MARKERS TO REVISIT DETAILS", color=Muted, fontSize=8.sp, letterSpacing=.6.sp)
        Spacer(Modifier.height(5.dp))
        val findingTitles = listOf("Door-frame transfer / DEVICE KEY 0213", "Chair-bolt scoring", "Fresh paint sample", "Solvent floor residue")
        val findingDetails = listOf(
            "A thin strip of blue-grey polymer is caught beneath the strike plate. It is consistent with a temporary access shim, not ordinary door wear.",
            "The bolt grooves show the chair was loosened with a six-point tool. A crescent of clean metal sits beneath older rust: the chair was moved after the room was abandoned.",
            "The top coat is still tacky beneath the vent. Under it, the older lettering reads R-09. The room was relabelled after the corridor was sealed.",
            "A solvent trace remains inside the concrete pores. The cleaner missed the narrow line beneath the door, suggesting the room was cleared in a hurry."
        )
        if(step == 1 && !sideTicket) {
            EvidencePanel("OPTIONAL SIDE LEAD", "A torn ticket beneath the platform grate", "The ticket is not needed to solve the main case. Its time stamp may reveal who used the maintenance ramp.")
            SecondaryAction("RECOVER 00:26 TICKET", claimTicket)
        } else if(step == 1 && sideTicket) {
            EvidencePanel("BONUS LEAD SECURED", "00:26 maintenance ticket", "Reward unlocked: an unlogged passenger used the service ramp.")
        }
        if(step == 3 && !sidePatch) {
            EvidencePanel("OPTIONAL SIDE LEAD", "A clean rectangle in the dust", "The cleaned patch has a faint industrial marker. Collecting it may identify who had access to the maintenance supplies.")
            SecondaryAction("SAMPLE THE CLEANED PATCH", claimPatch)
        } else if(step == 3 && sidePatch) {
            EvidencePanel("BONUS LEAD SECURED", "Industrial solvent trace", "Reward unlocked: the cleaning agent matches East Quay maintenance stock.")
        }
        val selectedRecorded = (findings and (1 shl step)) != 0
        if (selectedRecorded) {
            EvidencePanel("FIELD FINDING / LOGGED", findingTitles[step], findingDetails[step])
        } else {
            EvidencePanel("UNVERIFIED OBSERVATION", findingTitles[step], "This detail is visible on the body-cam frame but has not yet been documented as evidence.")
            PrimaryAction("DOCUMENT THIS FINDING", "Add the selected detail to the case record", recordFinding)
        }
        Spacer(Modifier.height(8.dp))
        if (step < 3) PrimaryAction("INSPECT NEXT AREA", "Move to the next point of interest", { setStep(step + 1) })
        if (step == 3 && !clueFound) PrimaryAction("BAG FLOOR RESIDUE", "Preserve a physical sample for the evidence board", preserve)
        if (findings.countOneBits() == 4) {
            Spacer(Modifier.height(10.dp))
            EvidencePanel("SCENE RECONSTRUCTION / 4 OF 4", "R-09 was deliberately concealed", "The shimmed door, recently moved chair, painted-over R-09 marking and hurried solvent clean point to a room that was actively used after its official closure.")
            Label("NEW LEAD: R-09  /  EAST QUAY SUBLEVEL", Teal)
        } else {
            Label("SCENE RECORD  /  "+findings.countOneBits()+" OF 4 DETAILS DOCUMENTED", Muted)
        }
        Spacer(Modifier.height(12.dp))
        SecondaryAction("RETURN TO EVIDENCE BOARD", evidence)
    }
}

@Composable
private fun PortraitCard(name: String, role: String, initials: String, tint: Color) {
    Box(Modifier.fillMaxWidth().height(150.dp).background(Brush.verticalGradient(listOf(tint, Panel, Ink)), RoundedCornerShape(14.dp)), Alignment.Center) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            IllustratedPortrait(initials, tint)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(name, color = Paper, fontSize = 16.sp, letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Label(role, Gold)
                Spacer(Modifier.height(8.dp))
                Text(when(initials) {
                    "AR" -> "Dark fringe, teal work jacket, and a guarded look that never quite meets the camera."
                    "MV" -> "Long chestnut hair, a worn photographer's coat, and the camera strap she never left behind."
                    "LO" -> "Short black bob, charcoal police coat, and the measured stare of a detective who trusts records more than people."
                    else -> "Weathered features, greying temples, port-authority jacket, and a jaw set by years of night shifts."
                }, color = Muted, fontSize = 11.sp, lineHeight = 16.sp)
            }
        }
    }
}

@Composable
private fun IllustratedPortrait(initials: String, tint: Color) {
    Canvas(Modifier.size(width = 124.dp, height = 142.dp)) {
        val w = size.width
        val h = size.height
        val isAva = initials == "AR"
        val isMara = initials == "MV"
        val isLena = initials == "LO"
        val isWoman = isAva || isMara || isLena
        val skin = if (isWoman) Color(0xFFD3A58C) else Color(0xFFB98568)
        val hair = when(initials) { "AR" -> Color(0xFF241B20); "MV" -> Color(0xFF4A3028); "LO" -> Color(0xFF171B20); else -> Color(0xFF252C32) }
        val coat = when(initials) { "AR" -> Color(0xFF243C42); "MV" -> Color(0xFF493C32); "LO" -> Color(0xFF343A43); else -> Color(0xFF303943) }
        val faceX = if (isAva || isLena) .51f else .50f
        drawRoundRect(Brush.linearGradient(listOf(tint.copy(alpha=.58f), Color(0xFF111A22), Color(0xFF080D13))), Offset(1f,1f), Size(w-2f,h-2f), androidx.compose.ui.geometry.CornerRadius(18f,18f))
        drawCircle(tint.copy(alpha=.16f), w*.43f, Offset(w*.51f,h*.38f))
        for (i in 0..5) drawLine(Color.White.copy(alpha=.025f), Offset(w*(.08f+i*.17f),0f), Offset(w*(.02f+i*.17f),h), 1f)
        // shoulders, collar and neck
        drawOval(Color.Black.copy(alpha=.32f), Offset(w*.08f,h*.67f), Size(w*.84f,h*.48f))
        drawOval(coat, Offset(w*.10f,h*.68f), Size(w*.80f,h*.46f))
        drawLine(tint.copy(alpha=.7f), Offset(w*.27f,h*.82f), Offset(w*.43f,h*.69f), 2f)
        drawLine(tint.copy(alpha=.7f), Offset(w*.73f,h*.82f), Offset(w*.57f,h*.69f), 2f)
        drawRoundRect(skin, Offset(w*.43f,h*.56f), Size(w*.14f,h*.19f), androidx.compose.ui.geometry.CornerRadius(7f,7f))
        // hair silhouette and face
        drawOval(hair, Offset(w*.22f,h*.12f), Size(w*.56f,h*.57f))
        drawOval(Brush.linearGradient(listOf(Color(0xFFE4B99C),skin,Color(0xFF966B5B))), Offset(w*.29f,h*.22f), Size(w*.42f,h*.47f))
        if (isAva) {
            drawOval(hair, Offset(w*.20f,h*.17f), Size(w*.22f,h*.57f))
            drawOval(hair, Offset(w*.59f,h*.15f), Size(w*.20f,h*.60f))
            drawOval(hair, Offset(w*.27f,h*.10f), Size(w*.48f,h*.23f))
            drawLine(Color(0xFF574047), Offset(w*.49f,h*.13f), Offset(w*.44f,h*.35f), 3f)
        } else if (isMara) {
            drawOval(hair, Offset(w*.18f,h*.18f), Size(w*.20f,h*.62f))
            drawOval(hair, Offset(w*.62f,h*.17f), Size(w*.20f,h*.64f))
            drawOval(hair, Offset(w*.25f,h*.08f), Size(w*.52f,h*.24f))
            drawLine(Color(0xFF80604C), Offset(w*.38f,h*.13f), Offset(w*.44f,h*.32f), 2f)
        } else if (isLena) {
            drawOval(hair, Offset(w*.22f,h*.15f), Size(w*.18f,h*.57f))
            drawOval(hair, Offset(w*.60f,h*.15f), Size(w*.18f,h*.57f))
            drawOval(hair, Offset(w*.27f,h*.09f), Size(w*.48f,h*.19f))
            drawRoundRect(hair, Offset(w*.28f,h*.19f), Size(w*.44f,h*.08f), androidx.compose.ui.geometry.CornerRadius(8f,8f))
            drawLine(Color(0xFF59616A), Offset(w*.32f,h*.16f), Offset(w*.62f,h*.13f), 1.5f)
        } else {
            drawOval(hair, Offset(w*.28f,h*.11f), Size(w*.44f,h*.21f))
            drawRoundRect(hair, Offset(w*.29f,h*.20f), Size(w*.12f,h*.19f), androidx.compose.ui.geometry.CornerRadius(5f,5f))
            drawLine(Color(0xFF687078), Offset(w*.37f,h*.18f), Offset(w*.62f,h*.16f), 1.5f)
        }
        // facial structure, eyes, nose and mouth
        drawLine(Color(0xFF74564D), Offset(w*.35f,h*.405f), Offset(w*.45f,h*.395f), 1.7f)
        drawLine(Color(0xFF74564D), Offset(w*.55f,h*.395f), Offset(w*.65f,h*.405f), 1.7f)
        drawOval(Color(0xFFF0D6C1).copy(alpha=.65f), Offset(w*.365f,h*.416f), Size(w*.105f,h*.047f))
        drawOval(Color(0xFFF0D6C1).copy(alpha=.65f), Offset(w*.53f,h*.416f), Size(w*.105f,h*.047f))
        drawCircle(Color(0xFF292426), w*.018f, Offset(w*.415f,h*.438f))
        drawCircle(Color(0xFF292426), w*.018f, Offset(w*.585f,h*.438f))
        drawCircle(Color.White.copy(alpha=.8f), w*.006f, Offset(w*.421f,h*.431f))
        drawCircle(Color.White.copy(alpha=.8f), w*.006f, Offset(w*.591f,h*.431f))
        drawLine(Color(0xFF8D6254), Offset(w*faceX,h*.45f), Offset(w*.48f,h*.54f), 1.8f)
        drawLine(Color(0xFF80564F), Offset(w*.43f,h*.59f), Offset(w*.57f,h*.59f), 1.8f)
        drawLine(Color.White.copy(alpha=.13f), Offset(w*.31f,h*.51f), Offset(w*.36f,h*.55f), 1f)
        if (isMara) {
            drawLine(Color(0xFFB58C68), Offset(w*.28f,h*.72f), Offset(w*.68f,h*.98f), 3f)
            drawCircle(Color(0xFFC6A36A), 3f, Offset(w*.69f,h*.84f))
        } else if (isLena) {
            drawRoundRect(Gold.copy(alpha=.8f), Offset(w*.67f,h*.73f), Size(w*.10f,h*.13f), androidx.compose.ui.geometry.CornerRadius(2f,2f))
            drawLine(Color(0xFF9AA7AD), Offset(w*.68f,h*.77f), Offset(w*.75f,h*.77f), 1f)
        } else if (isAva) {
            drawCircle(Color(0xFFC6A36A), 2.5f, Offset(w*.69f,h*.53f))
            drawLine(Color(0xFF574047), Offset(w*.30f,h*.31f), Offset(w*.40f,h*.37f), 1.5f)
        } else {
            drawLine(Color(0xFF777D80).copy(alpha=.8f), Offset(w*.30f,h*.31f), Offset(w*.36f,h*.36f), 2f)
            drawLine(Color(0xFF777D80).copy(alpha=.8f), Offset(w*.64f,h*.36f), Offset(w*.70f,h*.31f), 2f)
            drawLine(Color(0xFF574A45).copy(alpha=.6f), Offset(w*.38f,h*.62f), Offset(w*.62f,h*.62f), 2f)
            drawLine(Color(0xFF574A45).copy(alpha=.45f), Offset(w*.40f,h*.64f), Offset(w*.60f,h*.64f), 1f)
        }
        drawLine(Gold.copy(alpha=.8f), Offset(w*.12f,h*.91f), Offset(w*.88f,h*.91f), 2f)
        drawCircle(Gold.copy(alpha=.75f), 2.2f, Offset(w*.84f,h*.12f))
    }
}


@Composable
private fun VoiceNarration(script: String) {
    val context = LocalContext.current
    var ready by remember { mutableStateOf(false) }
    var speaking by remember { mutableStateOf(false) }
    val engine = remember { arrayOfNulls<TextToSpeech>(1) }
    DisposableEffect(context) {
        val speaker = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val result = engine[0]?.setLanguage(Locale.US)
                engine[0]?.setSpeechRate(0.84f)
                engine[0]?.setPitch(0.78f)
                ready = result != TextToSpeech.LANG_MISSING_DATA &&
                    result != TextToSpeech.LANG_NOT_SUPPORTED
            }
        }
        engine[0] = speaker
        onDispose {
            engine[0]?.stop()
            engine[0]?.shutdown()
            engine[0] = null
            ready = false
            speaking = false
        }
    }
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
        .background(Color(0xFF15232D))
        .border(1.dp, Color(0xFF52616A).copy(alpha=.5f), RoundedCornerShape(10.dp))
        .clickable {
            val speaker = engine[0]
            if (speaker != null && ready) {
                if (speaking) {
                    speaker.stop()
                    speaking = false
                } else {
                    speaker.speak(script, TextToSpeech.QUEUE_FLUSH, null, "nightline-original-script")
                    speaking = true
                }
            }
        }.padding(horizontal = 13.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Text(if (speaking) "■" else "▶", color = Gold, fontSize = 14.sp)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(if (speaking) "STOP NARRATION" else "PLAY NIGHTLINE NARRATION",
                color = Paper, fontSize = 10.sp, letterSpacing = 1.sp, fontWeight = FontWeight.Bold)
            Text("OFFLINE ENGLISH VOICE • LOW, SLOW DELIVERY", color = Muted, fontSize = 8.sp)
        }
        Text(if (ready) "READY" else "LOADING", color = Teal, fontSize = 8.sp)
    }
}

@Composable
private fun StoryIntroductionScreen(begin: () -> Unit, back: () -> Unit) {
    var page by remember { mutableIntStateOf(0) }
    val total = 11
    Page {
        Label("NIGHTLINE ORIGINAL  /  CINEMATIC PROLOGUE", Gold)
        Spacer(Modifier.height(12.dp))
        Box(Modifier.fillMaxWidth().height(174.dp).clip(RoundedCornerShape(16.dp)).background(Brush.verticalGradient(listOf(Color(0xFF253744), Color(0xFF101923), Color(0xFF070B10))))) {
            Canvas(Modifier.fillMaxSize()) {
                val w=size.width; val h=size.height
                drawCircle(Color(0xFFB78E61).copy(alpha=.12f),w*.31f,Offset(w*.76f,h*.18f))
                for(i in 0..12){ val x=w*(i/12f); val bh=h*(.25f+((i*29)%55)/100f); drawRect(Color(0xFF09111A),Offset(x,h-bh),Size(w*.07f,bh)); for(j in 0..2) drawRect(Gold.copy(alpha=if((i+j)%4==0).42f else .10f),Offset(x+w*.018f,h-bh+h*(.06f+j*.08f)),Size(w*.012f,h*.025f)) }
                drawLine(Color(0xFF8299A5).copy(alpha=.3f),Offset(0f,h*.82f),Offset(w,h*.82f),1f)
                for(i in 0..24) drawLine(Color(0xFFB7C4CA).copy(alpha=.12f),Offset(w*(i/24f),h*.06f),Offset(w*(i/24f-.07f),h*.76f),1f)
            }
            Column(Modifier.align(Alignment.BottomStart).padding(15.dp)) {
                Label("BLACKWATER CITY  /  02:13 AM", Gold)
                Text("EVERY DISAPPEARANCE LEAVES A SHADOW.",color=Paper,fontSize=11.sp,letterSpacing=1.sp,fontWeight=FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement=Arrangement.spacedBy(5.dp)){ repeat(total){i->Box(Modifier.weight(1f).height(3.dp).background(if(i<=page)Gold else Raised,CircleShape))} }
        Spacer(Modifier.height(15.dp))
        VoiceNarration(when(page) {
            0 -> "Blackwater never sleeps. For six months, people have vanished around the waterfront. Every missing-person report circles the same place: East Quay."
            1 -> "Mara Voss is twenty-two. A photography student who documented abandoned buildings. She disappeared three nights ago. Her camera was found, but its memory card was removed."
            2 -> "Ava Reed was Mara's roommate and closest friend. She says Mara left alone. Her last voice note asks why the side entrance light was already on."
            3 -> "Elias Ward worked the East Quay night shift. His log says the building was locked all night. The access record says otherwise."
            6 -> "Detective Lena Ortiz leads the missing-person investigation. She is sharp, exhausted, and frustrated by the gaps in the East Quay records."
            9 -> "Detective Ortiz reveals that Mara was listed as cargo, not as a missing person."
            else -> "Someone is watching this investigation. The next lead is waiting in the East Quay archive."
        })
        Spacer(Modifier.height(10.dp))
        when(page){
            0 -> {
                Label("PROLOGUE  /  01 — THE CITY",Teal)
                Text("BLACKWATER NEVER SLEEPS",color=Paper,fontSize=25.sp,lineHeight=30.sp,fontWeight=FontWeight.Light,letterSpacing=1.sp)
                Spacer(Modifier.height(10.dp))
                Text("For six months, people have vanished around the waterfront. No pattern the police will admit to. No connection the newspapers can prove. But every missing-person report circles the same place: East Quay.",color=Color(0xFFC1C7C9),fontSize=14.sp,lineHeight=23.sp)
                Spacer(Modifier.height(12.dp))
                EvidencePanel("POLICE RADIO / TRANSCRIPT","Dispatch, 01:58 AM","“Unit 4, another call from the East Quay district. Same report. A witness says the street was empty… then someone was simply gone.”")
                Text("Rain keeps falling. The city keeps its secrets.",color=Muted,fontSize=12.sp)
            }
            1 -> {
                Label("PERSON OF INTEREST  /  MISSING",Gold)
                PortraitCard("MARA VOSS","22  /  MISSING PERSON  /  CASE 001","MV",Color(0xFF725B66))
                Spacer(Modifier.height(12.dp))
                Text("MARA VOSS",color=Paper,fontSize=22.sp,fontWeight=FontWeight.Light,letterSpacing=1.4.sp)
                Text("A photography student who documented abandoned buildings and places scheduled for demolition. She disappeared three nights ago. Her camera was found—but its memory card was removed.",color=Color(0xFFC1C7C9),fontSize=13.sp,lineHeight=21.sp)
                Spacer(Modifier.height(10.dp))
                EvidencePanel("LAST RECORDED MESSAGE  /  23:41","Draft never sent","“If anything happens, don't trust the people who say I left willingly.”")
            }
            2 -> {
                Label("CHARACTER INTRODUCTION  /  WITNESS",Gold)
                PortraitCard("AVA REED","24  /  ROOMMATE & CLOSE FRIEND","AR",Color(0xFF35535A))
                Spacer(Modifier.height(12.dp))
                Text("AVA REED",color=Paper,fontSize=22.sp,fontWeight=FontWeight.Light,letterSpacing=1.4.sp)
                Text("Mara's roommate. She says Mara left the apartment alone before midnight. She has not answered the police since the second interview.",color=Color(0xFFC1C7C9),fontSize=13.sp,lineHeight=21.sp)
                Spacer(Modifier.height(10.dp))
                EvidencePanel("RECOVERED VOICE NOTE / AVA","A message recorded, not sent","“Mara… you said nobody knew about the side entrance. So why was the light already on?”")
                Label("HER STORY MAY NOT BE THE WHOLE STORY.",Teal)
            }
            3 -> {
                Label("CHARACTER INTRODUCTION  /  SECURITY",Gold)
                PortraitCard("ELIAS WARD","41  /  EAST QUAY NIGHT SECURITY","EW",Color(0xFF46515B))
                Spacer(Modifier.height(12.dp))
                Text("ELIAS WARD",color=Paper,fontSize=22.sp,fontWeight=FontWeight.Light,letterSpacing=1.4.sp)
                Text("Former port authority officer. Now responsible for the East Quay archive and service levels. His shift log says the building was locked all night.",color=Color(0xFFC1C7C9),fontSize=13.sp,lineHeight=21.sp)
                Spacer(Modifier.height(10.dp))
                EvidencePanel("SECURITY LOG / 23:08","Manual override recorded","The log shows an access override under a supervisor code. Elias says the system has been offline for months.")
                Label("THE RECORDS DISAGREE WITH HIM.",Teal)
            }
            4 -> {
                Label("YOUR ROLE  /  THE INVESTIGATOR",Gold)
                Box(Modifier.fillMaxWidth().background(Panel,RoundedCornerShape(14.dp)).padding(16.dp)){
                    Column {
                        Label("INDEPENDENT INVESTIGATOR  /  BLACKWATER",Teal)
                        Text("You are not police. You are the person families call when official reports stop making sense.",color=Paper,fontSize=18.sp,lineHeight=25.sp,fontWeight=FontWeight.Light)
                        Spacer(Modifier.height(10.dp))
                        Text("You knew Mara only through the photographs she sent while researching the waterfront. One of them showed a door that should not exist on any East Quay blueprint.",color=Muted,fontSize=13.sp,lineHeight=21.sp)
                    }
                }
                Spacer(Modifier.height(12.dp))
                EvidencePanel("INCOMING MESSAGE / PRIVATE LINE","Unknown sender","“You were never supposed to find me.”")
                EvidencePanel("ATTACHMENT / IMAGE_0213.JPG","A room you do not recognise","A stopped clock. A reflection in the glass. A second figure standing behind the camera.")
            }
            5 -> {
                Label("INCOMING CALL  /  UNKNOWN NUMBER",Color(0xFFE18A7D))
                Box(Modifier.fillMaxWidth().background(Color(0xFF151B22),RoundedCornerShape(16.dp)).padding(18.dp),contentAlignment=Alignment.Center){
                    Column(horizontalAlignment=Alignment.CenterHorizontally){
                        Box(Modifier.size(76.dp).background(Color(0xFF27323B),CircleShape),contentAlignment=Alignment.Center){Text("?",color=Gold,fontSize=38.sp,fontWeight=FontWeight.Light)}
                        Spacer(Modifier.height(10.dp))
                        Text("UNKNOWN CALLER",color=Paper,fontSize=18.sp,letterSpacing=2.sp)
                        Text("PRIVATE NUMBER  /  SIGNAL UNSTABLE",color=Muted,fontSize=9.sp,letterSpacing=1.sp)
                    }
                }
                Spacer(Modifier.height(14.dp))
                EvidencePanel("CALL CONNECTED / 00:04","Distorted voice","“You have the photograph. Good. Now listen carefully: if you go to East Quay, do not use the front entrance.”")
                EvidencePanel("CALL DISCONNECTED","A final warning","“And don't let Elias know you're coming.”")
                Text("The line goes dead. Your phone unlocks. One new case file is waiting.",color=Color(0xFFC1C7C9),fontSize=13.sp,lineHeight=21.sp)
            }
            6 -> {
                Label("CHARACTER INTRODUCTION  /  POLICE LIAISON", Gold)
                PortraitCard("DETECTIVE LENA ORTIZ", "36  /  BLACKWATER MAJOR CRIMES", "LO", Color(0xFF46545D))
                Spacer(Modifier.height(12.dp))
                Text("THE OFFICIAL VERSION", color=Paper, fontSize=22.sp, fontWeight=FontWeight.Light, letterSpacing=1.2.sp)
                Text("Detective Lena Ortiz is leading the missing-person investigation. She is sharp, exhausted, and increasingly frustrated by the gaps in the East Quay records. She has not asked for your help—and she does not want you interfering.", color=Color(0xFFC1C7C9), fontSize=13.sp, lineHeight=21.sp)
                Spacer(Modifier.height(10.dp))
                EvidencePanel("POLICE INTERVIEW / EXCERPT", "Ortiz to Ava Reed", "“You told us Mara left at 11:50. The building camera records a movement at 12:17. I need you to explain the difference.”")
                Text("Ortiz is not your enemy. But she is not your ally, either.", color=Muted, fontSize=12.sp)
            }
            7 -> {
                Label("CASE RECONSTRUCTION  /  MARA'S LAST NIGHT", Gold)
                Text("THE HOURS THAT DISAPPEARED", color=Paper, fontSize=23.sp, lineHeight=28.sp, fontWeight=FontWeight.Light)
                Spacer(Modifier.height(12.dp))
                EvidencePanel("20:14 / PHOTO UPLOADED", "East Quay service gate", "Mara sends you a photograph of a rusted door beneath the old ferry offices. The image metadata is intact, but its location tag has been stripped.")
                EvidencePanel("22:46 / MESSAGE DELETED", "A conversation with no contact name", "A recovered notification preview reads: “You said the lower room was sealed. Someone opened it.” The message itself is gone.")
                EvidencePanel("23:41 / DRAFT NEVER SENT", "Mara's final note", "“If anything happens, don't trust the people who say I left willingly.”")
                Text("The timeline has holes. Someone made sure they would stay that way.", color=Muted, fontSize=12.sp)
            }
            8 -> {
                Label("VISUAL EVIDENCE  /  IMAGE_0213.JPG", Gold)
                Text("A ROOM THAT ISN'T ON THE MAP", color=Paper, fontSize=23.sp, lineHeight=28.sp, fontWeight=FontWeight.Light)
                Box(Modifier.fillMaxWidth().height(170.dp).clip(RoundedCornerShape(15.dp)).background(Brush.verticalGradient(listOf(Color(0xFF29333A), Color(0xFF101820), Color(0xFF070B10))))) {
                    Canvas(Modifier.fillMaxSize()) {
                        val w=size.width; val h=size.height
                        drawRect(Color(0xFF111A20), Offset(w*.12f,h*.12f), Size(w*.76f,h*.78f))
                        drawRect(Color(0xFF34414A), Offset(w*.20f,h*.20f), Size(w*.60f,h*.62f))
                        drawRect(Color(0xFF090E13), Offset(w*.34f,h*.30f), Size(w*.32f,h*.52f))
                        drawRect(Color(0xFFB18C60).copy(alpha=.6f), Offset(w*.47f,h*.43f), Size(w*.06f,h*.025f))
                        drawCircle(Color(0xFFD0A66C).copy(alpha=.12f), w*.20f, Offset(w*.50f,h*.48f))
                        drawLine(Color(0xFF91A3AA).copy(alpha=.35f), Offset(w*.5f,h*.04f), Offset(w*.5f,h*.96f), 1f)
                        drawLine(Color(0xFF91A3AA).copy(alpha=.25f), Offset(w*.08f,h*.78f), Offset(w*.92f,h*.78f), 1f)
                    }
                    Label("RECOVERED IMAGE / LOW LIGHT", Gold)
                }
                Spacer(Modifier.height(12.dp))
                Text("A stopped clock reads 02:13. A reflection in the glass shows a second figure behind the camera. The room resembles the old ferry office basement, but the walls in the photograph are newer than the building itself.", color=Color(0xFFC1C7C9), fontSize=13.sp, lineHeight=21.sp)
                Spacer(Modifier.height(10.dp))
                EvidencePanel("IMAGE ANALYSIS / UNCONFIRMED", "One detail does not belong", "The reflection shows a small red indicator above the door. East Quay's public floor plans show no powered equipment in that corridor.")
            }
            9 -> {
                Label("RECOVERED AUDIO  /  LENA ORTIZ", Gold)
                PortraitCard("DETECTIVE LENA ORTIZ", "36  /  MAJOR CRIMES  /  BLACKWATER", "LO", Color(0xFF46545D))
                Spacer(Modifier.height(12.dp))
                Text("THE CALL SHE NEVER LOGGED", color=Paper, fontSize=23.sp, lineHeight=28.sp, fontWeight=FontWeight.Light)
                Text("At 01:06, a private number calls your device. The voice is clear this time. Detective Ortiz.", color=Color(0xFFC1C7C9), fontSize=13.sp, lineHeight=21.sp)
                Spacer(Modifier.height(10.dp))
                MessageBubble("ORTIZ: I read the report you were sent. It is missing a page.", "01:06 AM", false)
                MessageBubble("YOU: You filed it. Why would you remove it?", "01:06 AM", true)
                MessageBubble("ORTIZ: I didn't. Someone signed into my terminal after I left. The page was a transfer order. Mara wasn't listed as a missing person. She was listed as cargo.", "01:07 AM", false)
                MessageBubble("YOU: Who authorised it?", "01:07 AM", true)
                MessageBubble("ORTIZ: The signature is mine. The handwriting isn't.", "01:08 AM", false)
                Spacer(Modifier.height(10.dp))
                EvidencePanel("AUDIO METADATA / UNVERIFIED", "Call ends before the name", "A second voice is audible behind Ortiz. Three quiet knocks. Then a door latch—and the recording cuts.")
                Label("ORTIZ HAS JUST MADE HERSELF A WITNESS.", Teal)
            }
            else -> {
                Label("THE INVESTIGATION BEGINS  /  YOUR FIRST LEAD", Gold)
                Text("YOU HAVE ONE NIGHT TO GET AHEAD", color=Paper, fontSize=23.sp, lineHeight=29.sp, fontWeight=FontWeight.Light)
                Spacer(Modifier.height(10.dp))
                Text("The call ends. A second notification appears before you can move.", color=Color(0xFFC1C7C9), fontSize=13.sp, lineHeight=21.sp)
                MessageBubble("Unknown: If you want the truth, start with the archive. Don't trust the shift log.", "02:14 AM", false)
                MessageBubble("You: Who is this?", "02:14 AM", true)
                MessageBubble("Unknown: Someone who made the same mistake you are about to make.", "02:15 AM", false)
                Spacer(Modifier.height(10.dp))
                EvidencePanel("CASE OBJECTIVE / 001", "Find Mara Voss", "Recover the missing timeline, identify who entered the East Quay sublevel, and establish what happened at 02:13. Every contact has a reason to hide something.")
                EvidencePanel("YOUR INVESTIGATION RULE", "Evidence before accusation", "Messages can be deleted. Witnesses can lie. Records can be altered. Keep every clue, compare every timestamp, and decide who deserves your trust.")
                Label("CASE 001: THE GIRL WHO CALLED AT 2:13", Teal)
            }
        }
        Spacer(Modifier.height(16.dp))
        if(page<total-1) PrimaryAction("CONTINUE","Continue the prologue") { page++ }
        else PrimaryAction("UNLOCK INVESTIGATOR PHONE","Enter NIGHTLINE and begin exploring the case",begin)
        Spacer(Modifier.height(8.dp))
        SecondaryAction(if(page==0)"BACK TO TITLE" else "PREVIOUS SCENE"){ if(page==0) back() else page-- }
        Spacer(Modifier.height(8.dp))
        Text("SCENE "+(page+1)+" OF "+total+"   •   CASE 001: THE GIRL WHO CALLED AT 2:13",color=Muted,fontSize=8.sp,letterSpacing=.7.sp)
    }
}

@Composable
private fun ChapterOneRecapScreen(branch:String, archive:Boolean, dock:Boolean, apartment:Boolean, sideTicket:Boolean, sidePatch:Boolean, alternate:Boolean, photo:Boolean, call:Boolean, deleted:Boolean, memo:Boolean, continueChapter:()->Unit) {
 Page {
  Label("CASE TRANSITION / INVESTIGATOR FIELD RECORD", Gold); Spacer(Modifier.height(8.dp))
  Text("WHAT THE NIGHT\\nLEFT BEHIND", color=Paper, fontSize=30.sp, lineHeight=35.sp, fontWeight=FontWeight.Light)
  Text("CASE 001  →  CASE 002", color=Teal, fontSize=10.sp, letterSpacing=2.sp); Spacer(Modifier.height(15.dp))
  Box(Modifier.fillMaxWidth().height(145.dp).clip(RoundedCornerShape(15.dp)).background(Brush.verticalGradient(listOf(Color(0xFF344854), Color(0xFF111B25), Color(0xFF080D13))))) {
   Canvas(Modifier.fillMaxSize()) { val w=size.width; val h=size.height; drawRect(Color(0xFF101923)); for(i in 0..10) { val x=i*w/10f; drawRect(Color(0xFF05090E), Offset(x,h*.43f), Size(w/13f,h*.57f)); drawLine(Color(0xFF9AAAB0).copy(alpha=.18f), Offset(x,h*.43f), Offset(x+18f,h*.43f), 2f) }; drawRect(Color(0xFF070B10).copy(alpha=.7f), Offset(0f,h*.82f), Size(w,h*.18f)); drawCircle(Gold.copy(alpha=.16f), h*.18f, Offset(w*.78f,h*.24f)) }
   Column(Modifier.align(Alignment.BottomStart).padding(15.dp)) { Label("BLACKWATER CITY / EAST QUAY", Gold); Text("THE ROOM WAS NEVER EMPTY.", color=Paper, fontSize=17.sp, letterSpacing=1.1.sp) }
  }
  Spacer(Modifier.height(16.dp)); Label("THE INVESTIGATION / IN ORDER", Gold)
  EvidencePanel("01 / DEVICE RECOVERED", "Mara phone was unlocked", "You explored the recovered handset and began tracing the last known signal.")
  EvidencePanel(if(archive) "02 / ARCHIVE VERIFIED" else "02 / ARCHIVE LEAD", "The East Quay exchange was active", if(archive) "A manual override at 23:08 proved the sublevel had not been shut down as reported." else "The records pointed toward a restricted exchange beneath East Quay.")
  EvidencePanel(if(dock) "03 / TERMINAL VERIFIED" else "03 / TERMINAL LEAD", "The 00:26 timeline did not hold", if(dock) "A terminal ticket contradicted the witness account and exposed a staged timeline." else "The ferry terminal became a key point in the movement timeline.")
  EvidencePanel(if(apartment) "04 / APARTMENT VERIFIED" else "04 / APARTMENT LEAD", "A second person entered Mara flat", if(apartment) "A second cup and a wet footprint placed another visitor inside after Mara was said to have left." else "The apartment raised the possibility that Mara had not left alone.")
  EvidencePanel("05 / INTERROGATION CHOICE", if(branch=="AVA") "Ava Reed was given a chance to cooperate" else if(branch=="ELIAS") "Elias Ward was confronted with the access record" else "The suspect interviews remain unresolved", if(branch=="AVA") "Ava admitted the side entrance was used and claimed a third person was already inside." else if(branch=="ELIAS") "Elias admitted lending an override key after an order to falsify the alarm log." else "The investigator next move will determine which witness can be trusted.")
  if(sideTicket || sidePatch) EvidencePanel("OPTIONAL FORENSICS / RECOVERED", "The contractor trail began to emerge", listOfNotNull(if(sideTicket) "The maintenance ticket revealed an unlogged passenger." else null, if(sidePatch) "The R-09 solvent matched restricted contractor stock." else null).joinToString(" "))
  if(alternate) EvidencePanel("HIDDEN ROUTE / CONFIRMED", "The extraction was supported from inside", "Combining the passenger ticket and solvent trace exposed an altered manifest and a contractor crew inside R-09 after shutdown.")
  Spacer(Modifier.height(10.dp)); Label("THE CASE CHANGED THE INVESTIGATOR POSITION", Teal)
  Text("Mara was not simply missing. Someone moved her through a controlled route, falsified the records, and used the 02:13 call to disguise the extraction. The evidence now points beyond the East Quay witnesses—to the people who controlled the contractors.", color=Paper, fontSize=14.sp, lineHeight=22.sp)
  Spacer(Modifier.height(14.dp))
  EvidencePanel("NEW MESSAGE / UNKNOWN SENDER", "You found the route. You still do not know who signed for it.", "ATTACHMENT: NORTHLINE FREIGHT TERMINAL / DISPATCH OFFICE")
  Spacer(Modifier.height(16.dp)); PrimaryAction("CONTINUE TO CHAPTER 002", "Northline Freight Terminal • The contractor lead", continueChapter)
  Spacer(Modifier.height(8.dp)); Text("YOUR EVIDENCE AND DECISIONS CARRY FORWARD.", color=Muted, fontSize=8.sp, letterSpacing=.8.sp)
 }
}

@Composable
private fun ChapterThreeScreen(stage:Int, report:Boolean, audio:Boolean, visitor:Boolean, branch:String, ending:Boolean, alternate:Boolean, board:Boolean, ledger:Boolean, cctv:Boolean, nikoBranch:String, june:String, tomas:String,
 setStage:(Int)->Unit, getReport:()->Unit, getAudio:()->Unit, getVisitor:()->Unit, setBranch:(String)->Unit, setJune:(String)->Unit, setTomas:(String)->Unit, closeCase:()->Unit, home:()->Unit, nextChapter:()->Unit) {
 Page {
  Label("NIGHTLINE ORIGINAL / CASE 003", Gold); Spacer(Modifier.height(7.dp))
  Text("THE OBSERVER", color=Paper, fontSize=29.sp, letterSpacing=1.4.sp)
  Text("CHAPTER 003 / BLACKWATER MAJOR CRIMES", color=Teal, fontSize=9.sp, letterSpacing=1.1.sp)
  Spacer(Modifier.height(12.dp))
  Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.spacedBy(5.dp)) { (0..5).forEach { n -> Box(Modifier.weight(1f).height(3.dp).background(if(stage>=n) Gold else Raised, CircleShape)) } }
  Spacer(Modifier.height(14.dp))
  when(stage) {
   0 -> {
    Label("06:12 AM / POLICE ADMINISTRATION ANNEX", Gold)
    Text("A report with your name on it.", color=Paper, fontSize=22.sp)
    Text("The annex is almost empty. A cleaner leaves a trolley outside the records room. Your access badge opens a terminal that should have been disconnected years ago. A paper cup beside the keyboard is still warm.", color=Muted, fontSize=13.sp, lineHeight=20.sp)
    EvidencePanel("LOCATION / SEALED RECORDS", "The missing transfer page", if(report) "The recovered page lists Mara Voss as cargo transfer R-09. The authorisation bears Lena Ortiz's credentials—but the timestamp is from after she signed out." else "A physical copy of the East Quay transfer order was withheld from the case file. Recover the missing page.")
    if(!report) PrimaryAction("RECOVER THE REPORT PAGE","Inspect the sealed records drawer",getReport)
    EvidencePanel(if(audio) "AUDIO / RESTORED" else "TERMINAL CACHE / CORRUPTED","The midnight access recording",if(audio) "A voice says: 'Keep the investigator moving. They are following the route we left.' The speaker is not identified." else "The terminal retained a short audio fragment from the night the report was altered.")
    if(!audio) PrimaryAction("RESTORE AUDIO FRAGMENT","Recover the cached terminal recording",getAudio)
    EvidencePanel(if(visitor) "ENTRY LOG / RECOVERED" else "SECURITY / VISITOR REGISTER","The unlisted visitor",if(visitor) "A visitor entered using a temporary badge issued to an account that was closed six years ago." else "The physical visitor book has one page cut out. The digital log records a badge that no longer exists.")
    if(!visitor) PrimaryAction("RECONSTRUCT VISITOR LOG","Compare the paper register with the badge cache",getVisitor)
    Spacer(Modifier.height(10.dp)); PrimaryAction("REQUEST ORTIZ INTERVIEW","Detective Lena Ortiz • proceed to interview",{setStage(1)})
    Text("EVIDENCE RECOVERED: ${listOf(report,audio,visitor).count{it}} / 3",color=Teal,fontSize=9.sp)
   }
   1 -> {
    Label("PERSON OF INTEREST / INTERNAL AFFAIRS ROOM",Gold)
    Text("DETECTIVE LENA ORTIZ",color=Paper,fontSize=25.sp,letterSpacing=1.1.sp)
    PortraitCard("LENA ORTIZ","36 / MAJOR CRIMES / BLACKWATER","LO",Color(0xFF46545D))
    EvidencePanel("OPENING STATEMENT","“I told you the report was altered.”","Ortiz says she never authorised Mara's transfer. She admits the credentials are hers, but says someone copied her sign-out token. She keeps glancing at the observation window.")
    if(branch.isBlank()) {
     ChoiceCard("A","Show her the missing report page first.","Give her a chance to explain the signature before you reveal the audio.") { setBranch("REPORT_FIRST") }
     Spacer(Modifier.height(8.dp)); ChoiceCard("B","Play the recording and watch her reaction.","The audio may expose what she knows—but could make her shut down.") { setBranch("AUDIO_FIRST") }
    } else {
     EvidencePanel("INTERVIEW PATH / "+branch,if(branch=="REPORT_FIRST")"The document-led approach" else "The audio-led approach",if(branch=="REPORT_FIRST")"Ortiz recognises the transfer code and names a closed unit: NIGHT WINDOW." else "Ortiz reacts to the phrase 'keep the investigator moving'. She says it was an internal instruction and refuses to identify who issued it.")
     PrimaryAction("CONTINUE THE INVESTIGATION","Two annex staff members may know who entered the records room",{setStage(2)})
    }
    Text("NIKO VALE / "+if(nikoBranch=="COOPERATIVE")"COOPERATIVE STATEMENT" else if(nikoBranch=="CONFRONTATIONAL")"REMOTE CREDENTIAL CLAIM" else "UNRESOLVED",color=Muted,fontSize=8.sp)
   }
   2 -> {
    Label("WITNESS INTERVIEW / RECORDS ARCHIVIST",Gold)
    Text("JUNE PARK",color=Paper,fontSize=27.sp,letterSpacing=1.5.sp)
    PortraitCard("JUNE PARK","29 / ARCHIVE SPECIALIST / CITY RECORDS","JP",Color(0xFF46534D))
    EvidencePanel("JUNE'S ACCOUNT","“That drawer was empty when I arrived.”","June opened the records room at 05:40. The drawer was unlocked, the paper cup was warm, and a maintenance badge was beneath the desk. She insists she never touched it.")
    if(report) EvidencePanel("DOCUMENT PRESSURE","The missing transfer page","June recognises the form number. The same template moved sealed files between departments—not people.")
    if(visitor) EvidencePanel("VISITOR LOG PRESSURE","The expired badge","June remembers a grey-coated visitor who knew the archive layout without asking directions.")
    if(june.isBlank()) {
     ChoiceCard("A","Protect June. Ask her to reconstruct the morning.","She offers to check the paper register and becomes a cooperative witness.") { setJune("PROTECTED") }
     Spacer(Modifier.height(8.dp)); ChoiceCard("B","Tell her the badge makes her timeline impossible.","She admits moving the cup, but says it was left by someone already inside.") { setJune("CONFRONTED") }
    } else {
     EvidencePanel("JUNE'S FOLLOW-UP / "+june,if(june=="PROTECTED")"A witness willing to help" else "A witness under pressure",if(june=="PROTECTED")"June identifies the grey-coated visitor as a regular courier to the deputy commissioner's office." else "June says the visitor had a key and called the investigator by a name she had never heard.")
     PrimaryAction("INTERVIEW SECURITY TECHNICIAN","Find who maintained the expired badge system",{setStage(3)})
    }
   }
   3 -> {
    Label("WITNESS INTERVIEW / SECURITY SYSTEMS",Gold)
    Text("TOMAS BELL",color=Paper,fontSize=27.sp,letterSpacing=1.5.sp)
    PortraitCard("TOMAS BELL","42 / SECURITY SYSTEMS TECHNICIAN","TB",Color(0xFF3E4A58))
    EvidencePanel("TOMAS'S ACCOUNT","“That badge should not exist.”","Tomas maintains the annex access system. A hidden maintenance channel can still issue temporary credentials. He looks at the ceiling camera before answering.")
    EvidencePanel("SYSTEM TRACE","A second terminal session","The records terminal was accessed remotely while the investigator was inside. The session used a local network bridge, not the public internet.")
    if(tomas.isBlank()) {
     ChoiceCard("A","Offer Tomas protection if he gives you the maintenance route.","He agrees to export the bridge logs, but asks that June's name stay out of the report.") { setTomas("PROTECTED") }
     Spacer(Modifier.height(8.dp)); ChoiceCard("B","Warn him that withholding logs makes him part of the cover-up.","He gives you the bridge location, but deletes his personal access history.") { setTomas("THREATENED") }
    } else {
     EvidencePanel("TOMAS'S FOLLOW-UP / "+tomas,if(tomas=="PROTECTED")"Technical cooperation" else "Damaged trust",if(tomas=="PROTECTED")"Tomas exports the bridge logs. The remote session came from STORAGE 6B—although the building has no room with that number." else "Tomas reveals the bridge was behind the observation window, but his access history is gone.")
     PrimaryAction("RECONSTRUCT THE TIMELINE","Compare all witness accounts against the recovered records",{setStage(4)})
    }
   }
   4 -> {
    Label("FULL CASE RECONSTRUCTION / NIGHT WINDOW",Gold)
    Text("Three witnesses. One impossible timeline.",color=Paper,fontSize=21.sp)
    EvidencePanel(if(report)"VERIFIED / TRANSFER ORDER" else "MISSING / TRANSFER ORDER","Ortiz credentials",if(report)"The signature is genuine but the timestamp falls after Ortiz signed out." else "Without the withheld page, the credential claim cannot be independently tested.")
    EvidencePanel(if(audio)"VERIFIED / TERMINAL AUDIO" else "MISSING / AUDIO","NIGHT WINDOW instruction",if(audio)"The recording confirms an internal observer was directing the investigation." else "The speaker and instruction remain unknown.")
    EvidencePanel(if(visitor)"VERIFIED / VISITOR REGISTER" else "MISSING / VISITOR","Expired temporary badge",if(visitor)"The badge belongs to a closed account. Someone retained access long after termination." else "The missing page prevents identification of the unlisted visitor.")
    EvidencePanel("JUNE PARK / "+if(june=="PROTECTED")"COOPERATIVE WITNESS" else "PARTIAL ADMISSION","The grey-coated visitor",if(june=="PROTECTED")"June identifies a courier linked to the deputy commissioner's office." else "June admits moving the cup and says the visitor knew the investigator's name.")
    EvidencePanel("TOMAS BELL / "+if(tomas=="PROTECTED")"LOGS PRESERVED" else "ACCESS HISTORY DELETED","Storage 6B",if(tomas=="PROTECTED")"The remote session originated from a room missing from the annex floor plan." else "The bridge was behind the observation window, but the access chain has been damaged.")
    EvidencePanel("CARRY-FORWARD / NORTHLINE","Niko's dispatch chain",if(board && ledger && cctv)"Northline's route, contractor ledger and second vehicle support an organised transfer." else "The incomplete Northline record leaves the transfer route partly obscured.")
    if(alternate) EvidencePanel("CASE 001 / HIDDEN ROUTE","The extraction was authorised","Your original contractor deduction links the transfer order to the restricted R-09 supply chain.")
    EvidencePanel("ORTIZ'S RESPONSE",if(branch=="REPORT_FIRST")"She gives you a name, not a confession." else "She asks you to stop the recording.","“NIGHT WINDOW was never a department. It was a watchlist. People who could see a case before it existed.”")
    Spacer(Modifier.height(12.dp)); PrimaryAction("SEAL CHAPTER 003","Record the evidence and preserve all three witness statements",closeCase)
   }
   else -> {
    Label("CHAPTER 003 / CASE FILE SEALED",Gold)
    Text("YOU WERE ON THE LIST BEFORE MARA DISAPPEARED.",color=Paper,fontSize=24.sp,lineHeight=30.sp)
    EvidencePanel("INVESTIGATION RESULT","NIGHT WINDOW identified",if(report && audio && visitor)"The report, cached instruction and expired badge establish a covert watchlist. Ortiz's credentials were copied after sign-out. June's courier account and Tomas's bridge logs point to a hidden room." else "The annex exposed a covert watchlist, but missing records leave the observer unresolved.")
    EvidencePanel("JUNE PARK / WITNESS CONSEQUENCE",if(june=="PROTECTED")"A new route to the deputy commissioner" else "A damaged witness account",if(june=="PROTECTED")"June agrees to testify about the grey-coated courier." else "June's partial admission may be used against her. The courier remains unidentified.")
    EvidencePanel("TOMAS BELL / SECURITY CONSEQUENCE",if(tomas=="PROTECTED")"Technical witness secured" else "The access trail is damaged",if(tomas=="PROTECTED")"Tomas preserves logs identifying the hidden Storage 6B bridge." else "Tomas reveals the bridge but deletes his access history.")
    EvidencePanel("LENA ORTIZ / FINAL STATEMENT","“I didn't put you on that list.”","Ortiz gives you a sealed envelope. Inside is a photograph of your desk, taken three days before Mara vanished.")
    EvidencePanel("NEXT LEAD / CHAPTER 004","THE WATCHLIST","The envelope contains six names. Five are crossed out. The last is marked ACTIVE. A note reads: 'Ask the courier what happened to Storage 6B.'")
    Label("CHAPTER COMPLETE",Teal); PrimaryAction("ENTER STORAGE 6B","Follow the courier lead • Chapter 004",nextChapter)
   }
  }
 }
}

@Composable
private fun ChapterTwoScreen(stage:Int, board:Boolean, ledger:Boolean, cctv:Boolean, branch:String, ending:Boolean, alternate:Boolean, ticket:Boolean, solvent:Boolean, previousBranch:String, avaStyle:String, eliasStyle:String,
 setStage:(Int)->Unit, getBoard:()->Unit, getLedger:()->Unit, getCctv:()->Unit, setBranch:(String)->Unit, closeCase:()->Unit, home:()->Unit, nextChapter:()->Unit) {
 Page {
  Label("NIGHTLINE ORIGINAL / CASE 002", Gold); Spacer(Modifier.height(7.dp))
  Text("THE BLACKWATER LIST", color=Paper, fontSize=27.sp)
  Text("CHAPTER 002  /  NORTHLINE FREIGHT TERMINAL", color=Teal, fontSize=9.sp, letterSpacing=1.15.sp)
  Spacer(Modifier.height(12.dp))
  Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.spacedBy(5.dp)) { (0..3).forEach { n -> Box(Modifier.weight(1f).height(3.dp).background(if(stage>=n) Gold else Raised, CircleShape)) } }
  Spacer(Modifier.height(14.dp))
  when(stage) {
   0 -> {
    Label("04:41 AM / RAIN WARNING / YARD ACCESS RESTRICTED", Gold)
    Text("Northline Freight Terminal", color=Paper, fontSize=22.sp)
    Text("A freight yard hangs above the river on rusted steel. The dispatch office is still lit. A monitor inside shows a live feed of the investigator standing outside.", color=Muted, fontSize=13.sp, lineHeight=20.sp)
    Spacer(Modifier.height(12.dp))
    EvidencePanel("LOCATION / DISPATCH OFFICE", "The contractor's control room", "A wall map tracks night shuttles between Northline, East Quay and three unlisted stops.")
    EvidencePanel(if(board) "E-04 / RECOVERED" else "INSPECT / DISPATCH BOARD", "The route allocation screen", if(board) "A shuttle was manually rerouted to platform C-9. The authorisation was entered from N.VALE." else "Three routes have been erased from the public schedule. Inspect the dispatch terminal.") 
    if(!board) PrimaryAction("ACCESS DISPATCH TERMINAL","Recover the deleted route allocation",getBoard)
    EvidencePanel(if(ledger) "E-05 / RECOVERED" else "INSPECT / LOCKER 14", "The sealed contractor ledger", if(ledger) "The R-09 solvent order was billed to Northline Logistics under a false maintenance code." else "A locker key is taped beneath the desk. The ledger inside is marked R-09.")
    if(!ledger) PrimaryAction("OPEN LOCKER 14","Recover the contractor supply ledger",getLedger)
    EvidencePanel(if(cctv) "E-06 / RECOVERED" else "INSPECT / YARD CAMERA 03", "The rain-obscured CCTV feed", if(cctv) "A second vehicle entered after the shuttle left. Its rear plate has been deliberately masked." else "The camera buffer is due to overwrite. A figure appears beside the service gate.")
    if(!cctv) PrimaryAction("RESTORE CCTV BUFFER","Save the last available yard footage",getCctv)
    Spacer(Modifier.height(10.dp))
    PrimaryAction("INTERVIEW NIKO VALE","Night dispatch supervisor • proceed to the control booth",{setStage(1)})
    Text("EVIDENCE SECURED: ${listOf(board,ledger,cctv).count{it}} / 3", color=Teal, fontSize=9.sp, letterSpacing=1.sp)
   }
   1 -> {
    Label("PERSON OF INTEREST / LIVE INTERROGATION",Gold)
    Text("NIKO VALE",color=Paper,fontSize=28.sp,letterSpacing=2.sp)
    Text("38  /  NIGHT DISPATCH SUPERVISOR  /  NORTHLINE LOGISTICS",color=Teal,fontSize=8.sp,letterSpacing=.8.sp)
    Box(Modifier.fillMaxWidth().height(112.dp).clip(RoundedCornerShape(13.dp)).background(Brush.horizontalGradient(listOf(Color(0xFF26343B),Color(0xFF111820),Color(0xFF080C11))))) {
     Canvas(Modifier.fillMaxSize()) { val w=size.width; val h=size.height; drawCircle(Color(0xFF9AADB0).copy(alpha=.12f),h*.36f,Offset(w*.78f,h*.38f)); drawOval(Color(0xFF0B1117),Offset(w*.67f,h*.25f),Size(w*.21f,h*.93f)); drawOval(Color(0xFF9A8170),Offset(w*.735f,h*.08f),Size(w*.09f,h*.50f)); drawRect(Color(0xFF080D12),Offset(w*.70f,h*.27f),Size(w*.16f,h*.06f)); drawLine(Gold.copy(alpha=.35f),Offset(w*.05f,h*.82f),Offset(w*.95f,h*.82f),1f) }
     Column(Modifier.align(Alignment.BottomStart).padding(11.dp)) { Text("N.V.",color=Gold,fontSize=13.sp,fontWeight=FontWeight.Bold); Text("He watches the evidence, not your face.",color=Paper,fontSize=9.sp) }
    }
    Spacer(Modifier.height(12.dp))
    EvidencePanel("NIKO / OPENING STATEMENT","“I dispatch freight. I don't move people.”","He says the East Quay shuttle was empty and the R-09 order was routine maintenance. He asks what proof you actually have.")
    if(branch.isBlank()) {
     ChoiceCard("A","Keep the tone calm. Let him explain the route.","He offers a partial timeline, but keeps the authorisation name to himself.") { setBranch("COOPERATIVE") }
     Spacer(Modifier.height(8.dp))
     ChoiceCard("B","Put the dispatch override in front of him.","He becomes defensive and claims someone used his terminal credentials.") { setBranch("CONFRONTATIONAL") }
    } else {
     EvidencePanel("INTERVIEW PATH / "+branch,if(branch=="COOPERATIVE")"A controlled opening" else "A direct confrontation",if(branch=="COOPERATIVE")"Niko admits he was told to keep platform C-9 off the public schedule. He says the instruction came through a sealed contractor channel." else "Niko admits his terminal credentials were used to reroute the shuttle, but insists the command was issued remotely.")
     PrimaryAction("TEST HIS ACCOUNT","Compare his statement against the recovered evidence",{setStage(2)})
    }
    Text("CASE 001 WITNESS FILE: "+if(previousBranch=="AVA")"AVA REED — SIDE ENTRANCE WITNESS" else if(previousBranch=="ELIAS")"ELIAS WARD — OVERRIDE KEY" else "NO WITNESS BRANCH COMMITTED",color=Muted,fontSize=8.sp)
   }
   2 -> {
    Label("CONTRADICTION ANALYSIS / NIKO VALE",Gold)
    Text("The terminal tells a different story.",color=Paper,fontSize=21.sp)
    EvidencePanel(if(board)"MATCH / ROUTE ALLOCATION" else "GAP / ROUTE ALLOCATION","Platform C-9",if(board)"The route was deleted manually using Niko's terminal credentials." else "No dispatch record recovered. Niko's denial remains difficult to test.")
    EvidencePanel(if(ledger)"MATCH / CONTRACTOR SUPPLY" else "GAP / CONTRACTOR SUPPLY","R-09 maintenance order",if(ledger)"The solvent order was billed through Northline Logistics under a false code." else "The supply chain remains unverified.")
    EvidencePanel(if(cctv)"MATCH / YARD FOOTAGE" else "GAP / YARD FOOTAGE","Second vehicle at the service gate",if(cctv)"A second vehicle entered after the shuttle. Niko's account does not mention it." else "The overwritten camera feed leaves the vehicle unidentified.")
    if(alternate) EvidencePanel("CARRY-FORWARD / HIDDEN ROUTE CONFIRMED","You already proved the contractor extraction route","The passenger ticket and solvent trace make Niko's denial untenable. The new evidence places his terminal at the centre of the operation.")
    else if(ticket || solvent) EvidencePanel("CARRY-FORWARD / PARTIAL FORENSICS","Case 001 evidence changes the pressure","Your earlier "+if(ticket)"unlogged passenger" else "restricted solvent trace"+" gives you a specific contradiction, but not the complete route.")
    if(avaStyle=="PROTECT") EvidencePanel("WITNESS PROTECTION / AVA REED","Ava's contractor identification","Ava's protected statement identifies the same city contractor badge seen at Northline. Niko is shown the badge description, not Ava's name. He confirms the contractor used a sealed dispatch channel.")
    if(avaStyle=="FOLLOWUP") EvidencePanel("FOLLOW-UP LEAD / CIVIC OFFICE VISITOR","A second archive visitor","Ava places a woman connected to the Civic Office at the archive on two occasions. Niko recognises the description but refuses to name her without seeing the visitor register. A new records-office lead is available.")
    if(avaStyle=="PRESERVE") EvidencePanel("SEALED STATEMENT / AVA REED","Source identity withheld","Ava's statement survives with one identifying detail removed. Niko can be questioned about the visitor's route, but the witness identity remains protected and the direct identification is deferred.")
    if(eliasStyle=="PRESS") EvidencePanel("PAPER-TRAIL LEAD / ELIAS WARD","Locker fourteen was never audited","Elias's handwritten shift notes point to an original paper log. Niko recognises the locker reference and admits the digital route history was edited after the shift.")
    if(eliasStyle=="FOLLOWUP") EvidencePanel("OVERRIDE LEAD / INITIALS N.V.","The record was changed by a contractor override","Elias identifies the override initials N.V. The initials can be compared with Northline's contractor audit, but the original paper record is still vulnerable.")
    if(eliasStyle=="PRESERVE") EvidencePanel("CHAIN OF CUSTODY / ELIAS WARD","Original shift log secured","The paper log was sealed before any further confrontation. Niko is shown the preserved discrepancy; Elias agrees to return for a formal statement and the override audit becomes a direct lead.")
    EvidencePanel("NIKO'S RESPONSE",if(branch=="COOPERATIVE")"He stops denying the route." else "He stops answering the question.","“I didn't choose the destination. I was paid to keep the line open. The name you want isn't on any payroll.”")
    Spacer(Modifier.height(12.dp))
    PrimaryAction("LOCK THE FINDINGS","Record the contradiction and close Chapter 002",closeCase)
   }
   else -> {
    Label("CHAPTER 002 / CASE FILE SEALED",Gold)
    Text("THE NAME WAS NEVER ON THE MANIFEST.",color=Paper,fontSize=25.sp,lineHeight=31.sp)
    EvidencePanel("INVESTIGATION RESULT","Northline's dispatch chain exposed",if(alternate && board && ledger) "The investigator tied the R-09 extraction to Niko's terminal, contractor supplies and a second vehicle. Niko admits he maintained the route but claims the destination was chosen by someone above him." else "The investigator uncovered a hidden route and forced Niko to admit that Northline kept an unlisted line open. Missing evidence leaves parts of the chain unresolved.")
    EvidencePanel("NIKO VALE / FINAL STATEMENT","“Ask who watches the watchers.”","Niko slides a printed still across the table. It shows the investigator entering the terminal. The image was captured before the investigator arrived.")
    if(avaStyle=="PROTECT") EvidencePanel("CARRY-FORWARD / WITNESS ROUTE","Ava's identity remains protected","The contractor badge description is attached to the case without exposing Ava. A later witness can verify the contractor's identity.")
    if(avaStyle=="FOLLOWUP") EvidencePanel("CARRY-FORWARD / CIVIC OFFICE","The unnamed visitor becomes an active lead","Ava's account gives the investigation two archive visit windows. The Civic Office visitor register is now a priority lead; Ava remains willing to identify the woman privately.")
    if(avaStyle=="PRESERVE") EvidencePanel("CARRY-FORWARD / SEALED TESTIMONY","Ava remains a protected cooperating witness","Her edited public statement survives without exposing her source. The investigator must recover the visitor register independently before requesting a private identification.")
    if(eliasStyle=="PRESS") EvidencePanel("CARRY-FORWARD / ORIGINAL RECORD","The unaltered shift log is requested","Elias's paper trail preserves a second version of the Northline dispatch record. The altered digital log is no longer the only account of that night.")
    if(eliasStyle=="FOLLOWUP") EvidencePanel("CARRY-FORWARD / CONTRACTOR AUDIT","Override initials N.V. require verification","The Northline contractor audit can identify who used the override. Until the original paper log is secured, the company can still dispute Elias's account.")
    if(eliasStyle=="PRESERVE") EvidencePanel("CARRY-FORWARD / ADMISSIBLE RECORD","The original shift log is preserved","The sealed paper record survives outside Northline's digital system. Elias has agreed to a formal follow-up, and the override audit is now a direct evidence route.")
    EvidencePanel("NEW LEAD / CHAPTER 003","THE OBSERVER","A name is written on the back of the still: L. ORTIZ. The same name appears in the sealed police report from East Quay.")
    Spacer(Modifier.height(12.dp))
    PrimaryAction("CONTINUE TO CHAPTER 003","The Observer • Blackwater Major Crimes",nextChapter)
    Spacer(Modifier.height(8.dp)); SecondaryAction("RETURN TO NIGHTLINE",home)
   }
  }
 }
}

@Composable
private fun Chapter001Screen(stage:Int, branch:String, archive:Boolean, dock:Boolean, apartment:Boolean, solved:Boolean, sideTicket:Boolean, sidePatch:Boolean, alternateSolved:Boolean,
 setStage:(Int)->Unit, setBranch:(String)->Unit, getArchive:()->Unit, getDock:()->Unit, getApartment:()->Unit, solve:()->Unit, solveAlternate:()->Unit, home:()->Unit) {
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
    if(sideTicket) EvidencePanel("OPTIONAL / VERIFIED","00:26 service-ramp passenger","The maintenance ticket confirms an unlogged passenger travelled during the window when Mara vanished.")
    if(sidePatch) EvidencePanel("OPTIONAL / VERIFIED","R-09 contractor solvent","The floor residue matches a restricted maintenance supply issued to the sublevel.")
    if(archive&&dock&&apartment&&!solved) PrimaryAction("SUBMIT DEDUCTION","The disappearance was a coordinated extraction; the witness timeline was staged.",solve)
    if(archive&&dock&&apartment&&sideTicket&&sidePatch&&!alternateSolved) {
     Spacer(Modifier.height(8.dp))
     PrimaryAction("TRACE THE HIDDEN ROUTE","Combine the passenger ticket with the contractor solvent to identify the extraction route.",solveAlternate)
    }
    if(alternateSolved) EvidencePanel("ALTERNATE DEDUCTION / CONFIRMED","The contractor route is exposed","The unlogged passenger used the maintenance shuttle. Restricted solvent places the contractor crew inside R-09 after the official shutdown. The extraction was supported by an authorised third party.")
    if(solved){
     EvidencePanel("DEDUCTION ACCEPTED","One timeline, three corroborating locations","The active sublevel, falsified witness timing and second visitor establish a planned extraction.")
     PrimaryAction("CLOSE CASE 001","Read the final outcome",{setStage(3)})
    } else PrimaryAction("RETURN TO LOCATIONS","All three evidence sets are required",{setStage(0)})
   }
   else -> {
    Label("CASE FILE CLOSED / 001",Gold)
    Text("The room was never empty.",color=Paper,fontSize=27.sp,lineHeight=33.sp)
    Spacer(Modifier.height(12.dp))
    EvidencePanel("OFFICIAL FINDING","Mara was moved through the East Quay sublevel","The access log, terminal ticket and apartment residue establish a coordinated extraction. The 02:13 call was routed locally to make the disappearance look impossible.")
    EvidencePanel("YOUR CONSEQUENCE",if(alternateSolved) "The contractor network is now exposed" else if(branch=="AVA")"Ava becomes a protected witness" else "Elias's key trail remains open",if(alternateSolved) "Your optional evidence changes the official finding: the passenger manifest was altered and the R-09 cleaning order came from a contractor. Ava's testimony can now be checked against a named route, while Elias's sealed ledger becomes a live lead." else if(sideTicket && sidePatch) "You recovered both optional leads, but did not complete the hidden route deduction. The case record notes an unidentified passenger and restricted solvent; the contractor remains unnamed." else if(sideTicket) "The 00:26 ticket establishes an unlogged passenger on the service ramp. The case can identify a second movement, but not who authorised it." else if(sidePatch) "The solvent trace links the cleanup to restricted R-09 stock. The contractor order is still missing, leaving the person who authorised it protected." else if(branch=="AVA")"Ava's cooperation provides a witness who can identify the third person, but she withheld the side entrance until given a chance to correct her story." else "Elias exposes an override-key chain but refuses to name the supervisor. The person who authorised the falsified log remains free.")
    EvidencePanel("CHAPTER 002 UNLOCKED / THE BLACKWATER LIST","A list of six names","Mara's name is crossed out. The next line is dated tomorrow—and carries your own case number.")
    Label("CHAPTER COMPLETE",Teal)
    Text("Case 001 is closed. The investigation is not.",color=Paper,fontSize=15.sp)
    PrimaryAction("REVIEW INVESTIGATION RECAP","See what you uncovered before Chapter 002",home)
   }
  }
 }
}


@Composable
private fun ChapterFourScreen(stage:Int, evidence:Int, courier:String, priya:String, alternate:Boolean, june:String, tomas:String,
 setStage:(Int)->Unit, collect:(Int)->Unit, setCourier:(String)->Unit, setPriya:(String)->Unit, close:()->Unit, home:()->Unit, nextChapter:()->Unit) {
 Page {
  Label("NIGHTLINE ORIGINAL / CASE 004",Gold); Spacer(Modifier.height(7.dp))
  Text("THE WATCHLIST",color=Paper,fontSize=29.sp,letterSpacing=1.3.sp)
  Text("CHAPTER 004 / STORAGE 6B • OLD MERIDIAN EXCHANGE",color=Teal,fontSize=9.sp,letterSpacing=1.sp)
  Spacer(Modifier.height(12.dp))
  Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(5.dp)){(0..4).forEach{n->Box(Modifier.weight(1f).height(3.dp).background(if(stage>=n)Gold else Raised,CircleShape))}}
  Spacer(Modifier.height(14.dp))
  when(stage) {
   0 -> {
    Label("07:26 AM / SERVICE LEVEL BELOW THE CITY",Gold)
    Text("A room that does not exist.",color=Paper,fontSize=23.sp)
    Text("The courier's route ends beneath the abandoned Meridian Exchange. The public entrance is sealed, but a service lift still answers to an old maintenance code. Behind it: a corridor of numbered doors, fresh footprints and the low hum of a server rack.",color=Muted,fontSize=13.sp,lineHeight=20.sp)
    EvidencePanel(if(evidence and 1 != 0)"E-12 / RECOVERED" else "SEARCH / SERVICE LIFT","The duplicated access token",if(evidence and 1 != 0)"The token was issued under a dead employee number. Its last successful use was Storage 6B." else "A maintenance token is wedged behind the lift panel. Its serial number belongs to an employee dismissed six years ago.")
    if(evidence and 1 == 0) PrimaryAction("RECOVER ACCESS TOKEN","Inspect the lift control panel",{collect(0)})
    EvidencePanel(if(evidence and 2 != 0)"E-13 / RECOVERED" else "SEARCH / SERVER ROOM","The six-name watchlist",if(evidence and 2 != 0)"Five names are crossed out. The active entry is not a suspect: it is the investigator's case number." else "A local server contains a cached print queue. One file is still recoverable.")
    if(evidence and 2 == 0) PrimaryAction("RESTORE PRINT QUEUE","Recover the cached watchlist",{collect(1)})
    EvidencePanel(if(evidence and 4 != 0)"E-14 / RECOVERED" else "SEARCH / LOCKER 06","The courier's personal locker",if(evidence and 4 != 0)"A photograph shows the courier meeting Mara after her disappearance. The reverse carries a time and a second location." else "A locker has been forced recently. Inside is a dry envelope and a strip of undeveloped photographs.")
    if(evidence and 4 == 0) PrimaryAction("OPEN LOCKER 06","Document the photograph and note",{collect(2)})
    Text("PHYSICAL EVIDENCE: ${Integer.bitCount(evidence)} / 3",color=Teal,fontSize=9.sp)
    Spacer(Modifier.height(10.dp)); PrimaryAction("QUESTION THE COURIER","Ivo Serrano • contractor courier",{setStage(1)})
   }
   1 -> {
    Label("INTERVIEW / CONTRACTOR COURIER",Gold)
    Text("IVO SERRANO",color=Paper,fontSize=27.sp,letterSpacing=1.5.sp)
    PortraitCard("IVO SERRANO","34 / PRIVATE COURIER / NIGHT CONTRACTS","IS",Color(0xFF665447))
    EvidencePanel("OPENING STATEMENT","“I deliver sealed packages. I don't open them.”","Ivo says he has never heard of NIGHT WINDOW. He claims the Meridian Exchange is abandoned and insists he was sent there to collect a parcel, not leave one.")
    if(evidence and 4 != 0) EvidencePanel("PHOTO CONTRADICTION","Mara Voss at the exchange","The photograph places Ivo with Mara after her disappearance. He recognises the coat but says the person wearing it was not Mara.")
    if(evidence and 1 != 0) EvidencePanel("ACCESS TOKEN","Dead employee credentials","Ivo says the token was handed to him by a woman from Records. He refuses to name her without protection.")
    if(courier.isBlank()){
     ChoiceCard("A","Offer witness protection and ask who hired him.","Ivo gives you a name, but asks you to keep his family out of the report."){setCourier("PROTECTED")}
     Spacer(Modifier.height(8.dp)); ChoiceCard("B","Confront him with the photograph and call him an accomplice.","He admits the delivery route but shuts down the identity of the sender."){setCourier("CONFRONTED")}
    } else {
     EvidencePanel("IVO'S FOLLOW-UP / "+courier,if(courier=="PROTECTED")"A protected source" else "A hostile witness",if(courier=="PROTECTED")"Ivo names Dr. Selene Varga, a contractor who handled identity screening for NIGHT WINDOW. He says she kept a second list." else "Ivo admits transporting sealed envelopes between the exchange and Major Crimes. He will not identify the sender.")
     PrimaryAction("INTERVIEW THE EXCHANGE CLERK","Priya Nair • former records operator",{setStage(2)})
    }
   }
   2 -> {
    Label("WITNESS INTERVIEW / FORMER EXCHANGE CLERK",Gold)
    Text("PRIYA NAIR",color=Paper,fontSize=27.sp,letterSpacing=1.5.sp)
    PortraitCard("PRIYA NAIR","31 / FORMER RECORDS OPERATOR / MERIDIAN","PN",Color(0xFF465B61))
    EvidencePanel("PRIYA'S ACCOUNT","“Storage 6B was never a storage room.”","Priya says the room was a screening office. People were brought in, checked against a list, then assigned new identities. She left after one visitor was recognised by a staff member.")
    if(evidence and 2 != 0) EvidencePanel("WATCHLIST PRESSURE","The active case number","Priya confirms the list was updated before the investigator opened the Mara Voss file.")
    if(courier=="PROTECTED") EvidencePanel("IVO'S TESTIMONY","Dr. Selene Varga","The name Ivo supplied matches a contractor who signed the exchange's screening invoices.")
    if(priya.isBlank()){
     ChoiceCard("A","Tell Priya you can protect her and June Park.","She agrees to identify the person who approved the screenings."){setPriya("PROTECTED")}
     Spacer(Modifier.height(8.dp)); ChoiceCard("B","Show her the watchlist and demand the approval chain.","She reveals a hidden approval code, but refuses to testify."){setPriya("PRESSED")}
    } else {
     EvidencePanel("PRIYA'S FOLLOW-UP / "+priya,if(priya=="PROTECTED")"A second protected witness" else "A partial disclosure",if(priya=="PROTECTED")"Priya identifies the approval authority as the Office of Civic Continuity. The office has no public director." else "Priya gives you the approval code: VARGA-0. The identity behind the office remains concealed.")
     PrimaryAction("RECONSTRUCT THE WATCHLIST","Compare the physical evidence and both witness accounts",{setStage(3)})
    }
   }
   3 -> {
    Label("CASE RECONSTRUCTION / THE ACTIVE ENTRY",Gold)
    Text("The list was built around you.",color=Paper,fontSize=22.sp)
    EvidencePanel(if(evidence and 1 != 0)"VERIFIED" else "MISSING","Dead employee token","A terminated employee account continued issuing credentials.")
    EvidencePanel(if(evidence and 2 != 0)"VERIFIED" else "MISSING","Six-name watchlist","The active entry is your case number. Five earlier entries were closed.")
    EvidencePanel(if(evidence and 4 != 0)"VERIFIED" else "MISSING","Courier photograph","Ivo's route intersects Mara's disappearance after the official timeline.")
    EvidencePanel("IVO SERRANO / "+if(courier=="PROTECTED")"PROTECTED SOURCE" else "HOSTILE SOURCE","The delivery chain",if(courier=="PROTECTED")"Ivo identifies Dr. Selene Varga and confirms the courier network moved screening files." else "Ivo confirms sealed deliveries but withholds the sender's identity.")
    EvidencePanel("PRIYA NAIR / "+if(priya=="PROTECTED")"COOPERATING WITNESS" else "PARTIAL DISCLOSURE","The approval authority",if(priya=="PROTECTED")"Priya links the screenings to the Office of Civic Continuity." else "Priya reveals the VARGA-0 approval code, but not the office's director.")
    EvidencePanel("PREVIOUS CHOICES / WITNESS STATUS","June Park • Tomas Bell",if(june=="PROTECTED" && tomas=="PROTECTED")"Both annex witnesses remain protected. Their testimony can corroborate the courier route and hidden room." else "At least one earlier witness relationship was damaged. The route is still supported, but the chain of custody is weaker.")
    if(alternate) EvidencePanel("ORIGINAL CASE / CONTRACTOR ROUTE","R-09 extraction confirmed","Your optional Chapter 001 deduction connects the old maintenance route to the exchange's screening network.")
    Spacer(Modifier.height(12.dp)); PrimaryAction("SEAL CHAPTER 004","Record the watchlist reconstruction and preserve the witnesses",close)
   }
   else -> {
    Label("CHAPTER 004 / CASE FILE SEALED",Gold)
    Text("YOUR CASE WAS THE NEXT ENTRY.",color=Paper,fontSize=25.sp,lineHeight=31.sp)
    EvidencePanel("INVESTIGATION RESULT","The Office of Civic Continuity",if(evidence==7)"The token, watchlist and photograph establish that the exchange remained operational. The investigator's case number was active before the investigation began." else "The exchange was a screening site. Missing physical evidence leaves the full courier route unresolved.")
    EvidencePanel("IVO SERRANO / CONSEQUENCE",if(courier=="PROTECTED")"Courier turned protected source" else "Courier's identity chain withheld",if(courier=="PROTECTED")"Ivo names Dr. Selene Varga and may testify about the sealed deliveries." else "Ivo confirms the delivery network but refuses to identify its controller.")
    EvidencePanel("PRIYA NAIR / CONSEQUENCE",if(priya=="PROTECTED")"Witness secured" else "Approval code recovered",if(priya=="PROTECTED")"Priya agrees to testify about the screening office and its hidden approval chain." else "The VARGA-0 code is preserved, but Priya will not appear in the official record.")
    EvidencePanel("NEXT LEAD / CHAPTER 005","THE CIVIC OFFICE","A message arrives from an unknown number: 'Stop looking for the director. You have already spoken to her.' Attached is a photograph of the investigator's first interview room.")
    Label("CHAPTER COMPLETE",Teal)
    PrimaryAction("ENTER THE CIVIC OFFICE","Follow the message • Chapter 005",nextChapter)
   }
  }
 }
}



@Composable
private fun ChapterFiveScreen(stage:Int, evidence:Int, naomi:String, selene:String, courier:String, priya:String,
 setStage:(Int)->Unit, collect:(Int)->Unit, setNaomi:(String)->Unit, setSelene:(String)->Unit, close:()->Unit, home:()->Unit, nextChapter:()->Unit) {
 Page {
  Label("NIGHTLINE ORIGINAL / CASE 005",Gold); Spacer(Modifier.height(7.dp))
  Text("THE CIVIC OFFICE",color=Paper,fontSize=29.sp,letterSpacing=1.3.sp)
  Text("CHAPTER 005 / OFFICE OF CIVIC CONTINUITY",color=Teal,fontSize=9.sp,letterSpacing=1.sp)
  Spacer(Modifier.height(12.dp))
  Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(5.dp)){(0..4).forEach{n->Box(Modifier.weight(1f).height(3.dp).background(if(stage>=n)Gold else Raised,CircleShape))}}
  Spacer(Modifier.height(14.dp))
  when(stage) {
   0 -> {
    Label("09:03 AM / GOVERNMENT QUARTER",Gold)
    Text("The building has no public director.",color=Paper,fontSize=22.sp)
    Text("The Office of Civic Continuity occupies three floors above a public complaints bureau. Its website lists no staff, no director and no telephone number. Yet the lobby receptionist recognises your face before you show your badge. A camera follows you past the security desk.",color=Muted,fontSize=13.sp,lineHeight=20.sp)
    EvidencePanel(if(evidence and 1 != 0)"E-15 / RECOVERED" else "SEARCH / PUBLIC COMPLAINTS DESK","The appointment ledger",if(evidence and 1 != 0)"Your interview with Lena Ortiz was entered here under a different case number. The appointment was booked two days before Mara vanished." else "A paper appointment book has been left open. Your own initials appear beside a meeting you never scheduled.")
    if(evidence and 1 == 0) PrimaryAction("PHOTOGRAPH THE LEDGER","Record the appointment entry",{collect(0)})
    EvidencePanel(if(evidence and 2 != 0)"E-16 / RECOVERED" else "SEARCH / SECURITY CONTROL","The camera retention order",if(evidence and 2 != 0)"The lobby footage was ordered preserved by a director's office, but the order predates the incident by three days." else "A security operator has overwritten the public feed but missed the local retention log.")
    if(evidence and 2 == 0) PrimaryAction("RECOVER RETENTION LOG","Copy the local camera order",{collect(1)})
    EvidencePanel(if(evidence and 4 != 0)"E-17 / RECOVERED" else "SEARCH / SEALED MAILROOM","The returned envelope",if(evidence and 4 != 0)"The envelope contains the original photograph of your desk. Its print code belongs to the Civic Office." else "A sealed envelope addressed to the investigator sits in a locked return tray.")
    if(evidence and 4 == 0) PrimaryAction("OPEN RETURNED ENVELOPE","Recover the print code and sender mark",{collect(2)})
    Spacer(Modifier.height(10.dp)); PrimaryAction("QUESTION THE RECEPTIONIST","Naomi Cross • administrative coordinator",{setStage(1)})
   }
   1 -> {
    Label("WITNESS INTERVIEW / ADMINISTRATION",Gold)
    Text("NAOMI CROSS",color=Paper,fontSize=27.sp,letterSpacing=1.5.sp)
    PortraitCard("NAOMI CROSS","27 / ADMINISTRATIVE COORDINATOR","NC",Color(0xFF4B5964))
    EvidencePanel("OPENING STATEMENT","“I only book the rooms. I don't know what happens inside them.”","Naomi says the Office does not conduct investigations. She claims the appointment ledger is a routine scheduling record. Her hands shake when you mention Lena Ortiz.")
    if(evidence and 1 != 0) EvidencePanel("LEDGER CONTRADICTION","A meeting before the disappearance","The appointment was created before the case existed. Naomi says the entry was copied from a standing instruction.")
    if(naomi.isBlank()){
     ChoiceCard("A","Keep Naomi out of the report and ask who issued the instruction.","She offers to identify the office that sent the booking request."){setNaomi("PROTECTED")}
     Spacer(Modifier.height(8.dp)); ChoiceCard("B","Tell her the ledger makes her an accessory.","She admits she changed the appointment name but refuses to identify the requester."){setNaomi("CONFRONTED")}
    } else {
     EvidencePanel("NAOMI'S FOLLOW-UP / "+naomi,if(naomi=="PROTECTED")"A cooperating staff witness" else "A pressured admission",if(naomi=="PROTECTED")"Naomi says the instruction came from the director's private calendar. The calendar owner was listed as L. Ortiz." else "Naomi admits changing the booking label from 'Director' to 'External Review'. She says the requester used Lena Ortiz's voice authorisation.")
     PrimaryAction("REQUEST THE DIRECTOR'S INTERVIEW","Dr. Selene Varga • identity screening contractor",{setStage(2)})
    }
   }
   2 -> {
    Label("FORMAL INTERVIEW / CIVIC CONTINUITY",Gold)
    Text("DR. SELENE VARGA",color=Paper,fontSize=27.sp,letterSpacing=1.4.sp)
    PortraitCard("DR. SELENE VARGA","44 / IDENTITY SCREENING / CONTRACTOR","SV",Color(0xFF5A4D61))
    EvidencePanel("OPENING STATEMENT","“You are not here because of Mara Voss.”","Varga says she advises the office on identity protection and witness relocation. She denies directing NIGHT WINDOW. She knows the investigator's old interview room, the questions asked there and a detail never entered into the official transcript.")
    if(evidence and 4 != 0) EvidencePanel("PRINT CODE CONTRADICTION","The photograph came from this office","The image of your desk was printed on the Civic Office's secure machine. Varga says the print room is shared by several departments.")
    if(courier=="PROTECTED") EvidencePanel("IVO SERRANO / SOURCE CONFIRMATION","The courier named Varga","Ivo's protected statement places Varga on the sealed delivery route.")
    if(priya=="PROTECTED") EvidencePanel("PRIYA NAIR / OFFICE AUTHORITY","The approval chain","Priya's testimony independently links the screening office to the Office of Civic Continuity.")
    if(selene.isBlank()){
     ChoiceCard("A","Show her the ledger and ask why she booked your interview.","She offers a carefully worded explanation, but confirms she knew your identity before the case opened."){setSelene("DOCUMENTS")}
     Spacer(Modifier.height(8.dp)); ChoiceCard("B","Play the recovered audio and accuse her of directing NIGHT WINDOW.","She refuses to answer and invokes a sealed witness-protection order."){setSelene("AUDIO")}
    } else {
     EvidencePanel("VARGA'S RESPONSE / "+selene,if(selene=="DOCUMENTS")"The paper trail exposed" else "The sealed order invoked",if(selene=="DOCUMENTS")"Varga admits she arranged a preliminary interview, but says the director approved it. She insists the director's name is already in your case file." else "Varga confirms the voice on the recording belongs to a senior official. She says the order was signed by someone you trusted.")
     PrimaryAction("RECONSTRUCT THE OFFICE","Compare the ledger, camera order and witness statements",{setStage(3)})
    }
   }
   3 -> {
    Label("CASE RECONSTRUCTION / AUTHORITY CHAIN",Gold)
    Text("The director was in the room with you.",color=Paper,fontSize=22.sp)
    EvidencePanel(if(evidence and 1 != 0)"VERIFIED" else "MISSING","Appointment ledger","The interview with Lena Ortiz was scheduled before Mara's disappearance, under an alternate case number.")
    EvidencePanel(if(evidence and 2 != 0)"VERIFIED" else "MISSING","Camera retention order","The office preserved footage of the investigator before the investigation officially began.")
    EvidencePanel(if(evidence and 4 != 0)"VERIFIED" else "MISSING","Returned envelope","The photograph of the investigator's desk was printed inside the Civic Office.")
    EvidencePanel("NAOMI CROSS / "+if(naomi=="PROTECTED")"COOPERATING WITNESS" else "PARTIAL ADMISSION","The booking instruction",if(naomi=="PROTECTED")"Naomi traces the appointment to L. Ortiz's private calendar." else "Naomi confirms the booking was relabelled but will not testify to who requested it.")
    EvidencePanel("DR. SELENE VARGA / "+if(selene=="DOCUMENTS")"DOCUMENTED ADMISSION" else "SEALED ORDER","The screening contractor",if(selene=="DOCUMENTS")"Varga admits arranging the preliminary interview and points to the director's authorisation." else "Varga confirms a senior official signed the order, but refuses to identify them.")
    EvidencePanel("CARRY-FORWARD / STORAGE 6B","The courier and clerk",if(courier=="PROTECTED" && priya=="PROTECTED")"Ivo and Priya both remain protected. Their accounts independently support the screening chain." else "The courier or clerk account is incomplete. The office's approval chain remains partly concealed.")
    Spacer(Modifier.height(12.dp)); PrimaryAction("SEAL CHAPTER 005","Preserve the office records and both witness statements",close)
   }
   else -> {
    Label("CHAPTER 005 / CASE FILE SEALED",Gold)
    Text("YOU HAVE ALREADY INTERVIEWED THE DIRECTOR.",color=Paper,fontSize=24.sp,lineHeight=30.sp)
    EvidencePanel("INVESTIGATION RESULT","L. ORTIZ / DIRECTOR'S AUTHORITY",if(evidence==7)"The ledger, retention order and returned envelope prove the office monitored the investigator before Mara vanished. Naomi's account points to L. Ortiz's private calendar; Varga confirms the director approved the preliminary interview." else "The office monitored the investigator before the case opened. Missing records leave the director's authorisation chain incomplete.")
    EvidencePanel("THE REVELATION","Lena Ortiz was not simply a detective","The appointment ledger identifies L. Ortiz as the authority who commissioned the investigator's first interview. Her police role gave NIGHT WINDOW access to every case file—and every witness.")
    EvidencePanel("WITNESS CONSEQUENCES","Naomi Cross • Dr. Selene Varga",if(naomi=="PROTECTED" && selene=="DOCUMENTS")"Both witnesses have supplied a traceable account. Their statements may expose the director's private calendar." else "At least one witness withheld evidence. The office's involvement is established, but the director's chain of command remains contested.")
    EvidencePanel("NEXT LEAD / CHAPTER 006","THE FIRST INTERVIEW","A recovered calendar entry lists one final appointment: Mara Voss, three days before she disappeared. The location is not an office. It is your own home.")
    Label("CHAPTER COMPLETE",Teal); PrimaryAction("CONTINUE TO CHAPTER 006","Follow the appointment to the investigator's home",nextChapter)
    Spacer(Modifier.height(8.dp)); SecondaryAction("RETURN TO NIGHTLINE",home)
   }
  }
 }
}


@Composable
private fun ChapterSixScreen(stage:Int, evidence:Int, daniel:String, maraTrace:String, naomi:String, selene:String, courier:String, priya:String, alternate:Boolean,
 setStage:(Int)->Unit, collect:(Int)->Unit, setDaniel:(String)->Unit, setMaraTrace:(String)->Unit, home:()->Unit, nextChapter:()->Unit) {
 Page {
  Label("NIGHTLINE ORIGINAL / CASE 006",Gold)
  Spacer(Modifier.height(7.dp))
  Text("THE HOUSE THAT REMEMBERED",color=Paper,fontSize=27.sp,letterSpacing=1.1.sp)
  Text("CHAPTER 006 / THE INVESTIGATOR'S HOME",color=Teal,fontSize=9.sp,letterSpacing=1.sp)
  Spacer(Modifier.height(12.dp))
  Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(5.dp)){(0..4).forEach{n->Box(Modifier.weight(1f).height(3.dp).background(if(stage>=n)Gold else Raised,CircleShape))}}
  Spacer(Modifier.height(14.dp))
  when(stage) {
   0 -> {
    Label("11:46 PM / BLACKWATER • RESIDENTIAL DISTRICT",Gold)
    Text("Someone had been inside.",color=Paper,fontSize=23.sp)
    Text("You return alone. The apartment door is locked, the chain is still fastened from the inside, and the hallway camera has been turned toward the wall. Nothing appears missing. But the calendar entry is real: Mara Voss came here three days before she disappeared. You never invited her. You are certain of that.",color=Muted,fontSize=13.sp,lineHeight=20.sp)
    EvidencePanel(if(evidence and 1 != 0)"E-18 / RECOVERED" else "SEARCH / ENTRYWAY","The second set of footprints",if(evidence and 1 != 0)"A partial print sits beneath the inside door handle. It was made after the floor was cleaned, and the tread matches neither your shoes nor the building staff's issue boots." else "Fine grey grit has been pressed into the runner beneath the inside handle. The door was opened from within, then wiped down.")
    if(evidence and 1 == 0) PrimaryAction("LIFT THE DOORWAY TRACE","Photograph the partial print",{collect(0)})
    EvidencePanel(if(evidence and 2 != 0)"E-19 / RECOVERED" else "SEARCH / KITCHEN","The untouched second cup",if(evidence and 2 != 0)"Two cups were set out. One carries your prints; the other has a faint crescent of dark lipstick and a trace of the same industrial solvent found at East Quay." else "A clean cup sits behind the coffee tin. Its rim has been wiped, but a crescent mark remains beneath the handle.")
    if(evidence and 2 == 0) PrimaryAction("TEST THE SECOND CUP","Recover the residue and print",{collect(1)})
    EvidencePanel(if(evidence and 4 != 0)"E-20 / RECOVERED" else "SEARCH / STUDY","The recorder under the desk",if(evidence and 4 != 0)"The device contains a clipped recording: Mara says your name, then asks whether you remember the night the river gates failed." else "A magnetic voice recorder is taped beneath the desk. Its battery is dead, but the memory card is intact.")
    if(evidence and 4 == 0) PrimaryAction("RECOVER THE VOICE NOTE","Copy the damaged recording",{collect(2)})
    EvidencePanel("CARRY-FORWARD / CHAPTER 005","The office knew this address",if(naomi=="PROTECTED" && selene=="DOCUMENTS")"Naomi's protected statement and Varga's documented admission establish that the appointment was authorised through Lena Ortiz's private calendar." else "The appointment trail points to Lena Ortiz, but one or more witnesses withheld details. The address itself is now evidence.")
    PrimaryAction("QUESTION THE BUILDING SUPERINTENDENT","Daniel Rusk • keyholder and neighbour",{setStage(1)})
   }
   1 -> {
    Label("WITNESS INTERVIEW / RESIDENTIAL BLOCK",Gold)
    Text("DANIEL RUSK",color=Paper,fontSize=27.sp,letterSpacing=1.5.sp)
    PortraitCard("DANIEL RUSK","51 / BUILDING SUPERINTENDENT / NIGHT SHIFT","DR",Color(0xFF52605C))
    EvidencePanel("OPENING STATEMENT","“You said you were out that night.”","Daniel claims the corridor camera failed during a routine power test. He says he did not see Mara, but remembers a visitor who asked which apartment belonged to the investigator. He keeps glancing at the key cabinet.")
    if(evidence and 1 != 0) EvidencePanel("PHYSICAL CONTRADICTION","The cleaned door trace","The grit under the handle contains a fragment of the building's old brass key coating. Daniel says those keys were all replaced.")
    if(daniel.isBlank()) {
     ChoiceCard("A","Offer to keep his name out of the report if he opens the key log.","Daniel agrees to show you the paper register, but asks you not to contact the police."){setDaniel("PROTECTED")}
     Spacer(Modifier.height(8.dp))
     ChoiceCard("B","Confront him with the camera and demand the master key.","Daniel admits he lent a duplicate key to a woman, but refuses to name her."){setDaniel("CONFRONTED")}
    } else {
     EvidencePanel("DANIEL'S FOLLOW-UP / "+daniel,if(daniel=="PROTECTED")"A cooperating building witness" else "A pressured admission",if(daniel=="PROTECTED")"The register shows a duplicate key checked out under the maintenance account. Daniel says the borrower signed with the initials L.O." else "Daniel admits a duplicate key left the cabinet, but claims the signature was already on the page when he arrived for shift. He will not identify the borrower.")
     PrimaryAction("EXAMINE MARA'S RECORDING","Reconstruct the visit from the recovered audio",{setStage(2)})
    }
   }
   2 -> {
    Label("AUDIO RECOVERY / 00:17:42",Gold)
    Text("“You don't remember the river.”",color=Paper,fontSize=22.sp,lineHeight=28.sp)
    EvidencePanel(if(evidence and 4 != 0)"AUDIO / RESTORED" else "AUDIO / DAMAGED","Mara's voice note",if(evidence and 4 != 0)"Mara: “If Lena sent me, she already knows what happened at the gates. Ask him about the blue light. Ask him why the report says nobody crossed.” A second voice is cut off before its first word." else "The recording is incomplete. A repeated waveform spike suggests a second speaker was present, but the card needs forensic recovery.")
    if(maraTrace.isBlank()) {
     ChoiceCard("A","Preserve the original and request a forensic reconstruction.","The damaged fragment is retained. The second voice may be recoverable later."){setMaraTrace("PRESERVED")}
     Spacer(Modifier.height(8.dp))
     ChoiceCard("B","Enhance the fragment now, even if the source is altered.","A short phrase becomes audible: “the gates were never closed.” The original waveform is partly overwritten."){setMaraTrace("ENHANCED")}
    } else {
     EvidencePanel("AUDIO DECISION / "+maraTrace,if(maraTrace=="PRESERVED")"Original source protected" else "Phrase recovered, source altered",if(maraTrace=="PRESERVED")"The original is intact. You can prove the clip was not edited, but the second speaker remains unidentified." else "The phrase points to a falsified river-gate report. The audio is less reliable as courtroom evidence.")
     if(evidence and 2 != 0) EvidencePanel("CUP RESIDUE / EAST QUAY MATCH","Industrial solvent trace","The residue on the second cup matches the solvent used to clean the East Quay sublevel. The visitor may have been present at both locations.")
     if(evidence and 1 != 0 && daniel=="PROTECTED") EvidencePanel("KEY LOG / L. ORTIZ","Duplicate key issued","Daniel's protected account and the partial print place an old building key in the visitor's hands.")
     PrimaryAction("RECONSTRUCT THE NIGHT","Compare the apartment evidence with the witness trail",{setStage(3)})
    }
   }
   3 -> {
    Label("CASE RECONSTRUCTION / THE RIVER GATES",Gold)
    Text("Mara came here to reopen a closed night.",color=Paper,fontSize=22.sp,lineHeight=28.sp)
    EvidencePanel(if(evidence and 1 != 0)"VERIFIED" else "INCOMPLETE","Entry trace","The doorway was cleaned after an unlogged visitor entered. "+if(daniel=="PROTECTED")"Daniel's key register ties a duplicate key to L.O." else "The missing key signature remains disputed.")
    EvidencePanel(if(evidence and 2 != 0)"VERIFIED" else "INCOMPLETE","Second cup","A visitor stayed long enough to share a drink. "+if(evidence and 2 != 0)"The residue links the apartment to the East Quay cleanup." else "The residue has not been recovered.")
    EvidencePanel(if(evidence and 4 != 0)"VERIFIED" else "INCOMPLETE","Mara's voice note","The recording names the river gates and a report that claims nobody crossed. "+if(maraTrace=="PRESERVED")"The original waveform remains intact." else if(maraTrace=="ENHANCED")"A phrase was recovered, but the source was altered." else "The audio decision is unresolved.")
    EvidencePanel("PREVIOUS WITNESS CONSEQUENCES","Ivo • Priya • Naomi • Varga",if(courier=="PROTECTED" && priya=="PROTECTED" && naomi=="PROTECTED" && selene=="DOCUMENTS")"Four cooperating sources establish the contractor, office and authorisation chain. Daniel's account now connects that chain to your front door." else "The earlier chain has gaps. The apartment evidence stands independently, but the person who arranged the visit may challenge your reconstruction.")
    EvidencePanel("OPTIONAL DEDUCTION / EAST QUAY","The contractor route",if(alternate && evidence and 2 != 0)"The old solvent trace connects the apartment visit to the East Quay cleanup crew." else "The optional East Quay route is not fully corroborated. The matching residue could establish that the same contractor visited both scenes.")
    Spacer(Modifier.height(12.dp))
    PrimaryAction("SEAL CHAPTER 006","Preserve the apartment evidence and the river-gate lead",{setStage(4)})
   }
   else -> {
    Label("CHAPTER 006 / CASE FILE SEALED",Gold)
    Text("THE NIGHT THE RIVER DISAPPEARED.",color=Paper,fontSize=24.sp,lineHeight=30.sp)
    EvidencePanel("INVESTIGATION RESULT","Mara's appointment",if(evidence==7)"Three physical traces confirm an unlogged visitor entered the apartment, stayed, and left behind a recording. The visit was not a coincidence." else "The apartment was entered by an unlogged visitor. Missing evidence leaves the exact sequence unresolved.")
    EvidencePanel("DANIEL RUSK / CONSEQUENCE",if(daniel=="PROTECTED")"Key log preserved" else "Duplicate key admitted",if(daniel=="PROTECTED")"Daniel's register links a duplicate key to L.O. His statement is preserved as a protected account." else "Daniel admits a duplicate key was used but refuses to identify the borrower.")
    EvidencePanel("MARA'S RECORDING / CONSEQUENCE",if(maraTrace=="PRESERVED")"Original waveform preserved" else if(maraTrace=="ENHANCED")"Phrase recovered / source altered" else "Damaged audio",if(maraTrace=="PRESERVED")"The original recording can be authenticated. The second speaker remains unidentified." else "The phrase “the gates were never closed” points to a suppressed river-gate incident, but the altered source may be challenged.")
    EvidencePanel("NEXT LEAD / CHAPTER 007","THE BLUE LIGHT","The recovered audio references a river-gate incident that does not exist in the official archive. The last line is clearer now: “Ask why the flood siren was silent.”")
    Label("CHAPTER COMPLETE",Teal)
    PrimaryAction("CONTINUE TO CHAPTER 007","Investigate the silent flood siren",nextChapter)
    Spacer(Modifier.height(8.dp)); SecondaryAction("RETURN TO NIGHTLINE",home)
   }
  }
 }
}


@Composable
private fun ChapterSevenScreen(stage:Int, evidence:Int, anika:String, omar:String, daniel:String, maraTrace:String, naomi:String, selene:String, alternate:Boolean,
 setStage:(Int)->Unit, collect:(Int)->Unit, setAnika:(String)->Unit, setOmar:(String)->Unit, home:()->Unit, nextChapter:()->Unit) {
 Page {
  Label("NIGHTLINE ORIGINAL / CASE 007",Gold)
  Spacer(Modifier.height(7.dp))
  Text("THE BLUE LIGHT",color=Paper,fontSize=29.sp,letterSpacing=1.4.sp)
  Text("CHAPTER 007 / BLACKWATER RIVER GATE",color=Teal,fontSize=9.sp,letterSpacing=1.sp)
  Spacer(Modifier.height(12.dp))
  Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(5.dp)){(0..4).forEach{n->Box(Modifier.weight(1f).height(3.dp).background(if(stage>=n)Gold else Raised,CircleShape))}}
  Spacer(Modifier.height(14.dp))
  when(stage) {
   0 -> {
    Label("05:18 AM / FLOOD CONTROL STATION 03",Gold)
    Text("The siren never sounded.",color=Paper,fontSize=23.sp)
    Text("The river gate stands behind a fence of rusted mesh and warning signs. The city archive says the flood system was tested on the night Mara mentioned. The emergency siren log says it never activated. But the audio from your apartment describes a blue warning light—and a report claiming nobody crossed the gate. The river is low now. The concrete still carries a dark waterline above your head.",color=Muted,fontSize=13.sp,lineHeight=20.sp)
    EvidencePanel(if(evidence and 1 != 0)"E-21 / RECOVERED" else "SEARCH / SIREN CABINET","The disconnected relay",if(evidence and 1 != 0)"The siren relay was physically disconnected before the recorded test. The cut is clean and the screw heads show a contractor's calibration mark." else "A maintenance cabinet has been forced open. The siren relay is present, but its signal wire has been cut and carefully capped.")
    if(evidence and 1 == 0) PrimaryAction("DOCUMENT THE RELAY","Photograph the disconnected signal wire",{collect(0)})
    EvidencePanel(if(evidence and 2 != 0)"E-22 / RECOVERED" else "SEARCH / CONTROL ROOM","The amended gate log",if(evidence and 2 != 0)"A handwritten correction removes one crossing from the official record. The correction was entered under a system account assigned to the Civic Office." else "A paper log survives beneath a newer digital printout. The page has been amended in two different inks.")
    if(evidence and 2 == 0) PrimaryAction("COMPARE BOTH LOGS","Recover the original crossing entry",{collect(1)})
    EvidencePanel(if(evidence and 4 != 0)"E-23 / RECOVERED" else "SEARCH / WEST BANK","The blue indicator lens",if(evidence and 4 != 0)"The cracked lens contains a fragment of blue industrial resin matching the residue from the second cup at the investigator's apartment." else "A blue warning lens lies in the mud below the western service ladder. It was removed, not shattered by the flood.")
    if(evidence and 4 == 0) PrimaryAction("RECOVER THE BLUE LENS","Bag the resin fragment",{collect(2)})
    EvidencePanel("CARRY-FORWARD / APARTMENT","The voice note and key log",if(daniel=="PROTECTED" && maraTrace=="PRESERVED")"Daniel's protected key register ties L.O. to the apartment. Mara's original recording is intact and can be compared with the station's archived test audio." else "The apartment visit is established, but the key log or original recording is compromised. The river station may provide independent corroboration.")
    PrimaryAction("INTERVIEW THE FORMER OPERATOR","Anika Sayegh • flood systems engineer",{setStage(1)})
   }
   1 -> {
    Label("TECHNICAL INTERVIEW / FLOOD CONTROL",Gold)
    Text("ANIKA SAYEGH",color=Paper,fontSize=27.sp,letterSpacing=1.5.sp)
    PortraitCard("ANIKA SAYEGH","36 / FORMER FLOOD SYSTEMS ENGINEER","AS",Color(0xFF45636A))
    EvidencePanel("OPENING STATEMENT","“That siren was not broken. It was silenced.”","Anika designed the station's emergency relay. She says the city ordered a routine test, but someone arrived with a private calibration key. She resigned after the test report was rewritten. She refuses to say who gave the order.")
    if(evidence and 1 != 0) EvidencePanel("RELAY SIGNATURE","Contractor calibration mark","Anika recognises the mark as a private service code used by contractors retained by Civic Continuity.")
    if(evidence and 2 != 0) EvidencePanel("LOG DISCREPANCY","A crossing removed from the record","Anika says the handwritten entry is the only surviving record of a person crossing during the blackout.")
    if(anika.isBlank()) {
     ChoiceCard("A","Show her the original report and promise source protection.","Anika agrees to identify the operator who held the calibration key."){setAnika("PROTECTED")}
     Spacer(Modifier.height(8.dp))
     ChoiceCard("B","Accuse her of rewriting the report herself.","She admits she signed the amended test sheet, but says the signature was obtained under threat."){setAnika("CONFRONTED")}
    } else {
     EvidencePanel("ANIKA'S FOLLOW-UP / "+anika,if(anika=="PROTECTED")"Protected technical source" else "Coerced signatory",if(anika=="PROTECTED")"Anika names a night operator called M. Hale. The calibration key was checked out under a Civic Continuity service account." else "Anika confirms her signature is genuine, but says the crossing count was changed after she signed. She will not identify M. Hale.")
     PrimaryAction("FIND THE NIGHT WATCHMAN","Omar Bell • former river rescue diver",{setStage(2)})
    }
   }
   2 -> {
    Label("WITNESS INTERVIEW / WEST BANK",Gold)
    Text("OMAR BELL",color=Paper,fontSize=27.sp,letterSpacing=1.5.sp)
    PortraitCard("OMAR BELL","48 / FORMER RIVER RESCUE DIVER","OB",Color(0xFF62564B))
    EvidencePanel("OPENING STATEMENT","“I pulled someone out. The report says I didn't.”","Omar was on the rescue roster that night. The official report lists no rescue and no crossing. He says he carried a woman from the western bank to the service road, but the face was hidden by a foil blanket. He remembers a blue light moving under the water.")
    if(evidence and 4 != 0) EvidencePanel("BLUE LENS / MATERIAL MATCH","Resin from the warning assembly","The blue lens carries the same industrial resin found on the cup at the investigator's home. Omar says the light was attached to a portable unit, not the fixed gate.")
    if(anika=="PROTECTED") EvidencePanel("ANIKA'S ACCOUNT","M. Hale / service key","Anika's protected statement identifies a night operator who could disable the siren and amend the test log.")
    if(omar.isBlank()) {
     ChoiceCard("A","Show him Mara's voice note and ask him to identify the rescued woman.","Omar says he can identify the blanket and the person who signed the transport sheet."){setOmar("TRUSTED")}
     Spacer(Modifier.height(8.dp))
     ChoiceCard("B","Tell him the rescue never happened and challenge his account.","He admits he removed a page from the rescue ledger to protect someone still alive."){setOmar("PRESSED")}
    } else {
     EvidencePanel("OMAR'S FOLLOW-UP / "+omar,if(omar=="TRUSTED")"Cooperating eyewitness" else "Witness under pressure",if(omar=="TRUSTED")"Omar remembers a silver emergency blanket marked with a hand-drawn crescent. The transport sheet was signed by L. Ortiz." else "Omar admits removing the rescue page. He says the person he carried asked him to erase her name, but he will not say why.")
     PrimaryAction("RECONSTRUCT THE BLACKOUT","Compare the physical evidence and witness accounts",{setStage(3)})
    }
   }
   3 -> {
    Label("CASE RECONSTRUCTION / THE MISSING CROSSING",Gold)
    Text("Someone crossed while the city was looking away.",color=Paper,fontSize=22.sp,lineHeight=28.sp)
    EvidencePanel(if(evidence and 1 != 0)"VERIFIED" else "INCOMPLETE","Disconnected siren relay","The emergency warning was disabled before the test. "+if(evidence and 1 != 0)"The contractor calibration mark links the relay to Civic Continuity." else "The physical relay has not been documented.")
    EvidencePanel(if(evidence and 2 != 0)"VERIFIED" else "INCOMPLETE","Amended gate log","A crossing was removed from the official record. "+if(evidence and 2 != 0)"The amended account belongs to a Civic Continuity service login." else "The original crossing entry remains unverified.")
    EvidencePanel(if(evidence and 4 != 0)"VERIFIED" else "INCOMPLETE","Blue indicator lens","The portable warning light was removed from the west bank. "+if(evidence and 4 != 0)"Its resin matches the apartment residue." else "The material link has not been established.")
    EvidencePanel("ANIKA SAYEGH / "+if(anika=="PROTECTED")"PROTECTED SOURCE" else "COERCED SIGNATORY","The calibration key",if(anika=="PROTECTED")"Anika identifies M. Hale and the private service account." else "Anika confirms the report was altered after her signature.")
    EvidencePanel("OMAR BELL / "+if(omar=="TRUSTED")"COOPERATING EYEWITNESS" else "PARTIAL ADMISSION","The rescue that never happened",if(omar=="TRUSTED")"Omar remembers the silver blanket and says L. Ortiz signed the transport sheet." else "Omar admits removing a rescue page, but the rescued person's identity remains hidden.")
    EvidencePanel("APARTMENT LINK / MARA VOSS","The second cup and voice note",if(evidence and 4 != 0 && alternate)"The resin and contractor route connect the apartment to the river station. The blue light was portable, and someone carried it between locations." else "The apartment and river station may share a contractor, but the physical chain is incomplete.")
    Spacer(Modifier.height(12.dp))
    PrimaryAction("SEAL CHAPTER 007","Preserve the missing crossing and rescue testimony",{setStage(4)})
   }
   else -> {
    Label("CHAPTER 007 / CASE FILE SEALED",Gold)
    Text("THE CITY ERASED A RESCUE.",color=Paper,fontSize=24.sp,lineHeight=30.sp)
    EvidencePanel("INVESTIGATION RESULT","The silent flood siren",if(evidence==7)"The disconnected relay, amended gate log and recovered lens establish a deliberate blackout. A crossing and rescue were removed from the official record." else "The station's records were altered and the siren was disabled. Missing physical evidence leaves the crossing chain partly unresolved.")
    EvidencePanel("ANIKA SAYEGH / CONSEQUENCE",if(anika=="PROTECTED")"Technical source protected" else "Signature challenged",if(anika=="PROTECTED")"Anika identifies M. Hale and the Civic Continuity service account." else "Anika confirms the report was changed after she signed it, but withholds the operator's identity.")
    EvidencePanel("OMAR BELL / CONSEQUENCE",if(omar=="TRUSTED")"Rescue witness secured" else "Missing page admitted",if(omar=="TRUSTED")"Omar remembers a silver blanket and L. Ortiz's signature on the transport sheet." else "Omar admits removing the rescue page. The rescued person's identity remains concealed.")
    EvidencePanel("NEXT LEAD / CHAPTER 008","THE SILVER BLANKET","A transport receipt is recovered from the river station archive. The destination is a private clinic that closed six years ago. The patient name is blacked out—but the emergency contact is listed as the investigator.")
    Label("CHAPTER COMPLETE",Teal)
    PrimaryAction("CONTINUE TO CHAPTER 008","THE SILVER BLANKET / private clinic",nextChapter)
    Spacer(Modifier.height(8.dp))
    SecondaryAction("RETURN TO NIGHTLINE",home)
   }
  }
 }
}


@Composable
private fun ChapterEightScreen(
 stage:Int, evidence:Int, imani:String, patient:String, anika:String, omar:String,
 setStage:(Int)->Unit, collect:(Int)->Unit, setImani:(String)->Unit, setPatient:(String)->Unit, home:()->Unit, nextChapter:()->Unit
) {
 Page {
  Label("NIGHTLINE ORIGINAL / CASE 008",Gold)
  Spacer(Modifier.height(7.dp))
  Text("THE SILVER BLANKET",color=Paper,fontSize=29.sp,letterSpacing=1.2.sp)
  Text("CHAPTER 008 / ST. AGNES PRIVATE CLINIC",color=Teal,fontSize=9.sp,letterSpacing=1.sp)
  Spacer(Modifier.height(12.dp))
  Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(5.dp)) {
   (0..4).forEach { n -> Box(Modifier.weight(1f).height(3.dp).background(if(stage>=n) Gold else Raised,CircleShape)) }
  }
  Spacer(Modifier.height(14.dp))
  when(stage) {
   0 -> {
    Label("06:42 AM / NORTH DISTRICT",Gold)
    Text("The clinic has been closed for six years. Someone kept the lights on.",color=Paper,fontSize=22.sp,lineHeight=27.sp)
    Text("St. Agnes sits behind a wall of wet ivy. The front doors are chained, but a strip of fresh tape seals the side entrance. The river transport receipt names this building as the destination for the rescued patient. The patient field has been blacked out. The emergency contact field has not. It contains your name—and a phone number you have never seen.",color=Muted,fontSize=13.sp,lineHeight=20.sp)
    EvidencePanel(if(evidence and 1 != 0)"E-24 / RECOVERED" else "SEARCH / SIDE ENTRANCE","The silver emergency blanket",if(evidence and 1 != 0)"A thermal blanket with a crescent stitched into its hem. The stitching matches Omar's description. A faded laundry tag reads S.A. / ROOM 09." else "A silver thermal blanket is wedged behind a radiator. A small crescent has been stitched into the hem by hand.")
    if(evidence and 1 == 0) PrimaryAction("RECOVER THE BLANKET","Compare the crescent with Omar's account",{collect(0)})
    EvidencePanel(if(evidence and 2 != 0)"E-25 / RECOVERED" else "SEARCH / RECORDS ROOM","The transport ledger",if(evidence and 2 != 0)"The original receipt lists a patient transfer at 02:13. The destination code was overwritten, but the carbon copy preserves ST AGNES / ROOM 09." else "A carbon copy of the river transport receipt remains in a locked records drawer. The digital destination field was overwritten.")
    if(evidence and 2 == 0) PrimaryAction("LIFT THE CARBON COPY","Recover the original destination",{collect(1)})
    EvidencePanel(if(evidence and 4 != 0)"E-26 / RECOVERED" else "SEARCH / NURSES' STATION","The emergency contact card",if(evidence and 4 != 0)"The contact number is registered to a prepaid handset activated on the night Mara disappeared. The contact signature is yours—but the handwriting is not." else "A contact card has been folded inside a medication chart. Your name is written in the emergency-contact field.")
    if(evidence and 4 == 0) PrimaryAction("PHOTOGRAPH THE CONTACT CARD","Preserve the signature and number",{collect(2)})
    EvidencePanel("CARRY-FORWARD / RIVER GATE","Omar's memory and Anika's access trail",if(omar=="TRUSTED" && anika=="PROTECTED")"Omar's blanket description and Anika's calibration-key account independently point to a planned transfer." else "The river transfer is established, but one witness remains guarded. The clinic records may be the only surviving chain.")
    PrimaryAction("QUESTION THE NIGHT PHYSICIAN","Dr. Imani Vale • former emergency registrar",{setStage(1)})
   }
   1 -> {
    Label("INTERVIEW / TEMPORARY CONSULTING ROOM",Gold)
    Text("DR. IMANI VALE",color=Paper,fontSize=27.sp,letterSpacing=1.3.sp)
    PortraitCard("DR. IMANI VALE","39 / FORMER EMERGENCY REGISTRAR","IV",Color(0xFF6C596E))
    EvidencePanel("OPENING STATEMENT","“I did not admit a patient. I received a transfer.”","Imani says St. Agnes had already been stripped of its licence when the river transfer arrived. She was the only clinician on site. She will not identify the patient without proof that the transport receipt is authentic.")
    if(imani.isBlank()) {
     ChoiceCard("A","Show her the original carbon receipt and ask for the room number.","She confirms the patient was kept in Room 09 under an alias.") { setImani("RECEIPT") }
     Spacer(Modifier.height(8.dp))
     ChoiceCard("B","Tell her the emergency contact signature is forged.","She admits the contact field was filled in after the patient had been moved.") { setImani("SIGNATURE") }
     Spacer(Modifier.height(8.dp))
     ChoiceCard("C","Offer to protect her from the Civic Office.","She reveals a sealed audio cassette was left with the patient.") { setImani("PROTECTED") }
    } else {
     EvidencePanel("IMANI'S ACCOUNT / "+imani,"The transfer at 02:13",when(imani) {
      "RECEIPT" -> "Imani confirms Room 09 and says the patient arrived conscious, carrying no identification. The alias on the chart was S. Aster."
      "SIGNATURE" -> "Imani says the emergency contact was added after the transfer. She remembers a second person waiting outside the clinic, wearing a city contractor badge."
      else -> "Imani identifies the sealed cassette and gives you the key to the old medication safe. She asks that her name be kept out of the report."
     })
     PrimaryAction("ENTER ROOM 09","The patient file is still inside",{setStage(2)})
    }
   }
   2 -> {
    Label("ROOM 09 / PATIENT ARCHIVE",Gold)
    Text("A room prepared for someone who was never meant to wake up.",color=Paper,fontSize=21.sp,lineHeight=26.sp)
    PortraitCard("PATIENT S. ASTER","UNVERIFIED IDENTITY / TRANSFERRED 02:13","09",Color(0xFF53616C))
    EvidencePanel("PATIENT FILE","S. Aster",if(imani=="RECEIPT")"The chart confirms a conscious patient, severe memory loss, and a request to keep the patient's identity from the Civic Office." else if(imani=="PROTECTED")"The chart is incomplete, but the medication safe contains a sealed cassette and a note: 'If they ask, I was never here.'" else "The chart confirms a transfer but several pages have been removed. A contractor badge number appears in the margin.")
    EvidencePanel("AUDIO CASSETTE","A voice recorded after the transfer",if(evidence and 4 != 0)"The cassette label carries the same prepaid number as the emergency contact card." else "A sealed cassette is tucked behind the chart. Its label has been scraped away.")
    if(patient.isBlank()) {
     ChoiceCard("A","Play the cassette before opening the file.","The recording begins with your own voice, dated six years ago.") { setPatient("PLAYED") }
     Spacer(Modifier.height(8.dp))
     ChoiceCard("B","Preserve the cassette as evidence and open the file.","The file reveals a handwritten note: 'Do not let the investigator remember Room 09.'") { setPatient("PRESERVED") }
     Spacer(Modifier.height(8.dp))
     ChoiceCard("C","Call the emergency contact number from the card.","A phone in the locked bedside drawer rings. The caller ID reads NIGHTLINE.") { setPatient("CALLED") }
    } else {
     EvidencePanel("ROOM 09 / CONSEQUENCE",when(patient) {
      "PLAYED" -> "Your voice says: “If I come back here, do not tell me what happened.” The recording ends with a second voice saying Mara's name."
      "PRESERVED" -> "The note suggests your memory was deliberately altered. The cassette remains intact for forensic comparison."
      else -> "The bedside phone rings from inside the locked drawer. The display reads NIGHTLINE. The line disconnects when you touch it."
     },"The patient was not simply hidden. Someone prepared a future version of this investigation—and expected you to arrive.")
     PrimaryAction("RECONSTRUCT THE TRANSFER","Compare the clinic, river and apartment evidence",{setStage(3)})
    }
   }
   3 -> {
    Label("CASE RECONSTRUCTION / THE PATIENT",Gold)
    Text("The emergency contact was never meant to be found.",color=Paper,fontSize=22.sp,lineHeight=27.sp)
    EvidencePanel(if(evidence and 1 != 0)"VERIFIED" else "INCOMPLETE","Silver blanket / crescent stitch",if(evidence and 1 != 0)"Omar's description matches the recovered Room 09 blanket." else "The blanket description remains unverified.")
    EvidencePanel(if(evidence and 2 != 0)"VERIFIED" else "INCOMPLETE","River transport / Room 09",if(evidence and 2 != 0)"The carbon receipt proves the patient was moved from the river gate to St. Agnes." else "The clinic destination is supported by the surviving receipt, but the original copy is missing.")
    EvidencePanel(if(evidence and 4 != 0)"VERIFIED" else "INCOMPLETE","Emergency contact / prepaid line",if(evidence and 4 != 0)"The contact card links the investigator's name to a handset activated on the night of Mara's disappearance." else "The emergency contact field is visible, but the number and signature are not secured.")
    EvidencePanel("DR. IMANI VALE / WITNESS",if(imani=="PROTECTED")"Protected clinician" else "Limited cooperation",if(imani=="PROTECTED")"Imani identifies the sealed cassette and the contractor who waited outside." else "Imani confirms the transfer but withholds the identity of the waiting contractor.")
    EvidencePanel("ROOM 09 / PATIENT RESPONSE",when(patient){"PLAYED"->"Your recorded voice asks not to be told what happened.";"PRESERVED"->"A note warns that the investigator's memory may have been altered.";else->"A hidden bedside phone rings with the caller ID NIGHTLINE."},"The patient's identity remains sealed. The evidence now points back to an event in your own past.")
    Spacer(Modifier.height(12.dp))
    PrimaryAction("SEAL CHAPTER 008","Preserve the transfer and Room 09 evidence",{setStage(4)})
   }
   else -> {
    Label("CHAPTER 008 / CASE FILE SEALED",Gold)
    Text("YOU LEFT YOURSELF A WARNING.",color=Paper,fontSize=24.sp,lineHeight=30.sp)
    EvidencePanel("INVESTIGATION RESULT","The patient in Room 09",if(evidence==7)"The blanket, carbon receipt and contact card establish the transfer chain. The emergency contact was tied to a prepaid phone activated on the night Mara disappeared." else "The clinic received a patient from the river gate, but missing evidence leaves parts of the transfer chain unresolved.")
    EvidencePanel("IMANI VALE / CONSEQUENCE",if(imani=="PROTECTED")"Clinician protected" else "Clinician identified",if(imani=="PROTECTED")"Imani gives you the cassette key and a name for the contractor waiting outside." else "Imani confirms the transfer and Room 09, but refuses to name the contractor.")
    EvidencePanel("PATIENT / CONSEQUENCE",when(patient){"PLAYED"->"A recording of your own voice warns you not to remember Room 09.";"PRESERVED"->"The cassette remains intact. A note suggests your memory was altered.";"CALLED"->"The hidden phone rang with the caller ID NIGHTLINE.";else->"The patient record remains incomplete."},"The patient's identity remains sealed, but the evidence points to a deliberate attempt to erase your memory.")
    EvidencePanel("NEXT LEAD / CHAPTER 009","THE SECOND VOICE","The cassette contains a second voice saying Mara's name. A waveform printout carries a timestamp from the night before her disappearance—and a location: the old Blackwater radio station.")
    Label("CHAPTER COMPLETE",Teal)
    PrimaryAction("CONTINUE TO CHAPTER 009","THE SECOND VOICE / Blackwater radio station",nextChapter)
    Spacer(Modifier.height(8.dp))
    SecondaryAction("RETURN TO NIGHTLINE",home)
   }
  }
 }
}


@Composable
private fun ChapterNineScreen(
 stage:Int, evidence:Int, engineer:String, singer:String, patient:String, imani:String,
 setStage:(Int)->Unit, collect:(Int)->Unit, setEngineer:(String)->Unit, setSinger:(String)->Unit, home:()->Unit, nextChapter:()->Unit
) {
 Page {
  Label("NIGHTLINE ORIGINAL / CASE 009",Gold)
  Spacer(Modifier.height(7.dp))
  Text("THE SECOND VOICE",color=Paper,fontSize=29.sp,letterSpacing=1.2.sp)
  Text("CHAPTER 009 / BLACKWATER RADIO",color=Teal,fontSize=9.sp,letterSpacing=1.sp)
  Spacer(Modifier.height(12.dp))
  Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(5.dp)) {
   (0..5).forEach { n -> Box(Modifier.weight(1f).height(3.dp).background(if(stage>=n) Gold else Raised,CircleShape)) }
  }
  Spacer(Modifier.height(14.dp))
  when(stage) {
   0 -> {
    Label("01:17 AM / OLD BROADCAST HILL",Gold)
    Text("The station has been off-air for eleven years. The transmitter is warm.",color=Paper,fontSize=22.sp,lineHeight=27.sp)
    Text("A rusted chain hangs loose across the entrance. Inside, the corridor smells of wet carpet and hot dust. The cassette waveform from Room 09 points here. A red ON AIR lamp glows above a studio door, though the building has no electricity on its public meter. Somewhere beyond the glass, a microphone clicks on.",color=Muted,fontSize=13.sp,lineHeight=20.sp)
    EvidencePanel(if(evidence and 1 != 0)"E-27 / RECOVERED" else "SEARCH / TRANSMITTER ROOM","The warm relay housing",if(evidence and 1 != 0)"The relay was powered from a concealed battery bank. Its service tag bears the same Civic Continuity contractor code found at the river gate." else "A transmitter relay is warm despite the disconnected mains. A concealed battery bank is still feeding the broadcast line.")
    if(evidence and 1 == 0) PrimaryAction("TRACE THE POWER FEED","Find the hidden transmitter supply",{collect(0)})
    EvidencePanel(if(evidence and 2 != 0)"E-28 / RECOVERED" else "SEARCH / EDITING BOOTH","The two-track master tape",if(evidence and 2 != 0)"The master tape contains two voices recorded separately, then aligned. The second track was added six years after the original recording." else "A two-track master reel sits inside a locked editing deck. The label has been replaced, but the reel hubs show different wear.")
    if(evidence and 2 == 0) PrimaryAction("PRESERVE THE MASTER REEL","Recover the uncompressed source",{collect(1)})
    EvidencePanel(if(evidence and 4 != 0)"E-29 / RECOVERED" else "SEARCH / TRANSMISSION LOG","The overnight transmission sheet",if(evidence and 4 != 0)"A handwritten entry records a live transmission at 02:13. The operator's initials are crossed out and replaced with M.V." else "A paper transmission sheet records an overnight live broadcast. The operator's name has been scraped away.")
    if(evidence and 4 == 0) PrimaryAction("PHOTOGRAPH THE TRANSMISSION LOG","Preserve the original handwriting",{collect(2)})
    EvidencePanel("ROOM 09 CONNECTION","The warning recorded by your voice",if(patient=="PLAYED")"You heard your own voice warning you not to remember Room 09. The second voice said Mara's name." else "The cassette was preserved or the hidden phone was called. Either way, the second voice is now the strongest lead.")
    PrimaryAction("ENTER THE LIVE STUDIO","Someone is waiting behind the glass",{setStage(1)})
   }
   1 -> {
    Label("INTERVIEW / STUDIO CONTROL",Gold)
    Text("JONAH PIKE",color=Paper,fontSize=27.sp,letterSpacing=1.3.sp)
    PortraitCard("JONAH PIKE","41 / FORMER TRANSMISSION ENGINEER","JP",Color(0xFF536D70))
    EvidencePanel("OPENING STATEMENT","“I kept the station alive. I never put anyone on air.”","Jonah says the transmitter has been used for short bursts since the station closed. He claims he maintained it for emergency services. He denies knowing why the Room 09 recording contains a second voice.")
    if(evidence and 1 != 0) EvidencePanel("POWER ROUTE","Concealed battery bank","The contractor code on the relay matches a maintenance account Jonah says he was ordered not to question.")
    if(engineer.isBlank()) {
     ChoiceCard("A","Show him the contractor code and offer witness protection.","Jonah admits he received sealed maintenance orders and identifies the person who delivered them.")
     { setEngineer("PROTECTED") }
     Spacer(Modifier.height(8.dp))
     ChoiceCard("B","Accuse him of running an illegal broadcast.","Jonah admits transmitting a signal, but says the recording was already on the reel when he arrived.")
     { setEngineer("CONFRONTED") }
    } else {
     EvidencePanel("JONAH'S ACCOUNT / "+engineer,"The transmitter's hidden purpose",if(engineer=="PROTECTED")"Jonah names a courier called Sera Quinn. She delivered a sealed instruction packet and asked him to keep one studio channel open at 02:13." else "Jonah admits the signal was transmitted, but refuses to identify the person who supplied the master reel. He says the second voice was added later.")
     PrimaryAction("QUESTION THE ARCHIVE VOLUNTEER","Sera Quinn • former overnight presenter",{setStage(2)})
    }
   }
   2 -> {
    Label("INTERVIEW / ARCHIVE BOOTH",Gold)
    Text("SERA QUINN",color=Paper,fontSize=27.sp,letterSpacing=1.3.sp)
    PortraitCard("SERA QUINN","33 / FORMER OVERNIGHT PRESENTER","SQ",Color(0xFF795B4E))
    EvidencePanel("OPENING STATEMENT","“That voice is not a recording. It is a reply.”","Sera says the station received a call during the original broadcast. The caller knew the investigator's name and asked for Mara. Sera insists the second voice was captured live, not overdubbed.")
    if(evidence and 2 != 0) EvidencePanel("MASTER REEL","Two separately recorded tracks","The reel shows the second voice was recorded on a different date. Sera says the alignment was deliberate: someone wanted the two voices to sound simultaneous.")
    if(singer.isBlank()) {
     ChoiceCard("A","Play the isolated second track and ask her to identify the caller.","Sera recognises a phrase Mara used in private messages, but says the speaker may be imitating her.")
     { setSinger("TRACK") }
     Spacer(Modifier.height(8.dp))
     ChoiceCard("B","Show her the 02:13 transmission sheet and press for the operator.","Sera admits she was the presenter that night and signed the log under a false name.")
     { setSinger("LOG") }
     Spacer(Modifier.height(8.dp))
     ChoiceCard("C","Promise to keep her identity out of the case file.","Sera reveals a hidden call archive and gives you its access phrase.")
     { setSinger("PROTECTED") }
    } else {
     EvidencePanel("SERA'S ACCOUNT / "+singer,"The caller behind the second voice",when(singer) {
      "TRACK" -> "Sera recognises Mara's phrase “leave the porch light on”. She cannot confirm the voice is Mara, but says the caller knew a detail never broadcast."
      "LOG" -> "Sera admits she presented the 02:13 transmission under a false name. She says the live caller asked whether the investigator had remembered yet."
      else -> "Sera gives you the access phrase: BLUE STATIC. The hidden call archive contains a recording indexed under your initials."
     })
     PrimaryAction("OPEN THE HIDDEN CALL ARCHIVE","Recover the call linked to your initials",{setStage(3)})
    }
   }
   3 -> {
    Label("FORENSIC PLAYBACK / CALL ARCHIVE",Gold)
    Text("A call placed before Mara disappeared. A reply recorded six years later.",color=Paper,fontSize=21.sp,lineHeight=26.sp)
    EvidencePanel("ARCHIVE INDEX","INVESTIGATOR / 02:13",if(evidence and 4 != 0)"The transmission sheet confirms the 02:13 slot was active. The archive index uses your initials, not a caller number." else "The archive entry is indexed under your initials. The paper transmission log has not yet been preserved.")
    EvidencePanel("VOICE COMPARISON","Mara / unidentified second voice",if(singer=="TRACK")"The phrase matches a private message from Mara, but voice identity is not conclusive." else if(singer=="PROTECTED")"The hidden archive reveals a second recording indexed under your initials. Sera's access phrase unlocks its metadata." else "Sera admits the caller asked whether you had remembered. The caller's identity remains unverified.")
    EvidencePanel("JONAH PIKE / TRANSMISSION",if(engineer=="PROTECTED")"Protected technical witness" else "Partial admission",if(engineer=="PROTECTED")"Jonah identifies Sera as the courier who delivered the sealed instruction packet." else "Jonah confirms an illegal transmission but withholds the source of the master reel.")
    EvidencePanel("IMANI VALE / ROOM 09",if(imani=="PROTECTED")"Clinician protected" else "Clinician partially cooperative",if(imani=="PROTECTED")"Imani's account supports a planned transfer and a sealed recording." else "Imani confirms the patient transfer but leaves the contractor's identity unresolved.")
    Spacer(Modifier.height(12.dp))
    PrimaryAction("RECONSTRUCT THE TWO VOICES","Compare timing, transmission and witness accounts",{setStage(4)})
   }
   else -> {
    Label("CHAPTER 009 / CASE FILE SEALED",Gold)
    Text("THE CALL WAS WAITING FOR YOU.",color=Paper,fontSize=24.sp,lineHeight=30.sp)
    EvidencePanel("INVESTIGATION RESULT","A voice from two different nights",if(evidence==7)"The relay, master reel and transmission sheet establish a concealed broadcast chain. The second voice was recorded separately and inserted into the original signal." else "The station was powered and used after closure. Missing evidence leaves the full broadcast chain unresolved.")
    EvidencePanel("JONAH PIKE / CONSEQUENCE",if(engineer=="PROTECTED")"Technical witness protected" else "Operator confronted",if(engineer=="PROTECTED")"Jonah identifies Sera Quinn as the courier who kept the studio channel open." else "Jonah admits the illegal signal but does not identify who supplied the reel.")
    EvidencePanel("SERA QUINN / CONSEQUENCE",when(singer){"TRACK"->"Mara's private phrase recognised";"LOG"->"False presenter identity admitted";"PROTECTED"->"Hidden call archive disclosed";else->"Presenter account incomplete"},"The second voice cannot yet be identified. The evidence suggests someone assembled a conversation across six years.")
    EvidencePanel("NEXT LEAD / CHAPTER 010","THE EMPTY FREQUENCY","The call archive contains a final entry: a live response from a number disconnected six years ago. The exchange is registered to Blackwater Central Hospital. The caller left one instruction: ask the night nurse what happened to the other patient.")
    Label("CHAPTER COMPLETE",Teal)
    PrimaryAction("CONTINUE TO CHAPTER 010","THE EMPTY FREQUENCY / Central Hospital",nextChapter)
    Spacer(Modifier.height(8.dp))
    SecondaryAction("RETURN TO NIGHTLINE",home)
   }
  }
 }
}


@Composable
private fun ChapterTenScreen(
 stage:Int, evidence:Int, nurse:String, patientTwo:String, singer:String, patient:String,
 setStage:(Int)->Unit, collect:(Int)->Unit, setNurse:(String)->Unit, setPatientTwo:(String)->Unit, home:()->Unit, nextChapter:()->Unit
) {
 Page {
  Label("NIGHTLINE ORIGINAL / CASE 010",Gold)
  Spacer(Modifier.height(7.dp))
  Text("THE EMPTY FREQUENCY",color=Paper,fontSize=28.sp,letterSpacing=1.1.sp)
  Text("CHAPTER 010 / BLACKWATER CENTRAL HOSPITAL",color=Teal,fontSize=9.sp,letterSpacing=.8.sp)
  Spacer(Modifier.height(12.dp))
  Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(5.dp)) {
   (0..5).forEach { n -> Box(Modifier.weight(1f).height(3.dp).background(if(stage>=n) Gold else Raised,CircleShape)) }
  }
  Spacer(Modifier.height(14.dp))
  when(stage) {
   0 -> {
    Label("03:26 AM / EAST WING",Gold)
    Text("The number was disconnected six years ago. The hospital still answers it.",color=Paper,fontSize=22.sp,lineHeight=27.sp)
    Text("Central Hospital's east wing is closed for renovation. A nurse at the night desk recognises the number from the call archive but says it belongs to a room that no longer exists. The lift opens on a dark corridor. Behind a frosted observation window, a monitor is drawing a pulse for an empty bed.",color=Muted,fontSize=13.sp,lineHeight=20.sp)
    EvidencePanel(if(evidence and 1 != 0)"E-30 / RECOVERED" else "SEARCH / NURSES' DESK","The night register",if(evidence and 1 != 0)"The register lists a second patient admitted under the same alias used at St. Agnes. The discharge signature is dated six years in the future." else "A night register is hidden beneath the desk blotter. One patient entry has been written over, but the pressure marks remain.")
    if(evidence and 1 == 0) PrimaryAction("RECOVER THE REGISTER","Read the pressure marks beneath the altered entry",{collect(0)})
    EvidencePanel(if(evidence and 2 != 0)"E-31 / RECOVERED" else "SEARCH / OBSERVATION ROOM","The monitor trace",if(evidence and 2 != 0)"The monitor was replaying a saved trace. The waveform matches the rhythm embedded beneath the radio station's second voice." else "A bedside monitor is connected to no patient. Its pulse trace repeats in a precise loop.")
    if(evidence and 2 == 0) PrimaryAction("EXPORT THE MONITOR TRACE","Compare the pulse pattern with the broadcast",{collect(1)})
    EvidencePanel(if(evidence and 4 != 0)"E-32 / RECOVERED" else "SEARCH / MEDICATION CABINET","The sealed medication envelope",if(evidence and 4 != 0)"The envelope contains two patient wristband stubs. One carries Mara Voss's date of birth. The other carries the investigator's." else "A sealed medication envelope has been wedged behind the cabinet. Two wristband stubs are visible through its window.")
    if(evidence and 4 == 0) PrimaryAction("OPEN THE EVIDENCE ENVELOPE","Photograph both wristband stubs",{collect(2)})
    EvidencePanel("RADIO ARCHIVE / CALLER","The disconnected number",if(singer=="PROTECTED")"Sera's call archive identifies the extension as Room 17. The hospital directory says Room 17 was demolished." else "The final archive entry lists a hospital extension and a caller who asked about the other patient.")
    PrimaryAction("SPEAK TO THE NIGHT NURSE","Nurse Evelyn Shaw • East Wing supervisor",{setStage(1)})
   }
   1 -> {
    Label("INTERVIEW / EAST WING NURSES' STATION",Gold)
    Text("EVELYN SHAW",color=Paper,fontSize=27.sp,letterSpacing=1.3.sp)
    PortraitCard("EVELYN SHAW","56 / NIGHT SHIFT NURSE","ES",Color(0xFF5A697A))
    EvidencePanel("OPENING STATEMENT","“There was one patient. Then there were two charts.”","Evelyn says she worked the night the old extension called. She remembers a young woman in Room 17 and another patient kept behind a privacy screen. She says the second chart was removed before the morning handover.")
    if(evidence and 1 != 0) EvidencePanel("ALTERED REGISTER","Two admissions / one discharge","The pressure marks show a second patient entry was erased, not overwritten. Evelyn says she was ordered to use the same alias for both charts.")
    if(nurse.isBlank()) {
     ChoiceCard("A","Show her the recovered register and promise the record will protect her.","Evelyn agrees to explain why the second chart was removed.") { setNurse("PROTECTED") }
     Spacer(Modifier.height(8.dp))
     ChoiceCard("B","Accuse her of falsifying the handover record.","Evelyn admits signing the altered register, but says the instruction came from the hospital director.") { setNurse("CONFRONTED") }
    } else {
     EvidencePanel("EVELYN'S ACCOUNT / "+nurse,"The two patients",if(nurse=="PROTECTED")"Evelyn says Mara was brought in first. The second patient arrived later, unconscious, wearing a wristband with your date of birth. She was told never to place the two charts together." else "Evelyn admits signing the false handover. She says the director ordered her to separate the charts and remove Room 17 from the live directory.")
     PrimaryAction("ENTER THE SEALED WARD","The observation room still has power",{setStage(2)})
    }
   }
   2 -> {
    Label("SEALED WARD / ROOM 17",Gold)
    Text("Two beds. One set of footprints. No discharge record.",color=Paper,fontSize=21.sp,lineHeight=26.sp)
    PortraitCard("ROOM 17","PATIENT IDENTITIES WITHHELD","17",Color(0xFF465D68))
    EvidencePanel("PATIENT A / MARA VOSS","Admission record",if(evidence and 4 != 0)"The wristband stub matches Mara's date of birth. The admission time predates her reported disappearance." else "The sealed envelope may contain a wristband stub with Mara's date of birth.")
    EvidencePanel("PATIENT B / UNKNOWN","Second wristband",if(evidence and 4 != 0)"The second stub carries your date of birth. Its patient number is one digit away from Mara's." else "A second patient was admitted under a protected identity. The wristband has not been recovered.")
    EvidencePanel("MONITOR TRACE","A pulse with no patient",if(evidence and 2 != 0)"The repeating trace is a recording, not a live heartbeat. It was looped to make the ward appear occupied." else "The monitor repeats a trace with impossible regularity.")
    if(patientTwo.isBlank()) {
     ChoiceCard("A","Compare the two wristbands before opening the sealed chart.","The patient numbers are consecutive. Both charts were created in the same minute.") { setPatientTwo("COMPARED") }
     Spacer(Modifier.height(8.dp))
     ChoiceCard("B","Follow the monitor cable into the service duct.","The cable ends at a small recorder containing a spoken instruction.") { setPatientTwo("RECORDER") }
     Spacer(Modifier.height(8.dp))
     ChoiceCard("C","Leave the ward untouched and photograph the scene.","A reflection appears in the observation glass: someone is standing behind you.") { setPatientTwo("REFLECTION") }
    } else {
     EvidencePanel("ROOM 17 / CONSEQUENCE",when(patientTwo) {
      "COMPARED" -> "The wristbands are consecutive. The charts were created together, then separated before handover."
      "RECORDER" -> "The recorder says: “If both patients wake, the line must remain empty.” The voice is Evelyn's—but older."
      else -> "The glass reflection shows a figure in a hospital coat. When you turn, the corridor is empty. The photograph contains a timestamp from tomorrow."
     },"The second patient was not an accidental admission. The ward was prepared to keep two identities apart.")
     PrimaryAction("OPEN THE SEALED CHART","A name has been written beneath the adhesive strip",{setStage(3)})
    }
   }
   3 -> {
    Label("CASE RECONSTRUCTION / THE OTHER PATIENT",Gold)
    Text("Mara was not the only person they kept.",color=Paper,fontSize=22.sp,lineHeight=27.sp)
    EvidencePanel(if(evidence and 1 != 0)"VERIFIED" else "INCOMPLETE","Night register",if(evidence and 1 != 0)"Pressure marks establish two admissions under one alias." else "The second admission remains partially obscured.")
    EvidencePanel(if(evidence and 2 != 0)"VERIFIED" else "INCOMPLETE","Monitor trace",if(evidence and 2 != 0)"The empty bed was kept alive by a looped recording." else "The monitor trace has not been preserved.")
    EvidencePanel(if(evidence and 4 != 0)"VERIFIED" else "INCOMPLETE","Two wristband stubs",if(evidence and 4 != 0)"Mara and the investigator were admitted under consecutive patient numbers." else "The second patient's identity remains unverified.")
    EvidencePanel("EVELYN SHAW / WITNESS",if(nurse=="PROTECTED")"Protected witness" else "Handover challenged",if(nurse=="PROTECTED")"Evelyn confirms the second patient carried the investigator's date of birth." else "Evelyn confirms the director ordered the charts separated.")
    EvidencePanel("ROOM 17 / RESPONSE",when(patientTwo){"COMPARED"->"Two consecutive admissions";"RECORDER"->"A future recording in Evelyn's voice";else->"A photograph dated tomorrow"},"The hospital's records connect Mara's disappearance to a second patient whose identity is tied to you.")
    Spacer(Modifier.height(12.dp))
    PrimaryAction("SEAL CHAPTER 010","Preserve the two-patient admission evidence",{setStage(4)})
   }
   else -> {
    Label("CHAPTER 010 / CASE FILE SEALED",Gold)
    Text("THE OTHER PATIENT WAS YOU.",color=Paper,fontSize=24.sp,lineHeight=30.sp)
    EvidencePanel("INVESTIGATION RESULT","Room 17 / dual admission",if(evidence==7)"The register, monitor trace and wristbands establish a concealed two-patient admission. Mara arrived before the reported disappearance. A second patient carried the investigator's date of birth." else "The sealed ward was used to separate two patient records. Missing evidence leaves the second admission chain incomplete.")
    EvidencePanel("EVELYN SHAW / CONSEQUENCE",if(nurse=="PROTECTED")"Nurse protected" else "False handover admitted",if(nurse=="PROTECTED")"Evelyn confirms the second patient arrived unconscious and carried your date of birth." else "Evelyn admits signing the altered handover under the director's instruction.")
    EvidencePanel("ROOM 17 / CONSEQUENCE",when(patientTwo){"COMPARED"->"The patient numbers were consecutive";"RECORDER"->"A recording in Evelyn's voice warns about both patients waking";else->"A photograph carries tomorrow's timestamp"},"The hospital file is sealed, but one fact survives: Mara and the investigator were admitted as two separate patients.")
    EvidencePanel("NEXT LEAD / CHAPTER 011","THE HANDOVER","The director's signature appears on the removed chart. The signature is dated tomorrow—and the receiving clinician is listed as Dr. Imani Vale. Her clinic was closed six years ago. The handover destination is an address that does not exist on any city map.")
    Label("CHAPTER COMPLETE",Teal)
    PrimaryAction("CONTINUE TO CHAPTER 011","THE HANDOVER / Unmapped address",nextChapter)
   }
  }
 }
}


@Composable
private fun ChapterElevenScreen(
 stage:Int, evidence:Int, imani:String, guard:String, lower:String,
 nurse:String, patient:String, setStage:(Int)->Unit, collect:(Int)->Unit,
 setImani:(String)->Unit, setGuard:(String)->Unit, setLower:(String)->Unit, home:()->Unit, nextChapter:()->Unit
) {
 Page {
  Label("NIGHTLINE ORIGINAL / CASE 011",Gold)
  Spacer(Modifier.height(7.dp))
  Text("THE HANDOVER",color=Paper,fontSize=29.sp,letterSpacing=1.2.sp)
  Text("CHAPTER 011 / THE UNMAPPED ADDRESS",color=Teal,fontSize=9.sp,letterSpacing=.8.sp)
  Spacer(Modifier.height(12.dp))
  Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(5.dp)) {
   (0..6).forEach { n -> Box(Modifier.weight(1f).height(3.dp).background(if(stage>=n) Gold else Raised,CircleShape)) }
  }
  Spacer(Modifier.height(14.dp))
  when(stage) {
   0 -> {
    Label("04:08 AM / NORTH SERVICE ROAD",Gold)
    Text("The address is missing from every map. The road is not.",color=Paper,fontSize=23.sp,lineHeight=28.sp)
    Text("The hospital handover sheet gives a destination beyond the old tram depot. Navigation refuses the address, but the investigator's phone recognises the route as a saved location. A row of shuttered workshops ends at a building with no number, no sign and a new security camera.",color=Muted,fontSize=13.sp,lineHeight=20.sp)
    EvidencePanel(if(evidence and 1 != 0)"E-33 / RECOVERED" else "SCENE / ROAD MARKER","The painted delivery code",if(evidence and 1 != 0)"A faded loading code reads N-17. The same code appears on the back of the hospital handover sheet." else "A delivery code has been painted over on the curb. Fresh tyre marks stop exactly where the number should be.")
    if(evidence and 1 == 0) PrimaryAction("SCRAPE THE CURB MARKING","Reveal the old delivery code",{collect(0)})
    EvidencePanel(if(evidence and 2 != 0)"E-34 / RECOVERED" else "SCENE / SECURITY CAMERA","The camera's blind angle",if(evidence and 2 != 0)"The camera records the entrance but not the side door. Someone installed it to create the appearance of complete coverage." else "A new camera points at the front entrance. Its lens cannot see the narrow side passage.")
    if(evidence and 2 == 0) PrimaryAction("MAP THE CAMERA'S FIELD","Find the unobserved entrance",{collect(1)})
    EvidencePanel(if(evidence and 4 != 0)"E-35 / RECOVERED" else "SCENE / DRAIN CHANNEL","The torn transfer seal",if(evidence and 4 != 0)"The seal fragment carries Dr. Imani Vale's clinic stamp and a second signature written over hers." else "A strip of medical transfer tape is caught in the drain. The adhesive is still tacky.")
    if(evidence and 4 == 0) PrimaryAction("LIFT THE TRANSFER SEAL","Preserve the stamp and overwritten signature",{collect(2)})
    PrimaryAction("ENTER THROUGH THE SIDE PASSAGE","Someone left the light on inside",{setStage(1)})
   }
   1 -> {
    Label("INTERIOR / RECEPTION WITHOUT A NAME",Gold)
    Text("A waiting room arranged for people who were never meant to arrive.",color=Paper,fontSize=22.sp,lineHeight=27.sp)
    EvidencePanel("ROOM DETAIL / WAITING AREA","Twelve chairs. Thirteen appointment cards.","Every card is blank except one. It carries the investigator's initials and a time that has not happened yet. The wall clock runs backwards whenever the corridor lights flicker.")
    EvidencePanel("RECEPTION TERMINAL","A patient list with no patient names.","The terminal has been wiped, but its recent-access cache shows three files opened: TRANSFER, CONSENT and RETURN. The last file is still active.")
    EvidencePanel("CARRY-FORWARD / ROOM 17","The two-patient admission",if(patient=="COMPARED")"The consecutive wristband numbers make the blank appointment card look less like a threat and more like a continuation of the same procedure." else if(patient=="RECORDER")"The warning about both patients waking is printed on a label beneath the reception desk." else "The photograph dated tomorrow matches the timestamp on the appointment card. Someone is maintaining the chronology.")
    PrimaryAction("OPEN THE RECORDS ARCHIVE","A printer starts in the room behind reception",{setStage(2)})
   }
   2 -> {
    Label("ARCHIVE / DOCUMENT RECOVERY",Gold)
    Text("The printer has produced a handover form with your name already filled in.",color=Paper,fontSize=22.sp,lineHeight=27.sp)
    EvidencePanel(if(evidence and 8 != 0)"E-36 / RECOVERED" else "ARCHIVE / FORM 1","The original handover sheet",if(evidence and 8 != 0)"The original names Imani as receiving clinician, but the patient field is not Mara. It reads: SUBJECT ZERO." else "The carbon copy beneath the printed form may preserve the original patient name.")
    if(evidence and 8 == 0) PrimaryAction("LIFT THE CARBON COPY","Recover the erased patient field",{collect(3)})
    EvidencePanel(if(evidence and 16 != 0)"E-37 / RECOVERED" else "ARCHIVE / AUDIO LOG","The recorded handover",if(evidence and 16 != 0)"The audio log captures a second person asking whether the investigator remembers the procedure. The reply is Imani's voice: “Not yet.”" else "A small recorder is still connected to the archive terminal. Its file index is dated six years ago.")
    if(evidence and 16 == 0) PrimaryAction("EXPORT THE AUDIO LOG","Preserve the original file metadata",{collect(4)})
    EvidencePanel("ARCHIVE / ACCESS HISTORY","A familiar operator account","The last user logged in as L. ORTIZ. The account was used from this building less than an hour ago.")
    PrimaryAction("QUESTION THE RECEIVING CLINICIAN","Dr. Imani Vale is waiting downstairs",{setStage(3)})
   }
   3 -> {
    Label("INTERVIEW / LOWER RECEPTION",Gold)
    Text("DR. IMANI VALE",color=Paper,fontSize=27.sp,letterSpacing=1.3.sp)
    PortraitCard("DR. IMANI VALE","39 / FORMER EMERGENCY REGISTRAR","IV",Color(0xFF637A79))
    EvidencePanel("OPENING STATEMENT","“I signed a transfer. I did not choose the destination.”","Imani says the clinic was closed after a patient-transfer review. She claims the handover form was prepared by someone above her and that she was told the receiving site was temporary. She refuses to say who was waiting.")
    if(evidence and 8 != 0) EvidencePanel("DOCUMENT CONTRADICTION","SUBJECT ZERO / RECEIVING CLINICIAN","The original carbon copy identifies the patient as Subject Zero, not Mara Voss. Imani says the name was added after the transfer.")
    if(imani.isBlank()) {
     ChoiceCard("A","Show her the carbon copy and offer to protect her medical licence.","Imani admits she saw the investigator at the clinic before Mara disappeared. She says the investigator asked her to keep a second file hidden.") { setImani("PROTECTED") }
     Spacer(Modifier.height(8.dp))
     ChoiceCard("B","Confront her with the overwritten transfer seal.","Imani admits she signed the transfer, but says Lena Ortiz brought the patient and ordered the destination concealed.") { setImani("CONFRONTED") }
     Spacer(Modifier.height(8.dp))
     ChoiceCard("C","Play the recovered audio and ask why she said “not yet”.","Imani recognises the recording and says the voice asking the question belongs to the investigator.") { setImani("AUDIO") }
    } else {
     EvidencePanel("IMANI'S ACCOUNT / "+imani,"The missing consent",when(imani) {
      "PROTECTED" -> "Imani says you arrived at the clinic six years ago and asked her to hide a second file. She kept it because the file contained your signed consent."
      "CONFRONTED" -> "Imani says Lena Ortiz controlled the transfer. She signed the form after being told the patient would be moved to a secure observation site."
      else -> "Imani confirms the question on the recording was yours. You asked whether the procedure had worked. She answered: “Not yet.”"
     })
     PrimaryAction("CHECK THE PERIMETER OFFICE","A night guard has been listening",{setStage(4)})
    }
   }
   4 -> {
    Label("INTERVIEW / PERIMETER OFFICE",Gold)
    Text("MALIK DANE",color=Paper,fontSize=27.sp,letterSpacing=1.3.sp)
    PortraitCard("MALIK DANE","46 / NIGHT SECURITY CONTRACTOR","MD",Color(0xFF6A625B))
    EvidencePanel("OPENING STATEMENT","“I watch the door. I don't ask what comes through it.”","Malik says he was hired to keep the building empty. He has a visitor ledger, but the last page has been torn out. He recognises Lena Ortiz and says she never used the front entrance.")
    if(guard.isBlank()) {
     ChoiceCard("A","Offer to keep Malik's name out of the report.","He reveals a maintenance lift used by authorised visitors and gives you the access sequence.") { setGuard("PROTECTED") }
     Spacer(Modifier.height(8.dp))
     ChoiceCard("B","Tell him the missing ledger page makes him an accomplice.","He admits deleting the visitor entry for a woman who arrived carrying a hospital chart.") { setGuard("CONFRONTED") }
    } else {
     EvidencePanel("MALIK'S ACCOUNT / "+guard,"The route below the building",if(guard=="PROTECTED")"Malik gives you the lift access sequence and says the lift stops at a level not shown on the panel." else "Malik admits deleting a visitor entry. He says the visitor used Lena's credentials and carried a patient chart.")
     PrimaryAction("TAKE THE MAINTENANCE LIFT","The indicator shows a floor below the basement",{setStage(5)})
    }
   }
   5 -> {
    Label("SUBLEVEL / CONSENT ROOM",Gold)
    Text("The room is prepared for a patient who has already left.",color=Paper,fontSize=22.sp,lineHeight=27.sp)
    EvidencePanel(if(evidence and 32 != 0)"E-38 / RECOVERED" else "SUBLEVEL / GLASS CABINET","The sealed consent file",if(evidence and 32 != 0)"The file contains a signed consent form bearing your handwriting. The signature predates Mara's disappearance by six years." else "A sealed file is stored behind wired glass. The label reads SUBJECT ZERO / CONSENT.")
    if(evidence and 32 == 0) PrimaryAction("RECOVER THE CONSENT FILE","Photograph the signature and date",{collect(5)})
    EvidencePanel(if(evidence and 64 != 0)"E-39 / RECOVERED" else "SUBLEVEL / OBSERVATION WINDOW","The empty observation chair",if(evidence and 64 != 0)"The chair is fitted with a biometric sensor. Its last reading matches the pulse trace from Room 17." else "A chair faces a one-way window. A biometric sensor is still warm.")
    if(evidence and 64 == 0) PrimaryAction("EXPORT THE SENSOR HISTORY","Compare the last reading with Room 17",{collect(6)})
    EvidencePanel("CARRY-FORWARD / WITNESS CONSEQUENCE","Evelyn Shaw's statement",if(nurse=="PROTECTED")"Evelyn's protected statement confirms the second patient was unconscious when admitted." else "Evelyn's admission confirms the charts were separated under the director's instruction.")
    if(lower.isBlank()) {
     ChoiceCard("A","Preserve the room exactly as found.","The sensor history and consent form remain admissible, but the terminal locks before you can copy its directory.")
     { setLower("PRESERVED") }
     Spacer(Modifier.height(8.dp))
     ChoiceCard("B","Pull the terminal drive before the security system resets.","You recover a hidden directory, but the biometric record is corrupted.")
     { setLower("DRIVE") }
    } else {
     EvidencePanel("SUBLEVEL DECISION / "+lower,"What survived",if(lower=="PRESERVED")"The physical consent file and biometric history are intact. The hidden directory remains inaccessible." else "The hidden directory reveals a file called RETURN_TO_ORIGIN, but the biometric history is damaged.")
     PrimaryAction("RECONSTRUCT THE HANDOVER","Compare the address, consent and witness accounts",{setStage(6)})
    }
   }
   else -> {
    Label("CASE RECONSTRUCTION / SUBJECT ZERO",Gold)
    Text("You were not transferred to this place. You were brought back.",color=Paper,fontSize=24.sp,lineHeight=29.sp)
    EvidencePanel(if(evidence and 1 != 0)"VERIFIED" else "UNVERIFIED","Unmapped delivery address",if(evidence and 1 != 0)"The curb code links the building to the hospital transfer route." else "The address is absent from the city map; the delivery code remains unverified.")
    EvidencePanel(if(evidence and 8 != 0)"VERIFIED" else "UNVERIFIED","Original handover",if(evidence and 8 != 0)"The carbon copy identifies the receiving file as Subject Zero." else "The patient name on the original form is still unknown.")
    EvidencePanel(if(evidence and 32 != 0)"VERIFIED" else "UNVERIFIED","Consent file",if(evidence and 32 != 0)"Your handwriting appears on a consent form dated six years ago." else "The sealed file has not been recovered.")
    EvidencePanel("IMANI VALE / CONSEQUENCE",if(imani=="PROTECTED")"Clinician protected" else "Clinician challenged",when(imani) {
     "PROTECTED" -> "Imani says you asked her to hide a second file and that it contained your own signed consent."
     "CONFRONTED" -> "Imani names Lena Ortiz as the person who controlled the transfer."
     "AUDIO" -> "Imani confirms you asked whether the procedure had worked. She said: not yet."
     else -> "Imani's account remains incomplete."
    })
    EvidencePanel("MALIK DANE / CONSEQUENCE",if(guard=="PROTECTED")"Security witness protected" else "Visitor deletion admitted",if(guard=="PROTECTED")"Malik disclosed the hidden maintenance lift." else "Malik admits deleting a visitor entry made under Lena Ortiz's credentials.")
    EvidencePanel("LOWER LEVEL / CONSEQUENCE",if(lower=="PRESERVED")"Physical evidence preserved" else "Hidden directory recovered",if(lower=="PRESERVED")"The consent file and biometric history remain intact." else "RETURN_TO_ORIGIN was recovered, but the sensor history was corrupted.")
    EvidencePanel("NEXT LEAD / CHAPTER 012","THE RETURN PROTOCOL","The hidden directory contains a single instruction: “If Subject Zero remembers, return them to the first address.” Beneath it is a photograph of the investigator standing outside the East Quay building—taken tomorrow.")
    Label("CHAPTER COMPLETE",Teal)
    PrimaryAction("CONTINUE TO CHAPTER 012","THE RETURN PROTOCOL / East Quay",nextChapter)
   }
  }
 }
}


@Composable
private fun ChapterTwelveScreen(
 stage:Int, evidence:Int, archive:String, lena:String, protocol:String,
 imani:String, guard:String, lower:String, setStage:(Int)->Unit, collect:(Int)->Unit,
 setArchive:(String)->Unit, setLena:(String)->Unit, setProtocol:(String)->Unit, home:()->Unit
) {
 Page {
  Label("NIGHTLINE ORIGINAL / CASE 012",Gold)
  Spacer(Modifier.height(7.dp))
  Text("THE RETURN PROTOCOL",color=Paper,fontSize=27.sp,letterSpacing=1.sp)
  Text("CHAPTER 012 / EAST QUAY — ORIGINAL SITE",color=Teal,fontSize=9.sp)
  Spacer(Modifier.height(12.dp))
  Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(5.dp)) {
   (0..6).forEach { n -> Box(Modifier.weight(1f).height(3.dp).background(if(stage>=n) Gold else Raised,CircleShape)) }
  }
  Spacer(Modifier.height(14.dp))
  when(stage) {
   0 -> {
    Label("05:12 AM / EAST QUAY",Gold)
    Text("The first address is not where the story began. It is where someone decided it would.",color=Paper,fontSize=22.sp,lineHeight=28.sp)
    Text("The photograph from the hidden directory shows you outside the old East Quay building. The date is tomorrow. A chained service gate, an idling delivery van and an intercom that knows your name are waiting.",color=Muted,fontSize=13.sp,lineHeight=20.sp)
    EvidencePanel(if(evidence and 1 != 0)"E-40 / RECOVERED" else "PERIMETER / SERVICE GATE","The chain was cut from inside",if(evidence and 1 != 0)"The cut faces inward. Its adhesive residue matches the hospital wristband seal." else "One link has been cut recently, but the cut end faces inward.")
    if(evidence and 1 == 0) PrimaryAction("INSPECT THE CUT LINK","Photograph direction and residue",{collect(0)})
    EvidencePanel(if(evidence and 2 != 0)"E-41 / RECOVERED" else "PERIMETER / DELIVERY VAN","The running vehicle",if(evidence and 2 != 0)"The route sheet records a delivery here every six years, signed with your initials." else "The cabin is empty. A route sheet is folded beneath the wiper.")
    if(evidence and 2 == 0) PrimaryAction("RECOVER THE ROUTE SHEET","Preserve driver and route details",{collect(1)})
    EvidencePanel(if(evidence and 4 != 0)"E-42 / RECOVERED" else "PERIMETER / INTERCOM","The voice in the speaker",if(evidence and 4 != 0)"The intercom buffer is labelled SUBJECT ZERO and matches your archived voice sample." else "The intercom repeats a name and a short sequence. The voice sounds familiar.")
    if(evidence and 4 == 0) PrimaryAction("EXPORT THE INTERCOM BUFFER","Compare the voice sample",{collect(2)})
    PrimaryAction("ENTER THE BUILDING","The service corridor light switches on",{setStage(1)})
   }
   1 -> {
    Label("INTERIOR / SERVICE CORRIDOR",Gold)
    Text("Dust everywhere except for one path leading downstairs.",color=Paper,fontSize=22.sp)
    EvidencePanel("WALL OF KEYS","A hook marked with tomorrow's date","The outline is clean, as if a key was removed moments ago.")
    EvidencePanel("MAINTENANCE CONSOLE","A building that never lost power","The utility meter shows continuous consumption for six years. The generator is newer than the closure notice.")
    EvidencePanel("CARRY-FORWARD / SUBJECT ZERO","The consent file",if(lower=="PRESERVED")"The preserved consent file aligns with this building's first recorded power cycle." else "The recovered RETURN_TO_ORIGIN directory checksum matches this console.")
    PrimaryAction("OPEN THE ORIGINAL ARCHIVE","A terminal requests a witness credential",{setStage(2)})
   }
   2 -> {
    Label("ARCHIVE / SUBJECT ZERO RECORD",Gold)
    Text("The file is not a medical record. It is a history of decisions.",color=Paper,fontSize=22.sp)
    EvidencePanel(if(evidence and 8 != 0)"E-43 / RECOVERED" else "ARCHIVE / TIMELINE","The original sequence",if(evidence and 8 != 0)"Six years of staged transfers. Your file begins at the start; Mara's appears near the end." else "A damaged timeline lists transfers, interviews and returns.")
    if(evidence and 8 == 0) PrimaryAction("RESTORE THE TIMELINE","Recover the original event order",{collect(3)})
    EvidencePanel(if(evidence and 16 != 0)"E-44 / RECOVERED" else "ARCHIVE / VOICE FILE","The first instruction",if(evidence and 16 != 0)"Your younger voice says: “If I ask who Mara is, do not let me leave.”" else "A recording predates the Mara Voss case.")
    if(evidence and 16 == 0) PrimaryAction("PLAY THE FIRST INSTRUCTION","Preserve source and date",{collect(4)})
    if(archive.isBlank()) {
     ChoiceCard("A","Restore the timeline first.","You authorised the first transfer, but the motive is missing.") { setArchive("TIMELINE") }
     Spacer(Modifier.height(8.dp))
     ChoiceCard("B","Play the voice file first.","Your younger voice warns that the timeline may have been altered.") { setArchive("VOICE") }
    } else {
     EvidencePanel("ARCHIVE DECISION / "+archive,"The first reliable account",if(archive=="TIMELINE")"The timeline puts you at the centre of the original transfer chain." else "The voice warns that the official chronology was edited.")
     PrimaryAction("OPEN THE OBSERVATION GALLERY","A live monitor shows an occupied room",{setStage(3)})
    }
   }
   3 -> {
    Label("OBSERVATION GALLERY / LIVE FEED",Gold)
    Text("One room is occupied. The camera says it is empty.",color=Paper,fontSize=22.sp)
    EvidencePanel("CAMERA 01 / ROOM 09","The silver blanket","A figure sits beneath the silver thermal blanket from St. Agnes. A crescent scar on the visible hand matches your old case photograph.")
    EvidencePanel("CAMERA 02 / ROOM 17","The empty bed","The monitor waveform changes when you speak. This time, it is not a loop.")
    EvidencePanel("CAMERA 03 / EAST QUAY","A second observer","A figure stands behind the camera operator's chair. The feed cuts when you look directly at it.")
    PrimaryAction("TRACE THE LIVE FEED","The signal leads to the interview room",{setStage(4)})
   }
   4 -> {
    Label("INTERVIEW / OBSERVATION ROOM",Gold)
    Text("LENA ORTIZ",color=Paper,fontSize=27.sp)
    PortraitCard("LENA ORTIZ","FORMER MAJOR CRIMES DETECTIVE","LO",Color(0xFF6B5966))
    EvidencePanel("OPENING STATEMENT","“You asked me to keep you from remembering.”","Lena says you came to her six years ago after a procedure at East Quay. You asked her to build a case around Mara Voss, but never explained why.")
    if(lena.isBlank()) {
     ChoiceCard("A","Show her the first instruction and ask her to verify the voice.","Lena confirms the voice is yours. You asked her to become the external witness.") { setLena("VOICE") }
     Spacer(Modifier.height(8.dp))
     ChoiceCard("B","Confront her with the access history.","Lena admits she returned tonight to stop someone activating the final protocol.") { setLena("ACCESS") }
     Spacer(Modifier.height(8.dp))
     ChoiceCard("C","Ask why Mara was brought into the case.","Mara found Subject Zero and volunteered to help recover the missing years.") { setLena("MARA") }
    } else {
     EvidencePanel("LENA'S ACCOUNT / "+lena,"What she kept from you",when(lena){"VOICE"->"You asked Lena to make the investigation feel real enough that you would follow it.";"ACCESS"->"Lena returned to prevent activation, but does not know who holds final authority.";else->"Mara discovered the original file and chose to help recover the missing years."})
     PrimaryAction("ACCESS THE PROTOCOL CHAMBER","The final sequence awaits authorisation",{setStage(5)})
    }
   }
   5 -> {
    Label("PROTOCOL CHAMBER / MANUAL OVERRIDE",Gold)
    Text("Three controls. One asks what you want to remember.",color=Paper,fontSize=22.sp)
    EvidencePanel(if(evidence and 32 != 0)"E-45 / RECOVERED" else "CONTROL A / CONSENT","Original authorisation",if(evidence and 32 != 0)"Consent was recorded, withdrawn, then recorded again without a second signature." else "The terminal holds an original authorisation and a later withdrawal.")
    if(evidence and 32 == 0) PrimaryAction("EXPORT THE CONSENT LOG","Preserve both entries",{collect(5)})
    EvidencePanel(if(evidence and 64 != 0)"E-46 / RECOVERED" else "CONTROL B / MEMORY","The missing six years",if(evidence and 64 != 0)"Six years are marked WITHHELD, not erased." else "The local index lists six years of memory entries as WITHHELD.")
    if(evidence and 64 == 0) PrimaryAction("RESTORE THE MEMORY INDEX","Recover withheld metadata",{collect(6)})
    EvidencePanel("CONTROL C / RETURN","Subject Zero recognised","The terminal waits for a live response.")
    if(protocol.isBlank()) {
     ChoiceCard("A","Preserve the evidence and refuse activation.","The archive remains available for independent review.") { setProtocol("REFUSE") }
     Spacer(Modifier.height(8.dp))
     ChoiceCard("B","Activate the return protocol.","A sealed memory file opens, but access history begins deleting.") { setProtocol("ACTIVATE") }
     Spacer(Modifier.height(8.dp))
     ChoiceCard("C","Ask Lena to authorise it instead.","Lena reveals a second authorisation token hidden in her badge.") { setProtocol("LENA") }
    } else {
     EvidencePanel("PROTOCOL DECISION / "+protocol,"Immediate consequence",when(protocol){"REFUSE"->"The archive is preserved, but withheld memories remain inaccessible.";"ACTIVATE"->"The sealed file opens while access history erases itself.";else->"Lena's second token exposes another authorisation path."})
     PrimaryAction("BUILD THE FINAL TIMELINE","Compare consent, voice and witness accounts",{setStage(6)})
    }
   }
   else -> {
    Label("FINAL RECONSTRUCTION / THE FIRST CASE",Gold)
    Text("Mara was not the beginning. She was the person who tried to bring you back.",color=Paper,fontSize=23.sp,lineHeight=29.sp)
    EvidencePanel(if(evidence and 8 != 0)"VERIFIED" else "INCOMPLETE","Original timeline",if(evidence and 8 != 0)"The archive records a six-year chain beginning with Subject Zero." else "The original transfer sequence remains incomplete.")
    EvidencePanel(if(evidence and 16 != 0)"VERIFIED" else "INCOMPLETE","First instruction",if(evidence and 16 != 0)"Your younger voice requested a controlled investigation." else "The original instruction has not been preserved.")
    EvidencePanel(if(evidence and 32 != 0)"VERIFIED" else "INCOMPLETE","Consent history",if(evidence and 32 != 0)"Consent was withdrawn and re-entered without a second signature." else "The consent history remains incomplete.")
    EvidencePanel("LENA ORTIZ / CONSEQUENCE",lena.ifBlank{"No statement"},when(lena){"VOICE"->"Lena confirms you asked her to act as an external witness.";"ACCESS"->"Lena admits returning to stop the protocol."; "MARA"->"Mara found Subject Zero and volunteered to help.";else->"Lena's account remains incomplete."})
    EvidencePanel("ARCHIVE / CONSEQUENCE",archive.ifBlank{"No archive choice"},if(archive=="TIMELINE")"You are central to the original transfer chain." else "Your own voice warns the chronology may be false.")
    EvidencePanel("PROTOCOL / CONSEQUENCE",protocol.ifBlank{"No activation decision"},when(protocol){"REFUSE"->"The archive is preserved.";"ACTIVATE"->"A sealed memory file opened, at the cost of access history.";else->"Lena disclosed a second authorisation token."})
    EvidencePanel("NEXT LEAD / CHAPTER 013","THE WITNESS ROOM","The restored index lists one active location, reserved under Mara Voss's name for tonight. Her note reads: “Bring the person who remembers me.”")
    Label("CHAPTER COMPLETE",Teal)
    PrimaryAction("RETURN TO NIGHTLINE","Chapter 012 progress saved on this device",home)
   }
  }
 }
}
