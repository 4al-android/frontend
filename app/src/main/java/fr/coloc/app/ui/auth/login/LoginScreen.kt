package fr.coloc.app.ui.auth.login

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import fr.coloc.app.ui.PagePreviews
import fr.coloc.app.ui.PreviewPage
import fr.coloc.app.ui.components.PasswordOutlinedTextField

@Composable
fun LoginScreen(onLogin: () -> Unit) {
    val email = remember { mutableStateOf("") }
    val password = remember { mutableStateOf("") }
    val stayConnected = remember { mutableStateOf(false)}
    val error = remember { mutableStateOf(false) }


    Column() {
        Text("Content de vous revoir !")
        Text("Connectez-vous pour retrouver votre coloc.")

        OutlinedTextField(
            value = email.value,
            onValueChange = { email.value = it; error.value = false },
            label = { Text("E-mail") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = error.value,
        )
        PasswordOutlinedTextField(
            value = password.value,
            onValueChange = { password.value = it; error.value = false },
            modifier = Modifier.fillMaxWidth(),
            isError = error.value,
        )
        AnimatedVisibility(visible = error.value) {
            Text("Saisissez un e-mail et un mot de passe.", color = Color.Red)
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ){
            Checkbox(
                checked = stayConnected.value,
                onCheckedChange = {stayConnected.value = !stayConnected.value}
            )
            Text("Rester connecté")
        }

        Button(
            onClick = {
                if (email.value.isBlank() || password.value.isBlank()) error.value = true
                else onLogin()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Se connecter")
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Pas encore de compte ?")
            Text("Créer un compte")
        }

    }


}

@PagePreviews
@Composable
private fun LoginScreenPreview() = PreviewPage { LoginScreen(onLogin = {}) }