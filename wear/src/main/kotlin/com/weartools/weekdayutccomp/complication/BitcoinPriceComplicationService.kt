/*
 * Copyright (C) 2024-2026 amoledwatchfacesâ„¢
 *
 * Licensed under the GNU General Public License v3.0 (GPLv3)
 * You may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.gnu.org/licenses/gpl-3.0.html
 */
package com.weartools.weekdayutccomp.complication

import android.content.ComponentName
import android.content.ContentValues.TAG
import android.graphics.drawable.Icon.createWithResource
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.wear.watchface.complications.data.ComplicationData
import androidx.wear.watchface.complications.data.ComplicationText
import androidx.wear.watchface.complications.data.ComplicationType
import androidx.wear.watchface.complications.data.LongTextComplicationData
import androidx.wear.watchface.complications.data.MonochromaticImage
import androidx.wear.watchface.complications.data.PlainComplicationText
import androidx.wear.watchface.complications.data.RangedValueComplicationData
import androidx.wear.watchface.complications.data.ShortTextComplicationData
import androidx.wear.watchface.complications.datasource.ComplicationRequest
import androidx.wear.watchface.complications.datasource.SuspendingComplicationDataSourceService
import com.weartools.weekdayutccomp.R.drawable
import com.weartools.weekdayutccomp.preferences.UserPreferences
import com.weartools.weekdayutccomp.preferences.UserPreferencesRepository
import com.weartools.weekdayutccomp.receiver.ComplicationTapBroadcastReceiver
import com.weartools.weekdayutccomp.receiver.ComplicationToggleArgs
import com.weartools.weekdayutccomp.utils.CryptoHelper
import com.weartools.weekdayutccomp.utils.counterCurrencySymbols
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import java.math.RoundingMode
import java.text.DecimalFormat
import javax.inject.Inject

@AndroidEntryPoint
class BitcoinPriceComplicationService : SuspendingComplicationDataSourceService() {

    @Inject
    lateinit var dataStore: DataStore<UserPreferences>
    private val preferences by lazy { UserPreferencesRepository(dataStore).getPreferences() }

    private var price = 0f
    private var highPrice = 0f
    private var lowPrice = 0f
    private var shortPattern = "#.#K"
    private var longPattern = "$#,###"

    override fun getPreviewData(type: ComplicationType): ComplicationData? {
        return when (type) {
            ComplicationType.SHORT_TEXT -> {
                ShortTextComplicationData.Builder(
                    text = PlainComplicationText.Builder(text = "45K").build(),
                    contentDescription = ComplicationText.EMPTY)
                    .setMonochromaticImage(MonochromaticImage.Builder(image = createWithResource(this, drawable.ic_btc)).build())
                    .build()
            }
            ComplicationType.LONG_TEXT -> {
                LongTextComplicationData.Builder(
                    text = PlainComplicationText.Builder(text = "$45,000").build(),
                    contentDescription = ComplicationText.EMPTY)
                    .setTitle(PlainComplicationText.Builder(text = "BTC").build())
                    .setMonochromaticImage(MonochromaticImage.Builder(createWithResource(this, drawable.ic_btc)).build())
                    .build()
            }
            ComplicationType.RANGED_VALUE -> {
                RangedValueComplicationData.Builder(
                    value = 75F,
                    min = 0F,
                    max = 100F,
                    contentDescription = ComplicationText.EMPTY)
                    .setText(PlainComplicationText.Builder(text = "45K").build())
                    .setMonochromaticImage(MonochromaticImage.Builder(createWithResource(this, drawable.ic_btc)).build())
                    .build()
            }
            else -> {null}
        }
    }

    override suspend fun onComplicationRequest(request: ComplicationRequest): ComplicationData? {
        val args = ComplicationToggleArgs(providerComponent = ComponentName(this, javaClass), complicationInstanceId = request.complicationInstanceId)
        val complicationPendingIntent = ComplicationTapBroadcastReceiver.getToggleIntent(context = this, args = args)

        val counterCurrency = preferences.first().counterCurrency
        val counterCurrencySymbol = counterCurrencySymbols[counterCurrency.ordinal]

        //GET CURRENT PRICE
        val bitcoinPrice = CryptoHelper.fetchBitcoinPrice(counterCurrency)
        if (bitcoinPrice != null){
            price = bitcoinPrice.last
            highPrice = bitcoinPrice.high
            lowPrice = bitcoinPrice.low
            dataStore.updateData { it.copy(priceBTC = bitcoinPrice.last) }
            shortPattern = if (price >= 100000) "#K" else "#.#K"
            longPattern = "$counterCurrencySymbol#,###"
        }
        else {
            price = preferences.first().priceBTC
            shortPattern = if (price >= 100000) "#K!" else "#.#K!"
            longPattern = "$counterCurrencySymbol#,###!"
        }
        val priceString =
            if (price >= 100000) { DecimalFormat(shortPattern).apply { RoundingMode.HALF_EVEN }.format(price/1000.0) }
            else if (price >= 1000) { DecimalFormat(shortPattern).apply { RoundingMode.HALF_UP }.format(price/1000.0) }
            else { DecimalFormat(shortPattern).format(price) }

        return when (request.complicationType) {

            ComplicationType.SHORT_TEXT -> {
                ShortTextComplicationData.Builder(
                    text = PlainComplicationText.Builder(text = priceString).build(),
                    contentDescription = PlainComplicationText.Builder(text = "BTC").build())
                    .setMonochromaticImage(MonochromaticImage.Builder(createWithResource(this, drawable.ic_btc)).build())
                    .setTapAction(complicationPendingIntent)
                    .build()
            }
            ComplicationType.LONG_TEXT -> {
                LongTextComplicationData.Builder(
                    text = PlainComplicationText.Builder(text = DecimalFormat(longPattern).format(price.toInt())).build(),
                    contentDescription = PlainComplicationText.Builder(text = "BTC").build())
                    .setTitle(PlainComplicationText.Builder(text = "BTC").build())
                    .setMonochromaticImage(MonochromaticImage.Builder(createWithResource(this, drawable.ic_btc)).build())
                    .setTapAction(complicationPendingIntent)
                    .build()
            }
            ComplicationType.RANGED_VALUE -> {
                val minPrice = minOf(lowPrice, highPrice).let { if (it.isFinite()) it else 0f }
                val maxPrice = maxOf(lowPrice, highPrice).let { if (it.isFinite()) it else minPrice }
                val rawValue = if (bitcoinPrice == null) minPrice else price
                val safeValue = if (rawValue.isFinite()) rawValue.coerceIn(minPrice, maxPrice) else minPrice
                RangedValueComplicationData.Builder(
                    value = safeValue,
                    min = minPrice,
                    max = maxPrice,
                    contentDescription = PlainComplicationText.Builder(text = "BTC").build())
                    .setText(PlainComplicationText.Builder(text = priceString).build())
                    .setMonochromaticImage(MonochromaticImage.Builder(createWithResource(this, drawable.ic_btc)).build())
                    .setTapAction(complicationPendingIntent)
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

