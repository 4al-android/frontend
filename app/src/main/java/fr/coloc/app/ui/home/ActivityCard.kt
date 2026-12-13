package fr.coloc.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import fr.coloc.app.R
import fr.coloc.app.data.model.Activity
import fr.coloc.app.ui.components.Glyph
import fr.coloc.app.ui.components.Initials
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.components.LocalOfflineReadOnly
import fr.coloc.app.ui.components.Panel
import fr.coloc.app.ui.components.Stat
import fr.coloc.app.ui.theme.colors
import fr.coloc.app.ui.theme.memberColor
import kotlin.math.abs

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ActivityCard(activity: Activity, onThanks: () -> Unit) {
    val extra = activity.articles - activity.items.size
    val readOnly = LocalOfflineReadOnly.current
    val avatarColor = activity.author?.let { memberColor(it) } ?: colors.second
    val icon = when (activity.type) {
        "task_completed", "task_acknowledged" -> R.drawable.fig_tasks
        "fridge_item_added" -> R.drawable.fig_fridge
        "expense_added", "settlement_done" -> R.drawable.fig_euro
        "member_joined", "member_left" -> R.drawable.fig_members
        else -> R.drawable.fig_basket_activity
    }
    val subtitle = listOf(activity.timeAgo, activity.place.takeIf { activity.type == "shopping_done" }.orEmpty())
        .filter { it.isNotBlank() }
        .joinToString(" · ")

    Panel(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Initials(activity.authorInitials, avatarColor, 38.dp, 14, activity.authorPhoto)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Label(activity.title, 15, 700, line = 20)
                    if (subtitle.isNotBlank()) {
                        Label(subtitle, 12, 500, colors.muted, line = 16)
                    }
                }
                Box(Modifier.size(38.dp).background(colors.raised, CircleShape), contentAlignment = Alignment.Center) {
                    Glyph(icon, 18.dp, colors.accentText)
                }
            }
            if (activity.type == "shopping_done") {
                if (activity.items.isNotEmpty() || extra > 0) {
                    FlowRow(
                        Modifier.fillMaxWidth().background(colors.raised, RoundedCornerShape(20.dp)).padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        (activity.items + if (extra > 0) listOf("+$extra") else emptyList()).forEach { item ->
                            Label(
                                item, 12, 700,
                                modifier = Modifier.background(colors.card, CircleShape)
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
                Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Stat(stringResource(R.string.activity_articles), activity.articles.toString())
                    Stat(stringResource(R.string.activity_total), "%d,%02d".format(activity.totalCents / 100, activity.totalCents % 100), "€")
                    Stat(stringResource(R.string.activity_in_fridge), activity.inFridge.toString(), "/ ${activity.articles}", colors.accentText)
                }
            } else if (activity.place.isNotBlank()) {
                Box(Modifier.fillMaxWidth().background(colors.raised, RoundedCornerShape(16.dp)).padding(14.dp)) {
                    Label(activity.place, 13, 700)
                }
            }
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    Modifier.heightIn(min = 44.dp).then(
                        if (readOnly) Modifier else Modifier.clickable(role = Role.Button, onClick = onThanks),
                    ),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Glyph(
                        R.drawable.fig_heart,
                        18.dp,
                        tint = if (activity.thanked) colors.accentText else colors.muted,
                        description = stringResource(if (activity.thanked) R.string.activity_unthank else R.string.activity_thank),
                    )
                    Label(
                        stringResource(if (activity.thanks > 1) R.string.activity_thanks_many else R.string.activity_thanks_one, activity.thanks),
                        13,
                        700,
                        color = if (activity.thanked) colors.accentText else colors.text,
                    )
                }
                val palette = listOf(colors.accent, colors.second, colors.third)
                Row(horizontalArrangement = Arrangement.spacedBy((-6).dp)) {
                    activity.thankedByInitials.forEachIndexed { idx, init ->
                        Initials(init, palette[abs(idx) % palette.size], 28.dp, 11, activity.thankedByPhotos.getOrNull(idx))
                    }
                }
            }
        }
    }
}
