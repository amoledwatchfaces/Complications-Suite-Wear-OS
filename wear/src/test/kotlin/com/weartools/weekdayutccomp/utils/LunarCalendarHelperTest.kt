package com.weartools.weekdayutccomp.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.util.Locale

class LunarCalendarHelperTest {

    @Test
    fun regularDayTraditional() {
        val date = LocalDate.of(2026, 12, 25)
        val info = LunarCalendarHelper.getLunarDateInfo(date, LunarScript.TRADITIONAL)

        assertEquals(date, info.solarDate)
        assertEquals("丙午", info.ganZhiYear)
        assertEquals("馬", info.zodiac)
        assertEquals(11, info.lunarMonth)
        assertEquals(false, info.isLeapMonth)
        assertEquals(17, info.lunarDay)
        assertEquals("十一月", info.monthText)
        assertEquals("十七", info.dayText)
        assertEquals("十一月十七", info.monthDayText)
        assertNull(info.solarTerm)
        assertNull(info.festival)

        val text = LunarCalendarHelper.formatComplicationText(info, LunarScript.TRADITIONAL)
        assertEquals("十一月", text.shortTitle)
        assertEquals("十七", text.shortText)
        assertEquals("丙午年", text.longTitle)
        assertEquals("十一月十七", text.longText)
    }

    @Test
    fun ganZhiYearSwitchesAtLunarNewYearNotLiChun() {
        val liChun = LunarCalendarHelper.getLunarDateInfo(LocalDate.of(2026, 2, 4), LunarScript.TRADITIONAL)
        assertEquals("乙巳", liChun.ganZhiYear)
        assertEquals("蛇", liChun.zodiac)
        assertEquals("立春", liChun.solarTerm)
        assertNull(liChun.festival)
        val liChunText = LunarCalendarHelper.formatComplicationText(liChun, LunarScript.TRADITIONAL)
        assertNull(liChunText.shortTitle)
        assertEquals("立春", liChunText.shortText)
        assertEquals("乙巳年", liChunText.longTitle)
        assertEquals("立春", liChunText.longText)

        val newYear = LunarCalendarHelper.getLunarDateInfo(LocalDate.of(2026, 2, 17), LunarScript.TRADITIONAL)
        assertEquals("丙午", newYear.ganZhiYear)
        assertEquals("馬", newYear.zodiac)
        assertEquals("春節", newYear.festival)
        val newYearText = LunarCalendarHelper.formatComplicationText(newYear, LunarScript.TRADITIONAL)
        assertNull(newYearText.shortTitle)
        assertEquals("春節", newYearText.shortText)
        assertEquals("丙午年", newYearText.longTitle)
        assertEquals("春節", newYearText.longText)
    }

    @Test
    fun eveOnSmallMonthAndLargeMonth() {
        val smallMonthEve = LunarCalendarHelper.getLunarDateInfo(LocalDate.of(2025, 1, 28), LunarScript.TRADITIONAL)
        assertEquals(12, smallMonthEve.lunarMonth)
        assertEquals(29, smallMonthEve.lunarDay)
        assertEquals("除夕", smallMonthEve.festival)

        val largeMonthEve = LunarCalendarHelper.getLunarDateInfo(LocalDate.of(2024, 2, 9), LunarScript.TRADITIONAL)
        assertEquals(12, largeMonthEve.lunarMonth)
        assertEquals(30, largeMonthEve.lunarDay)
        assertEquals("除夕", largeMonthEve.festival)
    }

    @Test
    fun leapMonthExcludesFestivalButKeepsSolarTerm() {
        val leapFirst = LunarCalendarHelper.getLunarDateInfo(LocalDate.of(2025, 7, 25), LunarScript.TRADITIONAL)
        assertTrue(leapFirst.isLeapMonth)
        assertEquals("閏六月", leapFirst.monthText)
        assertEquals("初一", leapFirst.dayText)
        assertNull(leapFirst.festival)
        val leapFirstText = LunarCalendarHelper.formatComplicationText(leapFirst, LunarScript.TRADITIONAL)
        assertEquals("閏六月", leapFirstText.shortTitle)
        assertEquals("初一", leapFirstText.shortText)
        assertEquals("乙巳年", leapFirstText.longTitle)
        assertEquals("閏六月初一", leapFirstText.longText)

        val leapWithTerm = LunarCalendarHelper.getLunarDateInfo(LocalDate.of(2025, 8, 7), LunarScript.TRADITIONAL)
        assertTrue(leapWithTerm.isLeapMonth)
        assertEquals("立秋", leapWithTerm.solarTerm)
        assertNull(leapWithTerm.festival)
        val termText = LunarCalendarHelper.formatComplicationText(leapWithTerm, LunarScript.TRADITIONAL)
        assertNull(termText.shortTitle)
        assertEquals("立秋", termText.shortText)
        assertEquals("乙巳年", termText.longTitle)
        assertEquals("立秋", termText.longText)

        val leapMid = LunarCalendarHelper.getLunarDateInfo(LocalDate.of(2025, 8, 8), LunarScript.TRADITIONAL)
        assertTrue(leapMid.isLeapMonth)
        assertEquals(15, leapMid.lunarDay)
        assertNull(leapMid.festival)
    }

    @Test
    fun festivalAndSolarTermOverlapPriority() {
        val info = LunarCalendarHelper.getLunarDateInfo(LocalDate.of(2015, 2, 19), LunarScript.TRADITIONAL)
        assertEquals("春節", info.festival)
        assertEquals("雨水", info.solarTerm)

        val text = LunarCalendarHelper.formatComplicationText(info, LunarScript.TRADITIONAL)
        assertNull(text.shortTitle)
        assertEquals("春節", text.shortText)
        assertEquals("乙未年", text.longTitle)
        assertEquals("春節 · 雨水", text.longText)
    }

    @Test
    fun qingMingAndDongZhiNoDuplication() {
        val qingMing = LunarCalendarHelper.getLunarDateInfo(LocalDate.of(2026, 4, 5), LunarScript.TRADITIONAL)
        assertEquals("清明", qingMing.solarTerm)
        assertNull(qingMing.festival)
        val qingMingText = LunarCalendarHelper.formatComplicationText(qingMing, LunarScript.TRADITIONAL)
        assertNull(qingMingText.shortTitle)
        assertEquals("清明", qingMingText.shortText)
        assertEquals("丙午年", qingMingText.longTitle)
        assertEquals("清明", qingMingText.longText)

        val dongZhi = LunarCalendarHelper.getLunarDateInfo(LocalDate.of(2026, 12, 22), LunarScript.TRADITIONAL)
        assertEquals("冬至", dongZhi.solarTerm)
        assertNull(dongZhi.festival)
        val dongZhiText = LunarCalendarHelper.formatComplicationText(dongZhi, LunarScript.TRADITIONAL)
        assertNull(dongZhiText.shortTitle)
        assertEquals("冬至", dongZhiText.shortText)
        assertEquals("丙午年", dongZhiText.longTitle)
        assertEquals("冬至", dongZhiText.longText)
    }

    @Test
    fun allNineClassicFestivalsTraditional() {
        val cases = listOf(
            LocalDate.of(2026, 2, 16) to "除夕",
            LocalDate.of(2026, 2, 17) to "春節",
            LocalDate.of(2026, 3, 3) to "元宵",
            LocalDate.of(2026, 6, 19) to "端午",
            LocalDate.of(2026, 8, 19) to "七夕",
            LocalDate.of(2026, 8, 27) to "中元",
            LocalDate.of(2026, 9, 25) to "中秋",
            LocalDate.of(2026, 10, 18) to "重陽",
            LocalDate.of(2027, 1, 15) to "臘八"
        )
        for ((date, expected) in cases) {
            val info = LunarCalendarHelper.getLunarDateInfo(date, LunarScript.TRADITIONAL)
            assertEquals("Festival mismatch on $date", expected, info.festival)
        }
    }

    @Test
    fun nextEventsAcrossYearAndOnEventDay() {
        val dec25 = LunarCalendarHelper.getLunarDateInfo(LocalDate.of(2026, 12, 25), LunarScript.TRADITIONAL)
        assertEquals(UpcomingEvent("小寒", LocalDate.of(2027, 1, 5), 11), dec25.nextSolarTerm)
        assertEquals(UpcomingEvent("臘八", LocalDate.of(2027, 1, 15), 21), dec25.nextFestival)

        val dongZhi = LunarCalendarHelper.getLunarDateInfo(LocalDate.of(2026, 12, 22), LunarScript.TRADITIONAL)
        assertEquals("小寒", dongZhi.nextSolarTerm.name)
        assertTrue(dongZhi.nextSolarTerm.daysUntil >= 14)

        val springFestival = LunarCalendarHelper.getLunarDateInfo(LocalDate.of(2026, 2, 17), LunarScript.TRADITIONAL)
        assertEquals("元宵", springFestival.nextFestival.name)
        assertEquals(14, springFestival.nextFestival.daysUntil)
    }

    @Test
    fun scriptResolutionAndSimplifiedMapping() {
        assertEquals(LunarScript.TRADITIONAL, LunarCalendarHelper.resolveScript(Locale.TAIWAN))
        assertEquals(LunarScript.TRADITIONAL, LunarCalendarHelper.resolveScript(Locale.forLanguageTag("zh-HK")))
        assertEquals(LunarScript.TRADITIONAL, LunarCalendarHelper.resolveScript(Locale.US))
        assertEquals(LunarScript.SIMPLIFIED, LunarCalendarHelper.resolveScript(Locale.SIMPLIFIED_CHINESE))
        assertEquals(LunarScript.SIMPLIFIED, LunarCalendarHelper.resolveScript(Locale.forLanguageTag("zh-Hans")))
        assertEquals(LunarScript.SIMPLIFIED, LunarCalendarHelper.resolveScript(Locale.forLanguageTag("zh")))

        assertEquals("惊蛰", LunarCalendarHelper.getLunarDateInfo(LocalDate.of(2026, 3, 5), LunarScript.SIMPLIFIED).solarTerm)
        assertEquals("谷雨", LunarCalendarHelper.getLunarDateInfo(LocalDate.of(2026, 4, 20), LunarScript.SIMPLIFIED).solarTerm)
        assertEquals("小满", LunarCalendarHelper.getLunarDateInfo(LocalDate.of(2026, 5, 21), LunarScript.SIMPLIFIED).solarTerm)
        assertEquals("芒种", LunarCalendarHelper.getLunarDateInfo(LocalDate.of(2026, 6, 5), LunarScript.SIMPLIFIED).solarTerm)
        assertEquals("处暑", LunarCalendarHelper.getLunarDateInfo(LocalDate.of(2026, 8, 23), LunarScript.SIMPLIFIED).solarTerm)

        val cny = LunarCalendarHelper.getLunarDateInfo(LocalDate.of(2026, 2, 17), LunarScript.SIMPLIFIED)
        assertEquals("春节", cny.festival)
        assertEquals("马", cny.zodiac)
        val cnyText = LunarCalendarHelper.formatComplicationText(cny, LunarScript.SIMPLIFIED)
        assertNull(cnyText.shortTitle)
        assertEquals("春节", cnyText.shortText)
        assertEquals("丙午年", cnyText.longTitle)
        assertEquals("春节", cnyText.longText)

        assertEquals("重阳", LunarCalendarHelper.getLunarDateInfo(LocalDate.of(2026, 10, 18), LunarScript.SIMPLIFIED).festival)
        assertEquals("腊八", LunarCalendarHelper.getLunarDateInfo(LocalDate.of(2027, 1, 15), LunarScript.SIMPLIFIED).festival)
        assertEquals("闰六月", LunarCalendarHelper.getLunarDateInfo(LocalDate.of(2025, 7, 25), LunarScript.SIMPLIFIED).monthText)
    }
}
