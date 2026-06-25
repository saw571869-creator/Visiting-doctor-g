package com.example.data

data class Review(
    val reviewerNameAr: String,
    val reviewerNameEn: String,
    val rating: Float,
    val commentAr: String,
    val commentEn: String
)

data class Doctor(
    val id: Int,
    val nameAr: String,
    val nameEn: String,
    val specialtyAr: String,
    val specialtyEn: String,
    val specialtyKey: String, // "general", "pediatric", "cardio", "ortho"
    val rating: Float,
    val experienceYears: Int,
    val price: Double,
    val reviews: List<Review>,
    val lat: Float, // offset from center
    val lng: Float  // offset from center
) {
    fun localizedName(lang: AppLanguage) = if (lang == AppLanguage.AR) nameAr else nameEn
    fun localizedSpecialty(lang: AppLanguage) = if (lang == AppLanguage.AR) specialtyAr else specialtyEn
}

data class MedicalReport(
    val id: String,
    val doctorNameAr: String,
    val doctorNameEn: String,
    val date: String,
    val diagnosisAr: String,
    val diagnosisEn: String,
    val prescriptionsAr: String,
    val prescriptionsEn: String
) {
    fun localizedDoctor(lang: AppLanguage) = if (lang == AppLanguage.AR) doctorNameAr else doctorNameEn
    fun localizedDiagnosis(lang: AppLanguage) = if (lang == AppLanguage.AR) diagnosisAr else diagnosisEn
    fun localizedPrescriptions(lang: AppLanguage) = if (lang == AppLanguage.AR) prescriptionsAr else prescriptionsEn
}

object DoctorDataSource {
    val doctors = listOf(
        Doctor(
            id = 1,
            nameAr = "د. سليمان الفوزان",
            nameEn = "Dr. Sulaiman Al-Fawzan",
            specialtyAr = "استشاري طب الأسرة والطب العام",
            specialtyEn = "Consultant Family Medicine & GP",
            specialtyKey = "general",
            rating = 4.9f,
            experienceYears = 15,
            price = 150.0,
            reviews = listOf(
                Review("فهد الحربي", "Fahad Al-Harbi", 5f, "طبيب ممتاز ومتعاون جداً، وصل في الموعد وقدم فحصاً دقيقاً.", "Excellent doctor, arrived right on time and provided thorough examination."),
                Review("سارة عبد الله", "Sarah Abdullah", 4.8f, "زيارة منزلية مريحة جداً وتوفير ممتاز للوقت.", "Very convenient home visit, saved a lot of travel time.")
            ),
            lat = -0.015f,
            lng = 0.012f
        ),
        Doctor(
            id = 2,
            nameAr = "د. ليلى الشمري",
            nameEn = "Dr. Layla Al-Shammari",
            specialtyAr = "أخصائية طب الأطفال وحديثي الولادة",
            specialtyEn = "Pediatrician Specialist",
            specialtyKey = "pediatric",
            rating = 4.8f,
            experienceYears = 10,
            price = 180.0,
            reviews = listOf(
                Review("أم خالد", "Um Khalid", 5f, "تعاملها رائع ولطيف مع الأطفال، طمأنتني على صحة طفلي.", "Wonderful and gentle with kids. Really put my mind at ease."),
                Review("محمد العنزي", "Mohammad Al-Anazi", 4.5f, "مستوى عالٍ من الرعاية والتشخيص ممتاز.", "High level of pediatric care, diagnosis was spot on.")
            ),
            lat = 0.020f,
            lng = -0.018f
        ),
        Doctor(
            id = 3,
            nameAr = "د. ياسر العتيبي",
            nameEn = "Dr. Yasser Al-Otaibi",
            specialtyAr = "استشاري أمراض القلب والأوعية الدموية",
            specialtyEn = "Consultant Cardiologist",
            specialtyKey = "cardio",
            rating = 4.95f,
            experienceYears = 18,
            price = 250.0,
            reviews = listOf(
                Review("أبو فهد", "Abu Fahad", 5f, "طبيب متمكن، أحضر معه جهاز تخطيط قلب متنقل وفحصني بدقة.", "Highly skilled cardiologist, brought a mobile ECG and checked me thoroughly.")
            ),
            lat = -0.008f,
            lng = -0.010f
        ),
        Doctor(
            id = 4,
            nameAr = "د. ريم الدوسري",
            nameEn = "Dr. Reem Al-Dawsari",
            specialtyAr = "استشارية جراحة العظام والمفاصل",
            specialtyEn = "Consultant Orthopedist",
            specialtyKey = "ortho",
            rating = 4.7f,
            experienceYears = 12,
            price = 220.0,
            reviews = listOf(
                Review("خالد الدوسري", "Khalid Al-Dawsari", 4.5f, "ممتازة جداً في تشخيص آلام الظهر والمفاصل ووصف العلاج المناسب.", "Very good in diagnosing joint and back pain and advising therapies.")
            ),
            lat = 0.011f,
            lng = 0.022f
        )
    )

    val initialReports = listOf(
        MedicalReport(
            id = "REP-3012",
            doctorNameAr = "د. سليمان الفوزان",
            doctorNameEn = "Dr. Sulaiman Al-Fawzan",
            date = "2026-06-10",
            diagnosisAr = "التهاب بسيط في الحلق وجفاف طفيف بسبب تقلبات الجو.",
            diagnosisEn = "Mild pharyngitis and mild dehydration due to weather fluctuations.",
            prescriptionsAr = "1. أموكسيسيلين 500 ملغ (3 مرات يومياً)\n2. مسكن بنادول عند الحاجة\n3. زيادة شرب السوائل الدافئة",
            prescriptionsEn = "1. Amoxicillin 500mg (3 times daily)\n2. Panadol 500mg as needed for fever\n3. Increase intake of warm fluids"
        ),
        MedicalReport(
            id = "REP-2854",
            doctorNameAr = "د. ريم الدوسري",
            doctorNameEn = "Dr. Reem Al-Dawsari",
            date = "2026-05-18",
            diagnosisAr = "التواء خفيف في الكاحل الأيمن مع تجمع سوائل بسيط.",
            diagnosisEn = "Mild right ankle sprain with slight fluid retention.",
            prescriptionsAr = "1. راحة تامة مع رفع الكاحل لأعلى\n2. استخدام كمادات باردة 20 دقيقة كل ساعتين\n3. مرهم مضاد للالتهاب ومسكن موضعي",
            prescriptionsEn = "1. Rest and elevate the ankle\n2. Ice pack compression for 20 mins every 2 hours\n3. Topical anti-inflammatory gel twice daily"
        )
    )
}
