package fr.coloc.app.ui.fridge

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.theme.ColocTheme

@Composable
internal fun AddProductDialog(onDismiss: () -> Unit, onAdd: (String) -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Label("Ajouter un produit", 21, 800) },
        text = {
            OutlinedTextField(
                name, { name = it.take(80) }, label = { Text("Nom du produit") }, singleLine = true,
                textStyle = LocalTextStyle.current.copy(fontWeight = FontWeight.Medium),
            )
        },
        confirmButton = {
            TextButton(enabled = name.isNotBlank(), onClick = { onAdd(name.trim()) }) { Text("Ajouter") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Annuler") } },
    )
}

@Preview(name = "Ajouter un produit")
@Composable
private fun AddProductDialogPreview() = ColocTheme { AddProductDialog({}, {}) }
