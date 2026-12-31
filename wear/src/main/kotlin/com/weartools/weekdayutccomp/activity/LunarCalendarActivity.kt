package com.weartools.weekdayutccomp.activity

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.foundation.rotary.RotaryScrollableDefaults
import androidx.wear.compose.foundation.rotary.rotaryScrollable
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import com.weartools.weekdayutccomp.MainViewModel
import com.weartools.weekdayutccomp.theme.ComplicationsSuiteTheme
import com.weartools.weekdayutccomp.utils.LunarCalendarHelper
import com.weartools.weekdayutccomp.utils.LunarScript
import com.weartools.weekdayutccomp.utils.UpcomingEvent
import dagger.hilt.android.AndroidEntryPoint
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@AndroidEntryPoint
class LunarCalendarActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val viewModel = ViewModelProvider(this)[MainViewModel::class.java]
        setContent {
            val useDynamicColor = viewModel.preferences.collectAsState().value.useDynamicColor
            ComplicationsSuiteTheme(useDynamicColor = useDynamicColor) {
                LunarCalendarDetailScreen()
            }
        }
    }
}

@Composable
private fun LunarCalendarDetailScreen() {
    val context = LocalContext.current
    val script = remember(context) {
        LunarCalendarHelper.resolveScript(context.resources.configuration.locales[0])
    }
    val info = remember(script) {
        LunarCalendarHelper.getLunarDateInfo(LocalDate.now(), script)
    }

    val scrollState = rememberTransformingLazyColumnState()
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    val solarFormatter = remember { DateTimeFormatter.ofPattern("yyyy/MM/dd") }
    val shortDateFormatter = remember { DateTimeFormatter.ofPattern("MM/dd") }

    val nextTermLabel = if (script == LunarScript.SIMPLIFIED) "下一节气" else "下一節氣"
    val nextFestivalLabel = if (script == LunarScript.SIMPLIFIED) "下一节庆" else "下一節慶"
    val todayHighlight = remember(info) {
        buildList {
            if (info.festival != null) add(info.festival)
            if (info.solarTerm != null && info.solarTerm != info.festival) add(info.solarTerm)
        }.joinToString(" · ")
    }

    AppScaffold {
        ScreenScaffold(scrollState = scrollState) {
            TransformingLazyColumn(
                state = scrollState,
                contentPadding = PaddingValues(top = 28.dp, bottom = 48.dp, start = 14.dp, end = 14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxSize()
                    .rotaryScrollable(
                        RotaryScrollableDefaults.behavior(scrollableState = scrollState),
                        focusRequester = focusRequester
                    )
            ) {
                item {
                    Text(
                        text = info.solarDate.format(solarFormatter),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }

                item {
                    Text(
                        text = "${info.ganZhiYear}年（${info.zodiac}）",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.secondary,
                        textAlign = TextAlign.Center
                    )
                }

                item {
                    Text(
                        text = info.monthDayText,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                }

                if (todayHighlight.isNotEmpty()) {
                    item {
                        Text(
                            text = todayHighlight,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f))
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(4.dp))
                }

                item {
                    UpcomingEventRow(
                        label = nextTermLabel,
                        event = info.nextSolarTerm,
                        shortDateFormatter = shortDateFormatter
                    )
                }

                item {
                    UpcomingEventRow(
                        label = nextFestivalLabel,
                        event = info.nextFestival,
                        shortDateFormatter = shortDateFormatter
                    )
                }
            }
        }
    }
}

@Composable
private fun UpcomingEventRow(
    label: String,
    event: UpcomingEvent,
    shortDateFormatter: DateTimeFormatter
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = event.name,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "${event.daysUntil} 天",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = event.targetDate.format(shortDateFormatter),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
