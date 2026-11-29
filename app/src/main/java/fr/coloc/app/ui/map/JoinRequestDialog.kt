package fr.coloc.app.ui.map

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.theme.ColocTheme

@Composable
internal fun JoinRequestDialog(colocName: String, onDismiss: () -> Unit, onSend: (String) -> Unit) {
    var message by rememberSaveable { mutableStateOf("Bonjour ! Votre coloc m'intéresse, est-ce qu'on peut en discuter ?") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Label("Écrire à $colocName", 21, 800) },
        text = {
            OutlinedTextField(
                message, { message = it.take(MAX_LENGTH) }, label = { Text("Ton message") }, minLines = 3,
                textStyle = LocalTextStyle.current.copy(fontWeight = FontWeight.Medium),
            )
        },
        confirmButton = {
            TextButton(enabled = message.isNotBlank(), onClick = { onSend(message) }) { Text("Envoyer la demande") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Annuler") } },
    )
}

private const val MAX_LENGTH = 500

@Preview(name = "Demande d'adhésion")
@Composable
private fun JoinRequestDialogPreview() = ColocTheme { JoinRequestDialog("Coloc des Lilas", {}, {}) }
