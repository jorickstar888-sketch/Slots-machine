package com.example.slotsgamblingyay

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.slotsgamblingyay.ui.theme.SlotsgamblingYayTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SlotsgamblingYayTheme {
                Greeting()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Greeting() {
    var credits by remember { mutableIntStateOf(100) }
    var freeSpins by remember { mutableIntStateOf(0) }
    var lastWinAmount by remember { mutableIntStateOf(0) }
    var wonFreeSpins by remember { mutableIntStateOf(0) }

    var isSpinning by remember { mutableStateOf(false) }
    var speed by remember { mutableFloatStateOf(100f) }
    var spinJob: Job? by remember { mutableStateOf(null) }
    val coroutine = rememberCoroutineScope()

    var stoppedCount by remember { mutableIntStateOf(0) }

    var index1 by remember { mutableIntStateOf(0) }
    var index2 by remember { mutableIntStateOf(0) }
    var index3 by remember { mutableIntStateOf(0) }

    var showInfo by remember { mutableStateOf(false) }
    var showDisclaimer by remember { mutableStateOf(false) }

    val pictureItems = remember {
        listOf(
            R.drawable.seven to 1,
            R.drawable.banana to 10,
            R.drawable.bar1 to 5,
            R.drawable.bar2 to 5,
            R.drawable.bar3 to 5,
            R.drawable.bell to 8,
            R.drawable.bigwin to 2,
            R.drawable.cherry to 8,
            R.drawable.clover4 to 3,
            R.drawable.couplecoins to 5,
            R.drawable.crown to 4,
            R.drawable.diamond to 3,
            R.drawable.dollarsign to 4,
            R.drawable.freespinbadge to 10,
            R.drawable.grape to 10,
            R.drawable.horseshoe to 5,
            R.drawable.lemon to 10,
            R.drawable.orange to 12,
            R.drawable.watermelon to 8,
            R.drawable.weirdpurplefruit to 9,
        )
    }

    val weightedPool = remember(pictureItems) {
        pictureItems.flatMapIndexed { index, pair -> List(pair.second) { index } }
    }

    val isFinished = !isSpinning && stoppedCount == 3
    val isWin = isFinished && (lastWinAmount > 0 || wonFreeSpins > 0)

    val infiniteTransition = rememberInfiniteTransition(label = "winner")
    val winnerScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "scale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF1A1A1A), Color(0xFF333333))
                )
            )
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Black.copy(alpha = 0.5f),
                        titleContentColor = Color.White
                    ),
                    title = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Slots",
                                style = TextStyle(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 24.sp,
                                    shadow = Shadow(color = Color.Yellow, blurRadius = 8f)
                                )
                            )
                            Column(horizontalAlignment = Alignment.End, modifier = Modifier.padding(end = 8.dp)) {
                                Text("Credits: $credits", fontSize = 14.sp, color = Color(0xFFFFD700))
                                if (freeSpins > 0) {
                                    Text("Free Spins: $freeSpins", fontSize = 14.sp, color = Color(0xFF00FFCC))
                                }
                            }
                        }
                    },
                    actions = {
                        IconButton(onClick = { showDisclaimer = true }) {
                            Icon(Icons.Default.List, contentDescription = "Disclaimer", tint = Color.White)
                        }
                        IconButton(onClick = { showInfo = true }) {
                            Icon(Icons.Default.Info, contentDescription = "Info", tint = Color.White)
                        }
                        IconButton(onClick = {
                            isSpinning = false
                            spinJob?.cancel()
                            stoppedCount = 0
                            credits = 100
                            freeSpins = 0
                            lastWinAmount = 0
                            wonFreeSpins = 0
                        }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Reset", tint = Color.White)
                        }
                    }
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                Card(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth()
                        .border(4.dp, Color(0xFFFFD700), RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Black),
                    elevation = CardDefaults.cardElevation(defaultElevation = 24.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Reel(pictureItems[index1].first)
                        Reel(pictureItems[index2].first)
                        Reel(pictureItems[index3].first)
                    }
                }

                Box(
                    modifier = Modifier
                        .height(150.dp)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    if (isFinished) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            if (isWin) {
                                Text(
                                    text = "WINNER!",
                                    style = TextStyle(
                                        fontSize = 50.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color(0xFFFFD700),
                                        shadow = Shadow(color = Color.Red, blurRadius = 20f)
                                    ),
                                    modifier = Modifier.scale(winnerScale)
                                )
                                if (lastWinAmount > 0) {
                                    Text("+$lastWinAmount CREDITS", color = Color(0xFFFFD700), fontSize = 24.sp, fontWeight = FontWeight.Bold)
                                }
                                if (wonFreeSpins > 0) {
                                    Text("+$wonFreeSpins FREE SPINS", color = Color(0xFF00FFCC), fontSize = 24.sp, fontWeight = FontWeight.Bold)
                                }
                            } else {
                                Text(
                                    "TRY AGAIN",
                                    color = Color.Gray,
                                    fontSize = 30.sp,
                                    fontWeight = FontWeight.Light
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 32.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    if (isSpinning) {
                        Button(
                            onClick = {
                                stoppedCount++
                                if (stoppedCount >= 3) {
                                    isSpinning = false
                                    spinJob?.cancel()
                                    calculateWinnings(
                                        pictureItems[index1].first,
                                        pictureItems[index2].first,
                                        pictureItems[index3].first,
                                        onCreditsWin = { lastWinAmount = it; credits += it },
                                        onFreeSpinsWin = { wonFreeSpins = it; freeSpins += it }
                                    )
                                }
                            },
                            modifier = Modifier
                                .size(120.dp)
                                .border(4.dp, Color.Red, CircleShape),
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B0000))
                        ) {
                            Text("STOP", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        }
                    } else {
                        val canSpin = freeSpins > 0 || credits >= 5
                        Button(
                            onClick = {
                                if (freeSpins > 0) {
                                    freeSpins--
                                } else if (credits >= 5) {
                                    credits -= 5
                                } else return@Button

                                isSpinning = true
                                stoppedCount = 0
                                lastWinAmount = 0
                                wonFreeSpins = 0
                                spinJob = coroutine.launch(Dispatchers.Default) {
                                    while (true) {
                                        delay(speed.toLong())
                                        if (stoppedCount < 1) index1 = weightedPool.random()
                                        if (stoppedCount < 2) index2 = weightedPool.random()
                                        if (stoppedCount < 3) index3 = weightedPool.random()
                                    }
                                }
                            },
                            enabled = canSpin,
                            modifier = Modifier
                                .height(80.dp)
                                .fillMaxWidth(0.7f)
                                .border(2.dp, if (canSpin) Color(0xFFFFD700) else Color.Gray, RoundedCornerShape(40.dp)),
                            shape = RoundedCornerShape(40.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (freeSpins > 0) Color(0xFF006400) else Color(0xFFB8860B),
                                disabledContainerColor = Color.DarkGray
                            )
                        ) {
                            Text(
                                if (freeSpins > 0) "FREE SPIN!" else "SPIN (5 CREDITS)",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp
                            )
                        }
                    }
                }
            }
        }

        if (showInfo) {
            InfoScreen(onClose = { showInfo = false })
        }

        if (showDisclaimer) {
            DisclaimerScreen(onClose = { showDisclaimer = false })
        }
    }
}

@Composable
fun InfoScreen(onClose: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.95f))
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(top = 40.dp)) {
            Text(
                "PAYOUT TABLE",
                style = TextStyle(
                    color = Color(0xFFFFD700),
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    shadow = Shadow(color = Color.Yellow, blurRadius = 8f)
                ),
                modifier = Modifier.padding(bottom = 24.dp)
            )

            PayoutRow("3x SEVEN", "10,000")
            PayoutRow("3x BIG WIN", "5,000")
            PayoutRow("3x DIAMOND", "1,000")
            PayoutRow("3x CROWN", "500")
            PayoutRow("2x SEVEN", "1,000")
            PayoutRow("2x BIG WIN", "500")
            PayoutRow("2x DIAMOND", "100")
            PayoutRow("2x CROWN", "50")
            PayoutRow("3 OF A KIND", "50")
            PayoutRow("2 OF A KIND", "10")
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                "FREE SPINS",
                color = Color(0xFF00FFCC),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            PayoutRow("2x FREE SPIN BADGE", "1 SPIN")
            PayoutRow("3x FREE SPIN BADGE", "3 SPINS")

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = onClose,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD700))
            ) {
                Text("CLOSE", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun DisclaimerScreen(onClose: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.95f))
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(top = 40.dp)) {

            Text(
                "**GAMBLING DISCLAIMER & TERMS OF SERVICE**\n" +
                        "*Last Updated: 04/14/2026*\n" +
                        "\n" +
                        "---\n" +
                        "\n" +
                        "## 1. IMPORTANT NOTICE – FOR ENTERTAINMENT PURPOSES ONLY\n" +
                        "\n" +
                        "This mobile application (“Slots”) is a simulated slot machine experience intended solely for entertainment purposes. The App **does not offer real-money gambling**, and no real-world currency, prizes, or items of monetary value can be won, earned, or redeemed through gameplay.\n" +
                        "\n" +
                        "Use of this App does **not imply future success in real-world gambling**.\n" +
                        "\n" +
                        "---\n" +
                        "\n" +
                        "## 2. ELIGIBILITY\n" +
                        "\n" +
                        "By accessing or using the App, you represent and warrant that:\n" +
                        "\n" +
                        "* You are at least 21 years of age (or the legal age of majority in your jurisdiction, whichever is higher).\n" +
                        "* You are legally permitted to use such applications under the laws of your state or country.\n" +
                        "* You are not located in a jurisdiction where simulated gambling apps are prohibited.\n" +
                        "\n" +
                        "We reserve the right to restrict access at our discretion.\n" +
                        "\n" +
                        "---\n" +
                        "\n" +
                        "## 3. NO REAL MONEY GAMBLING\n" +
                        "\n" +
                        "* The App uses **virtual credits, coins, or tokens** that have **no cash value**.\n" +
                        "* Virtual items **cannot be redeemed, transferred, or exchanged** for real money, goods, or services.\n" +
                        "* Purchases made within the App are for **entertainment content only** and are **non-refundable**, except where required by law.\n" +
                        "\n" +
                        "---\n" +
                        "\n" +
                        "## 4. RESPONSIBLE PLAY\n" +
                        "\n" +
                        "We encourage responsible and mindful use of the App:\n" +
                        "\n" +
                        "* Do not treat gameplay as a source of income or financial strategy.\n" +
                        "* Set personal limits on time and spending.\n" +
                        "* If you feel that your use of gaming apps is becoming problematic, consider seeking assistance from professional support organizations.\n" +
                        "\n" +
                        "---\n" +
                        "\n" +
                        "## 5. USER CONDUCT\n" +
                        "\n" +
                        "You agree not to:\n" +
                        "\n" +
                        "* Use the App for any unlawful purpose.\n" +
                        "* Attempt to hack, exploit, reverse-engineer, or manipulate gameplay mechanics.\n" +
                        "* Use bots, scripts, or automated systems to gain advantage.\n" +
                        "* Engage in abusive, fraudulent, or disruptive behavior.\n" +
                        "\n" +
                        "Violation of these rules may result in suspension or termination of your account.\n" +
                        "\n" +
                        "---\n" +
                        "\n" +
                        "## 6. INTELLECTUAL PROPERTY\n" +
                        "\n" +
                        "All content within the App, including but not limited to graphics, sounds, logos, game mechanics, and software, is the property of the App developer or its licensors and is protected under U.S. and international intellectual property laws.\n" +
                        "\n" +
                        "You may not copy, distribute, or create derivative works without prior written consent.\n" +
                        "\n" +
                        "---\n" +
                        "\n" +
                        "## 7. IN-APP PURCHASES\n" +
                        "\n" +
                        "* The App may offer optional in-app purchases.\n" +
                        "* All purchases are processed through your mobile platform provider (e.g., Apple App Store or Google Play).\n" +
                        "* Prices and availability are subject to change without notice.\n" +
                        "* You are responsible for managing your purchase settings and parental controls.\n" +
                        "\n" +
                        "---\n" +
                        "\n" +
                        "## 8. DISCLAIMER OF WARRANTIES\n" +
                        "\n" +
                        "THE APP IS PROVIDED “AS IS” AND “AS AVAILABLE” WITHOUT WARRANTIES OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO:\n" +
                        "\n" +
                        "* MERCHANTABILITY\n" +
                        "* FITNESS FOR A PARTICULAR PURPOSE\n" +
                        "* NON-INFRINGEMENT\n" +
                        "\n" +
                        "We do not guarantee uninterrupted or error-free operation of the App.\n" +
                        "\n" +
                        "---\n" +
                        "\n" +
                        "## 9. LIMITATION OF LIABILITY\n" +
                        "\n" +
                        "TO THE MAXIMUM EXTENT PERMITTED BY LAW:\n" +
                        "\n" +
                        "* The developer shall not be liable for any indirect, incidental, or consequential damages.\n" +
                        "* Total liability shall not exceed the amount you have spent within the App in the past 12 months (if any).\n" +
                        "\n" +
                        "---\n" +
                        "\n" +
                        "## 10. ACCOUNT TERMINATION\n" +
                        "\n" +
                        "We reserve the right to suspend or terminate your access to the App at any time, with or without notice, for conduct that violates these Terms or is otherwise deemed harmful.\n" +
                        "\n" +
                        "---\n" +
                        "\n" +
                        "## 11. PRIVACY\n" +
                        "\n" +
                        "Your use of the App is also governed by our Privacy Policy, which outlines how we collect, use, and protect your information.\n" +
                        "\n" +
                        "---\n" +
                        "\n" +
                        "## 12. CHANGES TO TERMS\n" +
                        "\n" +
                        "We may update these Terms at any time. Continued use of the App after changes constitutes acceptance of the revised Terms.\n" +
                        "\n" +
                        "---\n" +
                        "\n" +
                        "## 13. GOVERNING LAW\n" +
                        "\n" +
                        "These Terms shall be governed by and construed in accordance with the laws of the **United States and the State of Pennsylvania, without regard to conflict of law principles.\n" +
                        "\n" +
                        "---\n" +
                        "\n" +
                        "## 14. CONTACT INFORMATION\n" +
                        "\n" +
                        "If you have questions about these Terms, please contact:\n" +
                        "\n" +
                        "Amazing Gambling.co\n" +
                        "AGamblingco@gmail.com\n" +
                        "501 E 6th Street 19013 Chester\n" +
                        "\n" +
                        "---\n" +
                        "\n" +
                        "## 15. ACKNOWLEDGMENT\n" +
                        "\n" +
                        "By downloading, accessing, or using the App, you acknowledge that you have read, understood, and agree to be bound by these Terms of Service and Gambling Disclaimer.\n" +
                        "\n" +
                        "---\n" +
                        "\n" +
                        "**Reminder:** This is a social casino-style experience. No real gambling occurs within this App.\n",
                color = Color(0xFF00FFCC),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = onClose,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD700))
            ) {
                Text("By pressing this button you automatically agree to the terms of service, CLOSE", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun PayoutRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp, horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = Color.White, fontSize = 18.sp)
        Text(value, color = Color(0xFFFFD700), fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun Reel(resId: Int) {
    Surface(
        modifier = Modifier
            .size(90.dp)
            .clip(RoundedCornerShape(8.dp)),
        color = Color.White,
        tonalElevation = 8.dp
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = resId),
                contentDescription = null,
                modifier = Modifier.size(70.dp)
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            0.0f to Color.White.copy(alpha = 0.3f),
                            0.5f to Color.Transparent,
                            1.0f to Color.Black.copy(alpha = 0.1f)
                        )
                    )
            )
        }
    }
}

private fun calculateWinnings(
    res1: Int, res2: Int, res3: Int,
    onCreditsWin: (Int) -> Unit,
    onFreeSpinsWin: (Int) -> Unit
) {
    val freeSpinIconCount = listOf(res1, res2, res3).count { it == R.drawable.freespinbadge }
    val wonFreeSpins = when (freeSpinIconCount) {
        2 -> 1
        3 -> 3
        else -> 0
    }
    onFreeSpinsWin(wonFreeSpins)

    val winAmount = if (res1 == res2 && res2 == res3) {
        when (res1) {
            R.drawable.seven -> 10000
            R.drawable.bigwin -> 5000
            R.drawable.crown -> 500
            R.drawable.diamond -> 1000
            R.drawable.freespinbadge -> 35
            R.drawable.orange -> 40
            R.drawable.couplecoins -> 100
            else -> 50
        }
    } else if (res1 == res2 || res2 == res3 || res1 == res3) {
        when {
            res1 == res2 || res1 == res3 -> getPairValue(res1)
            else -> getPairValue(res2)
        }
    } else {
        0
    }
    onCreditsWin(winAmount)
}

private fun getPairValue(res: Int): Int = when (res) {
    R.drawable.seven -> 1000
    R.drawable.bigwin -> 500
    R.drawable.crown -> 50
    R.drawable.diamond -> 100
    R.drawable.horseshoe -> 20
    R.drawable.couplecoins -> 50
    else -> 10
}
