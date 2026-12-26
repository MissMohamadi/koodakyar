package com.example.data

object ClinicConstants {
    const val CLINIC_NAME = "مطب کودک‌یار"
    const val DOCTOR_NAME = "دکتر مریم رضایی"
    const val SECRETARY_NAME = "سارا مرادی"

    const val PARENT_KARIMI_KEY = "parent_karimi"
    const val PARENT_KARIMI_NAME = "خانواده کریمی"

    const val SEED_PARENT_AHMADI_UID = "seed_parent_ahmadi"
    const val SEED_PARENT_AHMADI_NAME = "خانواده احمدی"

    const val SEED_PARENT_HOSSEINI_UID = "seed_parent_hosseini"
    const val SEED_PARENT_HOSSEINI_NAME = "خانواده حسینی"

    val BLOOD_TYPES = listOf("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-", "unknown")

    fun bloodTypeLabel(code: String): String =
        if (code == "unknown") "نامشخص" else code

    data class DefaultVaccineSeed(
        val id: String,
        val name: String,
        val targetAgeMonths: Int,
        val doseLabel: String,
        val description: String,
        val sortOrder: Int,
    )

    // Iran-inspired sample vaccine schedule — clearly marked as sample data until verified by doctor
    val SAMPLE_VACCINE_TEMPLATES = listOf(
        DefaultVaccineSeed("vac_birth_bcg", "ب‌ث‌ژ (BCG)", 0, "بدو تولد", "پیشگیری از سل — نیاز به تأیید پزشک", 1),
        DefaultVaccineSeed("vac_birth_hepb", "هپاتیت ب", 0, "بدو تولد", "نوبت صفر هپاتیت ب — نیاز به تأیید پزشک", 2),
        DefaultVaccineSeed("vac_birth_opv", "فلج اطفال خوراکی (OPV)", 0, "بدو تولد", "قطره بدو تولد — نیاز به تأیید پزشک", 3),
        DefaultVaccineSeed("vac_2m_penta", "پنتاوالان (پنج‌گانه)", 2, "۲ ماهگی", "نوبت اول — نیاز به تأیید پزشک", 4),
        DefaultVaccineSeed("vac_2m_opv", "فلج اطفال خوراکی (OPV)", 2, "۲ ماهگی", "نوبت اول — نیاز به تأیید پزشک", 5),
        DefaultVaccineSeed("vac_4m_penta", "پنتاوالان (پنج‌گانه)", 4, "۴ ماهگی", "نوبت دوم — نیاز به تأیید پزشک", 6),
        DefaultVaccineSeed("vac_4m_ipv", "فلج اطفال تزریقی (IPV)", 4, "۴ ماهگی", "نوبت چهار ماهگی — نیاز به تأیید پزشک", 7),
        DefaultVaccineSeed("vac_6m_penta", "پنتاوالان (پنج‌گانه)", 6, "۶ ماهگی", "نوبت سوم — نیاز به تأیید پزشک", 8),
        DefaultVaccineSeed("vac_12m_mmr", "MMR (سرخک، سرخجه، اوریون)", 12, "۱۲ ماهگی", "نوبت اول — نیاز به تأیید پزشک", 9),
        DefaultVaccineSeed("vac_18m_dtp", "سه‌گانه (DTP) یادآور", 18, "۱۸ ماهگی", "یادآور اول — نیاز به تأیید پزشک", 10),
        DefaultVaccineSeed("vac_18m_mmr", "MMR (سرخک، سرخجه، اوریون)", 18, "۱۸ ماهگی", "نوبت دوم — نیاز به تأیید پزشک", 11),
        DefaultVaccineSeed("vac_72m_dtp", "سه‌گانه (DTP) بدو مدرسه", 72, "۶ سالگی", "یادآور بدو ورود به مدرسه — نیاز به تأیید پزشک", 12),
    )

    val APPOINTMENT_REASONS = listOf(
        "معاینه و پایش رشد دوره‌ای",
        "واکسیناسیون",
        "تب و علائم سرماخوردگی",
        "مشاوره تغذیه کودک",
        "بررسی جواب آزمایش",
        "پیگیری ویزیت قبلی",
    )
}
