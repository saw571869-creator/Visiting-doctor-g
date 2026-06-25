package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.Doctor
import com.example.data.Localization
import com.example.ui.theme.*
import com.example.ui.viewmodel.AppViewModel

@Composable
fun HomeScreen(
    viewModel: AppViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsState()
    val lang = state.language
    var activeChatDoctorId by remember { mutableStateOf<Int?>(null) }

    // Temporary variables for booking
    var selectedDate by remember { mutableStateOf("2026-06-26") }
    var selectedTime by remember { mutableStateOf("11:00 AM") }

    // Temporary variables for payment
    var cardNumber by remember { mutableStateOf("") }
    var cardExpiry by remember { mutableStateOf("") }
    var cardCvv by remember { mutableStateOf("") }

    // Filtered doctor list
    val filteredDoctors = state.doctors.filter { doc ->
        val queryMatch = doc.localizedName(lang).contains(state.searchQuery, ignoreCase = true) ||
                doc.localizedSpecialty(lang).contains(state.searchQuery, ignoreCase = true)
        val specialtyMatch = state.selectedSpecialty == "all" || doc.specialtyKey == state.selectedSpecialty
        queryMatch && specialtyMatch
    }

    Box(modifier = modifier.fillMaxSize().background(MedicalBg)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Welcome Header Block
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            brush = androidx.compose.ui.graphics.Brush.linearGradient(
                                colors = listOf(MedicalSurface, MedicalSurfaceVariant)
                            )
                        )
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = if (lang == AppLanguage.AR) "مرحباً، أحمد" else "Welcome back, Ahmed",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MedicalTextPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (lang == AppLanguage.AR) "كيف يمكننا مساعدتك اليوم؟" else "How can we help you today?",
                                style = MaterialTheme.typography.bodySmall,
                                color = MedicalTextSecondary
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(MedicalPrimary.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.MedicalServices,
                                contentDescription = null,
                                tint = MedicalPrimaryBright,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }

            // Active Booking / Live Tracking Section
            item {
                AnimatedVisibility(
                    visible = state.activeVisit != null,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    state.activeVisit?.let { active ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MedicalSurface),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, MedicalPrimaryBright.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = Localization.getString("active_visit", lang),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MedicalPrimaryBright
                                        )
                                        Text(
                                            text = active.doctor.localizedName(lang),
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = MedicalTextPrimary
                                        )
                                    }

                                    // Pre-visit instant chat button
                                    Button(
                                        onClick = { activeChatDoctorId = active.doctor.id },
                                        colors = ButtonDefaults.buttonColors(containerColor = MedicalPrimary),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.testTag("chat_active_doctor_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Chat,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = Localization.getString("chat_now", lang),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // Live ETA & status indicators
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(MedicalSurfaceVariant.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text(
                                            text = Localization.getString("eta", lang),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MedicalTextSecondary
                                        )
                                        Text(
                                            text = "${active.etaMinutes} ${Localization.getString("minutes", lang)}",
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = MedicalSecondary
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = if (lang == AppLanguage.AR) "الموعد المجدول" else "Scheduled",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MedicalTextSecondary
                                        )
                                        Text(
                                            text = "${active.time} | ${active.date}",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MedicalTextPrimary
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Text(
                                    text = Localization.getString("live_tracking", lang),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MedicalTextSecondary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(bottom = 6.dp)
                                )

                                // Live Map simulation
                                SimulatedMapTracker(
                                    doctorLatOffset = active.doctorLat,
                                    doctorLngOffset = active.doctorLng,
                                    status = active.status,
                                    lang = lang,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }

            // Search Bar Component
            item {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = { viewModel.updateSearchQuery(it) },
                    placeholder = {
                        Text(
                            text = Localization.getString("search_placeholder", lang),
                            color = MedicalTextSecondary
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = MedicalPrimaryBright
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_bar"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MedicalPrimaryBright,
                        unfocusedBorderColor = MedicalSurfaceVariant,
                        focusedContainerColor = MedicalSurface,
                        unfocusedContainerColor = MedicalSurface,
                        focusedTextColor = MedicalTextPrimary,
                        unfocusedTextColor = MedicalTextPrimary
                    ),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            // Specialization Filter chips
            item {
                val filters = listOf(
                    "all" to Localization.getString("filter_all", lang),
                    "general" to Localization.getString("filter_general", lang),
                    "pediatric" to Localization.getString("filter_pediatric", lang),
                    "cardio" to Localization.getString("filter_cardio", lang),
                    "ortho" to Localization.getString("filter_ortho", lang)
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(filters) { (key, label) ->
                        val isSelected = state.selectedSpecialty == key
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(if (isSelected) MedicalPrimary else MedicalSurface)
                                .border(
                                    1.dp,
                                    if (isSelected) MedicalPrimaryBright else MedicalSurfaceVariant,
                                    RoundedCornerShape(20.dp)
                                )
                                .clickable { viewModel.selectSpecialty(key) }
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                                .testTag("filter_$key")
                        ) {
                            Text(
                                text = label,
                                color = if (isSelected) Color.White else MedicalTextPrimary,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }

            // List of available Doctors
            items(filteredDoctors) { doctor ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MedicalSurface),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("doctor_card_${doctor.id}")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Avatar block (uses a stylish letter icon)
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(
                                        brush = androidx.compose.ui.graphics.Brush.linearGradient(
                                            colors = listOf(MedicalPrimary, MedicalSecondary)
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(32.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = doctor.localizedName(lang),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MedicalTextPrimary
                                )
                                Text(
                                    text = doctor.localizedSpecialty(lang),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MedicalPrimaryBright,
                                    fontWeight = FontWeight.Medium
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                StarRatingBar(rating = doctor.rating)
                            }
                        }

                        Divider(
                            modifier = Modifier.padding(vertical = 12.dp),
                            color = MedicalSurfaceVariant.copy(alpha = 0.5f)
                        )

                        // Experience and Price indicators
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = Localization.getString("experience", lang),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MedicalTextSecondary
                                )
                                Text(
                                    text = "${doctor.experienceYears} ${Localization.getString("years", lang)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MedicalTextPrimary
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = Localization.getString("visit_price", lang),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MedicalTextSecondary
                                )
                                Text(
                                    text = "${doctor.price} ${Localization.getString("currency", lang)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MedicalSecondary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Action Buttons: Request Visit & Pre-Visit Chat
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { activeChatDoctorId = doctor.id },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("chat_button_${doctor.id}"),
                                border = ButtonDefaults.outlinedButtonBorder.copy(
                                    brush = androidx.compose.ui.graphics.SolidColor(MedicalPrimary)
                                ),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ChatBubbleOutline,
                                    contentDescription = null,
                                    tint = MedicalPrimaryBright,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = Localization.getString("chat_now", lang),
                                    color = MedicalTextPrimary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Button(
                                onClick = { viewModel.openBooking(doctor) },
                                modifier = Modifier
                                    .weight(1.3f)
                                    .testTag("book_button_${doctor.id}"),
                                colors = ButtonDefaults.buttonColors(containerColor = MedicalPrimary),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.HomeWork,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = Localization.getString("request_visit", lang),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // ==================== 1. BOOKING SHEET (DIALOG) ====================
        if (state.showBookingSheet && state.bookingDoctor != null) {
            val doc = state.bookingDoctor!!
            AlertDialog(
                onDismissRequest = { viewModel.closeBooking() },
                containerColor = MedicalSurface,
                title = {
                    Text(
                        text = Localization.getString("book_appointment", lang),
                        color = MedicalTextPrimary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "${Localization.getString("doctor", lang)} ${doc.localizedName(lang)}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MedicalPrimaryBright,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = Localization.getString("select_date", lang),
                            style = MaterialTheme.typography.bodySmall,
                            color = MedicalTextSecondary,
                            fontWeight = FontWeight.Bold
                        )
                        // Simple Interactive chips for date
                        val dates = listOf("2026-06-26", "2026-06-27", "2026-06-28")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            dates.forEach { date ->
                                val isDateSelected = selectedDate == date
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isDateSelected) MedicalPrimary else MedicalSurfaceVariant)
                                        .clickable { selectedDate = date }
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = date,
                                        color = if (isDateSelected) Color.White else MedicalTextPrimary,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
                        }

                        Text(
                            text = Localization.getString("select_time", lang),
                            style = MaterialTheme.typography.bodySmall,
                            color = MedicalTextSecondary,
                            fontWeight = FontWeight.Bold
                        )
                        // Simple chips for time slots
                        val times = listOf("09:00 AM", "11:30 AM", "04:00 PM")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            times.forEach { time ->
                                val isTimeSelected = selectedTime == time
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isTimeSelected) MedicalPrimary else MedicalSurfaceVariant)
                                        .clickable { selectedTime = time }
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = time,
                                        color = if (isTimeSelected) Color.White else MedicalTextPrimary,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { viewModel.openPayment(doc, selectedDate, selectedTime) },
                        colors = ButtonDefaults.buttonColors(containerColor = MedicalSecondary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("confirm_booking_btn")
                    ) {
                        Text(
                            text = Localization.getString("confirm_pay", lang),
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                dismissButton = {
                    TextButton(onClick = { viewModel.closeBooking() }) {
                        Text(text = Localization.getString("cancel", lang), color = MedicalEmergency)
                    }
                }
            )
        }

        // ==================== 2. SECURE PAYMENT GATEWAY SHEET ====================
        if (state.showPaymentSheet && state.bookingDoctor != null) {
            val doc = state.bookingDoctor!!
            AlertDialog(
                onDismissRequest = { viewModel.closePayment() },
                containerColor = MedicalSurface,
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = null,
                            tint = MedicalSecondary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = Localization.getString("secure_payment", lang),
                            color = MedicalTextPrimary,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CreditCardGraphic(
                            cardNumber = cardNumber,
                            expiry = cardExpiry,
                            cvv = cardCvv,
                            lang = lang
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        // Card number input
                        OutlinedTextField(
                            value = cardNumber,
                            onValueChange = { if (it.length <= 16) cardNumber = it },
                            placeholder = { Text(Localization.getString("card_number", lang), color = MedicalTextSecondary) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = MedicalTextPrimary,
                                unfocusedTextColor = MedicalTextPrimary,
                                focusedBorderColor = MedicalPrimaryBright,
                                unfocusedBorderColor = MedicalSurfaceVariant
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("payment_card_input")
                        )

                        // Expiry and CVV Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = cardExpiry,
                                onValueChange = { if (it.length <= 5) cardExpiry = it },
                                placeholder = { Text(Localization.getString("expiry_date", lang), color = MedicalTextSecondary) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = MedicalTextPrimary,
                                    unfocusedTextColor = MedicalTextPrimary,
                                    focusedBorderColor = MedicalPrimaryBright,
                                    unfocusedBorderColor = MedicalSurfaceVariant
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("payment_expiry_input")
                            )

                            OutlinedTextField(
                                value = cardCvv,
                                onValueChange = { if (it.length <= 3) cardCvv = it },
                                placeholder = { Text("CVV", color = MedicalTextSecondary) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = MedicalTextPrimary,
                                    unfocusedTextColor = MedicalTextPrimary,
                                    focusedBorderColor = MedicalPrimaryBright,
                                    unfocusedBorderColor = MedicalSurfaceVariant
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("payment_cvv_input")
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MedicalBg, RoundedCornerShape(8.dp))
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (lang == AppLanguage.AR) "المبلغ المستحق:" else "Total Amount Due:",
                                style = MaterialTheme.typography.bodySmall,
                                color = MedicalTextSecondary
                            )
                            Text(
                                text = "${doc.price} ${Localization.getString("currency", lang)}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MedicalSecondary
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { viewModel.processPayment(cardNumber, cardExpiry, cardCvv) },
                        colors = ButtonDefaults.buttonColors(containerColor = MedicalSecondary),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("submit_payment_btn")
                    ) {
                        Text(
                            text = Localization.getString("confirm_pay", lang),
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                dismissButton = {
                    TextButton(onClick = { viewModel.closePayment() }) {
                        Text(text = Localization.getString("cancel", lang), color = MedicalEmergency)
                    }
                }
            )
        }

        // ==================== 3. CHAT SHEET (DIALOG) ====================
        if (activeChatDoctorId != null) {
            val docId = activeChatDoctorId!!
            val doc = state.doctors.first { it.id == docId }
            var messageText by remember { mutableStateOf("") }
            val messages = state.chats[docId] ?: emptyList()

            AlertDialog(
                onDismissRequest = { activeChatDoctorId = null },
                containerColor = MedicalSurface,
                modifier = Modifier
                    .fillMaxWidth(0.95f)
                    .height(480.dp),
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(MedicalPrimary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Person, null, tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = doc.localizedName(lang),
                                style = MaterialTheme.typography.titleSmall,
                                color = MedicalTextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (lang == AppLanguage.AR) "نشط الآن للتشاور الأولي" else "Active now for consult",
                                style = MaterialTheme.typography.labelSmall,
                                color = MedicalSecondary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                },
                text = {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Messages display
                        LazyColumn(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .background(MedicalBg.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                .border(1.dp, MedicalSurfaceVariant, RoundedCornerShape(12.dp))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (messages.isEmpty()) {
                                item {
                                    Text(
                                        text = if (lang == AppLanguage.AR)
                                            "ابدأ الدردشة الاستشارية الفورية مع الطبيب وسيجيبك في غضون دقائق."
                                        else
                                            "Start instant consultation chat with the doctor. They will reply shortly.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MedicalTextSecondary,
                                        modifier = Modifier.padding(16.dp),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            } else {
                                items(messages) { msg ->
                                    val alignment = if (msg.isFromUser) Alignment.End else Alignment.Start
                                    val bg = if (msg.isFromUser) MedicalPrimary else MedicalSurfaceVariant
                                    val textColor = Color.White

                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalAlignment = alignment
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .clip(
                                                    RoundedCornerShape(
                                                        topStart = 12.dp,
                                                        topEnd = 12.dp,
                                                        bottomStart = if (msg.isFromUser) 12.dp else 0.dp,
                                                        bottomEnd = if (msg.isFromUser) 0.dp else 12.dp
                                                    )
                                                )
                                                .background(bg)
                                                .padding(10.dp)
                                                .widthIn(max = 200.dp)
                                        ) {
                                            Text(
                                                text = msg.messageText,
                                                color = textColor,
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }
                                        Text(
                                            text = msg.timestamp,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MedicalTextSecondary,
                                            modifier = Modifier.padding(top = 2.dp, start = 4.dp, end = 4.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Input field
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedTextField(
                                value = messageText,
                                onValueChange = { messageText = it },
                                placeholder = {
                                    Text(
                                        Localization.getString("chat_hint", lang),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MedicalTextSecondary
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("chat_input_text"),
                                textStyle = MaterialTheme.typography.bodySmall.copy(color = MedicalTextPrimary),
                                maxLines = 2,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MedicalPrimaryBright,
                                    unfocusedBorderColor = MedicalSurfaceVariant,
                                    focusedContainerColor = MedicalBg,
                                    unfocusedContainerColor = MedicalBg
                                )
                            )

                            IconButton(
                                onClick = {
                                    if (messageText.isNotBlank()) {
                                        viewModel.sendChatMessage(docId, messageText)
                                        messageText = ""
                                    }
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(MedicalSecondary, CircleShape)
                                    .testTag("chat_send_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Send,
                                    contentDescription = "Send",
                                    tint = Color.White
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { activeChatDoctorId = null }) {
                        Text(text = if (lang == AppLanguage.AR) "إغلاق" else "Close", color = MedicalPrimaryBright)
                    }
                }
            )
        }

        // ==================== 4. GENERAL NOTIFICATION ALERT DIALOG ====================
        if (state.showSuccessAlert != null) {
            val alertKey = state.showSuccessAlert!!
            AlertDialog(
                onDismissRequest = { viewModel.dismissAlert() },
                containerColor = MedicalSurface,
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (alertKey == "payment_error") Icons.Default.Error else Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = if (alertKey == "payment_error") MedicalEmergency else MedicalSecondary,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (lang == AppLanguage.AR) "إشعار التطبيق" else "App Notification",
                            color = MedicalTextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                text = {
                    Text(
                        text = Localization.getString(alertKey, lang),
                        color = MedicalTextPrimary,
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                confirmButton = {
                    Button(
                        onClick = { viewModel.dismissAlert() },
                        colors = ButtonDefaults.buttonColors(containerColor = MedicalPrimary)
                    ) {
                        Text(text = if (lang == AppLanguage.AR) "موافق" else "OK", fontWeight = FontWeight.Bold)
                    }
                }
            )
        }
    }
}
