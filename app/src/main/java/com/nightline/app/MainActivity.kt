package com.nightline.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF090D12)
private val Panel = Color(0xFF111923)
private val PanelLight = Color(0xFF182330)
private val Gold = Color(0xFFC6A36A)
private val Muted = Color(0xFF8995A3)
private val Paper = Color(0xFFE9E5DC)
private val Teal = Color(0xFF78A9A5)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(9, 13, 18)
        window.navigationBarColor = android.graphics.Color.rgb(9, 13, 18)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                background = Ink,
                surface = Panel,
                primary = Gold,
                secondary = Teal,
                onBackground = Paper,
                onSurface = Paper
            )) {
                NightlineApp()
            }
        }
    }
}

private enum class Screen { HOME, CASE, PHONE, EVIDENCE }

@Composable
private fun NightlineApp() {
    var screen by remember { mutableStateOf(Screen.HOME) }
    Surface(modifier = Modifier.fillMaxSize(), color = Ink) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.weight(1f)) {
                when (screen) {
                    Screen.HOME -> HomeScreen(
                        onContinue = { screen = Screen.CASE },
                        onPhone = { screen = Screen.PHONE },
                        onEvidence = { screen = Screen.EVIDENCE }
                    )
                    Screen.CASE -> CaseScreen(
                        onPhone = { screen = Screen.PHONE },
                        onEvidence = { screen = Screen.EVIDENCE }
                    )
                    Screen.PHONE -> PhoneScreen()
                    Screen.EVIDENCE -> EvidenceScreen()
                }
            }
            if (screen != Screen.HOME) {
                BottomBar(screen = screen, onSelect = { screen = it })
            }
        }
    }
}

@Composable
private fun HomeScreen(onContinue: () -> Unit, onPhone: () -> Unit, onEvidence: () -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(Color(0xFF17212C), Ink, Ink))
        ).padding(horizontal = 25.dp),
        horizontalAlignment = Alignment.Start
    ) {
        item {
            Spacer(Modifier.height(28.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(8.dp).background(Teal, CircleShape))
                Spacer(Modifier.width(9.dp))
                Label("INDEPENDENT INVESTIGATION NETWORK", Teal)
                Spacer(Modifier.weight(1f))
                Label("CASE FILE 001", Gold)
            }
            Spacer(Modifier.height(74.dp))
            Box(
                modifier = Modifier.size(66.dp).border(1.dp, Gold.copy(alpha = .7f), RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("N", color = Gold, fontSize = 37.sp, fontWeight = FontWeight.Light)
            }
            Spacer(Modifier.height(22.dp))
            Text("NIGHTLINE", color = Paper, fontSize = 39.sp, letterSpacing = 7.sp, fontWeight = FontWeight.Light)
            Spacer(Modifier.height(9.dp))
            Text("EVERY DISAPPEARANCE LEAVES A SHADOW.", color = Gold, fontSize = 10.sp, letterSpacing = 2.1.sp)
            Spacer(Modifier.height(43.dp))
            Label("YOUR FIRST CASE", Gold)
            Spacer(Modifier.height(12.dp))
            Text("THE GIRL WHO\nCALLED AT 2:13", color = Paper, fontSize = 29.sp, lineHeight = 35.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(13.dp))
            Text(
                "Mara Voss vanished without a trace. Three nights later, her phone called someone who should not have been able to answer.",
                color = Muted, fontSize = 14.sp, lineHeight = 22.sp
            )
            Spacer(Modifier.height(25.dp))
            PrimaryAction("OPEN CASE FILE", "Begin the investigation", onContinue)
            Spacer(Modifier.height(12.dp))
            SecondaryAction("REVIEW PHONE RECORDS", onPhone)
            Spacer(Modifier.height(12.dp))
            SecondaryAction("EVIDENCE ARCHIVE", onEvidence)
            Spacer(Modifier.height(36.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Label("BLACKWATER CITY", Muted)
                Label("BUILD 0.1.0  •  PRE-RELEASE", Muted)
            }
            Spacer(Modifier.height(22.dp))
        }
    }
}

@Composable
private fun CaseScreen(onPhone: () -> Unit, onEvidence: () -> Unit) {
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 22.dp)) {
        item {
            Spacer(Modifier.height(27.dp))
            Label("ACTIVE INVESTIGATION  /  001", Gold)
            Spacer(Modifier.height(15.dp))
            Text("The Girl Who\nCalled at 2:13", color = Paper, fontSize = 31.sp, lineHeight = 37.sp)
            Spacer(Modifier.height(8.dp))
            Text("MISSING PERSON • MARA VOSS • DAY 03", color = Muted, fontSize = 10.sp, letterSpacing = 1.3.sp)
            Spacer(Modifier.height(25.dp))
            Box(Modifier.fillMaxWidth().height(178.dp).background(
                Brush.linearGradient(listOf(Color(0xFF293746), Color(0xFF101720), Color(0xFF26313B))),
                RoundedCornerShape(16.dp)
            ), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("02 : 13", color = Gold, fontSize = 38.sp, letterSpacing = 4.sp, fontWeight = FontWeight.Light)
                    Spacer(Modifier.height(6.dp))
                    Label("UNKNOWN CALLER  •  INCOMING", Paper)
                }
            }
            Spacer(Modifier.height(25.dp))
            Label("CASE BRIEF", Gold)
            Spacer(Modifier.height(10.dp))
            Text("Mara Voss, 22, was last seen leaving the East Quay library. Her apartment was found locked from the inside. No forced entry. No confirmed sightings since.", color = Paper, fontSize = 14.sp, lineHeight = 22.sp)
            Spacer(Modifier.height(24.dp))
            Label("LEADS TO PURSUE", Gold)
            Spacer(Modifier.height(12.dp))
            LeadRow("01", "Mara's phone", "A recovered message thread", onPhone)
            LeadRow("02", "Unidentified photograph", "A room with no visible windows", onEvidence)
            LeadRow("03", "The last known sighting", "East Quay library • 21:46", onEvidence)
            Spacer(Modifier.height(22.dp))
            PrimaryAction("CONTINUE INVESTIGATION", "Examine the available leads", onPhone)
            Spacer(Modifier.height(25.dp))
        }
    }
}

@Composable
private fun PhoneScreen() {
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 22.dp)) {
        item {
            Spacer(Modifier.height(27.dp))
            Label("DEVICE EXTRACTION  /  MV-01", Gold)
            Spacer(Modifier.height(12.dp))
            Text("Mara's phone", color = Paper, fontSize = 30.sp)
            Text("LAST SYNC: 3 DAYS AGO • 23:08", color = Muted, fontSize = 10.sp, letterSpacing = 1.sp)
            Spacer(Modifier.height(24.dp))
            Text("MESSAGES  ·  UNKNOWN NUMBER", color = Teal, fontSize = 10.sp, letterSpacing = 1.3.sp)
            Spacer(Modifier.height(17.dp))
            MessageBubble("You said you deleted it. Tell me you deleted it.", "22:41", false)
            MessageBubble("I did. I swear. Please stop calling me.", "22:44", true)
            MessageBubble("Then why is it still happening?", "22:46", false)
            MessageBubble("I can hear them in the hallway.", "22:48", true)
            Spacer(Modifier.height(24.dp))
            Box(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(12.dp)).padding(16.dp)) {
                Column {
                    Label("RECOVERED — 02:13", Gold)
                    Spacer(Modifier.height(8.dp))
                    Text("You were never supposed to find me.", color = Paper, fontSize = 16.sp, lineHeight = 23.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("ATTACHMENT: image_0213.jpg  •  DAMAGED FILE", color = Muted, fontSize = 10.sp)
                }
            }
            Spacer(Modifier.height(20.dp))
            Text("Some messages have been permanently deleted. Recovery tools are not yet available in this preview.", color = Muted, fontSize = 12.sp, lineHeight = 19.sp)
            Spacer(Modifier.height(28.dp))
        }
    }
}

@Composable
private fun EvidenceScreen() {
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 22.dp)) {
        item {
            Spacer(Modifier.height(27.dp))
            Label("FORENSIC ARCHIVE  /  CASE 001", Gold)
            Spacer(Modifier.height(12.dp))
            Text("Evidence board", color = Paper, fontSize = 30.sp)
            Text("2 VERIFIED LEADS  •  1 UNRESOLVED", color = Muted, fontSize = 10.sp, letterSpacing = 1.sp)
            Spacer(Modifier.height(24.dp))
            EvidenceCard("E-001", "The 02:13 message", "Recovered from Mara's device. Sent after her reported disappearance.", "DIGITAL • VERIFIED")
            EvidenceCard("E-002", "Unknown room photograph", "A narrow room. Painted concrete. One chair. No windows visible. Metadata stripped.", "IMAGE • UNRESOLVED")
            EvidenceCard("E-003", "East Quay library", "Last confirmed location. Security footage has not yet been obtained.", "LOCATION • PENDING")
            Spacer(Modifier.height(20.dp))
            Text("DEDUCTION SYSTEM", color = Gold, fontSize = 10.sp, letterSpacing = 1.4.sp)
            Spacer(Modifier.height(8.dp))
            Text("Evidence connections and contradiction challenges will unlock as the investigation progresses. Every conclusion must be supported by something you found.", color = Muted, fontSize = 13.sp, lineHeight = 21.sp)
            Spacer(Modifier.height(28.dp))
        }
    }
}

@Composable
private fun BottomBar(screen: Screen, onSelect: (Screen) -> Unit) {
    Row(
        Modifier.fillMaxWidth().background(Color(0xFF0D131B)).padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        NavItem("CASE", Screen.CASE, screen, onSelect)
        NavItem("PHONE", Screen.PHONE, screen, onSelect)
        NavItem("EVIDENCE", Screen.EVIDENCE, screen, onSelect)
    }
}

@Composable
private fun NavItem(label: String, target: Screen, current: Screen, onSelect: (Screen) -> Unit) {
    Column(
        Modifier.clickable { onSelect(target) }.padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, color = if (current == target) Gold else Muted, fontSize = 10.sp, letterSpacing = 1.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(5.dp))
        Box(Modifier.width(20.dp).height(2.dp).background(if (current == target) Gold else Color.Transparent))
    }
}

@Composable
private fun PrimaryAction(title: String, subtitle: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().background(Gold, RoundedCornerShape(10.dp)).clickable { onClick() }.padding(17.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = Ink, fontSize = 11.sp, letterSpacing = 1.2.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(subtitle, color = Color(0xFF393027), fontSize = 11.sp)
        }
        Text("→", color = Ink, fontSize = 23.sp)
    }
}

@Composable
private fun SecondaryAction(title: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().border(1.dp, Color(0xFF34414D), RoundedCornerShape(10.dp))
            .clickable { onClick() }.padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, color = Paper, fontSize = 11.sp, letterSpacing = 1.1.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.weight(1f))
        Text("↗", color = Gold, fontSize = 18.sp)
    }
}

@Composable
private fun LeadRow(number: String, title: String, detail: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable { onClick() }.padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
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
    Column(
        Modifier.fillMaxWidth().padding(bottom = 10.dp),
        horizontalAlignment = if (outgoing) Alignment.End else Alignment.Start
    ) {
        Box(
            Modifier.fillMaxWidth(.88f)
                .background(if (outgoing) Color(0xFF263B3D) else PanelLight, RoundedCornerShape(13.dp))
                .padding(14.dp)
        ) {
            Column {
                Text(message, color = Paper, fontSize = 14.sp, lineHeight = 21.sp)
                Spacer(Modifier.height(6.dp))
                Text(time, color = Muted, fontSize = 9.sp, modifier = Modifier.align(Alignment.End))
            }
        }
    }
}

@Composable
private fun EvidenceCard(id: String, title: String, detail: String, status: String) {
    Column(
        Modifier.fillMaxWidth().padding(bottom = 12.dp)
            .background(Panel, RoundedCornerShape(12.dp)).padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Label(id, Gold)
            Spacer(Modifier.weight(1f))
            Label(status, Teal)
        }
        Spacer(Modifier.height(10.dp))
        Text(title, color = Paper, fontSize = 16.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(6.dp))
        Text(detail, color = Muted, fontSize = 12.sp, lineHeight = 19.sp)
    }
}

@Composable
private fun Label(value: String, color: Color) {
    Text(value, color = color, fontSize = 9.sp, letterSpacing = 1.15.sp, fontWeight = FontWeight.SemiBold)
}
