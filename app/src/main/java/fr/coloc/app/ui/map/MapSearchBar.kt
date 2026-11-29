package fr.coloc.app.ui.map

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.coloc.app.R
import fr.coloc.app.data.model.GeoPoint
import fr.coloc.app.data.model.Neighborhood
import fr.coloc.app.ui.ComponentPreviews
import fr.coloc.app.ui.components.Glyph
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.theme.ColocTheme
import fr.coloc.app.ui.theme.Manrope
import fr.coloc.app.ui.theme.colors

@Composable
internal fun MapSearchBar(
    query: String,
    suggestions: List<Neighborhood>,
    filtersShown: Boolean,
    onBack: () -> Unit,
    onQueryChanged: (String) -> Unit,
    onSuggestion: (Neighborhood) -> Unit,
    onFilters: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MapRoundButton(R.drawable.fig_arrow_back, "Retour", onBack)
            Row(
                Modifier.weight(1f).height(54.dp).shadow(6.dp, CircleShape).background(colors.card, CircleShape)
                    .border(1.dp, colors.border, CircleShape).padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Glyph(R.drawable.fig_search, 20.dp, colors.muted)
                Box(Modifier.weight(1f)) {
                    if (query.isEmpty()) Label("Quartier, ville…", 16, 500, colors.muted)
                    BasicTextField(
                        query, onQueryChanged, Modifier.fillMaxWidth(),
                        singleLine = true,
                        textStyle = TextStyle(color = colors.text, fontFamily = Manrope, fontWeight = FontWeight.SemiBold, fontSize = 16.sp),
                        cursorBrush = SolidColor(colors.accentText),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    )
                }
            }
            MapRoundButton(
                R.drawable.fig_filter, if (filtersShown) "Masquer les filtres" else "Afficher les filtres", onFilters,
                background = if (filtersShown) colors.greenBg else colors.card,
            )
        }
        if (suggestions.isNotEmpty()) {
            val shape = RoundedCornerShape(22.dp)
            Column(
                Modifier.padding(horizontal = 64.dp).fillMaxWidth().shadow(6.dp, shape).clip(shape)
                    .background(colors.card).border(1.dp, colors.border, shape),
            ) {
                suggestions.forEach { hit ->
                    Row(
                        Modifier.fillMaxWidth().clickable(role = Role.Button) { onSuggestion(hit) }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Glyph(R.drawable.fig_pin, 18.dp, colors.muted)
                        Column {
                            Label(hit.name, 15, 700)
                            Label(hit.city, 13, 500, colors.muted)
                        }
                    }
                }
            }
        }
    }
}

@ComponentPreviews
@Composable
private fun MapSearchBarPreview() = ColocTheme {
    MapSearchBar(
        "Bell",
        listOf(Neighborhood("Belleville", "Paris 20e", GeoPoint(48.87, 2.38)), Neighborhood("Bellecour", "Lyon", GeoPoint(45.75, 4.83))),
        filtersShown = true, {}, {}, {}, {}, Modifier.padding(16.dp),
    )
}
