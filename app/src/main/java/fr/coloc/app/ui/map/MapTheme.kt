package fr.coloc.app.ui.map

import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.graphics.Color
import com.mapbox.maps.extension.compose.style.BooleanValue
import com.mapbox.maps.extension.compose.style.ColorValue
import com.mapbox.maps.extension.compose.style.MapStyle
import com.mapbox.maps.extension.compose.style.standard.LightPresetValue
import com.mapbox.maps.extension.compose.style.standard.MapboxStandardStyle
import com.mapbox.maps.extension.compose.style.standard.ThemeValue
import com.mapbox.maps.extension.compose.style.standard.rememberStandardStyleState
import fr.coloc.app.data.model.GeoPoint

internal object MapTheme {
    val studioStyleUrl: String? = null

    val theme: ThemeValue = ThemeValue.FADED

    const val show3d = false

    val defaultCenter = GeoPoint(48.8566, 2.3522)
    const val DEFAULT_ZOOM = 12.0

    const val FOCUS_ZOOM = 14.0

    val Light = MapPalette(
        lightPreset = LightPresetValue.DAY,
        land = Color(0xFFE7ECE5),
        water = Color(0xFFB7D3D1),
        greenspace = Color(0xFFC8DDC9),
        roads = Color(0xFFFFFFFF),
        buildings = Color(0xFFD7DED5),
    )

    val Dark = MapPalette(
        lightPreset = LightPresetValue.NIGHT,
        land = null,
        water = null,
        greenspace = null,
        roads = null,
        buildings = null,
    )
}

internal data class MapPalette(
    val lightPreset: LightPresetValue,
    val land: Color?,
    val water: Color?,
    val greenspace: Color?,
    val roads: Color?,
    val buildings: Color?,
)

@Composable
internal fun MapThemeStyle(dark: Boolean) {
    MapTheme.studioStyleUrl?.let { MapStyle(style = it); return }
    val palette = if (dark) MapTheme.Dark else MapTheme.Light
    key(dark) {
        MapboxStandardStyle(
            standardStyleState = rememberStandardStyleState {
                configurationsState.apply {
                    lightPreset = palette.lightPreset
                    theme = MapTheme.theme
                    show3dObjects = BooleanValue(MapTheme.show3d)
                    palette.land?.let { colorLand = ColorValue(it) }
                    palette.water?.let { colorWater = ColorValue(it) }
                    palette.greenspace?.let { colorGreenspace = ColorValue(it) }
                    palette.roads?.let { colorRoads = ColorValue(it) }
                    palette.buildings?.let { colorBuildings = ColorValue(it) }
                }
            },
        )
    }
}
