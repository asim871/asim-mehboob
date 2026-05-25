package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.ClerkUser
import com.example.data.ClerkAuthManager
import com.example.data.KbcQuestion
import com.example.data.QuestionBank
import com.example.ui.*
import com.example.ui.components.*
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainAppScreen()
            }
        }
    }
}

@Composable
fun MainAppScreen(viewModel: KbcViewModel = viewModel()) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val context = LocalContext.current

    Box(modifier = Modifier.fillMaxSize()) {
        // Space cosmic stars bg is displayed across all interactive game screens
        SpaceStarsBackground()

        AnimatedContent(
            targetState = currentScreen,
            transitionSpec = {
                fadeIn() togetherWith fadeOut()
            },
            label = "ScreenTransition"
        ) { screen ->
            when (screen) {
                Screen.Splash -> KbcSplashScreen(
                    viewModel = viewModel,
                    onStartClick = {
                        viewModel.setScreen(Screen.Dashboard)
                    }
                )
                Screen.Dashboard -> {
                    androidx.activity.compose.BackHandler {
                        viewModel.setScreen(Screen.Splash)
                    }
                    KbcDashboardScreen(viewModel = viewModel)
                }
                Screen.Game -> {
                    val finishedReason by viewModel.gameFinishedReason.collectAsState()
                    androidx.activity.compose.BackHandler {
                        if (finishedReason != null) {
                            viewModel.setScreen(Screen.Dashboard)
                        } else {
                            viewModel.quitGameAndTakeCash()
                        }
                    }
                    KbcGamePlayScreen(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun KbcSplashScreen(
    viewModel: KbcViewModel,
    onStartClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val user by viewModel.clerkUser.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Welcoming tagline / logo
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(top = 16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = "KBC Star",
                tint = PrimaryGold.copy(alpha = 0.7f),
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "سنسنی خیز اورمعلوماتی ذہنی آزمائش",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.widthIn(max = 500.dp)
        ) {
            // Elegant large glowing golden Urdu display logo
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.padding(bottom = 20.dp)
            ) {
                // Background glow circle
                Box(
                    modifier = Modifier
                        .size(140.dp)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(PrimaryGold.copy(alpha = 0.25f), Color.Transparent)
                            )
                        )
                )

                Image(
                    painter = painterResource(id = R.drawable.kbc_logo_1779731788110),
                    contentDescription = "Logo Star",
                    modifier = Modifier
                        .size(135.dp)
                        .clip(CircleShape)
                )
            }

            Text(
                text = "کون بنے گا",
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.Normal,
                textAlign = TextAlign.Center
            )

            Text(
                text = "کروڑپتی",
                color = PrimaryGold,
                fontSize = 54.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.offset(y = (-10).dp)
            )

            Text(
                text = "AI-Driven Urdu Trivia Challenge",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 13.sp,
                fontWeight = FontWeight.Light,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        // Rules preview card / Play status button
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.widthIn(max = 500.dp)
        ) {
            val localUser = user
            if (localUser != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = NavyAccent.copy(alpha = 0.6f)),
                    border = BorderStroke(1.dp, PrimaryGold.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "خوش آمدید، ${localUser.fullName}",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = localUser.email,
                                color = Color.White.copy(alpha = 0.6f),
                                fontSize = 11.sp
                            )
                        }

                        Box(
                            modifier = Modifier
                                .border(BorderStroke(1.dp, SuccessGreen), RoundedCornerShape(8.dp))
                                .background(SuccessGreen.copy(alpha = 0.15f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text("مہمان کھلاڑی ایکٹو", color = SuccessGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Button(
                onClick = onStartClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("splash_start_button"),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGold),
                shape = RoundedCornerShape(16.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
            ) {
                Text(
                    text = "کھیل کے میدان میں داخل ہوں",
                    color = NavyBg,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "حقیقی اصول • 4 جاندار لائف لائنز • سنسنی خیز ذہنی آزمائش",
                color = Color.White.copy(alpha = 0.5f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun KbcDashboardScreen(
    viewModel: KbcViewModel,
    modifier: Modifier = Modifier
) {
    val user by viewModel.clerkUser.collectAsState()
    val context = LocalContext.current

    val localUser = user
    if (localUser == null) {
        LaunchedEffect(Unit) {
            viewModel.setScreen(Screen.Splash)
        }
        return
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Clerk Profile Header Section
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.widthIn(max = 500.dp)
            ) {
                // Floating Clerk branding badge
                Box(
                    modifier = Modifier
                        .border(BorderStroke(1.dp, ClerkBlue), RoundedCornerShape(12.dp))
                        .background(ClerkBlue.copy(alpha = 0.12f))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(6.dp).background(Color(0xFF00E676), CircleShape))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "SECURE CLERK ACCOUNT SESSION",
                            color = Color.White,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Avatar and User details
                Box(
                    modifier = Modifier
                        .size(86.dp)
                        .border(BorderStroke(2.5.dp, PrimaryGold), CircleShape)
                        .padding(4.dp)
                        .background(NavyAccent, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AccountCircle,
                        contentDescription = "Avatar Placeholder",
                        tint = PrimaryGold,
                        modifier = Modifier.size(64.dp)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = localUser.fullName,
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                Text(
                    text = localUser.email,
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal
                )
            }

            // High-stakes game statistics card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 500.dp)
                    .padding(vertical = 20.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = NavyBg.copy(alpha = 0.9f)),
                border = BorderStroke(1.5.dp, PrimaryGold.copy(alpha = 0.3f))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "کیرئیر کی کارکردگی (Career Highlights)",
                        color = PrimaryGold,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        StatItem(
                            label = "کل انعامی رقم",
                            value = "Rs. " + String.format(java.util.Locale.US, "%,d", localUser.totalWinnings),
                            icon = Icons.Default.Star,
                            iconColor = PrimaryGold
                        )
                        VerticalDivider(
                            modifier = Modifier.height(45.dp),
                            thickness = 1.dp,
                            color = Color.White.copy(alpha = 0.15f)
                        )
                        StatItem(
                            label = "کھیلے گئے میچ",
                            value = localUser.gamesPlayed.toString(),
                            icon = Icons.Default.PlayArrow,
                            iconColor = Color.Cyan
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        StatItem(
                            label = "بلند ترین لیول",
                            value = "سوال " + localUser.highestLevelReached.toString(),
                            icon = Icons.Default.Done,
                            iconColor = PrimaryGold
                        )
                        VerticalDivider(
                            modifier = Modifier.height(45.dp),
                            thickness = 1.dp,
                            color = Color.White.copy(alpha = 0.15f)
                        )
                        StatItem(
                            label = "مسلسل کھیل (Streak)",
                            value = "${localUser.dailyStreak} دن",
                            icon = Icons.Default.Favorite,
                            iconColor = Color(0xFFFF5722)
                        )
                    }
                }
            }

            // Action Buttons
            Column(
                modifier = Modifier.widthIn(max = 500.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Button(
                    onClick = { viewModel.startNewGame() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("start_game_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGold),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = "Play", tint = NavyBg)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("کھیل شروع کریں (Play KBC)", color = NavyBg, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedButton(
                    onClick = {
                        ClerkAuthManager.signOut(context)
                        ClerkAuthManager.initialize(context)
                        viewModel.setScreen(Screen.Splash)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("reset_stats_button"),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "Reset Stats", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("پلیئر ریسیٹ کریں (Reset Stats)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun StatItem(
    label: String,
    value: String,
    icon: ImageVector,
    iconColor: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = label, tint = iconColor, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(label, color = Color.White.copy(alpha = 0.5f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(value, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
fun KbcGamePlayScreen(
    viewModel: KbcViewModel,
    modifier: Modifier = Modifier
) {
    val questionState by viewModel.questionState.collectAsState()
    val level by viewModel.currentLevel.collectAsState()
    
    val fiftyFiftyUsed by viewModel.lifelineFiftyFiftyUsed.collectAsState()
    val disabledOptions by viewModel.disabledOptions.collectAsState()
    val flipUsed by viewModel.lifelineFlipUsed.collectAsState()
    val audienceUsed by viewModel.lifelineAudienceUsed.collectAsState()
    val audiencePollResult by viewModel.audiencePollResult.collectAsState()
    val phoneUsed by viewModel.lifelinePhoneUsed.collectAsState()
    val phoneFriendMessage by viewModel.phoneFriendMessage.collectAsState()

    val timerRemaining by viewModel.timerRemaining.collectAsState()
    val timerActive by viewModel.timerActive.collectAsState()

    val selectedAnswer by viewModel.selectedAnswer.collectAsState()
    val isAnswerChecked by viewModel.isAnswerChecked.collectAsState()
    val wonAmount by viewModel.wonAmount.collectAsState()

    val finishedReason by viewModel.gameFinishedReason.collectAsState()
    
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Main play scroll list to accommodate large content safe scrollability
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Topic Prize and Back to dashboard bar
                val currentPrize = QuestionBank.levelPrizes.getOrNull(level - 1) ?: "Rs. 1,000"
                KbcTopHeader(
                    level = level,
                    prize = currentPrize,
                    onQuitClick = { viewModel.quitGameAndTakeCash() }
                )

                // Row of lifelines
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LifelineButton(
                        icon = Icons.Default.Refresh,
                        label = "سوال بدلیں",
                        isUsed = flipUsed,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.useFlipQuestion()
                        }
                    )
                    LifelineButton(
                        icon = Icons.Default.Delete,
                        label = "50-50",
                        isUsed = fiftyFiftyUsed,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.useFiftyFifty()
                        }
                    )
                    LifelineButton(
                        icon = Icons.Default.Person,
                        label = "عوام رائے",
                        isUsed = audienceUsed,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.useAskAudience()
                        }
                    )
                    LifelineButton(
                        icon = Icons.Default.Phone,
                        label = "فون دوست",
                        isUsed = phoneUsed,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.usePhoneAFriend()
                        }
                    )
                }

                // Interactive Clock
                Spacer(modifier = Modifier.height(4.dp))
                HighStakesTimer(
                    secondsRemaining = timerRemaining,
                    initialDuration = QuestionBank.getTimerForLevel(level),
                    isActive = timerActive
                )

                // Central Active Question Box
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    when (val state = questionState) {
                        is QuestionState.Loading -> {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(color = PrimaryGold)
                                Spacer(modifier = Modifier.height(10.dp))
                                Text("نئی آزمائش تیار ہو رہی ہے...", color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        is QuestionState.Error -> {
                            Text(state.message, color = DangerRed, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                        is QuestionState.Success -> {
                            val question = state.question
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .verticalScroll(rememberScrollState()),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                // Zone checkpoints indicators
                                Row(
                                    modifier = Modifier.padding(bottom = 6.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (level >= 5) {
                                        Badge(containerColor = SuccessGreen, modifier = Modifier.padding(horizontal = 4.dp)) {
                                            Text("پہلا پڑاؤ محفوظ", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    if (level >= 10) {
                                        Badge(containerColor = SuccessGreen, modifier = Modifier.padding(horizontal = 4.dp)) {
                                            Text("دوسرا پڑاؤ محفوظ", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }

                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = NavyBg.copy(alpha = 0.8f)),
                                    shape = RoundedCornerShape(18.dp),
                                    border = BorderStroke(1.5.dp, PrimaryGold.copy(alpha = 0.4f))
                                ) {
                                    Text(
                                        text = question.questionText,
                                        color = Color.White,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        textAlign = TextAlign.Center,
                                        lineHeight = 28.sp,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(18.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                // Animated Options list
                                val options = listOf(
                                    Triple("A", question.optionA, "A" in disabledOptions),
                                    Triple("B", question.optionB, "B" in disabledOptions),
                                    Triple("C", question.optionC, "C" in disabledOptions),
                                    Triple("D", question.optionD, "D" in disabledOptions)
                                )

                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    options.forEach { (letter, text, isDisabled) ->
                                        // Option colors and states
                                        val isSelected = selectedAnswer == letter
                                        val isCorrect = isAnswerChecked && letter == question.correctAnswer
                                        val isWrong = isAnswerChecked && isSelected && letter != question.correctAnswer

                                        OptionCard(
                                            letter = letter,
                                            text = text,
                                            isSelected = isSelected,
                                            isCorrect = isCorrect,
                                            isWrong = isWrong,
                                            isDisabled = isDisabled,
                                            onClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                viewModel.selectAnswer(letter)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                        else -> {}
                    }
                }

                // Interactive Bottom state controller button
                Spacer(modifier = Modifier.height(4.dp))
                if (questionState is QuestionState.Success) {
                    val question = (questionState as QuestionState.Success).question
                    
                    if (!isAnswerChecked) {
                        Button(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                viewModel.lockAndCheckAnswer()
                            },
                            enabled = selectedAnswer != null,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PrimaryGold,
                                disabledContainerColor = Color.White.copy(alpha = 0.15f)
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 600.dp)
                                .height(46.dp)
                                .testTag("lock_answer_button")
                        ) {
                            Text(
                                text = if (selectedAnswer != null) "جواب لاک کریں!" else "اپنا انتخاب منتخب کریں",
                                color = if (selectedAnswer != null) NavyBg else Color.White.copy(alpha = 0.4f),
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    } else if (finishedReason == null) {
                        // Answer is checked and correct (since finishedReason is null, otherwise overlay takes place!)
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 600.dp)
                                .padding(bottom = 8.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = SuccessGreen.copy(alpha = 0.12f)),
                            border = BorderStroke(1.dp, SuccessGreen)
                        ) {
                            Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.End) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = "Correct", tint = SuccessGreen)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("درست جواب! مبارک ہو!", color = SuccessGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                                Text(
                                    text = question.explanation,
                                    color = Color.White.copy(alpha = 0.85f),
                                    fontSize = 11.sp,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.padding(top = 4.dp).fillMaxWidth()
                                )
                            }
                        }

                        Button(
                            onClick = { viewModel.proceedToNextLevel() },
                            colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 600.dp)
                                .height(46.dp)
                                .testTag("next_question_button")
                        ) {
                            Text("اگلے سوال پر بڑھیں", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Life line Modals overlays
            val localAudience = audiencePollResult
            if (localAudience != null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.7f))
                        .clickable(
                            interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                            indication = null,
                            onClick = {}
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    AudiencePollModal(
                        pollData = localAudience,
                        onDismiss = { viewModel.dismissAudiencePoll() } // Dismiss it safely
                    )
                }
            }

            val localPhoneFriend = phoneFriendMessage
            if (localPhoneFriend != null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.7f))
                        .clickable(
                            interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                            indication = null,
                            onClick = {}
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    PhoneAFriendModal(
                        message = localPhoneFriend,
                        onDismiss = { viewModel.dismissPhoneFriend() }
                    )
                }
            }

            // Final Game Over / Summary Dialog
            if (finishedReason != null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.85f))
                        .padding(20.dp)
                        .clickable(
                            interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                            indication = null,
                            onClick = {}
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 480.dp)
                            .shadow(24.dp, RoundedCornerShape(24.dp)),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = NavyBg),
                        border = BorderStroke(2.dp, PrimaryGold)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            val titleText: String
                            val icon: ImageVector
                            val iconColor: Color
                            val descriptionText: String

                            when (finishedReason) {
                                GameFinishReason.TIMEOUT -> {
                                    titleText = "وقت ختم!"
                                    icon = Icons.Default.Warning
                                    iconColor = DangerRed
                                    descriptionText = "افسوس! وقت کی حد ختم ہو گئی۔ ہار ماننے کی ضرورت نہیں، دوبارہ کوشش کریں!"
                                }
                                GameFinishReason.WRONG_ANSWER -> {
                                    titleText = "غلط جواب!"
                                    icon = Icons.Default.Clear
                                    iconColor = DangerRed
                                    descriptionText = "آپ نے غلط جواب کا انتخاب کیا۔ کھیل یہیں ختم ہوتا ہے۔"
                                }
                                GameFinishReason.WALK_AWAY -> {
                                    titleText = "کھیل مکمل!"
                                    icon = Icons.Default.Star
                                    iconColor = PrimaryGold
                                    descriptionText = "شاندار فیصلہ! آپ نے یہاں کھیل چھوڑنے اور اپنی رقم بچانے کا صحیح انتخاب کیا۔"
                                }
                                GameFinishReason.JACKPOT -> {
                                    titleText = "جیک پاٹ کروڑ پتی!"
                                    icon = Icons.Default.Star
                                    iconColor = PrimaryGold
                                    descriptionText = "لاجواب! ناقابل یقین کھیل! آپ نے تمام 15 سوالات کے صحیح جواب دے کر 1 کروڑ روپے کا گرینڈ جیک پاٹ جیت لیا ہے!"
                                }
                                null -> {
                                    titleText = ""
                                    icon = Icons.Default.Info
                                    iconColor = Color.White
                                    descriptionText = ""
                                }
                            }

                            // Glowing award icon
                            Box(
                                modifier = Modifier
                                    .size(80.dp)
                                    .background(iconColor.copy(alpha = 0.12f), CircleShape)
                                    .border(BorderStroke(2.dp, iconColor), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(icon, contentDescription = titleText, tint = iconColor, modifier = Modifier.size(44.dp))
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = titleText,
                                color = Color.White,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = descriptionText,
                                color = Color.White.copy(alpha = 0.7f),
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center,
                                lineHeight = 20.sp,
                                modifier = Modifier.padding(horizontal = 10.dp)
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            Text(
                                text = "آپ نے جیتی ہوئی کل رقم:",
                                color = Color.White.copy(alpha = 0.5f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = wonAmount,
                                color = PrimaryGold,
                                fontSize = 34.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(top = 4.dp)
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            Button(
                                onClick = { viewModel.setScreen(Screen.Dashboard) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("dashboard_return_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGold),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("مرکزی صفحہ (Dashboard)", color = NavyBg, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
