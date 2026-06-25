package com.example.ui.screens

import androidx.compose.animation.core.*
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.Localization
import com.example.ui.theme.*

@Composable
fun StarRatingBar(rating: Float, modifier: Modifier = Modifier) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        repeat(5) { index ->
            val isFilled = index < rating.toInt()
            Icon(
                imageVector = if (isFilled) Icons.Default.Star else Icons.Default.StarBorder,
                contentDescription = "Star $index",
                tint = if (isFilled) MedicalAccent else MedicalTextSecondary.copy(alpha = 0.4f),
                modifier = Modifier.size(16.dp)
            )
        }
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = "%.1f".format(rating),
            style = MaterialTheme.typography.labelSmall,
            color = MedicalAccent,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun SimulatedMapTracker(
    doctorLatOffset: Float, // from -0.05 to 0.05
    doctorLngOffset: Float,
    status: String,
    lang: AppLanguage,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )
    val pulseRadius by infiniteTransition.animateFloat(
        initialValue = 10f,
        targetValue = 35f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseRadius"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(220.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MedicalBg.copy(alpha = 0.7f))
            .border(1.dp, MedicalPrimary.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
    ) {
        // Draw the abstract maps elements
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val centerX = w / 2f
            val centerY = h / 2f

            // Draw clean background Grid gridlines representing roads
            val gridSpacing = 40f
            var x = 0f
            while (x < w) {
                drawLine(
                    color = MedicalSurfaceVariant.copy(alpha = 0.3f),
                    start = Offset(x, 0f),
                    end = Offset(x, h),
                    strokeWidth = 2f
                )
                x += gridSpacing
            }
            var y = 0f
            while (y < h) {
                drawLine(
                    color = MedicalSurfaceVariant.copy(alpha = 0.3f),
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = 2f
                )
                y += gridSpacing
            }

            // Draw simulated major avenues/streets
            drawLine(
                color = MedicalSurfaceVariant.copy(alpha = 0.7f),
                start = Offset(0f, centerY),
                end = Offset(w, centerY),
                strokeWidth = 12f
            )
            drawLine(
                color = MedicalSurfaceVariant.copy(alpha = 0.7f),
                start = Offset(centerX, 0f),
                end = Offset(centerX, h),
                strokeWidth = 12f
            )
            
            // Diagonals representing bypass roads
            drawLine(
                color = MedicalSurfaceVariant.copy(alpha = 0.5f),
                start = Offset(0f, 0f),
                end = Offset(w, h),
                strokeWidth = 6f
            )

            // Patient location is strictly center
            // Pulsing target circle around patient location
            drawCircle(
                color = MedicalSecondary.copy(alpha = pulseAlpha),
                radius = pulseRadius,
                center = Offset(centerX, centerY)
            )
            drawCircle(
                color = MedicalSecondary,
                radius = 8f,
                center = Offset(centerX, centerY)
            )

            // Compute doctor coordinates relative to Canvas size
            // Scale offsets (range -0.03 to 0.03) to pixels
            val maxOffset = 0.03f
            val docX = centerX + (doctorLngOffset / maxOffset) * (centerX * 0.8f)
            val docY = centerY + (doctorLatOffset / maxOffset) * (centerY * 0.8f)

            // Draw route line from doctor to center
            if (status == "on_way") {
                drawLine(
                    color = MedicalPrimaryBright,
                    start = Offset(docX, docY),
                    end = Offset(centerX, centerY),
                    strokeWidth = 4f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 10f), 0f)
                )
            }

            // Draw doctor point
            drawCircle(
                color = MedicalPrimaryBright,
                radius = 12f,
                center = Offset(docX, docY)
            )
            drawCircle(
                color = Color.White,
                radius = 5f,
                center = Offset(docX, docY)
            )
        }

        // Home Label at center
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = (-24).dp)
                .background(MedicalSecondary, RoundedCornerShape(4.dp))
                .padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
            Text(
                text = if (lang == AppLanguage.AR) "موقعك" else "My Home",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }

        // Live status indicator top-left
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp)
                .background(MedicalSurface.copy(alpha = 0.9f), RoundedCornerShape(8.dp))
                .border(1.dp, MedicalPrimary.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(if (status == "on_way") MedicalPrimaryBright else MedicalSecondary)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = Localization.getString(
                    if (status == "on_way") "status_on_way" else "status_arrived",
                    lang
                ),
                color = MedicalTextPrimary,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold
            )
        }

        // Info Overlay Bottom
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(MedicalSurface.copy(alpha = 0.9f))
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.DirectionsCar,
                    contentDescription = null,
                    tint = MedicalPrimaryBright,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = Localization.getString("doctor_status", lang),
                    color = MedicalTextSecondary,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Text(
                text = if (status == "on_way") {
                    if (lang == AppLanguage.AR) "تتبع مباشر للطبيب" else "Live Tracking Connected"
                } else {
                    if (lang == AppLanguage.AR) "وصل الطبيب لمنزلك" else "Doctor has arrived"
                },
                color = if (status == "on_way") MedicalPrimaryBright else MedicalSecondary,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
fun CreditCardGraphic(
    cardNumber: String,
    expiry: String,
    cvv: String,
    lang: AppLanguage
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(
                brush = androidx.compose.ui.graphics.Brush.linearGradient(
                    colors = listOf(MedicalPrimary, MedicalSurfaceVariant, MedicalSecondary)
                )
            )
            .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        // Safe payment stamp top right
        Row(
            modifier = Modifier.align(Alignment.TopEnd),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.7f),
                modifier = Modifier.size(12.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = Localization.getString("secure_payment", lang),
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.7f)
            )
        }

        // Card Issuer Symbol top left
        Text(
            text = "VISA / MADA",
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.align(Alignment.TopStart)
        )

        // Chip Graphic
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset(y = (-15).dp)
                .size(36.dp, 26.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color(0xFFE2E8F0).copy(alpha = 0.8f))
        )

        // Masked or Real Card Number
        val displayCardNumber = if (cardNumber.isBlank()) {
            "•••• •••• •••• ••••"
        } else {
            cardNumber.chunked(4).joinToString(" ")
        }
        Text(
            text = displayCardNumber,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = FontFamily.Monospace,
                letterSpacing = 2.sp
            ),
            color = Color.White,
            modifier = Modifier.align(Alignment.Center)
        )

        // Bottom Info Row
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = if (lang == AppLanguage.AR) "حامل البطاقة" else "CARD HOLDER",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.6f)
                )
                Text(
                    text = if (lang == AppLanguage.AR) "أحمد بن علي" else "Ahmed Bin Ali",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = if (lang == AppLanguage.AR) "تاريخ الانتهاء" else "EXPIRY",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.6f)
                )
                Text(
                    text = expiry.ifBlank { "MM/YY" },
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "CVV",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.6f)
                )
                Text(
                    text = cvv.ifBlank { "•••" },
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun EmergencyRingingOverlay(
    onDismiss: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulseRed")
    val redPulseScale by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "redPulse"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.95f))
            .clickable(enabled = false) {},
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(24.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .background(MedicalEmergency.copy(alpha = 0.15f * redPulseScale), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .background(MedicalEmergency, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PhoneInTalk,
                        contentDescription = "Calling",
                        tint = Color.White,
                        modifier = Modifier.size(38.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "اتصال طوارئ نشط",
                color = MedicalEmergency,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "DIALING 911 EMERGENCY SERVICES",
                color = Color.White.copy(alpha = 0.7f),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 8.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "جاري إرسال موقعك الجغرافي وحالتك الصحية تلقائياً لغرفة العمليات لضمان أسرع استجابة طبية.",
                color = MedicalTextSecondary,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium,
                lineHeight = 22.sp
            )

            Spacer(modifier = Modifier.height(64.dp))

            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = MedicalSurfaceVariant),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth(0.7f)
                    .testTag("cancel_emergency_button")
            ) {
                Text(
                    text = "إنهاء المكالمة (End Call)",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
