package fr.coloc.app.ui.fridge

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import fr.coloc.app.R
import fr.coloc.app.ui.components.ColocSwitch
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.theme.ColocTheme
import fr.coloc.app.ui.theme.colors

@Composable
internal fun AddProductDialog(onDismiss: () -> Unit, onAdd: (name: String, mine: Boolean) -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    var mine by rememberSaveable { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Label(stringResource(R.string.fridge_add_product), 21, 800) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                OutlinedTextField(
                    name, { name = it.take(80) }, label = { Text(stringResource(R.string.fridge_dialog_name)) }, singleLine = true,
                    textStyle = LocalTextStyle.current.copy(fontWeight = FontWeight.Medium),
                )
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Label(stringResource(R.string.fridge_for_me), 15, 700)
                        Label(stringResource(if (mine) R.string.fridge_mine_desc else R.string.fridge_shared_desc), 13, 500, colors.muted)
                    }
                    ColocSwitch(mine, { mine = it })
                }
            }
        },
        confirmButton = {
            TextButton(enabled = name.isNotBlank(), onClick = { onAdd(name.trim(), mine) }) { Text(stringResource(R.string.add)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

@Preview(name = "Ajouter un produit")
@Composable
private fun AddProductDialogPreview() = ColocTheme { AddProductDialog({}, { _, _ -> }) }
