package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

// Colors for our Space and Gold KBC theme
val NavyBg = Color(0xFF030D2B)
val NavyAccent = Color(0xFF0A1E54)
val NavyLight = Color(0xFF0F2E7E)
val PrimaryGold = Color(0xFFFFD700)
val SecondaryGold = Color(0xFFEAA100)
val SuccessGreen = Color(0xFF00AA55)
val DangerRed = Color(0xFFD32F2F)
val ClerkBlue = Color(0xFF2F46E5)
val ClerkBg = Color(0xFF0B0F19)

@Composable
fun SpaceStarsBackground(modifier: Modifier = Modifier) {
    val stars = remember {
        val random = java.util.Random(12345L)
        List(60) {
            Triple(
                Offset(random.nextFloat(), random.nextFloat()), // normalized coordinates
                random.nextFloat() * 2.5f + 1f, // radius
                random.nextFloat() * 0.7f + 0.3f // alpha
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF010618),
                        Color(0xFF030E2E),
                        Color(0xFF0B1B4F)
                    )
                )
            )
            .drawBehind {
                val sizeVal = size
                stars.forEach { (normalizedOffset, radius, alpha) ->
                    drawCircle(
                        color = Color.White.copy(alpha = alpha),
                        radius = radius,
                        center = Offset(normalizedOffset.x * sizeVal.width, normalizedOffset.y * sizeVal.height)
                    )
                }
            }
    )
}

@Composable
fun KbcTopHeader(
    level: Int,
    prize: String,
    onQuitClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Quit Button (Take voluntary escape cash)
        OutlinedButton(
            onClick = onQuitClick,
            modifier = Modifier
                .height(40.dp)
                .testTag("quit_game_button"),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryGold),
            border = BorderStroke(1.5.dp, PrimaryGold),
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp)
        ) {
            Icon(Icons.Default.ExitToApp, contentDescription = "Quit", modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("رقم لیں (Quit)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }

        // Active Level indicator
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "سوال $level - 15",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = prize,
                color = PrimaryGold,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
fun LifelineButton(
    icon: ImageVector,
    label: String,
    isUsed: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scale by animateFloatAsState(
        targetValue = if (isUsed) 0.9f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .scale(scale)
            .padding(horizontal = 4.dp)
    ) {
        IconButton(
            onClick = { if (!isUsed) onClick() },
            modifier = Modifier
                .size(54.dp)
                .shadow(if (isUsed) 0.dp else 6.dp, CircleShape)
                .border(
                    BorderStroke(
                        if (isUsed) 1.dp else 2.dp,
                        if (isUsed) Color.White.copy(alpha = 0.2f) else PrimaryGold
                    ),
                    CircleShape
                )
                .background(
                    if (isUsed) Color.Black.copy(alpha = 0.4f) else NavyAccent,
                    CircleShape
                ),
            enabled = !isUsed
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isUsed) Color.White.copy(alpha = 0.3f) else PrimaryGold,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            color = if (isUsed) Color.White.copy(alpha = 0.4f) else Color.White,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
    }
}


@Composable
fun HighStakesTimer(
    secondsRemaining: Int,
    initialDuration: Int,
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    if (initialDuration <= 0) {
        // Unlimited / High stakes level!
        Box(
            modifier = modifier
                .size(76.dp)
                .border(BorderStroke(2.dp, PrimaryGold), CircleShape)
                .background(NavyAccent, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.Favorite, contentDescription = "Safe", tint = PrimaryGold, modifier = Modifier.size(22.dp))
                Text(
                    text = "لامحدود",
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }
        }
        return
    }

    val fractionRemaining = if (initialDuration > 0) secondsRemaining.toFloat() / initialDuration else 0f
    
    val ringColor = when {
        secondsRemaining <= 10 -> DangerRed
        secondsRemaining <= 18 -> Color(0xFFFFA500)
        else -> PrimaryGold
    }

    // Gentle pulsing for extreme tension!
    val pulseScale by rememberInfiniteTransition().animateFloat(
        initialValue = 1.0f,
        targetValue = if (secondsRemaining <= 10 && isActive) 1.12f else 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    Box(
        modifier = modifier
            .size(76.dp)
            .scale(pulseScale)
            .shadow(10.dp, CircleShape)
            .background(NavyBg, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        // Redial timer circle
        Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
            // Background track
            drawCircle(
                color = Color.White.copy(alpha = 0.08f),
                style = Stroke(width = 5.dp.toPx())
            )
            // Active timer outline
            drawArc(
                color = ringColor,
                startAngle = -90f,
                sweepAngle = fractionRemaining * 360f,
                useCenter = false,
                style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = secondsRemaining.toString(),
                color = if (secondsRemaining <= 10) DangerRed else Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = "سیکنڈ",
                color = Color.White.copy(alpha = 0.5f),
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun OptionCard(
    letter: String,
    text: String,
    isSelected: Boolean,
    isCorrect: Boolean,
    isWrong: Boolean,
    isDisabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (isDisabled) {
        // 50-50 removed this option
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(52.dp)
                .background(Color.Transparent)
        )
        return
    }

    val cardBg = when {
        isCorrect -> SuccessGreen
        isWrong -> DangerRed
        isSelected -> NavyLight
        else -> NavyAccent.copy(alpha = 0.85f)
    }

    val borderAndTextGold = if (isCorrect || isWrong) Color.White else PrimaryGold

    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .clickable { onClick() }
            .testTag("option_${letter}_card"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        border = BorderStroke(1.5.dp, if (isSelected && !isCorrect && !isWrong) PrimaryGold else Color.White.copy(alpha = 0.15f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Letter Option Bubble
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .background(if (isSelected || isCorrect || isWrong) Color.White.copy(alpha = 0.2f) else NavyBg, CircleShape)
                    .border(BorderStroke(1.dp, borderAndTextGold), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = letter,
                    color = borderAndTextGold,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Text in Urdu
            Text(
                text = text,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.End
            )
        }
    }
}

@Composable
fun ClerkAuthView(
    onSuccess: (email: String, firstName: String, lastName: String) -> Unit,
    onBack: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ClerkBg)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .shadow(16.dp, RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF131926)),
            border = BorderStroke(1.dp, Color(0xFF2E3748))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Clerk Branding Header
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Clerk Logo",
                        tint = ClerkBlue,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "clerk",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.5).sp
                    )
                }
                Text(
                    text = "کون بنے گا کروڑپتی اکاؤنٹ مینجمنٹ",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 4.dp)
                )

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "سائن ان کریں / نیا اکاؤنٹ بنائیں",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                if (error != null) {
                    Text(
                        text = error ?: "",
                        color = DangerRed,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                // First Name Inputs
                OutlinedTextField(
                    value = firstName,
                    onValueChange = { firstName = it },
                    label = { Text("پہلا نام (First Name)", color = Color.Gray, fontSize = 12.sp) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = ClerkBlue,
                        unfocusedBorderColor = Color(0xFF2E3748)
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("first_name_input")
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = lastName,
                    onValueChange = { lastName = it },
                    label = { Text("آخری نام (Last Name)", color = Color.Gray, fontSize = 12.sp) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = ClerkBlue,
                        unfocusedBorderColor = Color(0xFF2E3748)
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("last_name_input")
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("ای میل پتہ (Email Address)", color = Color.Gray, fontSize = 12.sp) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = ClerkBlue,
                        unfocusedBorderColor = Color(0xFF2E3748)
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("email_input")
                )

                Spacer(modifier = Modifier.height(20.dp))

                if (isLoading) {
                    CircularProgressIndicator(color = ClerkBlue, modifier = Modifier.size(24.dp))
                } else {
                    Button(
                        onClick = {
                            if (email.isBlank() || firstName.isBlank() || lastName.isBlank()) {
                                error = "براہ کرم تمام معلومات درست فراہم کریں۔"
                                return@Button
                            }
                            if (!email.contains("@")) {
                                error = "درست ای میل پتہ داخل کریں۔"
                                return@Button
                            }
                            error = null
                            isLoading = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .testTag("clerk_submit_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = ClerkBlue),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("محفوظ سائن ان (Secure Clerk Sign-In)", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }

                if (isLoading) {
                    LaunchedEffect(Unit) {
                        delay(1200)
                        isLoading = false
                        onSuccess(email.trim(), firstName.trim(), lastName.trim())
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Security Tagline
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Shield",
                        tint = Color.Gray,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Securely powered by Clerk Identity",
                        color = Color.Gray,
                        fontSize = 10.sp
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                TextButton(onClick = onBack) {
                    Text("پیچھے جائیں", color = PrimaryGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun AudiencePollModal(
    pollData: Map<String, Int>,
    onDismiss: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(2.dp, PrimaryGold),
        colors = CardDefaults.cardColors(containerColor = NavyBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Default.Person, contentDescription = "Audience", tint = PrimaryGold, modifier = Modifier.size(34.dp))
            Text(
                text = "عوام کی رائے (Audience Poll Results)",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Draw a high-quality stylized responsive bar chart representing poll state
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf("A", "B", "C", "D").forEach { opt ->
                    val percentage = pollData[opt] ?: 0
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.End
                    ) {
                        Text(
                            text = "$percentage%",
                            color = PrimaryGold,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.width(45.dp),
                            textAlign = TextAlign.Start
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(16.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.White.copy(alpha = 0.08f))
                        ) {
                            if (percentage > 0) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(fraction = (percentage.toFloat() / 100f).coerceIn(0.01f, 1.0f))
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            Brush.horizontalGradient(
                                                colors = listOf(NavyLight, PrimaryGold)
                                            )
                                        )
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "آپشن $opt",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.width(60.dp),
                            textAlign = TextAlign.End
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGold),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("ٹھیک ہے", color = NavyBg, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun PhoneAFriendModal(
    message: String,
    onDismiss: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(2.dp, PrimaryGold),
        colors = CardDefaults.cardColors(containerColor = NavyBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Spinning/calling phone icon
            Icon(Icons.Default.Phone, contentDescription = "Call", tint = PrimaryGold, modifier = Modifier.size(34.dp))
            Text(
                text = "دوست کو فون (Phone A Friend)",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = message,
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGold),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("بہت شکریہ", color = NavyBg, fontWeight = FontWeight.Bold)
            }
        }
    }
}
