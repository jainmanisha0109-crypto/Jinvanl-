package com.example.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.cos
import kotlin.math.floor

data class PanchangInfo(
    val formattedDate: String,
    val liveClock: String,
    val sunrise: String,
    val sunset: String,
    val tithiHindi: String,
    val choghadiyaHindi: String,
    val choghadiyaQuality: String,
    val isAuspicious: Boolean
)

object PanchangCalculator {

    private val shuklaTithis = listOf(
        "शुक्ल प्रतिपदा", "शुक्ल द्वितीया", "शुक्ल तृतीया", "शुक्ल चतुर्थी", "शुक्ल पंचमी",
        "शुक्ल षष्ठी", "शुक्ल सप्तमी", "शुक्ल अष्टमी", "शुक्ल नवमी", "शुक्ल दशमी",
        "शुक्ल एकादशी", "शुक्ल द्वादशी", "शुक्ल त्रयोदशी", "शुक्ल चतुर्दशी", "पूर्णिमा"
    )

    private val krishnaTithis = listOf(
        "कृष्ण प्रतिपदा", "कृष्ण द्वितीया", "कृष्ण तृतीया", "कृष्ण चतुर्थी", "कृष्ण पंचमी",
        "कृष्ण षष्ठी", "कृष्ण सप्तमी", "कृष्ण अष्टमी", "कृष्ण नवमी", "कृष्ण दशमी",
        "कृष्ण एकादशी", "कृष्ण द्वादशी", "कृष्ण त्रयोदशी", "कृष्ण चतुर्दशी", "अमावस्या"
    )

    private data class ChoghadiyaSlot(
        val hindi: String,
        val quality: String,
        val auspicious: Boolean
    )

    private val udveg = ChoghadiyaSlot("उद्वेग", "Caution", false)
    private val chara = ChoghadiyaSlot("चर", "Good", true)
    private val labh = ChoghadiyaSlot("लाभ", "Gain · Auspicious", true)
    private val amrit = ChoghadiyaSlot("अमृत", "Best · Auspicious", true)
    private val kaal = ChoghadiyaSlot("काल", "Avoid", false)
    private val shubh = ChoghadiyaSlot("शुभ", "Auspicious", true)
    private val rog = ChoghadiyaSlot("रोग", "Caution", false)

    // Standard Vedic weekday day-Choghadiya sequences (Sunday=1 .. Saturday=7)
    private val dayChoghadiyaByWeekday = mapOf(
        Calendar.SUNDAY to listOf(udveg, chara, labh, amrit, kaal, shubh, rog, udveg),
        Calendar.MONDAY to listOf(amrit, kaal, shubh, rog, udveg, chara, labh, amrit),
        Calendar.TUESDAY to listOf(rog, udveg, chara, labh, amrit, kaal, shubh, rog),
        Calendar.WEDNESDAY to listOf(labh, amrit, kaal, shubh, rog, udveg, chara, labh),
        Calendar.THURSDAY to listOf(shubh, rog, udveg, chara, labh, amrit, kaal, shubh),
        Calendar.FRIDAY to listOf(chara, labh, amrit, kaal, shubh, rog, udveg, chara),
        Calendar.SATURDAY to listOf(kaal, shubh, rog, udveg, chara, labh, amrit, kaal)
    )

    private val nightChoghadiyaByWeekday = mapOf(
        Calendar.SUNDAY to listOf(shubh, amrit, chara, rog, kaal, labh, udveg, shubh),
        Calendar.MONDAY to listOf(chara, rog, kaal, labh, udveg, shubh, amrit, chara),
        Calendar.TUESDAY to listOf(kaal, labh, udveg, shubh, amrit, chara, rog, kaal),
        Calendar.WEDNESDAY to listOf(udveg, shubh, amrit, chara, rog, kaal, labh, udveg),
        Calendar.THURSDAY to listOf(amrit, chara, rog, kaal, labh, udveg, shubh, amrit),
        Calendar.FRIDAY to listOf(rog, kaal, labh, udveg, shubh, amrit, chara, rog),
        Calendar.SATURDAY to listOf(labh, udveg, shubh, amrit, chara, rog, kaal, labh)
    )

    fun now(): PanchangInfo {
        val cal = Calendar.getInstance()
        val nowDate = cal.time
        val dateFormat = SimpleDateFormat("EEEE, dd MMMM yyyy", Locale.ENGLISH)
        val clockFormat = SimpleDateFormat("hh:mm:ss a", Locale.ENGLISH)

        // Seasonal Sunrise/Sunset approximation for India (~23°N)
        val dayOfYear = cal.get(Calendar.DAY_OF_YEAR)
        val seasonalShiftMins = (42.0 * cos(2.0 * Math.PI * (dayOfYear - 172) / 365.0)).toInt()
        val sunriseTotalMins = 6 * 60 + 18 - seasonalShiftMins / 2
        val sunsetTotalMins = 18 * 60 + 12 + seasonalShiftMins / 2

        val sunriseStr = formatMinutes(sunriseTotalMins)
        val sunsetStr = formatMinutes(sunsetTotalMins)

        // Approximate synodic lunar cycle (known New Moon: 2024-01-11 11:57 UTC)
        val referenceNewMoonMs = 1704974220000L
        val synodicMonthMs = 29.53058867 * 24.0 * 3600.0 * 1000.0
        val elapsedMs = nowDate.time - referenceNewMoonMs
        val cyclePos = ((elapsedMs % synodicMonthMs) + synodicMonthMs) % synodicMonthMs
        val tithiIndex = floor((cyclePos / synodicMonthMs) * 30.0).toInt().coerceIn(0, 29)
        val tithiHindi = if (tithiIndex < 15) {
            shuklaTithis[tithiIndex]
        } else {
            krishnaTithis[tithiIndex - 15]
        }

        val currentMins = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
        val choghadiya = if (currentMins in sunriseTotalMins until sunsetTotalMins) {
            val dayDuration = (sunsetTotalMins - sunriseTotalMins).coerceAtLeast(1)
            val slot = (((currentMins - sunriseTotalMins) * 8) / dayDuration).coerceIn(0, 7)
            (dayChoghadiyaByWeekday[dayOfWeek] ?: dayChoghadiyaByWeekday.getValue(Calendar.SUNDAY))[slot]
        } else {
            val nightStart = sunsetTotalMins
            val minutesAfterSunset = if (currentMins >= nightStart) {
                currentMins - nightStart
            } else {
                (24 * 60 - nightStart) + currentMins
            }
            val nightDuration = (24 * 60 - (sunsetTotalMins - sunriseTotalMins)).coerceAtLeast(1)
            val slot = ((minutesAfterSunset * 8) / nightDuration).coerceIn(0, 7)
            (nightChoghadiyaByWeekday[dayOfWeek] ?: nightChoghadiyaByWeekday.getValue(Calendar.SUNDAY))[slot]
        }

        return PanchangInfo(
            formattedDate = dateFormat.format(nowDate),
            liveClock = clockFormat.format(nowDate).lowercase(Locale.ENGLISH),
            sunrise = sunriseStr,
            sunset = sunsetStr,
            tithiHindi = tithiHindi,
            choghadiyaHindi = choghadiya.hindi,
            choghadiyaQuality = choghadiya.quality,
            isAuspicious = choghadiya.auspicious
        )
    }

    private fun formatMinutes(totalMinutes: Int): String {
        val h24 = (totalMinutes / 60).coerceIn(0, 23)
        val mins = (totalMinutes % 60).coerceIn(0, 59)
        val amPm = if (h24 < 12) "AM" else "PM"
        val h12 = when {
            h24 == 0 -> 12
            h24 > 12 -> h24 - 12
            else -> h24
        }
        return String.format(Locale.ENGLISH, "%02d:%02d %s", h12, mins, amPm)
    }

    fun todayEpochDay(): Long {
        val cal = Calendar.getInstance()
        val year = cal.get(Calendar.YEAR)
        val dayOfYear = cal.get(Calendar.DAY_OF_YEAR)
        return year * 400L + dayOfYear
    }
}
