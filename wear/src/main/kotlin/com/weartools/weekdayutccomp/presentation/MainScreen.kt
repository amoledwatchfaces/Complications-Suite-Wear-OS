package com.weartools.weekdayutccomp.presentation


import android.content.Intent
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddLocation
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.outlined.AttachMoney
import androidx.compose.material.icons.outlined.Euro
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.concurrent.futures.await
import androidx.core.net.toUri
import androidx.navigation.NavHostController
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.TransformingLazyColumnState
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.foundation.rotary.RotaryScrollableDefaults
import androidx.wear.compose.foundation.rotary.rotaryScrollable
import androidx.wear.compose.material3.AppCard
import androidx.wear.compose.material3.CheckboxButton
import androidx.wear.compose.material3.ConfirmationDialogDefaults
import androidx.wear.compose.material3.FailureConfirmationDialog
import androidx.wear.compose.material3.FilledTonalButton
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.ListHeader
import androidx.wear.compose.material3.ListSubHeader
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.OpenOnPhoneDialog
import androidx.wear.compose.material3.OpenOnPhoneDialogDefaults
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.SwitchButton
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.TitleCard
import androidx.wear.compose.material3.confirmationDialogCurvedText
import androidx.wear.compose.material3.lazy.TransformationSpec
import androidx.wear.compose.material3.lazy.transformedHeight
import androidx.wear.compose.material3.openOnPhoneDialogCurvedText
import androidx.wear.remote.interactions.RemoteActivityHelper
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberPermissionState
import com.weartools.weekdayutccomp.BuildConfig
import com.weartools.weekdayutccomp.MainViewModel
import com.weartools.weekdayutccomp.R
import com.weartools.weekdayutccomp.enums.DateFormat
import com.weartools.weekdayutccomp.enums.MoonIconType
import com.weartools.weekdayutccomp.enums.Request
import com.weartools.weekdayutccomp.preferences.UserPreferences
import com.weartools.weekdayutccomp.presentation.ui.ChipWithEditText
import com.weartools.weekdayutccomp.presentation.ui.DateFormatListPicker
import com.weartools.weekdayutccomp.presentation.ui.DialogChip
import com.weartools.weekdayutccomp.presentation.ui.ListItemsWidget
import com.weartools.weekdayutccomp.presentation.ui.LoaderBox
import com.weartools.weekdayutccomp.presentation.ui.LocationChooseDialog
import com.weartools.weekdayutccomp.presentation.ui.PermissionAskDialog
import com.weartools.weekdayutccomp.presentation.ui.WorldClockWidget
import com.weartools.weekdayutccomp.utils.CounterCurrency
import com.weartools.weekdayutccomp.utils.openPlayStore
import kotlinx.coroutines.launch

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun MainScreen(
    navController: NavHostController,
    listState: TransformingLazyColumnState = rememberTransformingLazyColumnState(),
    transformationSpec: TransformationSpec,
    focusRequester: FocusRequester,
    viewModel: MainViewModel,
    open: Request,
    currentLocale: String,
    preferences: UserPreferences,
) {
    val context = LocalContext.current
    val loaderState by viewModel.loaderStateStateFlow.collectAsState()
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val coroutineScope = rememberCoroutineScope()
    var showOpenOnPhoneDialog by remember { mutableStateOf(false) }
    var showOpenOnPhoneFailure by remember { mutableStateOf(false) }

    //AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(preferences.value.locale))

    val listLongFormat = stringArrayResource(id = R.array.longformats).toList()
    val listShortFormat = stringArrayResource(id = R.array.shortformats).toList()
    val listTimeDiffStyles = stringArrayResource(id = R.array.timediffstyle).toList()

    val permissionStateNotifications = rememberPermissionState(permission = "android.permission.POST_NOTIFICATIONS")
    val permissionState = rememberPermissionState(
        permission = "android.permission.ACCESS_COARSE_LOCATION",
        onPermissionResult = {
            if (it){
                viewModel.setLocationDialogState(false)
                viewModel.requestLocation(context = context)
            }
            else{
                Toast.makeText(context, "Permissions Denied!", Toast.LENGTH_LONG).show()
                viewModel.setLocationDialogState(true)
            }

        }
    )

    /** ICONS **/
    val moonIconTypeList = listOf(MoonIconType.SIMPLE,MoonIconType.DEFAULT,MoonIconType.TRANSPARENT)
    val moonIconTypeStringList = stringArrayResource(id = R.array.iconTypesArray).toList()


    /** ONCLICK OPENERS **/
    var longTextFormat by remember { mutableStateOf(false) }
    var longTitleFormat by remember { mutableStateOf(false) }
    var shortTextFormat by remember { mutableStateOf(false) }
    var shortTitleFormat by remember { mutableStateOf(false) }
    var isTImeZOnClick by remember { mutableStateOf(false) }
    var isTImeZOnClick2 by remember { mutableStateOf(false) }
    var timeDiffs by remember { mutableStateOf(false) }
    var moonIconChange by remember{ mutableStateOf(false) }
    var openLocationChoose by remember{ mutableStateOf(false) }
    var changeCryptoCounterCurrency by remember{ mutableStateOf(false) }

    LaunchedEffect(open) {
        coroutineScope.launch {
            when (open) {
                Request.SUNRISE_SUNSET, Request.MOON_PHASE -> { listState.animateScrollToItem(index = 7, 120) }
                Request.SUNRISE_SUNSET_OPEN_LOCATION, Request.MOON_PHASE_OPEN_LOCATION -> { openLocationChoose = openLocationChoose.not() }
                Request.CUSTOM_TEXT -> { listState.animateScrollToItem(index = 22,120) }
                Request.WORLD_CLOCK -> { listState.animateScrollToItem(index = 1,120) }
                else -> {}
            }
        }
    }

    ScreenScaffold(
        scrollState = listState
    ) { paddingValues ->
        TransformingLazyColumn(
            contentPadding = paddingValues,
            modifier = Modifier
                .fillMaxSize()
                .rotaryScrollable(
                    RotaryScrollableDefaults.behavior(scrollableState = listState),
                    focusRequester = focusRequester
                ),
            state = listState,
        ) {

            // List Header
            item { ListHeader{
                Text(
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.secondary,
                    text = stringResource(id = R.string.settings),
                    style = MaterialTheme.typography.titleMedium
                )
            } }

            // Time Format (Common)
            item { ListSubHeader(
                modifier = Modifier.fillMaxWidth().transformedHeight(this, transformationSpec),
                transformation = SurfaceTransformation(transformationSpec),
                label = {
                    Text(
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.tertiary,
                        text = stringResource(id = R.string.time_ampm_setting_preference_category_title),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            )}
            item {
                SwitchButton(
                    modifier = Modifier.fillMaxWidth().transformedHeight(this, transformationSpec),
                    transformation = SurfaceTransformation(transformationSpec),
                    checked = preferences.isLeadingZero,
                    onCheckedChange = {
                        viewModel.setLeadingZero(it,context)
                    },
                    label = { Text(stringResource(id = R.string.time_setting_leading_zero_title)) },
                    secondaryLabel = {
                        if (preferences.isLeadingZero) {
                            Text(text = stringResource(id = R.string.time_setting_leading_zero_summary_on))
                        } else
                            Text(text = stringResource(id = R.string.time_setting_leading_zero_summary_off))
                    }
                )
            }
            item {
                SwitchButton(
                    modifier = Modifier.fillMaxWidth().transformedHeight(this, transformationSpec),
                    transformation = SurfaceTransformation(transformationSpec),
                    checked = preferences.isMilitary,
                    onCheckedChange = {
                        viewModel.setMilitary(it,context)
                    },
                    label = { Text(stringResource(id = R.string.time_ampm_setting_title)) },
                    secondaryLabel = {
                        if (preferences.isMilitary) {
                            Text(text = stringResource(id = R.string.time_ampm_setting_on))
                        } else
                            Text(text = stringResource(id = R.string.time_ampm_setting_off))
                    }
                )
            }
            item {
                SwitchButton(
                    modifier = Modifier.fillMaxWidth().transformedHeight(this, transformationSpec),
                    transformation = SurfaceTransformation(transformationSpec),
                    checked = preferences.useDynamicColor,
                    onCheckedChange = {
                        viewModel.setUseDynamicColor(it)
                    },
                    label = { Text(stringResource(id = R.string.dynamic_color)) },
                )
            }

            // World Clock
            item { ListSubHeader(
                modifier = Modifier.fillMaxWidth().transformedHeight(this, transformationSpec),
                transformation = SurfaceTransformation(transformationSpec),
                label = {
                    Text(
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.tertiary,
                        text = stringResource(id = R.string.wc_setting_preference_category_title),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            )}
            item {
                DialogChip(
                    modifier = Modifier.fillMaxWidth().transformedHeight(this, transformationSpec),
                    transformation = SurfaceTransformation(transformationSpec),
                    text = stringResource(id = R.string.wc_comp_name_1),
                    title = "${preferences.worldClock1.cityName} (${preferences.worldClock1.cityId})",
                    icon = {},
                    onClick = {
                        isTImeZOnClick = isTImeZOnClick.not()
                    },
                )
            }
            item {
                DialogChip(
                    modifier = Modifier.fillMaxWidth().transformedHeight(this, transformationSpec),
                    transformation = SurfaceTransformation(transformationSpec),
                    text = stringResource(id = R.string.wc_comp_name_2),
                    icon = {},
                    title = "${preferences.worldClock2.cityName} (${preferences.worldClock2.cityId})",
                    onClick = {
                        isTImeZOnClick2 = isTImeZOnClick2.not()
                    }
                )
            }

            // Moon Phase
            item { ListSubHeader(
                modifier = Modifier.fillMaxWidth().transformedHeight(this, transformationSpec),
                transformation = SurfaceTransformation(transformationSpec),
                label = {
                    Text(
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.tertiary,
                        text = stringResource(id = R.string.moon_setting_preference_category_title),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            )}
            item {
                DialogChip(
                    modifier = Modifier.fillMaxWidth().transformedHeight(this, transformationSpec),
                    transformation = SurfaceTransformation(transformationSpec),
                    text = stringResource(id = R.string.moon_setting_simple_icon_title),
                    icon = {
                        if (preferences.moonIconType == MoonIconType.SIMPLE) Icon(
                            painter = painterResource(id = R.drawable.ic_settings_moon_simple),
                            contentDescription = "Simple Moon Icon"
                        )
                        else Icon(
                            painter = painterResource(id = R.drawable.ic_settings_moon_detailed),
                            contentDescription = "Detailed Moon Icon",
                            tint = Color.Unspecified
                        )
                    },
                    title = moonIconTypeStringList[moonIconTypeList.indexOf(preferences.moonIconType)],
                    onClick = {
                        moonIconChange = moonIconChange.not()
                    }
                )
            }
            if (preferences.moonIconType == MoonIconType.SIMPLE || preferences.coarsePermission.not())
            {
                item {
                    SwitchButton(
                        modifier = Modifier.fillMaxWidth().transformedHeight(this, transformationSpec),
                        transformation = SurfaceTransformation(transformationSpec),
                        checked = preferences.isHemisphere,
                        onCheckedChange = {
                            viewModel.setHemisphere(it, context)
                        },
                        label = { Text(stringResource(id = R.string.moon_setting_hemi_title)) },
                        secondaryLabel = {
                            if (preferences.isHemisphere) {
                                Text(text = stringResource(id = R.string.moon_setting_hemi_on))
                            } else
                                Text(text = stringResource(id = R.string.moon_setting_hemi_off))
                        }
                    )
                }
            }
            item {
                AppCard(
                    modifier = Modifier.fillMaxWidth().transformedHeight(this, transformationSpec),
                    transformation = SurfaceTransformation(transformationSpec),
                    enabled = true,
                    time = {
                        Icon(
                            imageVector = if (preferences.locationName == stringResource(R.string.no_location_set)) Icons.Default.AddLocation else Icons.Default.LocationCity,
                            contentDescription = "Refresh Icon"
                        )},
                    title = {Text(text = preferences.locationName)},
                    appName = {Text(stringResource(id = R.string.location))},
                    onClick = {
                        openLocationChoose = openLocationChoose.not()
                    },
                ){}
            }
            item {
                TitleCard(
                    modifier = Modifier.fillMaxWidth().transformedHeight(this, transformationSpec),
                    title = {
                        Text(stringResource(id = R.string.countdown_style))
                    },
                    subtitle = {
                        Text(
                            when (preferences.timeDiffStyle) {
                                "SHORT_DUAL_UNIT" -> "${stringResource(id = R.string.e_g_)} 5h 45m"
                                "SHORT_SINGLE_UNIT" -> "${stringResource(id = R.string.e_g_)} 6h"
                                else -> "${stringResource(id = R.string.e_g_)} 5:45"
                            })

                    },
                    transformation = SurfaceTransformation(transformationSpec),
                    onClick = {
                        timeDiffs = timeDiffs.not()
                    },
                ){
                    Text(preferences.timeDiffStyle, fontSize = 12.sp)
                }
            }

            // Date
            item { ListSubHeader(
                modifier = Modifier.fillMaxWidth().transformedHeight(this, transformationSpec),
                transformation = SurfaceTransformation(transformationSpec),
                label = {
                    Text(
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.tertiary,
                        text = stringResource(id = R.string.date_setting_preference_category_title),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            )}
            item {
                DialogChip(
                    modifier = Modifier.fillMaxWidth().transformedHeight(this, transformationSpec),
                    transformation = SurfaceTransformation(transformationSpec),
                    text = stringResource(id = R.string.date_long_text_format),
                    icon = {},
                    title = preferences.longText,
                    onClick = {
                        longTextFormat = longTextFormat.not()
                    }
                )
            }
            item {
                DialogChip(
                    modifier = Modifier.fillMaxWidth().transformedHeight(this, transformationSpec),
                    transformation = SurfaceTransformation(transformationSpec),
                    text = stringResource(id = R.string.date_long_title_format),
                    icon = {},
                    title = preferences.longTitle,
                    onClick = {
                        longTitleFormat = longTitleFormat.not()
                    }
                )
            }
            item {
                DialogChip(
                    modifier = Modifier.fillMaxWidth().transformedHeight(this, transformationSpec),
                    transformation = SurfaceTransformation(transformationSpec),
                    text = stringResource(id = R.string.date_short_text_format),
                    icon = {},
                    title = preferences.shortText,
                    onClick = {
                        shortTextFormat = shortTextFormat.not()
                    }
                )
            }
            item {
                DialogChip(
                    modifier = Modifier.fillMaxWidth().transformedHeight(this, transformationSpec),
                    transformation = SurfaceTransformation(transformationSpec),
                    text = stringResource(id = R.string.date_short_title_format),
                    icon = {},
                    title = preferences.shortTitle,
                    onClick = {
                        shortTitleFormat = shortTitleFormat.not()
                    }
                )
            }
            item {
                CheckboxButton(
                    modifier = Modifier.fillMaxWidth().transformedHeight(this, transformationSpec),
                    transformation = SurfaceTransformation(transformationSpec),
                    checked = preferences.dateShowIcon,
                    onCheckedChange = {
                        viewModel.setDateShowIcon(context, it)
                    },
                    label = { Text(stringResource(id = R.string.date_show_icon)) },
                    icon = { Icon(painterResource(R.drawable.ic_calendar_today),
                        contentDescription = "Calendar Today"
                    )
                    }
                )
            }
            /** Jalali / Hijri IntentOpen Toggle **/
            item {
                SwitchButton(
                    modifier = Modifier.fillMaxWidth().transformedHeight(this, transformationSpec),
                    transformation = SurfaceTransformation(transformationSpec),
                    checked = preferences.jalaliHijriDateComplications,
                    onCheckedChange = {
                        viewModel.setJalaliHijriComplicationsState(context, it)
                    },
                    label = { Text(stringResource(id = R.string.date_comp_jalali_hijri_settings)) },
                    secondaryLabel = {
                        if (preferences.jalaliHijriDateComplications) {
                            Text(text = stringResource(id = R.string.persian_date_complications))
                        } else
                            Text(text = stringResource(id = R.string.persian_date_complications))
                    }
                )
            }

            // Custom Text
            item { ListSubHeader(
                modifier = Modifier.fillMaxWidth().transformedHeight(this, transformationSpec),
                transformation = SurfaceTransformation(transformationSpec),
                label = {
                    Text(
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.tertiary,
                        text = stringResource(id = R.string.custom_text_comp_name_category),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            )}
            item {
                ChipWithEditText(
                    modifier = Modifier.fillMaxWidth().transformedHeight(this, transformationSpec),
                    transformationSpec = SurfaceTransformation(transformationSpec),
                    row1 = stringResource(id = R.string.custom_text_p1),
                    row2 = preferences.customText,
                    viewModel = viewModel,
                    context = context,
                    isText = true,
                    keyboardController = keyboardController,
                    focusManager = focusManager
                ) }
            item {
                ChipWithEditText(
                    modifier = Modifier.fillMaxWidth().transformedHeight(this, transformationSpec),
                    transformationSpec = SurfaceTransformation(transformationSpec),
                    row1 = stringResource(id = R.string.custom_title_p1),
                    row2 = preferences.customTitle,
                    viewModel = viewModel,
                    context = context,
                    isText = false,
                    isTitle = true,
                    keyboardController = keyboardController,
                    focusManager = focusManager
                ) }

            // Barometer
            item { ListSubHeader(
                modifier = Modifier.fillMaxWidth().transformedHeight(this, transformationSpec),
                transformation = SurfaceTransformation(transformationSpec),
                label = {
                    Text(
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.tertiary,
                        text = stringResource(id = R.string.barometer_category),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            )}
            item {
                SwitchButton(
                    modifier = Modifier.fillMaxWidth().transformedHeight(this, transformationSpec),
                    transformation = SurfaceTransformation(transformationSpec),
                    checked = preferences.pressureHPA,
                    onCheckedChange = {
                        viewModel.setBarometerHPA(it, context)
                    },
                    label = { Text(stringResource(id = R.string.barometer_use_hpa)) },
                    secondaryLabel = {
                        if (preferences.pressureHPA) {
                            Text(text = stringResource(id = R.string.barometer_hpa))
                        } else
                            Text(text = stringResource(id = R.string.barometer_inHg))
                    }
                )
            }

            // Crypto
            item { ListSubHeader(
                modifier = Modifier.fillMaxWidth().transformedHeight(this, transformationSpec),
                transformation = SurfaceTransformation(transformationSpec),
                label = {
                    Text(
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.tertiary,
                        text = stringResource(id = R.string.crypto_complications),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            )}
            item {
                DialogChip(
                    modifier = Modifier.fillMaxWidth().transformedHeight(this, transformationSpec),
                    transformation = SurfaceTransformation(transformationSpec),
                    text = stringResource(R.string.counter_currency),
                    icon = { Icon(imageVector =
                        when (preferences.counterCurrency){
                            CounterCurrency.USD -> Icons.Outlined.AttachMoney
                            CounterCurrency.EUR -> Icons.Outlined.Euro
                            else -> Icons.Outlined.AttachMoney
                        }, contentDescription = "Counter Currency Icon")},
                    title = preferences.counterCurrency.name,
                    onClick = {
                        changeCryptoCounterCurrency = changeCryptoCounterCurrency.not()
                    }
                )
            }

            // About
            item { ListSubHeader(
                modifier = Modifier.fillMaxWidth().transformedHeight(this, transformationSpec),
                transformation = SurfaceTransformation(transformationSpec),
                label = {
                    Text(
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.tertiary,
                        text = stringResource(id = R.string.app_info),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            )}
            item {
                DialogChip(
                    modifier = Modifier.fillMaxWidth().transformedHeight(this, transformationSpec),
                    transformation = SurfaceTransformation(transformationSpec),
                    text = stringResource(id = R.string.language),
                    icon = { Icon(imageVector = Icons.Outlined.Language, contentDescription = "Play Store Icon")},
                    title = currentLocale,
                    onClick = { navController.navigate("language_screen")}
                )
            }
            item {
                DialogChip(
                    modifier = Modifier.fillMaxWidth().transformedHeight(this, transformationSpec),
                    transformation = SurfaceTransformation(transformationSpec),
                    text = stringResource(id = R.string.version),
                    icon = { Icon(imageVector = Icons.Outlined.Info, contentDescription = "Play Store Icon")},
                    title = BuildConfig.VERSION_NAME,
                    onClick = {context.openPlayStore()}
                )
            }
            item {
                FilledTonalButton(
                    modifier = Modifier
                        .fillMaxWidth()
                        .transformedHeight(this, transformationSpec),
                    transformation = SurfaceTransformation(transformationSpec),
                    onClick = {
                        coroutineScope.launch {
                            val referrer = Uri.encode("utm_source=wear_utility&utm_medium=cross_sell&utm_campaign=complications_suite")
                            val intent = Intent(Intent.ACTION_VIEW)
                                .addCategory(Intent.CATEGORY_BROWSABLE)
                                .setData("https://play.google.com/store/apps/details?id=com.amoledwatchfaces.catalog&referrer=$referrer".toUri())
                            try {
                                RemoteActivityHelper(context).startRemoteActivity(targetIntent = intent, targetNodeId = null).await()
                                showOpenOnPhoneDialog = true
                            } catch (_: Throwable) {
                                showOpenOnPhoneFailure = true
                            }
                        }
                    },
                    icon = {
                        Image(
                            painter = painterResource(id = R.drawable.ic_catalog_app),
                            contentDescription = stringResource(id = R.string.catalog_app_title),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                        )
                    },
                    label = {
                        Text(
                            text = stringResource(id = R.string.catalog_app_title),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    secondaryLabel = {
                        Text(
                            text = stringResource(id = R.string.catalog_app_subtitle),
                            maxLines = 1,
                            modifier = Modifier.basicMarquee()
                        )
                    }
                )
            }
            item {
                ListSubHeader(
                    modifier = Modifier
                        .fillMaxWidth()
                        .transformedHeight(this, transformationSpec),
                    transformation = SurfaceTransformation(transformationSpec),
                    label = {
                        Text(
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.outlineVariant,
                            text = "amoledwatchfaces.com",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                )
            }
        }
    }

    if (loaderState) {
        LoaderBox()
    }

    if (isTImeZOnClick || isTImeZOnClick2) {

        WorldClockWidget(
            viewModel = viewModel,
            preferences = preferences,
            worldClock1 = isTImeZOnClick,
            focusRequester = focusRequester,
            context = context,
            callback = {
                isTImeZOnClick = false
                isTImeZOnClick2 = false
                return@WorldClockWidget
            }
        )
    }

    if (longTextFormat || longTitleFormat|| shortTextFormat || shortTitleFormat) {

        val prValue = if (longTextFormat) preferences.longText
        else if (longTitleFormat) preferences.longTitle
        else if (shortTextFormat) preferences.shortText
        else preferences.shortTitle

        DateFormatListPicker(
            dateFormat = if (longTextFormat) { DateFormat.LONG_TEXT_FORMAT }
                         else if (longTitleFormat) { DateFormat.LONG_TITLE_FORMAT }
                         else if (shortTextFormat) { DateFormat.SHORT_TEXT_FORMAT }
                         else { DateFormat.SHORT_TITLE_FORMAT },

            viewModel = viewModel,
            context = context,
            focusManager = focusManager,
            focusRequester = focusRequester,
            keyboardController = keyboardController,
            preValue = prValue,
            items = if (longTextFormat) listLongFormat else listShortFormat,
            callback = {
                if (it == -1) {
                    longTextFormat = false
                    longTitleFormat = false
                    shortTextFormat = false
                    shortTitleFormat = false
                    return@DateFormatListPicker
                }
            })
    }

    if (moonIconChange){
        ListItemsWidget(
            focusRequester = focusRequester,
            titles = stringResource(id = R.string.icon_type),
            items = moonIconTypeStringList,
            preValue = moonIconTypeStringList[moonIconTypeList.indexOf(preferences.moonIconType)],
            callback ={
                if (it == -1) {
                    moonIconChange=false
                    return@ListItemsWidget
                }else {
                    viewModel.setMoonIcon(moonIconTypeList[it],context)
                    moonIconChange = moonIconChange.not()
                }
            }
        )
    }

    if (openLocationChoose){
        viewModel.setLocationDialogState(true)
        LocationChooseDialog(
            focusRequester = focusRequester,
            permissionState = permissionState,
            viewModel = viewModel,
            context = context,
            callback ={
                if (it == -1) {
                    openLocationChoose = false
                    return@LocationChooseDialog
                }else
                    openLocationChoose = openLocationChoose.not()
            }
        )
    }

    if (timeDiffs){
        ListItemsWidget(
            focusRequester = focusRequester,
            titles = stringResource(id = R.string.countdown_style_style),
            items = listTimeDiffStyles,
            preValue = preferences.timeDiffStyle,
            callback ={
            if (it == -1) {
                timeDiffs = false
                return@ListItemsWidget
            }else{
                viewModel.setTimeDiffStyle(listTimeDiffStyles[it],context)
                timeDiffs = timeDiffs.not()
            }
        } )

    }

    if (changeCryptoCounterCurrency){
        ListItemsWidget(
            focusRequester = focusRequester,
            titles = "Counter Currency",
            items = listOf("USD","EUR"),
            preValue = preferences.counterCurrency.name,
            callback ={
                if (it == -1) {
                    changeCryptoCounterCurrency=false
                    return@ListItemsWidget
                }else {
                    viewModel.setCounterCurrency(
                        value = CounterCurrency.entries[it],
                        context
                    )
                    changeCryptoCounterCurrency = changeCryptoCounterCurrency.not()
                }
            }
        )
    }

    if (Build.VERSION.SDK_INT > 32 && !preferences.notificationAsked) {
        PermissionAskDialog(
            focusRequester = focusRequester,
            viewModel = viewModel,
            permissionStateNotifications = permissionStateNotifications
        )
    }

    val openOnPhoneText = stringResource(id = R.string.open_on_phone)
    val openOnPhoneStyle = OpenOnPhoneDialogDefaults.curvedTextStyle
    OpenOnPhoneDialog(
        visible = showOpenOnPhoneDialog,
        onDismissRequest = { showOpenOnPhoneDialog = false },
        curvedText = { openOnPhoneDialogCurvedText(text = openOnPhoneText, style = openOnPhoneStyle) }
    )

    val openOnPhoneFailedText = stringResource(id = R.string.open_on_phone_failed)
    val failureStyle = ConfirmationDialogDefaults.curvedTextStyle
    FailureConfirmationDialog(
        visible = showOpenOnPhoneFailure,
        onDismissRequest = { showOpenOnPhoneFailure = false },
        curvedText = { confirmationDialogCurvedText(text = openOnPhoneFailedText, style = failureStyle) }
    )
    }

