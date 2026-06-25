package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.Localization
import com.example.ui.theme.*
import com.example.ui.viewmodel.AppViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainContainer(
    viewModel: AppViewModel
) {
    val state by viewModel.state.collectAsState()
    val lang = state.language
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = true,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = MedicalSurface,
                modifier = Modifier.width(280.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                                colors = listOf(MedicalPrimary, MedicalSurface)
                            )
                        )
                        .padding(24.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.MedicalServices,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = Localization.getString("drawer_title", lang),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Text(
                        text = Localization.getString("drawer_subtitle", lang),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Drawer navigation links
                val drawerTabs = listOf(
                    "home" to Triple(Icons.Default.Home, Localization.getString("nav_home", lang), "drawer_home_btn"),
                    "profile" to Triple(Icons.Default.AccountCircle, Localization.getString("nav_profile", lang), "drawer_profile_btn"),
                    "sports" to Triple(Icons.Default.DirectionsRun, Localization.getString("nav_sports", lang), "drawer_sports_btn"),
                    "settings" to Triple(Icons.Default.Settings, Localization.getString("nav_settings", lang), "drawer_settings_btn")
                )

                drawerTabs.forEach { (tabKey, info) ->
                    val (icon, label, tag) = info
                    val isSelected = state.currentTab == tabKey
                    NavigationDrawerItem(
                        label = { Text(text = label, fontWeight = FontWeight.Bold) },
                        selected = isSelected,
                        onClick = {
                            viewModel.setTab(tabKey)
                            scope.launch { drawerState.close() }
                        },
                        icon = { Icon(imageVector = icon, contentDescription = null) },
                        colors = NavigationDrawerItemDefaults.colors(
                            selectedContainerColor = MedicalPrimary.copy(alpha = 0.2f),
                            selectedIconColor = MedicalPrimaryBright,
                            selectedTextColor = MedicalPrimaryBright,
                            unselectedContainerColor = Color.Transparent,
                            unselectedIconColor = MedicalTextSecondary,
                            unselectedTextColor = MedicalTextPrimary
                        ),
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                            .testTag(tag)
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                // Bottom Drawer Action: Emergency Direct Trigger
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MedicalEmergency.copy(alpha = 0.1f))
                        .clickable {
                            scope.launch { drawerState.close() }
                            viewModel.showEmergencyConfirmation(true)
                        }
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.PhoneInTalk,
                            contentDescription = null,
                            tint = MedicalEmergency,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = Localization.getString("emergency_bar", lang),
                            color = MedicalEmergency,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                Column {
                    // 1. TOP EMERGENCY RED BANNER (شريط علوي اتصال طوارئ 911)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MedicalEmergency)
                            .clickable { viewModel.showEmergencyConfirmation(true) }
                            .padding(vertical = 10.dp, horizontal = 16.dp)
                            .testTag("top_emergency_banner"),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Emergency Warning",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = Localization.getString("emergency_bar", lang).uppercase(),
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        )
                    }

                    // 2. PRIMARY NAVIGATION BAR
                    TopAppBar(
                        title = {
                            Text(
                                text = when (state.currentTab) {
                                    "home" -> Localization.getString("app_name", lang)
                                    "profile" -> Localization.getString("nav_profile", lang)
                                    "sports" -> Localization.getString("nav_sports", lang)
                                    "settings" -> Localization.getString("nav_settings", lang)
                                    else -> Localization.getString("app_name", lang)
                                },
                                fontWeight = FontWeight.Bold,
                                color = MedicalTextPrimary,
                                style = MaterialTheme.typography.titleMedium
                            )
                        },
                        navigationIcon = {
                            IconButton(
                                onClick = { scope.launch { drawerState.open() } },
                                modifier = Modifier.testTag("open_drawer_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Menu,
                                    contentDescription = "Open Drawer Menu",
                                    tint = MedicalPrimaryBright
                                )
                            }
                        },
                        actions = {
                            // Quick dynamic language toggle button top right
                            IconButton(
                                onClick = {
                                    val nextLang = if (lang == AppLanguage.AR) AppLanguage.EN else AppLanguage.AR
                                    viewModel.setLanguage(nextLang)
                                },
                                modifier = Modifier.testTag("quick_lang_btn")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .background(MedicalSurfaceVariant, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (lang == AppLanguage.AR) "EN" else "عربي",
                                        color = MedicalTextPrimary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = MedicalSurface)
                    )
                }
            },
            bottomBar = {
                // 3. BOTTOM NAVIGATION PILLS (أيقونات تنقل في الأسفل)
                NavigationBar(
                    containerColor = MedicalSurface,
                    modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                ) {
                    val bottomTabs = listOf(
                        "home" to Triple(Icons.Default.Home, Localization.getString("nav_home", lang), "bottom_home_btn"),
                        "profile" to Triple(Icons.Default.AccountCircle, Localization.getString("nav_profile", lang), "bottom_profile_btn"),
                        "sports" to Triple(Icons.Default.DirectionsRun, Localization.getString("nav_sports", lang), "bottom_sports_btn"),
                        "settings" to Triple(Icons.Default.Settings, Localization.getString("nav_settings", lang), "bottom_settings_btn")
                    )

                    bottomTabs.forEach { (tabKey, info) ->
                        val (icon, label, tag) = info
                        val isSelected = state.currentTab == tabKey
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = { viewModel.setTab(tabKey) },
                            icon = { Icon(imageVector = icon, contentDescription = label) },
                            label = {
                                Text(
                                    text = label,
                                    fontSize = 10.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color.White,
                                selectedTextColor = MedicalPrimaryBright,
                                indicatorColor = MedicalPrimary,
                                unselectedIconColor = MedicalTextSecondary,
                                unselectedTextColor = MedicalTextSecondary
                            ),
                            modifier = Modifier.testTag(tag)
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                // Switch Content depending on Tab selection state
                when (state.currentTab) {
                    "home" -> HomeScreen(viewModel = viewModel)
                    "profile" -> ProfileScreen(viewModel = viewModel)
                    "sports" -> SportsScreen(viewModel = viewModel)
                    "settings" -> SettingsScreen(viewModel = viewModel)
                    else -> HomeScreen(viewModel = viewModel)
                }
            }
        }

        // ==================== EMERGENCY ALERT CONFIRMATION DIALOG ====================
        if (state.showEmergencyDialog) {
            AlertDialog(
                onDismissRequest = { viewModel.showEmergencyConfirmation(false) },
                containerColor = MedicalSurface,
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = MedicalEmergency,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = Localization.getString("emergency_dialog_title", lang),
                            color = MedicalTextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                text = {
                    Text(
                        text = Localization.getString("emergency_dialog_body", lang),
                        color = MedicalTextPrimary,
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                confirmButton = {
                    Button(
                        onClick = { viewModel.triggerEmergencyCall() },
                        colors = ButtonDefaults.buttonColors(containerColor = MedicalEmergency),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("confirm_emergency_btn")
                    ) {
                        Text(
                            text = Localization.getString("call", lang),
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { viewModel.showEmergencyConfirmation(false) }
                    ) {
                        Text(
                            text = Localization.getString("cancel", lang),
                            color = MedicalPrimaryBright,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            )
        }

        // Active dialing simulator overlay
        AnimatedVisibility(
            visible = state.isEmergencyRinging,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            EmergencyRingingOverlay(
                onDismiss = { viewModel.stopEmergencyCall() }
            )
        }
    }
}
