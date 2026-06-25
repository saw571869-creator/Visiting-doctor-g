package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.Localization
import com.example.ui.theme.*
import com.example.ui.viewmodel.AppViewModel

@Composable
fun SettingsScreen(
    viewModel: AppViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsState()
    val lang = state.language

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MedicalBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Section Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = null,
                    tint = MedicalPrimaryBright,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = Localization.getString("nav_settings", lang),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MedicalTextPrimary
                )
            }
        }

        // Language Switcher Options (تغيير اللغه)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MedicalSurface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MedicalPrimary.copy(alpha = 0.15f), RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Language,
                            contentDescription = null,
                            tint = MedicalPrimaryBright,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = Localization.getString("language_settings", lang),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MedicalTextPrimary
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Language toggles
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AppLanguage.values().forEach { languageOption ->
                            val isSelected = state.language == languageOption
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) MedicalPrimary else MedicalSurfaceVariant)
                                    .clickable { viewModel.setLanguage(languageOption) }
                                    .padding(vertical = 12.dp)
                                    .testTag("lang_toggle_${languageOption.code}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = languageOption.label,
                                        color = if (isSelected) Color.White else MedicalTextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Text(
                                        text = languageOption.code.uppercase(),
                                        color = if (isSelected) Color.White.copy(alpha = 0.7f) else MedicalTextSecondary,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Dark Mode State Configuration Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MedicalSurface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MedicalPrimary.copy(alpha = 0.15f), RoundedCornerShape(16.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.DarkMode,
                            contentDescription = null,
                            tint = MedicalPrimaryBright,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = Localization.getString("dark_mode", lang),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold,
                                color = MedicalTextPrimary
                            )
                            Text(
                                text = if (lang == AppLanguage.AR) "مثبت تلقائياً لحماية العينين" else "Fixed automatically for eye comfort",
                                style = MaterialTheme.typography.labelSmall,
                                color = MedicalTextSecondary
                            )
                        }
                    }

                    Switch(
                        checked = true,
                        onCheckedChange = {}, // Forced dark mode as requested
                        enabled = false,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = MedicalSecondary,
                            checkedTrackColor = MedicalPrimary.copy(alpha = 0.4f)
                        )
                    )
                }
            }
        }

        // Security Encryption Notice Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MedicalSurface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MedicalPrimary.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.VerifiedUser,
                            contentDescription = null,
                            tint = MedicalSecondary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (lang == AppLanguage.AR) "أمان البيانات والخصوصية" else "Data Privacy & Compliance",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MedicalTextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (lang == AppLanguage.AR) {
                            "تطبيق طبيب الزائر متوافق بالكامل مع المعايير الصحية العالمية لتشفير وحماية البيانات الطبية المشتركة. استشاراتك المنزلية وملفاتك الحيوية سرية وآمنة بالكامل."
                        } else {
                            "Visitor Doctor is fully HIPAA compliant. Your clinical parameters, chats, payments, and digital reports are end-to-end encrypted for secure clinical consultation."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MedicalTextSecondary,
                        lineHeight = 18.sp
                    )
                }
            }
        }

        // App Information Footer
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = Localization.getString("app_name", lang),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MedicalPrimaryBright
                )
                Text(
                    text = "v1.0.0 (Stable Release) • AI Studio",
                    style = MaterialTheme.typography.labelSmall,
                    color = MedicalTextSecondary
                )
            }
        }
    }
}
