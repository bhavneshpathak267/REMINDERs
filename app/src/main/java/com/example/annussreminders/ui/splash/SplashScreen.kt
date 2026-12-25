package com.example.annussreminders.ui.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.annussreminders.domain.viewmodels.SplashDestination
import com.example.annussreminders.domain.viewmodels.SplashViewModel

@Composable
fun SplashScreen(
    viewModel: SplashViewModel,
    onNavigateToHub: () -> Unit,
    onNavigateToLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val destination by viewModel.destination.collectAsStateWithLifecycle()
    val currentOnHub by rememberUpdatedState(onNavigateToHub)
    val currentOnLogin by rememberUpdatedState(onNavigateToLogin)

    val scale = remember { Animatable(0.4f) }
    val alpha = remember { Animatable(0f) }

    // Non-blocking infinite pulse animation using rememberInfiniteTransition
    val infiniteTransition = rememberInfiniteTransition(label = "pulseTransition")
    val pulseAnim by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    LaunchedEffect(Unit) {
        // Trigger smooth entry animation
        scale.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing)
        )
        alpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 600)
        )

        // Trigger auth check (which includes a non-blocking delay)
        viewModel.checkAuthState()
    }

    LaunchedEffect(destination) {
        when (destination) {
            is SplashDestination.Hub -> currentOnHub()
            is SplashDestination.Login -> currentOnLogin()
            is SplashDestination.Initial -> Unit
        }
    }

    val gradientBrush = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF1E1B4B), // Deep Midnight Blue / Indigo
            Color(0xFF3B0764), // Rich Plum / Deep Purple
            Color(0xFF581C87)  // Soft Warm Violet / Rose-Purple
        )
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(gradientBrush),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .scale(scale.value * pulseAnim)
                .alpha(alpha.value)
                .padding(24.dp)
        ) {
            // Glassmorphic Glowing Icon Container with Bell & Heart
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(110.dp)
            ) {
                // Outer Glow ring
                Surface(
                    shape = CircleShape,
                    color = Color(0xFFF43F5E).copy(alpha = 0.25f),
                    modifier = Modifier.size(110.dp)
                ) {}

                // Inner Glassmorphic Circle
                Surface(
                    shape = CircleShape,
                    color = Color(0xFFFFFFFF).copy(alpha = 0.12f),
                    shadowElevation = 8.dp,
                    tonalElevation = 4.dp,
                    modifier = Modifier.size(88.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.NotificationsActive,
                            contentDescription = "Annus's Reminders Logo",
                            tint = Color(0xFFFBCFE8), // Soft Rose Pink
                            modifier = Modifier.size(44.dp)
                        )
                    }
                }

                // Tiny Heart Emblem Badge
                Surface(
                    shape = CircleShape,
                    color = Color(0xFFF43F5E),
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .size(32.dp)
                        .align(Alignment.TopEnd)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = "Heart",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // App Name with warm glow / tint
            Text(
                text = "Annus's Reminders",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = 28.sp,
                    letterSpacing = 0.5.sp
                ),
                fontWeight = FontWeight.Bold,
                color = Color(0xFFFDE047) // Soft Warm Gold / Rose tint
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Tagline
            Text(
                text = "Organize notes & tasks effortlessly",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFE2E8F0).copy(alpha = 0.8f)
            )

            Spacer(modifier = Modifier.height(36.dp))

            // Cozy Personalized Greeting Pill Badge
            Surface(
                shape = RoundedCornerShape(50),
                color = Color(0xFFF43F5E).copy(alpha = 0.2f),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFF43F5E).copy(alpha = 0.4f)),
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                Text(
                    text = "Welcome Loviee ♥",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFFFDA4AF), // Warm Rose
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(48.dp))

            // Refined subtle pulsing loading indicator
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                color = Color(0xFFFBCFE8).copy(alpha = 0.7f),
                strokeWidth = 2.5.dp
            )
        }
    }
}
