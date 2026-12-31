package com.weartools.weekdayutccomp.complication

import android.app.PendingIntent
import android.content.ContentValues.TAG
import android.content.Intent
import android.util.Log
import androidx.wear.watchface.complications.data.ComplicationData
import androidx.wear.watchface.complications.data.ComplicationText
import androidx.wear.watchface.complications.data.ComplicationType
import androidx.wear.watchface.complications.data.LongTextComplicationData
import androidx.wear.watchface.complications.data.PlainComplicationText
import androidx.wear.watchface.complications.data.ShortTextComplicationData
import androidx.wear.watchface.complications.datasource.ComplicationRequest
import androidx.wear.watchface.complications.datasource.SuspendingComplicationDataSourceService
import com.weartools.weekdayutccomp.R
import com.weartools.weekdayutccomp.activity.LunarCalendarActivity
import com.weartools.weekdayutccomp.utils.LunarCalendarHelper
import com.weartools.weekdayutccomp.utils.LunarScript
import java.time.LocalDate

class LunarDateComplicationService : SuspendingComplicationDataSourceService() {

    private fun openScreen(): PendingIntent {
        val intent = Intent(this, LunarCalendarActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    override fun getPreviewData(type: ComplicationType): ComplicationData? {
        val script = LunarCalendarHelper.resolveScript(resources.configuration.locales[0])
        val longTitle = if (script == LunarScript.SIMPLIFIED) "农历" else "農曆"

        return when (type) {
            ComplicationType.SHORT_TEXT -> {
                ShortTextComplicationData.Builder(
                    text = PlainComplicationText.Builder(text = "十六").build(),
                    contentDescription = ComplicationText.EMPTY
                )
                    .setTitle(PlainComplicationText.Builder(text = "十一月").build())
                    .build()
            }

            ComplicationType.LONG_TEXT -> {
                LongTextComplicationData.Builder(
                    text = PlainComplicationText.Builder(text = "五月初五 · 端午").build(),
                    contentDescription = ComplicationText.EMPTY
                )
                    .setTitle(PlainComplicationText.Builder(text = longTitle).build())
                    .build()
            }

            else -> null
        }
    }

    override suspend fun onComplicationRequest(request: ComplicationRequest): ComplicationData? {
        val script = LunarCalendarHelper.resolveScript(resources.configuration.locales[0])
        val info = LunarCalendarHelper.getLunarDateInfo(LocalDate.now(), script)
        val formatted = LunarCalendarHelper.formatComplicationText(info, script)
        val contentDescription = PlainComplicationText
            .Builder(text = getString(R.string.date_comp_lunar_name))
            .build()

        return when (request.complicationType) {
            ComplicationType.SHORT_TEXT -> {
                ShortTextComplicationData.Builder(
                    text = PlainComplicationText.Builder(text = formatted.shortText).build(),
                    contentDescription = contentDescription
                )
                    .setTitle(PlainComplicationText.Builder(text = formatted.shortTitle).build())
                    .setTapAction(openScreen())
                    .build()
            }

            ComplicationType.LONG_TEXT -> {
                LongTextComplicationData.Builder(
                    text = PlainComplicationText.Builder(text = formatted.longText).build(),
                    contentDescription = contentDescription
                )
                    .setTitle(PlainComplicationText.Builder(text = formatted.longTitle).build())
                    .setTapAction(openScreen())
                    .build()
            }

            else -> {
                if (Log.isLoggable(TAG, Log.WARN)) {
                    Log.w(TAG, "Unexpected complication type ${request.complicationType}")
                }
                null
            }
        }
    }
}
