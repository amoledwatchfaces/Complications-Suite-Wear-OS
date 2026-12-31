package com.weartools.weekdayutccomp.presentation.ui

import android.content.Context
import android.util.Log
import androidx.annotation.DrawableRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import com.weartools.weekdayutccomp.R
import com.weartools.weekdayutccomp.activity.Icon
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.BufferedReader
import java.io.InputStreamReader

@Composable
fun IconItem(
    icon: Icon,
    onClick: () -> Unit
) {
    val painter = ImageUtil.rememberIconPainter(icon)

    Icon(
        modifier = Modifier
            .size(24.dp)
            .clickable(onClick = onClick),
        painter = painter,
        contentDescription = icon.name.ifEmpty { "Icon" },
        tint = MaterialTheme.colorScheme.secondary,
    )
}

object CustomAppIcons {
    val all: List<Icon> = listOf(
        Icon(id = "app_adidas", name = "Adidas", drawableResId = R.drawable.ic_app_adidas),
        Icon(id = "app_adidas_running", name = "Adidas Running", drawableResId = R.drawable.ic_app_adidas_running),
        Icon(id = "app_google_fit", name = "Google Fit", drawableResId = R.drawable.ic_app_google_fit),
        Icon(id = "app_google_keep", name = "Google Keep", drawableResId = R.drawable.ic_app_google_keep),
        Icon(id = "app_google_maps", name = "Google Maps", drawableResId = R.drawable.ic_app_google_maps),
        Icon(id = "app_map_my_run", name = "Map My Run", drawableResId = R.drawable.ic_app_map_my_run),
        Icon(id = "app_nike", name = "Nike", drawableResId = R.drawable.ic_app_nike),
        Icon(id = "app_nike_run_club", name = "Nike Run Club", drawableResId = R.drawable.ic_app_nike_run_club),
        Icon(id = "app_nike_training_club", name = "Nike Training Club", drawableResId = R.drawable.ic_app_nike_training_club),
        Icon(id = "app_runkeeper", name = "Runkeeper", drawableResId = R.drawable.ic_app_runkeeper),
        Icon(id = "app_samsung_health", name = "Samsung Health", drawableResId = R.drawable.ic_app_samsung_health),
        Icon(id = "app_spotify", name = "Spotify", drawableResId = R.drawable.ic_app_spotify),
        Icon(id = "app_strava", name = "Strava", drawableResId = R.drawable.ic_app_strava),
        Icon(id = "app_telegram", name = "Telegram", drawableResId = R.drawable.ic_app_telegram),
        Icon(id = "app_whatsapp", name = "WhatsApp", drawableResId = R.drawable.ic_app_whatsapp),
        Icon(id = "app_youtube_music", name = "YouTube Music", drawableResId = R.drawable.ic_app_youtube_music),
    )

    private val byId: Map<String, Int> = all.mapNotNull { icon ->
        icon.drawableResId?.let { icon.id to it }
    }.toMap()

    @DrawableRes
    fun getDrawableRes(id: String): Int? = byId[id]
}

object ImageUtil {
    fun createImageVector(name: String): ImageVector? {
        if (name.isEmpty() || CustomAppIcons.getDrawableRes(name) != null) return null
        try {
            val className = "androidx.compose.material.icons.filled.${name}Kt"
            val cl = Class.forName(className)
            val method = cl.declaredMethods.first()
            return method.invoke(null, Icons.Filled) as ImageVector
        } catch (ex: Exception) {
            Log.e("ImageNotFound", name)
            return null
        }
    }

    @Composable
    fun rememberIconPainter(icon: Icon): Painter {
        val drawableResId = icon.drawableResId
        return when {
            drawableResId != null -> painterResource(id = drawableResId)
            icon.image != null -> rememberVectorPainter(image = icon.image!!)
            else -> rememberVectorPainter(image = Icons.Filled.Image)
        }
    }

    @Composable
    fun rememberIconPainter(iconId: String, fallback: ImageVector): Painter {
        val customRes = CustomAppIcons.getDrawableRes(iconId)
        return if (customRes != null) {
            painterResource(id = customRes)
        } else {
            rememberVectorPainter(image = createImageVector(iconId) ?: fallback)
        }
    }
}

interface IconsViewModel {

    val state: StateFlow<IconsState>

    fun updateSearch(search: String)

    fun onClickIcon(icon: Icon)
}

data class IconsState(
    val icons: List<Icon> = emptyList(),
    val loading: Boolean = true
)

class IconsViewModelImp(
    private val applicationContext: Context
) : IconsViewModel, ViewModel() {

    private val _state = MutableStateFlow(IconsState())
    override val state = _state

    private var searchJob: Job? = null

    init {
        updateSearch("")
    }

    override fun updateSearch(search: String) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(400)

            _state.update { it.copy(loading = true) }

            val customIcons = CustomAppIcons.all.filter {
                search.isBlank() ||
                    it.name.contains(search, ignoreCase = true) ||
                    it.id.contains(search, ignoreCase = true)
            }

            val materialIcons = getNamesIcons()
                .filter { it.contains(search, ignoreCase = true) }
                .map { parseIconItem(it) }
                .filter { it.image != null }

            updateSelection(customIcons + materialIcons)
        }
    }

    private fun updateSelection(icons: List<Icon>) {
        _state.update { it.copy(icons = icons, loading = false) }
    }

    override fun onClickIcon(icon: Icon) {

    }

    private fun parseIconItem(line: String): Icon {
        val splitted = line.split(",")
        val id = splitted[0]
        val name = splitted[1]
        val image = ImageUtil.createImageVector(id)

        return Icon(id = id, name = name, image = image)
    }

    private fun getNamesIcons(): List<String> {
        val inputStream = applicationContext.assets.open("icons-names.txt")
        val reader = BufferedReader(InputStreamReader(inputStream))
        val lines = reader.readLines()
        reader.close()
        return lines
    }
}