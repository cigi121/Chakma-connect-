package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.*
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Screen 1: Splash Screen
@Composable
fun SplashScreen(
    onSplashFinished: () -> Unit
) {
    LaunchedEffect(Unit) {
        delay(2200)
        onSplashFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .clickable { onSplashFinished() },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(24.dp)
        ) {
            LotusLogo(size = 110.dp)

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "CHAKMA",
                fontSize = 28.sp,
                fontWeight = FontWeight.Black,
                color = TextPrimary,
                letterSpacing = 4.sp
            )

            Text(
                text = "CONNECTS",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = SecondaryPink,
                letterSpacing = 6.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Connecting the Chakma Community\nWorldwide",
                fontSize = 14.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(60.dp))

            CircularProgressIndicator(
                color = SecondaryPink,
                strokeWidth = 3.dp,
                modifier = Modifier.size(36.dp)
            )
        }
    }
}

// Screen 2: Welcome / Onboarding Screen with Auto-Sliding Carousel
@Composable
fun WelcomeScreen(
    onContinueMobile: () -> Unit,
    onContinueGoogle: () -> Unit,
    onContinueEmail: () -> Unit,
    onLoginClick: () -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { 3 })
    val coroutineScope = rememberCoroutineScope()

    // Auto-slide every 2 seconds, pause on manual swipe and resume automatically
    LaunchedEffect(pagerState.isScrollInProgress) {
        if (!pagerState.isScrollInProgress) {
            while (true) {
                delay(2000)
                val nextPage = (pagerState.currentPage + 1) % 3
                pagerState.animateScrollToPage(nextPage)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Navigation Bar (Logo & Skip)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LotusLogo(size = 32.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "CHAKMA CONNECT",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        color = TextPrimary,
                        letterSpacing = 2.sp
                    )
                }

                TextButton(
                    onClick = onContinueMobile,
                    modifier = Modifier.testTag("onboarding_skip_btn")
                ) {
                    Text(
                        text = "Skip",
                        color = SecondaryPink,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Full-Screen / Large Hero Carousel
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) { page ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    when (page) {
                        0 -> OnboardingSlideContent(
                            tag = "A TRADITION OF TOGETHERNESS",
                            title = "Welcome to Chakma Connect",
                            description = "Connect with the Chakma community, make genuine friends, build meaningful relationships, and find your perfect life partner in a safe, respectful, and trusted environment.",
                            heroVisual = {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(230.dp)
                                        .clip(RoundedCornerShape(24.dp))
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(PrimaryPurple.copy(alpha = 0.5f), CardBackground)
                                            )
                                        )
                                        .border(1.dp, PrimaryPurple.copy(alpha = 0.6f), RoundedCornerShape(24.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        LotusLogo(size = 90.dp)
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Surface(
                                            color = SecondaryPink.copy(alpha = 0.2f),
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Text(
                                                text = "🌸 Safe & Trusted Community",
                                                color = SecondaryPink,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        )

                        1 -> OnboardingSlideContent(
                            tag = "GENUINE FRIENDSHIPS",
                            title = "Build Genuine Friendships",
                            description = "Discover new friends, connect with nearby Chakma members, send friend requests, chat instantly, and build lifelong friendships through meaningful conversations.",
                            heroVisual = {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(230.dp)
                                        .clip(RoundedCornerShape(24.dp))
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(SecondaryPink.copy(alpha = 0.35f), CardBackground)
                                            )
                                        )
                                        .border(1.dp, SecondaryPink.copy(alpha = 0.6f), RoundedCornerShape(24.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Surface(
                                                modifier = Modifier.size(60.dp),
                                                shape = CircleShape,
                                                color = PrimaryPurple
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(Icons.Default.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(32.dp))
                                                }
                                            }
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Icon(Icons.Default.Handshake, contentDescription = null, tint = SecondaryPink, modifier = Modifier.size(36.dp))
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Surface(
                                                modifier = Modifier.size(60.dp),
                                                shape = CircleShape,
                                                color = SecondaryPink
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(Icons.Default.PersonOutline, contentDescription = null, tint = Color.White, modifier = Modifier.size(32.dp))
                                                }
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(14.dp))
                                        Text(
                                            text = "🤝 Friendly Handshakes & Instant Chat",
                                            color = TextPrimary,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        )

                        2 -> OnboardingSlideContent(
                            tag = "LIFE PARTNERSHIP",
                            title = "Find Your Perfect Life Partner",
                            description = "When the time feels right, express your feelings, send thoughtful gifts, and make a heartfelt marriage proposal to someone special with confidence and respect.",
                            heroVisual = {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(230.dp)
                                        .clip(RoundedCornerShape(24.dp))
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(Color(0xFFE91E63).copy(alpha = 0.4f), CardBackground)
                                            )
                                        )
                                        .border(1.dp, Color(0xFFE91E63).copy(alpha = 0.6f), RoundedCornerShape(24.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Favorite, contentDescription = null, tint = SecondaryPink, modifier = Modifier.size(42.dp))
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Icon(Icons.Default.CardGiftcard, contentDescription = null, tint = Color(0xFFFFD700), modifier = Modifier.size(36.dp))
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Icon(Icons.Default.VolunteerActivism, contentDescription = null, tint = SecondaryPink, modifier = Modifier.size(42.dp))
                                        }
                                        Spacer(modifier = Modifier.height(14.dp))
                                        Surface(
                                            color = Color(0xFFE91E63).copy(alpha = 0.25f),
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Text(
                                                text = "💍 Proposals & Gift Expressing",
                                                color = Color.White,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        )
                    }
                }
            }

            // Pagination Indicator Dots (Interactive & Animated)
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 12.dp)
            ) {
                for (i in 0 until 3) {
                    val isActive = pagerState.currentPage == i
                    val width by animateDpAsState(targetValue = if (isActive) 26.dp else 8.dp, label = "dotWidth")
                    Box(
                        modifier = Modifier
                            .height(8.dp)
                            .width(width)
                            .clip(CircleShape)
                            .background(if (isActive) SecondaryPink else TextSecondary.copy(alpha = 0.4f))
                            .clickable {
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(i)
                                }
                            }
                            .testTag("dot_indicator_$i")
                    )
                    if (i < 2) Spacer(modifier = Modifier.width(6.dp))
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Primary Bottom Action: Get Started Button
            ChakmaPrimaryButton(
                text = "Get Started",
                onClick = onContinueMobile,
                modifier = Modifier.testTag("onboarding_get_started_btn")
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Secondary Social Login Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onContinueGoogle,
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp),
                    shape = RoundedCornerShape(23.dp),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = CardBackground)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.GMobiledata, contentDescription = "Google", tint = Color.White, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Google", color = TextPrimary, fontSize = 13.sp)
                    }
                }

                OutlinedButton(
                    onClick = onContinueEmail,
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp),
                    shape = RoundedCornerShape(23.dp),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = CardBackground)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Mail, contentDescription = "Email", tint = TextPrimary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Email", color = TextPrimary, fontSize = 13.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Already have an account? ", color = TextSecondary, fontSize = 13.sp)
                Text(
                    text = "Login",
                    color = SecondaryPink,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { onLoginClick() }
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun OnboardingSlideContent(
    tag: String,
    title: String,
    description: String,
    heroVisual: @Composable () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        heroVisual()

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = tag,
            color = SecondaryPink,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = title,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = description,
            fontSize = 13.sp,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            lineHeight = 18.sp,
            modifier = Modifier.padding(horizontal = 12.dp)
        )
    }
}

// Screen 3: Mobile & Email Login / Signup Screen
@Composable
fun MobileSignupScreen(
    selectedCountry: String,
    onOpenCountryPicker: () -> Unit,
    onBackClick: () -> Unit,
    onSendOtpClick: (String, Boolean) -> Unit
) {
    var isEmailMode by remember { mutableStateOf(false) }
    var mobileNumber by remember { mutableStateOf("98765 43210") }
    var emailAddress by remember { mutableStateOf("user@chakma.org") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(horizontal = 24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            Spacer(modifier = Modifier.height(40.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBackClick) {
                    Icon(Icons.Default.ArrowBackIosNew, contentDescription = "Back", tint = TextPrimary)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = if (isEmailMode) "Login / Signup\nwith Email" else "Login / Signup\nwith Mobile",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                lineHeight = 34.sp
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Selector Tab Row: Mobile vs Email
            Surface(
                color = CardBackground,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Row(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .padding(4.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (!isEmailMode) SecondaryPink else Color.Transparent)
                            .clickable { isEmailMode = false }
                            .testTag("mobile_tab_selector"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Mobile Number",
                            color = if (!isEmailMode) Color.White else TextSecondary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .padding(4.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isEmailMode) SecondaryPink else Color.Transparent)
                            .clickable { isEmailMode = true }
                            .testTag("email_tab_selector"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Email Address",
                            color = if (isEmailMode) Color.White else TextSecondary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (!isEmailMode) {
                Text("Country", color = TextSecondary, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(6.dp))

                // Country Dropdown
                Card(
                    onClick = onOpenCountryPicker,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBackground)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(selectedCountry, color = TextPrimary, fontSize = 15.sp)
                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = TextSecondary)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text("Mobile Number", color = TextSecondary, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = mobileNumber,
                    onValueChange = { mobileNumber = it },
                    placeholder = { Text("Enter mobile number", color = TextSecondary) },
                    modifier = Modifier.fillMaxWidth().testTag("mobile_number_input"),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = CardBackground,
                        unfocusedContainerColor = CardBackground,
                        focusedBorderColor = SecondaryPink,
                        unfocusedBorderColor = Color.Transparent,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                )
            } else {
                Text("Email Address", color = TextSecondary, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = emailAddress,
                    onValueChange = { emailAddress = it },
                    placeholder = { Text("Enter your email address", color = TextSecondary) },
                    modifier = Modifier.fillMaxWidth().testTag("email_address_input"),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = CardBackground,
                        unfocusedContainerColor = CardBackground,
                        focusedBorderColor = SecondaryPink,
                        unfocusedBorderColor = Color.Transparent,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            ChakmaPrimaryButton(
                text = "Send OTP",
                onClick = {
                    val target = if (isEmailMode) emailAddress else mobileNumber
                    onSendOtpClick(target, isEmailMode)
                }
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "We will send a 6-digit OTP code to verify your ${if (isEmailMode) "email address" else "mobile number"}.",
                color = TextSecondary,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

// Screen 4: OTP Verification Screen
@Composable
fun OtpVerificationScreen(
    targetInput: String,
    isEmail: Boolean,
    generatedOtpCode: String,
    errorMessage: String?,
    isExistingUser: Boolean = true,
    formattedPreview: String = "",
    onBackClick: () -> Unit,
    onVerifyClick: (String) -> Unit,
    onResendOtpClick: () -> Unit
) {
    var enteredOtp by remember { mutableStateOf(generatedOtpCode) }
    var otpExpirySeconds by remember { mutableIntStateOf(300) } // 5 minutes validity
    var resendCooldownSeconds by remember { mutableIntStateOf(60) } // 60s resend timer
    val scrollState = rememberScrollState()

    LaunchedEffect(generatedOtpCode) {
        enteredOtp = generatedOtpCode
        otpExpirySeconds = 300
        resendCooldownSeconds = 60
        
        while (otpExpirySeconds > 0) {
            delay(1000)
            otpExpirySeconds -= 1
            if (resendCooldownSeconds > 0) {
                resendCooldownSeconds -= 1
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(horizontal = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
        ) {
            Spacer(modifier = Modifier.height(40.dp))

            IconButton(onClick = onBackClick) {
                Icon(Icons.Default.ArrowBackIosNew, contentDescription = "Back", tint = TextPrimary)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Verify OTP Code",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.weight(1f))
                
                // User Account Status Badge
                Surface(
                    color = if (isExistingUser) Color(0xFF1E3A2B) else Color(0xFF3B1E2B),
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp, 
                        if (isExistingUser) Color(0xFF2ECC71) else SecondaryPink
                    )
                ) {
                    Text(
                        text = if (isExistingUser) "✓ Registered User" else "👤 New Account",
                        color = if (isExistingUser) Color(0xFF2ECC71) else SecondaryPink,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "A 6-digit verification code has been sent via ${if (isEmail) "Email" else "SMS"} to:\n$targetInput",
                color = TextSecondary,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Realistic SMS or Email Preview Box
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                border = androidx.compose.foundation.BorderStroke(1.dp, PrimaryPurple.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (isEmail) Icons.Default.Email else Icons.Default.Sms,
                            contentDescription = null,
                            tint = SecondaryPink,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isEmail) "Incoming Email Message" else "Incoming SMS Message",
                            color = SecondaryPink,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (formattedPreview.isNotBlank()) formattedPreview else if (isEmail) {
                            "Subject: Chakma Connect Verification Code\nYour verification code is $generatedOtpCode. It is valid for 5 minutes. Please do not share this code with anyone."
                        } else {
                            "«Chakma Connect: Your verification code is $generatedOtpCode. This code is valid for 5 minutes. Do not share it with anyone.»"
                        },
                        color = TextPrimary,
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Text Input for OTP Code
            OutlinedTextField(
                value = enteredOtp,
                onValueChange = { if (it.length <= 6) enteredOtp = it },
                label = { Text("6-Digit OTP Code") },
                modifier = Modifier.fillMaxWidth().testTag("otp_code_input"),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = CardBackground,
                    unfocusedContainerColor = CardBackground,
                    focusedBorderColor = SecondaryPink,
                    unfocusedBorderColor = Color.Transparent,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                trailingIcon = {
                    TextButton(onClick = { enteredOtp = generatedOtpCode }) {
                        Text("Auto-fill", color = SecondaryPink, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            )

            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = errorMessage,
                    color = Color(0xFFFF5252),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Timer & Expiry Indicator
            val mins = otpExpirySeconds / 60
            val secs = otpExpirySeconds % 60
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Timer,
                        contentDescription = null,
                        tint = if (otpExpirySeconds > 0) TextSecondary else Color.Red,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (otpExpirySeconds > 0) "Code valid for: ${String.format("%02d:%02d", mins, secs)}" else "OTP Code Expired!",
                        color = if (otpExpirySeconds > 0) TextSecondary else Color.Red,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                if (resendCooldownSeconds > 0) {
                    Text(
                        text = "Resend in ${resendCooldownSeconds}s",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            ChakmaPrimaryButton(
                text = if (isExistingUser) "Verify & Restore Account" else "Verify & Complete Registration",
                onClick = { onVerifyClick(enteredOtp) }
            )

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Text("Didn't receive code? ", color = TextSecondary, fontSize = 13.sp)
                Text(
                    text = if (resendCooldownSeconds == 0) "Resend OTP Now" else "Resend Cooldown (${resendCooldownSeconds}s)",
                    color = if (resendCooldownSeconds == 0) SecondaryPink else TextSecondary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clickable(enabled = resendCooldownSeconds == 0) {
                            resendCooldownSeconds = 60
                            otpExpirySeconds = 300
                            onResendOtpClick()
                        }
                        .testTag("resend_otp_btn")
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "🔒 Security: Encrypted session. Max 5 OTP attempts & 5 requests/hour limit.",
                color = TextSecondary.copy(alpha = 0.7f),
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

// Screen 18: Country Code List Bottom Sheet / Screen
@Composable
fun CountryCodePickerSheet(
    onCountrySelected: (String) -> Unit,
    onClose: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }

    val countries = listOf(
        "India" to "+91",
        "Bangladesh" to "+880",
        "United Arab Emirates" to "+971",
        "United States" to "+1",
        "Canada" to "+1",
        "United Kingdom" to "+44",
        "Australia" to "+61",
        "Malaysia" to "+60",
        "Singapore" to "+65",
        "Japan" to "+81",
        "Thailand" to "+66"
    )

    val filtered = countries.filter {
        it.first.contains(searchQuery, ignoreCase = true) || it.second.contains(searchQuery)
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = DarkBackground
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onClose) {
                        Icon(Icons.Default.ArrowBackIosNew, contentDescription = "Back", tint = TextPrimary)
                    }
                    Text("Select Country", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search Country", color = TextSecondary) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextSecondary) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = CardBackground,
                    unfocusedContainerColor = CardBackground,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn {
                items(filtered) { (name, code) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onCountrySelected("$name ($code)")
                            }
                            .padding(vertical = 14.dp, horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(name, color = TextPrimary, fontSize = 16.sp)
                        Text(code, color = SecondaryPink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    }
                    HorizontalDivider(color = CardBackground)
                }
            }
        }
    }
}
