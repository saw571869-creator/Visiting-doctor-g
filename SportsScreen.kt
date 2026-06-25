package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.Localization
import com.example.ui.theme.*
import com.example.ui.viewmodel.AppViewModel

@Composable
fun SportsScreen(
    viewModel: AppViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsState()
    val lang = state.language

    // Infinite heartbeat pulse scale animation
    val infiniteTransition = rememberInfiniteTransition(label = "pulseHeart")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    Box(modifier = modifier.fillMaxSize().background(MedicalBg)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Dashboard Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.DirectionsRun,
                        contentDescription = null,
                        tint = MedicalPrimaryBright,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = Localization.getString("health_tracker", lang),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MedicalTextPrimary
                    )
                }
            }

            // Steps Progress Circular Ring
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MedicalSurface),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MedicalPrimary.copy(alpha = 0.15f), RoundedCornerShape(16.dp))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = Localization.getString("steps", lang),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MedicalTextPrimary
                        )
                        Text(
                            text = Localization.getString("steps_goal", lang),
                            style = MaterialTheme.typography.bodySmall,
                            color = MedicalTextSecondary
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        // Drawing Steps Circle using Canvas
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(160.dp)
                        ) {
                            val targetSteps = 10000f
                            val currentSteps = state.steps.toFloat()
                            val progressSweep = (currentSteps / targetSteps) * 360f

                            Canvas(modifier = Modifier.size(150.dp)) {
                                // Background circle ring
                                drawCircle(
                                    color = MedicalSurfaceVariant,
                                    radius = size.minDimension / 2,
                                    style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
                                )

                                // Foreground progress ring
                                drawArc(
                                    color = MedicalPrimaryBright,
                                    startAngle = -90f,
                                    sweepAngle = progressSweep,
                                    useCenter = false,
                                    style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
                                )
                            }

                            // Inner label texts
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Default.DirectionsWalk,
                                    contentDescription = null,
                                    tint = MedicalPrimaryBright,
                                    modifier = Modifier.size(28.dp)
                                )
                                Text(
                                    text = "%,d".format(state.steps),
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MedicalTextPrimary
                                )
                                Text(
                                    text = if (lang == AppLanguage.AR) "خطوة" else "steps",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MedicalTextSecondary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = if (lang == AppLanguage.AR) "أحسنت! قطعت %d%% من هدفك اليوم.".format((state.steps / 100f).toInt()) else "Well done! You hit %d%% of your goal today.".format((state.steps / 100f).toInt()),
                            style = MaterialTheme.typography.bodySmall,
                            color = MedicalSecondary,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // Vitals Row: Heart Rate & Calories Burned
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Heart Rate Pulsing Card
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MedicalSurface),
                        modifier = Modifier
                            .weight(1f)
                            .height(140.dp)
                            .border(1.dp, MedicalPrimary.copy(alpha = 0.1f), RoundedCornerShape(16.dp)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(MedicalEmergency.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Favorite,
                                    contentDescription = null,
                                    tint = MedicalEmergency,
                                    modifier = Modifier
                                        .size(24.dp)
                                        .size(24.dp * pulseScale) // Heartbeat visual pulse!
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = Localization.getString("heart_rate", lang),
                                style = MaterialTheme.typography.labelSmall,
                                color = MedicalTextSecondary,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = "${state.heartRate} BPM",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MedicalTextPrimary
                            )
                        }
                    }

                    // Calories Card
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MedicalSurface),
                        modifier = Modifier
                            .weight(1f)
                            .height(140.dp)
                            .border(1.dp, MedicalPrimary.copy(alpha = 0.1f), RoundedCornerShape(16.dp)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(MedicalAccent.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = MedicalAccent,
                                    modifier = Modifier.size(24.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = Localization.getString("calories", lang),
                                style = MaterialTheme.typography.labelSmall,
                                color = MedicalTextSecondary,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = "${state.calories} ${Localization.getString("kcal", lang)}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MedicalTextPrimary
                            )
                        }
                    }
                }
            }

            // Sync Biometrics Card with Doctor Action
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MedicalSurface),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MedicalPrimary.copy(alpha = 0.15f), RoundedCornerShape(16.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Sync,
                            contentDescription = null,
                            tint = MedicalPrimaryBright,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (lang == AppLanguage.AR) "مشاركة البيانات الطبية مع طبيبك" else "Share Sports Data with Doctor",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MedicalTextPrimary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (lang == AppLanguage.AR) "يساعد هذا الإجراء طبيبك على تتبع معدلات نشاطك ونبضات قلبك بدقة قبل الزيارة المنزلية." else "This enables your visiting doctor to monitor your live vitals and steps metrics to tailor diagnostics.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MedicalTextSecondary,
                            textAlign = TextAlign.Center,
                            lineHeight = 16.sp
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = { viewModel.syncSportsData() },
                            colors = ButtonDefaults.buttonColors(containerColor = MedicalPrimary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("sync_health_data_btn")
                        ) {
                            Icon(imageVector = Icons.Default.CloudUpload, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = Localization.getString("sync_doctor", lang),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Processing overlay during synchronization
        if (state.isSyncingSports) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.85f)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator(
                        color = MedicalPrimaryBright,
                        strokeWidth = 4.dp,
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = if (lang == AppLanguage.AR) "جاري تشفير ومزامنة مؤشرات الصحة..." else "Encrypting & sharing health vitals...",
                        color = Color.White,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
