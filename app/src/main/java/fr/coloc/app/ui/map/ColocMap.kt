package fr.coloc.app.ui.map

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import com.mapbox.geojson.Point
import com.mapbox.maps.ViewAnnotationAnchor
import com.mapbox.maps.dsl.cameraOptions
import com.mapbox.maps.toCameraOptions
import com.mapbox.maps.extension.compose.DisposableMapEffect
import com.mapbox.maps.extension.compose.MapboxMap
import com.mapbox.maps.extension.compose.animation.viewport.MapViewportState
import com.mapbox.maps.extension.compose.annotation.ViewAnnotation
import com.mapbox.maps.plugin.locationcomponent.OnIndicatorPositionChangedListener
import com.mapbox.maps.plugin.locationcomponent.createDefault2DPuck
import com.mapbox.maps.plugin.locationcomponent.location
import com.mapbox.maps.viewannotation.annotationAnchor
import com.mapbox.maps.viewannotation.geometry
import com.mapbox.maps.viewannotation.viewAnnotationOptions
import fr.coloc.app.data.model.GeoPoint
import fr.coloc.app.data.model.MapArea
import fr.coloc.app.data.model.MapResults
import fr.coloc.app.ui.theme.colors

@Composable
internal fun ColocMap(
    viewport: MapViewportState,
    results: MapResults,
    home: GeoPoint?,
    selectedId: String?,
    showUserLocation: Boolean,
    onAreaChanged: (MapArea) -> Unit,
    onUserMoved: (GeoPoint) -> Unit,
    onColocClick: (String) -> Unit,
    onMapClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (LocalInspectionMode.current) {
        Box(modifier.background(colors.raised))
        return
    }
    val dark = isSystemInDarkTheme()
    val areaChanged by rememberUpdatedState(onAreaChanged)
    val userMoved by rememberUpdatedState(onUserMoved)

    MapboxMap(
        modifier,
        mapViewportState = viewport,
        compass = {},
        scaleBar = {},
        onMapClickListener = { onMapClick(); false },
        style = { MapThemeStyle(dark) },
    ) {
        DisposableMapEffect(Unit) { mapView ->
            val map = mapView.mapboxMap
            val idle = map.subscribeMapIdle {
                val camera = map.cameraState
                val bounds = map.coordinateBoundsForCamera(camera.toCameraOptions())
                areaChanged(MapArea(bounds.west(), bounds.south(), bounds.east(), bounds.north(), camera.zoom.toInt()))
            }
            onDispose { idle.cancel() }
        }
        DisposableMapEffect(showUserLocation) { mapView ->
            val listener = OnIndicatorPositionChangedListener { userMoved(GeoPoint(it.latitude(), it.longitude())) }
            mapView.location.updateSettings {
                enabled = showUserLocation
                locationPuck = createDefault2DPuck(withBearing = false)
            }
            if (showUserLocation) mapView.location.addOnIndicatorPositionChangedListener(listener)
            onDispose { mapView.location.removeOnIndicatorPositionChangedListener(listener) }
        }

        home?.let { ViewAnnotation(anchoredAt(it)) { HomeMarker() } }
        results.clusters.forEach { cluster ->
            ViewAnnotation(anchoredAt(cluster.position)) {
                ClusterMarker(cluster.count) {
                    viewport.easeTo(cameraOptions {
                        center(cluster.position.toPoint())
                        zoom((viewport.cameraState?.zoom ?: MapTheme.DEFAULT_ZOOM) + 2)
                    })
                }
            }
        }
        results.colocs.forEach { coloc ->
            key(coloc.id) {
                ViewAnnotation(anchoredAt(coloc.position)) {
                    ColocMarker(coloc.membersCount, coloc.name, coloc.id == selectedId) { onColocClick(coloc.id) }
                }
            }
        }
    }
}

internal fun GeoPoint.toPoint(): Point = Point.fromLngLat(longitude, latitude)

private fun anchoredAt(position: GeoPoint) = viewAnnotationOptions {
    geometry(position.toPoint())
    allowOverlap(true)
    annotationAnchor { anchor(ViewAnnotationAnchor.CENTER) }
}
