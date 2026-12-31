package com.weartools.weekdayutccomp.utils

import com.tyme.solar.SolarDay
import java.time.LocalDate
import java.util.Locale

enum class LunarScript {
    TRADITIONAL,
    SIMPLIFIED
}

data class UpcomingEvent(
    val name: String,
    val targetDate: LocalDate,
    val daysUntil: Int
)

data class LunarDateInfo(
    val solarDate: LocalDate,
    val lunarYear: Int,
    val ganZhiYear: String,
    val zodiac: String,
    val lunarMonth: Int,
    val isLeapMonth: Boolean,
    val lunarDay: Int,
    val monthText: String,
    val dayText: String,
    val monthDayText: String,
    val solarTerm: String?,
    val festival: String?,
    val nextSolarTerm: UpcomingEvent,
    val nextFestival: UpcomingEvent
)

data class LunarComplicationText(
    val shortTitle: String,
    val shortText: String,
    val longTitle: String,
    val longText: String
)

object LunarCalendarHelper {

    private val SOLAR_TERMS_TRAD = arrayOf(
        "冬至", "小寒", "大寒", "立春", "雨水", "驚蟄",
        "春分", "清明", "穀雨", "立夏", "小滿", "芒種",
        "夏至", "小暑", "大暑", "立秋", "處暑", "白露",
        "秋分", "寒露", "霜降", "立冬", "小雪", "大雪"
    )

    private val SOLAR_TERMS_SIMP = arrayOf(
        "冬至", "小寒", "大寒", "立春", "雨水", "惊蛰",
        "春分", "清明", "谷雨", "立夏", "小满", "芒种",
        "夏至", "小暑", "大暑", "立秋", "处暑", "白露",
        "秋分", "寒露", "霜降", "立冬", "小雪", "大雪"
    )

    private val ZODIACS_TRAD = arrayOf(
        "鼠", "牛", "虎", "兔", "龍", "蛇",
        "馬", "羊", "猴", "雞", "狗", "豬"
    )

    private val ZODIACS_SIMP = arrayOf(
        "鼠", "牛", "虎", "兔", "龙", "蛇",
        "马", "羊", "猴", "鸡", "狗", "猪"
    )

    private val MONTH_NAMES = arrayOf(
        "正月", "二月", "三月", "四月", "五月", "六月",
        "七月", "八月", "九月", "十月", "十一月", "十二月"
    )

    private val DAY_NAMES = arrayOf(
        "初一", "初二", "初三", "初四", "初五", "初六", "初七", "初八", "初九", "初十",
        "十一", "十二", "十三", "十四", "十五", "十六", "十七", "十八", "十九", "二十",
        "廿一", "廿二", "廿三", "廿四", "廿五", "廿六", "廿七", "廿八", "廿九", "三十"
    )

    fun resolveScript(locale: Locale): LunarScript {
        if (!locale.language.equals("zh", ignoreCase = true)) {
            return LunarScript.TRADITIONAL
        }
        if (locale.script.equals("Hans", ignoreCase = true)) {
            return LunarScript.SIMPLIFIED
        }
        if (locale.script.isEmpty() && (
                locale.country.equals("CN", ignoreCase = true) ||
                locale.country.equals("SG", ignoreCase = true) ||
                locale.country.isEmpty()
            )
        ) {
            return LunarScript.SIMPLIFIED
        }
        return LunarScript.TRADITIONAL
    }

    fun getLunarDateInfo(
        date: LocalDate,
        script: LunarScript = LunarScript.TRADITIONAL
    ): LunarDateInfo {
        val solarDay = SolarDay.fromYmd(date.year, date.monthValue, date.dayOfMonth)
        val lunarDay = solarDay.lunarDay
        val lunarMonth = lunarDay.lunarMonth
        val lunarYear = lunarMonth.lunarYear

        // Use LunarYear's sixty-cycle so the year switches at 正月初一 (Lunar New Year), not 立春.
        val yearSixtyCycle = lunarYear.sixtyCycle
        val zodiacIndex = yearSixtyCycle.earthBranch.zodiac.index
        val zodiac = when (script) {
            LunarScript.TRADITIONAL -> ZODIACS_TRAD[zodiacIndex]
            LunarScript.SIMPLIFIED -> ZODIACS_SIMP[zodiacIndex]
        }

        val month = lunarMonth.month
        val isLeap = lunarMonth.isLeap
        val day = lunarDay.day
        val leapPrefix = when (script) {
            LunarScript.TRADITIONAL -> "閏"
            LunarScript.SIMPLIFIED -> "闰"
        }
        val monthText = (if (isLeap) leapPrefix else "") + MONTH_NAMES[month - 1]
        val dayText = DAY_NAMES[day - 1]
        val monthDayText = monthText + dayText

        val termDay = solarDay.termDay
        val solarTerm = if (termDay.dayIndex == 0) {
            solarTermName(termDay.solarTerm.index, script)
        } else {
            null
        }

        val festival = findFestival(solarDay, script)
        val nextSolarTerm = findNextSolarTerm(solarDay, script)
        val nextFestival = findNextFestival(solarDay, script)

        return LunarDateInfo(
            solarDate = date,
            lunarYear = lunarYear.year,
            ganZhiYear = yearSixtyCycle.name,
            zodiac = zodiac,
            lunarMonth = month,
            isLeapMonth = isLeap,
            lunarDay = day,
            monthText = monthText,
            dayText = dayText,
            monthDayText = monthDayText,
            solarTerm = solarTerm,
            festival = festival,
            nextSolarTerm = nextSolarTerm,
            nextFestival = nextFestival
        )
    }

    fun formatComplicationText(
        info: LunarDateInfo,
        script: LunarScript = LunarScript.TRADITIONAL
    ): LunarComplicationText {
        val longTitle = when (script) {
            LunarScript.TRADITIONAL -> "農曆"
            LunarScript.SIMPLIFIED -> "农历"
        }

        val highlight = info.festival ?: info.solarTerm
        val shortTitle: String
        val shortText: String
        if (highlight != null) {
            shortTitle = info.monthDayText
            shortText = highlight
        } else {
            shortTitle = info.monthText
            shortText = info.dayText
        }

        val longParts = buildList {
            add(info.monthDayText)
            if (info.festival != null) {
                add(info.festival)
            }
            if (info.solarTerm != null && info.solarTerm != info.festival) {
                add(info.solarTerm)
            }
        }

        return LunarComplicationText(
            shortTitle = shortTitle,
            shortText = shortText,
            longTitle = longTitle,
            longText = longParts.joinToString(" · ")
        )
    }

    private fun solarTermName(index: Int, script: LunarScript): String {
        return when (script) {
            LunarScript.TRADITIONAL -> SOLAR_TERMS_TRAD[index]
            LunarScript.SIMPLIFIED -> SOLAR_TERMS_SIMP[index]
        }
    }

    private fun findFestival(solarDay: SolarDay, script: LunarScript): String? {
        val tomorrowLunar = solarDay.next(1).lunarDay
        val tomorrowMonth = tomorrowLunar.lunarMonth
        if (!tomorrowMonth.isLeap && tomorrowMonth.month == 1 && tomorrowLunar.day == 1) {
            return "除夕"
        }

        val lunarDay = solarDay.lunarDay
        val lunarMonth = lunarDay.lunarMonth
        if (lunarMonth.isLeap) {
            return null
        }

        return when (lunarMonth.month to lunarDay.day) {
            1 to 1 -> if (script == LunarScript.TRADITIONAL) "春節" else "春节"
            1 to 15 -> "元宵"
            5 to 5 -> "端午"
            7 to 7 -> "七夕"
            7 to 15 -> "中元"
            8 to 15 -> "中秋"
            9 to 9 -> if (script == LunarScript.TRADITIONAL) "重陽" else "重阳"
            12 to 8 -> if (script == LunarScript.TRADITIONAL) "臘八" else "腊八"
            else -> null
        }
    }

    private fun findNextSolarTerm(solarDay: SolarDay, script: LunarScript): UpcomingEvent {
        var nextTerm = solarDay.termDay.solarTerm.next(1)
        var target = nextTerm.solarDay
        var daysUntil = target.subtract(solarDay)
        while (daysUntil <= 0) {
            nextTerm = nextTerm.next(1)
            target = nextTerm.solarDay
            daysUntil = target.subtract(solarDay)
        }
        return UpcomingEvent(
            name = solarTermName(nextTerm.index, script),
            targetDate = LocalDate.of(target.year, target.month, target.day),
            daysUntil = daysUntil
        )
    }

    private fun findNextFestival(solarDay: SolarDay, script: LunarScript): UpcomingEvent {
        for (offset in 1..400) {
            val candidate = solarDay.next(offset)
            val festival = findFestival(candidate, script)
            if (festival != null) {
                return UpcomingEvent(
                    name = festival,
                    targetDate = LocalDate.of(candidate.year, candidate.month, candidate.day),
                    daysUntil = offset
                )
            }
        }
        error("No lunar festival found within 400 days after $solarDay")
    }
}
