package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val isFromUser: Boolean,
    val messageText: String,
    val timestamp: String
)

data class ActiveVisit(
    val doctor: Doctor,
    val date: String,
    val time: String,
    val etaMinutes: Int,
    val doctorLat: Float,
    val doctorLng: Float,
    val status: String, // "on_way", "arrived"
    val isPaid: Boolean
)

data class AppState(
    val language: AppLanguage = AppLanguage.AR,
    val currentTab: String = "home", // "home", "profile", "sports", "settings"
    val doctors: List<Doctor> = DoctorDataSource.doctors,
    val searchQuery: String = "",
    val selectedSpecialty: String = "all", // "all", "general", "pediatric", "cardio", "ortho"
    val activeVisit: ActiveVisit? = null,
    val reports: List<MedicalReport> = DoctorDataSource.initialReports,
    
    // Chat state
    val chats: Map<Int, List<ChatMessage>> = mapOf(), // doctorId -> list of messages
    
    // Sports health state
    val steps: Int = 7542,
    val heartRate: Int = 72,
    val calories: Int = 312,
    
    // Dialog / UI state
    val showEmergencyDialog: Boolean = false,
    val isEmergencyRinging: Boolean = false,
    val showBookingSheet: Boolean = false,
    val bookingDoctor: Doctor? = null,
    val showPaymentSheet: Boolean = false,
    val showSuccessAlert: String? = null,
    val isSyncingSports: Boolean = false
)

class AppViewModel : ViewModel() {
    private val _state = MutableStateFlow(AppState())
    val state: StateFlow<AppState> = _state.asStateFlow()

    private var trackingJob: Job? = null
    private var healthSimulationJob: Job? = null

    init {
        startHealthSimulation()
    }

    fun setLanguage(lang: AppLanguage) {
        _state.update { it.copy(language = lang) }
    }

    fun setTab(tab: String) {
        _state.update { it.copy(currentTab = tab) }
    }

    fun updateSearchQuery(query: String) {
        _state.update { it.copy(searchQuery = query) }
    }

    fun selectSpecialty(specialty: String) {
        _state.update { it.copy(selectedSpecialty = specialty) }
    }

    fun showEmergencyConfirmation(show: Boolean) {
        _state.update { it.copy(showEmergencyDialog = show) }
    }

    fun triggerEmergencyCall() {
        viewModelScope.launch {
            _state.update { it.copy(showEmergencyDialog = false, isEmergencyRinging = true) }
            delay(4000) // Simulate calling for 4 seconds
            _state.update { it.copy(isEmergencyRinging = false) }
        }
    }

    fun stopEmergencyCall() {
        _state.update { it.copy(isEmergencyRinging = false) }
    }

    fun openBooking(doctor: Doctor) {
        _state.update { it.copy(bookingDoctor = doctor, showBookingSheet = true) }
    }

    fun closeBooking() {
        _state.update { it.copy(showBookingSheet = false, bookingDoctor = null) }
    }

    fun openPayment(doctor: Doctor, date: String, time: String) {
        // We temporarily store the pending details or transition directly to payment sheet
        _state.update { 
            it.copy(
                showBookingSheet = false,
                showPaymentSheet = true
            )
        }
    }

    fun closePayment() {
        _state.update { it.copy(showPaymentSheet = false) }
    }

    fun processPayment(cardNumber: String, expiry: String, cvv: String) {
        val currentDoctor = _state.value.bookingDoctor ?: return
        if (cardNumber.length < 16 || expiry.length < 4 || cvv.length < 3) {
            _state.update { it.copy(showSuccessAlert = "payment_error") }
            return
        }

        // Add pre-visit default chat messages
        val initialMessages = listOf(
            ChatMessage(isFromUser = true, messageText = Localization.getString("chat_preset_patient", _state.value.language), timestamp = getNowTime()),
            ChatMessage(isFromUser = false, messageText = Localization.getString("chat_preset_doctor", _state.value.language), timestamp = getNowTime(1))
        )

        _state.update { currentState ->
            val updatedChats = currentState.chats.toMutableMap()
            updatedChats[currentDoctor.id] = initialMessages

            currentState.copy(
                showPaymentSheet = false,
                activeVisit = ActiveVisit(
                    doctor = currentDoctor,
                    date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()),
                    time = "10:30 AM",
                    etaMinutes = 15,
                    doctorLat = currentDoctor.lat,
                    doctorLng = currentDoctor.lng,
                    status = "on_way",
                    isPaid = true
                ),
                chats = updatedChats,
                showSuccessAlert = "payment_success"
            )
        }
        startDoctorTrackingSimulation()
    }

    fun dismissAlert() {
        _state.update { it.copy(showSuccessAlert = null) }
    }

    fun sendChatMessage(doctorId: Int, messageText: String) {
        if (messageText.isBlank()) return

        val newMessage = ChatMessage(
            isFromUser = true,
            messageText = messageText,
            timestamp = getNowTime()
        )

        _state.update { currentState ->
            val currentChatList = currentState.chats[doctorId] ?: emptyList()
            val updatedChats = currentState.chats.toMutableMap()
            updatedChats[doctorId] = currentChatList + newMessage
            currentState.copy(chats = updatedChats)
        }

        // Simulate doctor quick reply
        viewModelScope.launch {
            delay(1500)
            val replyMessage = ChatMessage(
                isFromUser = false,
                messageText = if (_state.value.language == AppLanguage.AR) 
                    "تلقيت رسالتك، أنا أتابع حالتك وسأكون في موقعك في الموعد المحدد." 
                else 
                    "I received your message, I am monitoring your request and will arrive at your location as scheduled.",
                timestamp = getNowTime()
            )
            _state.update { currentState ->
                val currentChatList = currentState.chats[doctorId] ?: emptyList()
                val updatedChats = currentState.chats.toMutableMap()
                updatedChats[doctorId] = currentChatList + replyMessage
                currentState.copy(chats = updatedChats)
            }
        }
    }

    fun syncSportsData() {
        viewModelScope.launch {
            _state.update { it.copy(isSyncingSports = true) }
            delay(2000)
            _state.update { currentState ->
                // Add a simulated medical report generated by syncing metrics with Doctor!
                val newReportId = "REP-${(1000..9999).random()}"
                val currentLang = currentState.language
                val activeDocNameAr = currentState.activeVisit?.doctor?.nameAr ?: "د. سليمان الفوزان"
                val activeDocNameEn = currentState.activeVisit?.doctor?.nameEn ?: "Dr. Sulaiman Al-Fawzan"
                
                val syncedReport = MedicalReport(
                    id = newReportId,
                    doctorNameAr = activeDocNameAr,
                    doctorNameEn = activeDocNameEn,
                    date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()),
                    diagnosisAr = "تمت مزامنة مؤشرات اللياقة البدنية والقلب الحيوية. معدل النبض مستقر وضغط الدم ضمن الحدود الطبيعية. أحسنت في الحفاظ على معدل خطوات ممتاز.",
                    diagnosisEn = "Vital fitness and cardiac indicators synced. Pulse rate is stable and blood pressure within normal limits. Excellent job maintaining daily steps goal.",
                    prescriptionsAr = "الاستمرار في ممارسة رياضة المشي لـ 30 دقيقة يومياً والالتزام بنظام غذائي متزن.",
                    prescriptionsEn = "Continue walking 30 minutes daily and maintain a balanced, low-sodium diet."
                )

                currentState.copy(
                    isSyncingSports = false,
                    reports = listOf(syncedReport) + currentState.reports,
                    showSuccessAlert = "sync_success"
                )
            }
        }
    }

    private fun startDoctorTrackingSimulation() {
        trackingJob?.cancel()
        trackingJob = viewModelScope.launch {
            while (true) {
                delay(3000) // update every 3 seconds
                val currentVisit = _state.value.activeVisit ?: break
                if (currentVisit.etaMinutes > 1) {
                    val nextEta = currentVisit.etaMinutes - 1
                    // Interpolate coordinates closer to user location (0,0)
                    val nextLat = currentVisit.doctorLat * 0.8f
                    val nextLng = currentVisit.doctorLng * 0.8f
                    _state.update {
                        it.copy(
                            activeVisit = currentVisit.copy(
                                etaMinutes = nextEta,
                                doctorLat = nextLat,
                                doctorLng = nextLng,
                                status = "on_way"
                            )
                        )
                    }
                } else if (currentVisit.etaMinutes == 1) {
                    // Arrived!
                    _state.update {
                        it.copy(
                            activeVisit = currentVisit.copy(
                                etaMinutes = 0,
                                doctorLat = 0f,
                                doctorLng = 0f,
                                status = "arrived"
                            )
                        )
                    }
                    break
                }
            }
        }
    }

    private fun startHealthSimulation() {
        healthSimulationJob?.cancel()
        healthSimulationJob = viewModelScope.launch {
            while (true) {
                delay(5000) // subtly fluctuate heart rate and steps
                _state.update { currentState ->
                    val deltaSteps = (5..15).random()
                    val nextHr = (65..82).random()
                    val deltaCal = (deltaSteps * 0.04f).toInt()
                    currentState.copy(
                        steps = currentState.steps + deltaSteps,
                        heartRate = nextHr,
                        calories = currentState.calories + deltaCal
                    )
                }
            }
        }
    }

    private fun getNowTime(minuteOffset: Int = 0): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.MINUTE, minuteOffset)
        return SimpleDateFormat("hh:mm a", Locale.getDefault()).format(cal.time)
    }

    override fun onCleared() {
        super.onCleared()
        trackingJob?.cancel()
        healthSimulationJob?.cancel()
    }
}
